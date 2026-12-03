package com.example

import android.content.Context
import android.net.ConnectivityManager
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AiDoubtRepository
import com.example.ai.AiOfflineException
import com.example.data.local.StudyDatabase
import com.example.data.repository.StudyRepository
import com.example.model.DoubtMarksOption
import com.example.model.DoubtRole
import com.example.model.QuestionType
import com.example.model.SubjectId
import java.security.MessageDigest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QuestionBankIntegrityTest {

    private lateinit var context: Context
    private lateinit var database: StudyDatabase
    private lateinit var repository: StudyRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, StudyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = StudyRepository(context, database.studyDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `all six subjects contain exactly 200 unique MP Board questions totaling 1200`() = runTest {
        val loaded = repository.loadQuestionBank()

        assertEquals(6, loaded.subjects.size)
        assertEquals(1200, loaded.allQuestions.size)
        assertEquals(1200, loaded.allQuestions.map { it.id }.toSet().size)

        SubjectId.questionBankSubjects.forEach { subject ->
            val subjectQuestions = loaded.allQuestions.filter { it.subjectId == subject }
            assertEquals("Expected 200 questions for ${subject.displayName}", 200, subjectQuestions.size)
            assertEquals(200, subjectQuestions.map { it.id }.toSet().size)
            assertEquals(
                "Duplicate prompts found in ${subject.displayName}",
                200,
                subjectQuestions.map { it.question.trim() }.toSet().size
            )
            assertTrue(
                "Blank answers found in ${subject.displayName}",
                subjectQuestions.all { it.answer.isNotBlank() }
            )

            // Verify every MCQ has valid options and a valid correctOptionIndex
            subjectQuestions.filter { it.type == QuestionType.MCQ }.forEach { mcq ->
                assertTrue("MCQ ${mcq.id} missing options", mcq.options.size >= 2)
                val idx = mcq.correctOptionIndex
                assertNotNull("MCQ ${mcq.id} missing correctOptionIndex", idx)
                assertTrue("MCQ ${mcq.id} index out of bounds", idx!! in mcq.options.indices)
            }

            // Verify 3M/4M/5M answers follow expanded board-exam length (never 1-2 short lines)
            subjectQuestions.filter { it.marks >= 3 }.forEach { q ->
                assertTrue(
                    "Answer too short for ${q.id} (${q.marks}M): ${q.answer.length} chars",
                    q.answer.trim().length >= 90
                )
            }
            subjectQuestions.filter { it.marks == 2 }.forEach { q ->
                assertTrue(
                    "Answer too short for ${q.id} (2M): ${q.answer.length} chars",
                    q.answer.trim().length >= 45
                )
            }
        }
    }

    @Test
    fun `both social science pdfs remain completely unchanged in assets`() {
        val bundledPdfs = context.assets.list("social_science")?.sorted().orEmpty()
        assertEquals(
            listOf(
                "PDFGallery_20261030_193940_36b2b606.pdf",
                "PDFGallery_20261112_174457_9d249866.pdf"
            ),
            bundledPdfs
        )

        val expectedHashes = mapOf(
            "PDFGallery_20261030_193940_36b2b606.pdf" to
                "36b2b6060d63a610e621438fb63526dae535d47cdb1d43c6d8da697a1528e341",
            "PDFGallery_20261112_174457_9d249866.pdf" to
                "9d249866a925c84f35df1a4111b34481c735a04392c904f4f7e89650ff70dbc3"
        )

        bundledPdfs.forEach { fileName ->
            val bytes = context.assets.open("social_science/$fileName").use { it.readBytes() }
            assertTrue(bytes.size > 1_000_000)
            assertEquals("%PDF-", String(bytes.copyOfRange(0, 5), Charsets.US_ASCII))
            val actualSha256 = MessageDigest.getInstance("SHA-256")
                .digest(bytes)
                .joinToString("") { "%02x".format(it) }
            assertEquals("SHA-256 mismatch for $fileName", expectedHashes[fileName], actualSha256)
        }
    }

    @Test
    fun `bookmarking, completion, resume studying, and doubt history persist offline in Room`() = runTest {
        val loaded = repository.loadQuestionBank()
        val firstSocial = loaded.allQuestions.first { it.subjectId == SubjectId.SOCIAL_SCIENCE }

        repository.toggleBookmark(firstSocial.id, firstSocial.subjectId)
        repository.toggleCompleted(firstSocial.id, firstSocial.subjectId)
        repository.saveResumeState(firstSocial)

        val states = repository.observeQuestionStates().first()
        assertEquals(1, states.size)
        assertTrue(states.first().isBookmarked)
        assertTrue(states.first().isCompleted)

        val resume = repository.observeResumeState().first()
        assertNotNull(resume)
        assertEquals(firstSocial.id, resume?.questionId)
        assertEquals(SubjectId.SOCIAL_SCIENCE, resume?.subjectId)
        assertEquals(firstSocial.chapterId, resume?.chapterId)

        // Doubt history persistence
        val sessionId = "test_session_1"
        repository.ensureDoubtSession(
            sessionId = sessionId,
            title = "Quadratic Roots Doubt",
            subjectId = SubjectId.MATHS_STANDARD
        )
        repository.appendDoubtMessage(
            sessionId = sessionId,
            role = DoubtRole.USER,
            text = "Solve x^2 - 5x + 6 = 0",
            subjectId = SubjectId.MATHS_STANDARD,
            marksLabel = DoubtMarksOption.THREE_MARKS.label,
            hinglishMode = true,
            imagePath = null
        )
        repository.appendDoubtMessage(
            sessionId = sessionId,
            role = DoubtRole.MODEL,
            text = "Roots are x = 2 and x = 3.",
            subjectId = SubjectId.MATHS_STANDARD,
            marksLabel = DoubtMarksOption.THREE_MARKS.label,
            hinglishMode = true,
            imagePath = null
        )

        val sessions = repository.observeDoubtSessions().first()
        assertEquals(1, sessions.size)
        assertEquals(SubjectId.MATHS_STANDARD, sessions.first().subjectId)

        val messages = repository.observeDoubtMessages(sessionId).first()
        assertEquals(2, messages.size)
        assertEquals(DoubtRole.USER, messages[0].role)
        assertEquals(DoubtRole.MODEL, messages[1].role)

        repository.clearSessionMessages(sessionId)
        assertTrue(repository.observeDoubtMessages(sessionId).first().isEmpty())

        repository.deleteDoubtSession(sessionId)
        assertTrue(repository.observeDoubtSessions().first().isEmpty())
    }

    @Test
    fun `migration 1 to 2 creates resume and doubt history tables cleanly`() {
        val dbName = "migration_test.db"
        context.deleteDatabase(dbName)
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `question_states` (`questionId` TEXT NOT NULL, `subjectId` TEXT NOT NULL, `isBookmarked` INTEGER NOT NULL, `isCompleted` INTEGER NOT NULL, `selectedMcqIndex` INTEGER, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`questionId`))"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `social_pdf_states` (`slotId` TEXT NOT NULL, `displayName` TEXT NOT NULL, `sourceType` TEXT NOT NULL, `pathOrAsset` TEXT NOT NULL, `totalPages` INTEGER NOT NULL, `lastPage` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`slotId`))"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        helper.writableDatabase.close()

        val migratedDb = Room.databaseBuilder(context, StudyDatabase::class.java, dbName)
            .addMigrations(StudyDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()

        runTest {
            val migratedRepo = StudyRepository(context, migratedDb.studyDao())
            migratedRepo.ensureDoubtSession("m_sess", "Test", SubjectId.SCIENCE)
            assertEquals(1, migratedRepo.observeDoubtSessions().first().size)
        }
        migratedDb.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun `ai doubt repository reports clear offline error when internet is unavailable`() = runTest {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        shadowOf(cm).setDefaultNetworkActive(false)
        shadowOf(cm).clearAllNetworks()

        val aiRepo = AiDoubtRepository(context)
        try {
            aiRepo.streamDoubtReply(
                historyMessages = emptyList(),
                userQuestionText = "State Ohm's Law.",
                questionBitmap = null,
                subject = SubjectId.SCIENCE,
                marksOption = DoubtMarksOption.THREE_MARKS,
                hinglishMode = false,
                onPartialResponse = {}
            )
            fail("Expected AiOfflineException when offline")
        } catch (e: AiOfflineException) {
            val msg = aiRepo.formatReadableError(e)
            assertTrue(msg.contains("No internet connection", ignoreCase = true))
        }
    }
}
