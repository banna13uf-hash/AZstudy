package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import com.example.data.local.DoubtMessageEntity
import com.example.data.local.DoubtSessionEntity
import com.example.data.local.QuestionStateEntity
import com.example.data.local.SocialPdfStateEntity
import com.example.data.local.StudyDao
import com.example.data.local.StudyResumeEntity
import com.example.model.DoubtMessage
import com.example.model.DoubtRole
import com.example.model.DoubtSession
import com.example.model.QuestionType
import com.example.model.SocialPdfDocument
import com.example.model.SocialPdfSlot
import com.example.model.StudyQuestion
import com.example.model.StudyResumeState
import com.example.model.SubjectBankDto
import com.example.model.SubjectId
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.roundToInt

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

    fun observeResumeState(): Flow<StudyResumeState?> =
        studyDao.observeResumeState().map { entity ->
            entity?.let {
                StudyResumeState(
                    subjectId = SubjectId.fromId(it.subjectId),
                    chapterId = it.chapterId,
                    chapterTitle = it.chapterTitle,
                    questionId = it.questionId,
                    questionPrompt = it.questionPrompt,
                    updatedAt = it.updatedAt
                )
            }
        }

    suspend fun saveResumeState(question: StudyQuestion) {
        studyDao.upsertResumeState(
            StudyResumeEntity(
                id = 1,
                subjectId = question.subjectId.id,
                chapterId = question.chapterId,
                chapterTitle = question.chapterTitle,
                questionId = question.id,
                questionPrompt = question.question,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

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

    // --- AI Doubt History Persistence ---

    fun observeDoubtSessions(): Flow<List<DoubtSession>> =
        studyDao.observeDoubtSessions().map { list ->
            list.map {
                DoubtSession(
                    id = it.id,
                    title = it.title,
                    subjectId = SubjectId.fromId(it.subjectId),
                    createdAt = it.createdAt,
                    updatedAt = it.updatedAt
                )
            }
        }

    fun observeDoubtMessages(sessionId: String): Flow<List<DoubtMessage>> =
        studyDao.observeDoubtMessages(sessionId).map { list ->
            list.map { it.toDomain() }
        }

    suspend fun getDoubtMessagesOnce(sessionId: String): List<DoubtMessage> =
        studyDao.getDoubtMessagesOnce(sessionId).map { it.toDomain() }

    suspend fun ensureDoubtSession(
        sessionId: String,
        title: String,
        subjectId: SubjectId
    ) {
        val existing = studyDao.getDoubtSession(sessionId)
        val now = System.currentTimeMillis()
        if (existing == null) {
            studyDao.upsertDoubtSession(
                DoubtSessionEntity(
                    id = sessionId,
                    title = title,
                    subjectId = subjectId.id,
                    createdAt = now,
                    updatedAt = now
                )
            )
        } else {
            val resolvedTitle = if (existing.title == "New Doubt Session" && title.isNotBlank()) {
                title
            } else {
                existing.title
            }
            studyDao.upsertDoubtSession(
                existing.copy(
                    title = resolvedTitle,
                    subjectId = subjectId.id,
                    updatedAt = now
                )
            )
        }
    }

    suspend fun appendDoubtMessage(
        sessionId: String,
        role: DoubtRole,
        text: String,
        subjectId: SubjectId,
        marksLabel: String,
        hinglishMode: Boolean,
        imagePath: String? = null
    ): DoubtMessage {
        val now = System.currentTimeMillis()
        val entity = DoubtMessageEntity(
            sessionId = sessionId,
            role = role.name,
            text = text,
            subjectId = subjectId.id,
            marksLabel = marksLabel,
            hinglishMode = hinglishMode,
            imagePath = imagePath,
            createdAt = now
        )
        val rowId = studyDao.insertDoubtMessage(entity)
        return entity.copy(id = rowId).toDomain()
    }

    suspend fun clearSessionMessages(sessionId: String) = withContext(Dispatchers.IO) {
        val msgs = studyDao.getDoubtMessagesOnce(sessionId)
        msgs.forEach { msg ->
            msg.imagePath?.let { path -> runCatching { File(path).delete() } }
        }
        studyDao.deleteMessagesForSession(sessionId)
        val existing = studyDao.getDoubtSession(sessionId)
        if (existing != null) {
            studyDao.upsertDoubtSession(
                existing.copy(
                    title = "New Doubt Session",
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteDoubtSession(sessionId: String) = withContext(Dispatchers.IO) {
        val msgs = studyDao.getDoubtMessagesOnce(sessionId)
        msgs.forEach { msg ->
            msg.imagePath?.let { path -> runCatching { File(path).delete() } }
        }
        studyDao.deleteMessagesForSession(sessionId)
        studyDao.deleteDoubtSession(sessionId)
    }

    suspend fun saveDoubtBitmap(bitmap: Bitmap): String? = withContext(Dispatchers.IO) {
        runCatching {
            val scaled = scaleBitmapForAi(bitmap, maxDimPx = 1280)
            val dir = File(context.filesDir, "doubt_images").apply { mkdirs() }
            val outFile = File(dir, "doubt_${UUID.randomUUID()}.jpg")
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 85, fos)
            }
            outFile.absolutePath
        }.getOrNull()
    }

    suspend fun loadDoubtBitmap(imagePath: String): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(imagePath)
            if (!file.exists()) return@runCatching null
            BitmapFactory.decodeFile(file.absolutePath)
        }.getOrNull()
    }

    suspend fun decodeScaledBitmapFromUri(uri: Uri, maxDimPx: Int = 1280): Bitmap? =
        withContext(Dispatchers.IO) {
            runCatching {
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOpts)
                }
                val largest = max(boundsOpts.outWidth, boundsOpts.outHeight)
                var sampleSize = 1
                if (largest > maxDimPx) {
                    while (largest / sampleSize > maxDimPx * 2) {
                        sampleSize *= 2
                    }
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: return@runCatching null
                scaleBitmapForAi(raw, maxDimPx)
            }.getOrNull()
        }

    fun scaleBitmapForAi(bitmap: Bitmap, maxDimPx: Int = 1280): Bitmap {
        val maxSide = max(bitmap.width, bitmap.height)
        if (maxSide <= maxDimPx) return bitmap
        val ratio = maxDimPx.toFloat() / maxSide.toFloat()
        val targetW = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private fun DoubtMessageEntity.toDomain(): DoubtMessage = DoubtMessage(
        id = id,
        sessionId = sessionId,
        role = runCatching { DoubtRole.valueOf(role) }.getOrDefault(DoubtRole.USER),
        text = text,
        subjectId = SubjectId.fromId(subjectId),
        marksLabel = marksLabel,
        hinglishMode = hinglishMode,
        imagePath = imagePath,
        createdAt = createdAt
    )

    // --- Social Science Strict PDF Vault ---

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
