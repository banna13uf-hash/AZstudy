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

    // Resume Studying State
    @Query("SELECT * FROM study_resume_state WHERE id = 1 LIMIT 1")
    fun observeResumeState(): Flow<StudyResumeEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertResumeState(state: StudyResumeEntity)

    // AI Doubt History
    @Query("SELECT * FROM doubt_sessions ORDER BY updatedAt DESC")
    fun observeDoubtSessions(): Flow<List<DoubtSessionEntity>>

    @Query("SELECT * FROM doubt_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getDoubtSession(sessionId: String): DoubtSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDoubtSession(session: DoubtSessionEntity)

    @Query("DELETE FROM doubt_sessions WHERE id = :sessionId")
    suspend fun deleteDoubtSession(sessionId: String)

    @Query("SELECT * FROM doubt_messages WHERE sessionId = :sessionId ORDER BY createdAt ASC, id ASC")
    fun observeDoubtMessages(sessionId: String): Flow<List<DoubtMessageEntity>>

    @Query("SELECT * FROM doubt_messages WHERE sessionId = :sessionId ORDER BY createdAt ASC, id ASC")
    suspend fun getDoubtMessagesOnce(sessionId: String): List<DoubtMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoubtMessage(message: DoubtMessageEntity): Long

    @Query("DELETE FROM doubt_messages WHERE sessionId = :sessionId")
    suspend fun deleteMessagesForSession(sessionId: String)
}
