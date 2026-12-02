package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {
    @Query("SELECT * FROM question_states")
    fun observeAllQuestionStates(): Flow<List<QuestionStateEntity>>

    @Query("SELECT * FROM question_states WHERE questionId = :questionId LIMIT 1")
    suspend fun getQuestionState(questionId: String): QuestionStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuestionState(state: QuestionStateEntity)

    @Query("UPDATE question_states SET isCompleted = 0, selectedMcqIndex = NULL")
    suspend fun resetAllProgress()

    @Query("SELECT * FROM social_pdf_states")
    fun observeSocialPdfStates(): Flow<List<SocialPdfStateEntity>>

    @Query("SELECT * FROM social_pdf_states WHERE slotId = :slotId LIMIT 1")
    suspend fun getSocialPdfState(slotId: String): SocialPdfStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSocialPdfState(state: SocialPdfStateEntity)

    @Query("DELETE FROM social_pdf_states WHERE slotId = :slotId")
    suspend fun deleteSocialPdfState(slotId: String)
}
