package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import com.example.data.local.QuestionStateEntity
import com.example.data.local.SocialPdfStateEntity
import com.example.data.local.StudyDao
import com.example.model.ChapterInfo
import com.example.model.QuestionType
import com.example.model.SocialPdfDocument
import com.example.model.SocialPdfSlot
import com.example.model.StudyQuestion
import com.example.model.SubjectBankDto
import com.example.model.SubjectId
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

data class LoadedQuestionBank(
    val subjects: Map<SubjectId, SubjectBankDto>,
    val allQuestions: List<StudyQuestion>
)

class StudyRepository(
    private val context: Context,
    private val studyDao: StudyDao
) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val bankAdapter = moshi.adapter(SubjectBankDto::class.java)

    @Volatile
    private var cachedBank: LoadedQuestionBank? = null

    fun observeQuestionStates(): Flow<List<QuestionStateEntity>> =
        studyDao.observeAllQuestionStates()

    fun observeSocialPdfStates(): Flow<List<SocialPdfStateEntity>> =
        studyDao.observeSocialPdfStates()

    suspend fun loadQuestionBank(): LoadedQuestionBank = withContext(Dispatchers.IO) {
        cachedBank?.let { return@withContext it }

        val subjectMap = linkedMapOf<SubjectId, SubjectBankDto>()
        val flatQuestions = mutableListOf<StudyQuestion>()

        for (subject in SubjectId.questionBankSubjects) {
            val assetPath = subject.assetPath ?: continue
            val jsonText = context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use {
                it.readText()
            }
            val dto = bankAdapter.fromJson(jsonText)
                ?: error("Failed to parse $assetPath")
            subjectMap[subject] = dto

            var counter = 0
            for (chapter in dto.chapters) {
                for (q in chapter.questions) {
                    counter++
                    flatQuestions.add(
                        StudyQuestion(
                            id = q.id,
                            subjectId = subject,
                            chapterId = chapter.id,
                            chapterNumber = chapter.number,
                            chapterTitle = chapter.title,
                            numberInSubject = counter,
                            type = QuestionType.fromWire(q.type),
                            marks = q.marks,
                            question = q.question,
                            options = q.options.orEmpty(),
                            correctOptionIndex = q.correctOptionIndex,
                            answer = q.answer,
                            solution = q.solution
                        )
                    )
                }
            }
        }

        val loaded = LoadedQuestionBank(subjectMap, flatQuestions)
        cachedBank = loaded
        loaded
    }

    suspend fun toggleBookmark(questionId: String, subjectId: SubjectId) {
        val current = studyDao.getQuestionState(questionId)
        val updated = (current ?: QuestionStateEntity(
            questionId = questionId,
            subjectId = subjectId.id
        )).copy(
            isBookmarked = !(current?.isBookmarked ?: false),
            updatedAt = System.currentTimeMillis()
        )
        studyDao.upsertQuestionState(updated)
    }

    suspend fun toggleCompleted(questionId: String, subjectId: SubjectId) {
        val current = studyDao.getQuestionState(questionId)
        val updated = (current ?: QuestionStateEntity(
            questionId = questionId,
            subjectId = subjectId.id
        )).copy(
            isCompleted = !(current?.isCompleted ?: false),
            updatedAt = System.currentTimeMillis()
        )
        studyDao.upsertQuestionState(updated)
    }

    suspend fun recordMcqSelection(
        questionId: String,
        subjectId: SubjectId,
        selectedIndex: Int,
        isCorrect: Boolean
    ) {
        val current = studyDao.getQuestionState(questionId)
        val updated = (current ?: QuestionStateEntity(
            questionId = questionId,
            subjectId = subjectId.id
        )).copy(
            selectedMcqIndex = selectedIndex,
            isCompleted = (current?.isCompleted ?: false) || isCorrect,
            updatedAt = System.currentTimeMillis()
        )
        studyDao.upsertQuestionState(updated)
    }

    suspend fun resetAllProgress() {
        studyDao.resetAllProgress()
    }

    /**
     * Discovers any pre-bundled PDFs placed in assets/social_science/ without altering
     * their pages or order, and ensures they are registered in Room for offline reading.
     */
    suspend fun syncBundledSocialPdfs() = withContext(Dispatchers.IO) {
        val bundledFiles = runCatching {
            context.assets.list("social_science")?.filter {
                it.endsWith(".pdf", ignoreCase = true)
            }?.sorted() ?: emptyList()
        }.getOrDefault(emptyList())

        SocialPdfSlot.entries.forEachIndexed { index, slot ->
            val assetFile = bundledFiles.getOrNull(index) ?: return@forEachIndexed
            val assetFullPath = "social_science/$assetFile"
            runCatching {
                val existing = studyDao.getSocialPdfState(slot.slotId)
                // Do not overwrite if user manually imported a local override
                if (existing != null && existing.sourceType == "LOCAL_FILE" && File(existing.pathOrAsset).exists()) {
                    return@runCatching
                }
                val offlineCopy = ensureAssetCopiedToFiles(assetFullPath, "${slot.slotId}_bundled.pdf")
                val pageCount = countPdfPages(offlineCopy)
                if (existing == null || existing.pathOrAsset != assetFullPath || existing.totalPages != pageCount) {
                    studyDao.upsertSocialPdfState(
                        SocialPdfStateEntity(
                            slotId = slot.slotId,
                            displayName = assetFile,
                            sourceType = "ASSET",
                            pathOrAsset = assetFullPath,
                            totalPages = pageCount,
                            lastPage = existing?.lastPage ?: 0
                        )
                    )
                }
            }
        }
    }

    suspend fun importSocialPdfFromUri(slot: SocialPdfSlot, uri: Uri): Result<SocialPdfDocument> =
        withContext(Dispatchers.IO) {
            runCatching {
                val targetDir = File(context.filesDir, "social_science").apply { mkdirs() }
                val targetFile = File(targetDir, "${slot.slotId}.pdf")
                val displayName = queryDisplayName(uri) ?: "${slot.label}.pdf"

                context.contentResolver.openInputStream(uri)?.use { input ->
                    targetFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: error("Unable to read selected PDF file")

                val pageCount = countPdfPages(targetFile)
                require(pageCount > 0) { "Selected PDF contains no readable pages." }

                val entity = SocialPdfStateEntity(
                    slotId = slot.slotId,
                    displayName = displayName,
                    sourceType = "LOCAL_FILE",
                    pathOrAsset = targetFile.absolutePath,
                    totalPages = pageCount,
                    lastPage = 0
                )
                studyDao.upsertSocialPdfState(entity)

                SocialPdfDocument(
                    slot = slot,
                    displayName = displayName,
                    isBundledAsset = false,
                    pathOrAsset = targetFile.absolutePath,
                    totalPages = pageCount,
                    lastPage = 0,
                    isAvailable = true
                )
            }
        }

    suspend fun removeImportedSocialPdf(slot: SocialPdfSlot) = withContext(Dispatchers.IO) {
        val current = studyDao.getSocialPdfState(slot.slotId)
        if (current != null && current.sourceType == "LOCAL_FILE") {
            File(current.pathOrAsset).delete()
            studyDao.deleteSocialPdfState(slot.slotId)
            syncBundledSocialPdfs()
        }
    }

    suspend fun updateSocialPdfLastPage(slot: SocialPdfSlot, pageIndex: Int) {
        val current = studyDao.getSocialPdfState(slot.slotId) ?: return
        studyDao.upsertSocialPdfState(
            current.copy(
                lastPage = pageIndex.coerceIn(0, (current.totalPages - 1).coerceAtLeast(0)),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun renderPdfPage(
        doc: SocialPdfDocument,
        pageIndex: Int,
        targetWidthPx: Int
    ): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val file = if (doc.isBundledAsset) {
                ensureAssetCopiedToFiles(doc.pathOrAsset, "${doc.slot.slotId}_bundled.pdf")
            } else {
                File(doc.pathOrAsset)
            }
            if (!file.exists()) return@runCatching null

            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    if (pageIndex < 0 || pageIndex >= renderer.pageCount) return@runCatching null
                    renderer.openPage(pageIndex).use { page ->
                        val safeWidth = targetWidthPx.coerceIn(480, 1800)
                        val aspect = page.height.toFloat() / page.width.toFloat().coerceAtLeast(1f)
                        val heightPx = (safeWidth * aspect).toInt().coerceAtLeast(1)
                        val bitmap = Bitmap.createBitmap(safeWidth, heightPx, Bitmap.Config.ARGB_8888)
                        bitmap.eraseColor(Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmap
                    }
                }
            }
        }.getOrNull()
    }

    private fun ensureAssetCopiedToFiles(assetPath: String, fileName: String): File {
        val outDir = File(context.filesDir, "social_science_bundled").apply { mkdirs() }
        val outFile = File(outDir, fileName)
        if (!outFile.exists() || outFile.length() == 0L) {
            val tmpFile = File(outDir, "$fileName.tmp")
            context.assets.open(assetPath).use { input ->
                tmpFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            if (outFile.exists()) outFile.delete()
            tmpFile.renameTo(outFile)
        }
        return outFile
    }

    private fun countPdfPages(file: File): Int {
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                renderer.pageCount
            }
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0 && cursor.moveToFirst()) {
                    cursor.getString(nameIndex)
                } else {
                    null
                }
            }
        }.getOrNull()
    }
}
