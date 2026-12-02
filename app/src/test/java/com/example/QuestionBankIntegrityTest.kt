package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.StudyDatabase
import com.example.data.repository.StudyRepository
import com.example.model.SubjectId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QuestionBankIntegrityTest {

    private lateinit var database: StudyDatabase
    private lateinit var repository: StudyRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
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
    fun `all five question bank subjects contain exactly 100 unique questions each`() = runTest {
        val loaded = repository.loadQuestionBank()

        assertEquals(5, loaded.subjects.size)
        assertEquals(500, loaded.allQuestions.size)

        SubjectId.questionBankSubjects.forEach { subject ->
            val subjectQuestions = loaded.allQuestions.filter { it.subjectId == subject }
            assertEquals("Expected 100 questions for ${subject.displayName}", 100, subjectQuestions.size)
            assertEquals(100, subjectQuestions.map { it.id }.toSet().size)
            assertEquals(100, subjectQuestions.map { it.question.trim() }.toSet().size)
            assertTrue(subjectQuestions.all { it.answer.isNotBlank() })
        }

        // Strict rule: Social Science must never have invented questions in the question bank
        assertFalse(loaded.subjects.containsKey(SubjectId.SOCIAL_SCIENCE))
        assertTrue(loaded.allQuestions.none { it.subjectId == SubjectId.SOCIAL_SCIENCE })
    }

    @Test
    fun `both social science pdfs are bundled unchanged in assets`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bundledPdfs = context.assets.list("social_science")?.sorted().orEmpty()
        assertEquals(
            listOf(
                "PDFGallery_20261030_193940_36b2b606.pdf",
                "PDFGallery_20261112_174457_9d249866.pdf"
            ),
            bundledPdfs
        )
        bundledPdfs.forEach { fileName ->
            val header = context.assets.open("social_science/$fileName").use { input ->
                val buf = ByteArray(5)
                input.read(buf)
                String(buf, Charsets.US_ASCII)
            }
            assertEquals("%PDF-", header)
        }
    }

    @Test
    fun `bookmarking and completion persist offline in Room`() = runTest {
        repository.toggleBookmark("math_001", SubjectId.MATHS_STANDARD)
        repository.toggleCompleted("math_001", SubjectId.MATHS_STANDARD)

        val states = repository.observeQuestionStates().first()
        assertEquals(1, states.size)
        assertTrue(states.first().isBookmarked)
        assertTrue(states.first().isCompleted)
    }
}
