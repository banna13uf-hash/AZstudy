package com.example.model

import com.squareup.moshi.JsonClass

enum class QuestionType(val label: String, val shortLabel: String) {
    MCQ("Multiple Choice", "MCQ"),
    FILL_BLANK("Fill in the Blank", "Fill Blank"),
    TRUE_FALSE("True / False", "T/F"),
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
    val isPdfOnly: Boolean = false
) {
    MATHS_STANDARD(
        id = "maths_standard",
        displayName = "Mathematics Standard",
        shortTitle = "Maths Std",
        subtitle = "14 Chapters • 100 Qs & Solutions",
        assetPath = "questions/maths_standard.json"
    ),
    SCIENCE(
        id = "science",
        displayName = "Science",
        shortTitle = "Science",
        subtitle = "13 Chapters • Physics, Chem & Bio",
        assetPath = "questions/science.json"
    ),
    HINDI(
        id = "hindi",
        displayName = "Hindi",
        shortTitle = "Hindi",
        subtitle = "11 Units • Kshitij, Kritika & Grammar",
        assetPath = "questions/hindi.json"
    ),
    ENGLISH(
        id = "english",
        displayName = "English",
        shortTitle = "English",
        subtitle = "10 Units • First Flight, Footprints & Grammar",
        assetPath = "questions/english.json"
    ),
    SANSKRIT(
        id = "sanskrit",
        displayName = "Sanskrit",
        shortTitle = "Sanskrit",
        subtitle = "11 Units • Shemushi & Vyakaran",
        assetPath = "questions/sanskrit.json"
    ),
    SOCIAL_SCIENCE(
        id = "social_science",
        displayName = "Social Science",
        shortTitle = "Social Sci",
        subtitle = "Strict PDF Mode • Unchanged Source PDFs",
        assetPath = null,
        isPdfOnly = true
    );

    companion object {
        fun fromId(id: String): SubjectId =
            entries.firstOrNull { it.id == id } ?: MATHS_STANDARD

        val questionBankSubjects: List<SubjectId>
            get() = entries.filter { !it.isPdfOnly }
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
