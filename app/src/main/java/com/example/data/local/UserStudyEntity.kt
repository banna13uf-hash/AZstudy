package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "question_states")
data class QuestionStateEntity(
    @PrimaryKey val questionId: String,
    val subjectId: String,
    val isBookmarked: Boolean = false,
    val isCompleted: Boolean = false,
    val selectedMcqIndex: Int? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "social_pdf_states")
data class SocialPdfStateEntity(
    @PrimaryKey val slotId: String,
    val displayName: String,
    val sourceType: String, // "ASSET" or "LOCAL_FILE"
    val pathOrAsset: String,
    val totalPages: Int,
    val lastPage: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_resume_state")
data class StudyResumeEntity(
    @PrimaryKey val id: Int = 1,
    val subjectId: String,
    val chapterId: String,
    val chapterTitle: String,
    val questionId: String,
    val questionPrompt: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "doubt_sessions")
data class DoubtSessionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subjectId: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "doubt_messages")
data class DoubtMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sessionId: String,
    val role: String, // "USER" or "MODEL"
    val text: String,
    val subjectId: String,
    val marksLabel: String,
    val hinglishMode: Boolean,
    val imagePath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
