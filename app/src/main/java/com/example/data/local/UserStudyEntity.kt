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
