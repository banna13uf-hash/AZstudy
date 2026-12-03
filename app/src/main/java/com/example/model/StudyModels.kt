package com.example.model

import com.squareup.moshi.JsonClass

enum class QuestionType(val label: String, val shortLabel: String) {
    MCQ("Multiple Choice", "MCQ"),
    FILL_BLANK("Fill in the Blank", "Fill Blank"),
    TRUE_FALSE("True / False", "T/F"),
    ONE_WORD("One-Word Answer", "One Word"),
    VERY_SHORT("Very Short Answer", "Very Short"),
    SHORT("Short Answer", "Short"),
    LONG("Long Answer", "Long");

    companion object {
        fun fromWire(value: String): QuestionType =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: SHORT
    }
}

enum class SubjectId(
    val id: String,
    val displayName: String,
    val shortTitle: String,
    val subtitle: String,
    val assetPath: String?,
    val isPdfOnly: Boolean = false,
    val hasPdfVault: Boolean = false
) {
    MATHS_STANDARD(
        id = "maths_standard",
        displayName = "Mathematics Standard",
        shortTitle = "Maths Std",
        subtitle = "14 Chapters • 200 Qs & Solutions",
        assetPath = "questions/maths_standard.json"
    ),
    SCIENCE(
        id = "science",
        displayName = "Science",
        shortTitle = "Science",
        subtitle = "13 Chapters • 200 Qs (Phy, Chem & Bio)",
        assetPath = "questions/science.json"
    ),
    SOCIAL_SCIENCE(
        id = "social_science",
        displayName = "Social Science",
        shortTitle = "Social Sci",
        subtitle = "21 Chapters • 200 Qs + Strict PDF Vault",
        assetPath = "questions/social_science.json",
        isPdfOnly = false,
        hasPdfVault = true
    ),
    HINDI(
        id = "hindi",
        displayName = "Hindi",
        shortTitle = "Hindi",
        subtitle = "11 Units • 200 Qs (Kshitij, Kritika & Grammar)",
        assetPath = "questions/hindi.json"
    ),
    ENGLISH(
        id = "english",
        displayName = "English",
        shortTitle = "English",
        subtitle = "10 Units • 200 Qs (First Flight & Grammar)",
        assetPath = "questions/english.json"
    ),
    SANSKRIT(
        id = "sanskrit",
        displayName = "Sanskrit",
        shortTitle = "Sanskrit",
        subtitle = "11 Units • 200 Qs (Shemushi & Vyakaran)",
        assetPath = "questions/sanskrit.json"
    );

    companion object {
        fun fromId(id: String): SubjectId =
            entries.firstOrNull { it.id == id } ?: MATHS_STANDARD

        val questionBankSubjects: List<SubjectId>
            get() = entries.filter { it.assetPath != null }
    }
}

@JsonClass(generateAdapter = true)
data class SubjectBankDto(
    val subjectId: String,
    val subjectName: String,
    val chapters: List<ChapterDto>
)

@JsonClass(generateAdapter = true)
data class ChapterDto(
    val id: String,
    val number: Int,
    val title: String,
    val questions: List<QuestionDto>
)

@JsonClass(generateAdapter = true)
data class QuestionDto(
    val id: String,
    val type: String,
    val marks: Int,
    val question: String,
    val options: List<String>? = null,
    val correctOptionIndex: Int? = null,
    val answer: String,
    val solution: String? = null
)

data class ChapterInfo(
    val id: String,
    val subjectId: SubjectId,
    val number: Int,
    val title: String,
    val totalQuestions: Int,
    val completedCount: Int,
    val bookmarkedCount: Int
)

data class StudyQuestion(
    val id: String,
    val subjectId: SubjectId,
    val chapterId: String,
    val chapterNumber: Int,
    val chapterTitle: String,
    val numberInSubject: Int,
    val type: QuestionType,
    val marks: Int,
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int?,
    val answer: String,
    val solution: String?,
    val isBookmarked: Boolean = false,
    val isCompleted: Boolean = false,
    val selectedMcqIndex: Int? = null
)

data class SubjectOverview(
    val subjectId: SubjectId,
    val totalQuestions: Int,
    val completedQuestions: Int,
    val bookmarkedQuestions: Int,
    val chapterCount: Int
)

data class StudyResumeState(
    val subjectId: SubjectId,
    val chapterId: String,
    val chapterTitle: String,
    val questionId: String,
    val questionPrompt: String,
    val updatedAt: Long
)

enum class SocialPdfSlot(val slotId: String, val label: String) {
    PDF_1("pdf_1", "Social Science PDF 1"),
    PDF_2("pdf_2", "Social Science PDF 2");

    companion object {
        fun fromSlotId(slotId: String): SocialPdfSlot =
            entries.firstOrNull { it.slotId == slotId } ?: PDF_1
    }
}

data class SocialPdfDocument(
    val slot: SocialPdfSlot,
    val displayName: String,
    val isBundledAsset: Boolean,
    val pathOrAsset: String,
    val totalPages: Int,
    val lastPage: Int,
    val isAvailable: Boolean
)

enum class DoubtMarksOption(val label: String, val instruction: String) {
    AUTO("Auto", "Detect the appropriate MP Board mark weightage (1M, 2M, 3M, 4M or 5M) from the question."),
    ONE_MARK("1 Mark", "Format strictly as an MP Board 1-mark precise answer plus a short 'Why this is correct' note."),
    TWO_MARKS("2 Marks", "Format strictly as an MP Board 2-mark answer with 2 clear meaningful points or full calculation."),
    THREE_MARKS("3 Marks", "Format strictly as an MP Board 3-mark answer with 3 well-explained points or full derivation/diagram labels."),
    FOUR_MARKS("4 Marks", "Format strictly as an MP Board 4-mark comprehensive structured answer with key points, steps or examples."),
    FIVE_MARKS("5 Marks", "Format strictly as an MP Board 5-mark long board-exam-ready answer with Introduction, detailed numbered headings/steps and Conclusion.")
}

enum class DoubtRole {
    USER,
    MODEL
}

data class DoubtSession(
    val id: String,
    val title: String,
    val subjectId: SubjectId,
    val createdAt: Long,
    val updatedAt: Long
)

data class DoubtMessage(
    val id: Long,
    val sessionId: String,
    val role: DoubtRole,
    val text: String,
    val subjectId: SubjectId,
    val marksLabel: String,
    val hinglishMode: Boolean,
    val imagePath: String?,
    val createdAt: Long
)
