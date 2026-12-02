package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.QuestionStateEntity
import com.example.data.local.SocialPdfStateEntity
import com.example.data.local.StudyDatabase
import com.example.data.repository.LoadedQuestionBank
import com.example.data.repository.StudyRepository
import com.example.model.ChapterInfo
import com.example.model.QuestionType
import com.example.model.SocialPdfDocument
import com.example.model.SocialPdfSlot
import com.example.model.StudyQuestion
import com.example.model.SubjectId
import com.example.model.SubjectOverview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface StudyLoadState {
    data object Loading : StudyLoadState
    data class Error(val message: String) : StudyLoadState
    data class Ready(
        val allQuestions: List<StudyQuestion>,
        val subjectOverviews: List<SubjectOverview>,
        val chaptersBySubject: Map<SubjectId, List<ChapterInfo>>,
        val totalQuestions: Int,
        val totalCompleted: Int,
        val totalBookmarked: Int,
        val socialPdfDocs: List<SocialPdfDocument>
    ) : StudyLoadState
}

class StudyViewModel(application: Application) : AndroidViewModel(application) {
    private val database = StudyDatabase.getInstance(application)
    private val repository = StudyRepository(application, database.studyDao())

    private val rawBank = MutableStateFlow<LoadedQuestionBank?>(null)
    private val loadError = MutableStateFlow<String?>(null)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchSubjectFilter = MutableStateFlow<SubjectId?>(null)
    val searchSubjectFilter: StateFlow<SubjectId?> = _searchSubjectFilter

    private val _pdfStatusMessage = MutableStateFlow<String?>(null)
    val pdfStatusMessage: StateFlow<String?> = _pdfStatusMessage

    val uiState: StateFlow<StudyLoadState> = combine(
        rawBank,
        loadError,
        repository.observeQuestionStates(),
        repository.observeSocialPdfStates()
    ) { bank, error, qStates, pdfStates ->
        if (error != null) {
            return@combine StudyLoadState.Error(error)
        }
        if (bank == null) {
            return@combine StudyLoadState.Loading
        }

        val stateById: Map<String, QuestionStateEntity> = qStates.associateBy { it.questionId }
        val hydratedQuestions = bank.allQuestions.map { q ->
            val st = stateById[q.id]
            if (st != null) {
                q.copy(
                    isBookmarked = st.isBookmarked,
                    isCompleted = st.isCompleted,
                    selectedMcqIndex = st.selectedMcqIndex
                )
            } else {
                q
            }
        }

        val questionsBySubject = hydratedQuestions.groupBy { it.subjectId }
        val overviews = SubjectId.questionBankSubjects.map { subject ->
            val list = questionsBySubject[subject].orEmpty()
            val dto = bank.subjects[subject]
            SubjectOverview(
                subjectId = subject,
                totalQuestions = list.size,
                completedQuestions = list.count { it.isCompleted },
                bookmarkedQuestions = list.count { it.isBookmarked },
                chapterCount = dto?.chapters?.size ?: 0
            )
        }

        val chaptersMap = linkedMapOf<SubjectId, List<ChapterInfo>>()
        for (subject in SubjectId.questionBankSubjects) {
            val dto = bank.subjects[subject] ?: continue
            val subjectQs = questionsBySubject[subject].orEmpty().groupBy { it.chapterId }
            chaptersMap[subject] = dto.chapters.map { ch ->
                val chQs = subjectQs[ch.id].orEmpty()
                ChapterInfo(
                    id = ch.id,
                    subjectId = subject,
                    number = ch.number,
                    title = ch.title,
                    totalQuestions = chQs.size,
                    completedCount = chQs.count { it.isCompleted },
                    bookmarkedCount = chQs.count { it.isBookmarked }
                )
            }
        }

        val pdfBySlot: Map<String, SocialPdfStateEntity> = pdfStates.associateBy { it.slotId }
        val pdfDocs = SocialPdfSlot.entries.map { slot ->
            val st = pdfBySlot[slot.slotId]
            if (st != null) {
                SocialPdfDocument(
                    slot = slot,
                    displayName = st.displayName,
                    isBundledAsset = st.sourceType == "ASSET",
                    pathOrAsset = st.pathOrAsset,
                    totalPages = st.totalPages,
                    lastPage = st.lastPage,
                    isAvailable = true
                )
            } else {
                SocialPdfDocument(
                    slot = slot,
                    displayName = "Not Uploaded Yet",
                    isBundledAsset = false,
                    pathOrAsset = "",
                    totalPages = 0,
                    lastPage = 0,
                    isAvailable = false
                )
            }
        }

        StudyLoadState.Ready(
            allQuestions = hydratedQuestions,
            subjectOverviews = overviews,
            chaptersBySubject = chaptersMap,
            totalQuestions = hydratedQuestions.size,
            totalCompleted = hydratedQuestions.count { it.isCompleted },
            totalBookmarked = hydratedQuestions.count { it.isBookmarked },
            socialPdfDocs = pdfDocs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StudyLoadState.Loading
    )

    init {
        viewModelScope.launch {
            runCatching {
                repository.loadQuestionBank()
            }.onSuccess { bank ->
                rawBank.value = bank
            }.onFailure { err ->
                loadError.value = err.message ?: "Unable to load study bank."
            }
        }
        viewModelScope.launch {
            runCatching {
                repository.syncBundledSocialPdfs()
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSearchSubjectFilter(subjectId: SubjectId?) {
        _searchSubjectFilter.value = subjectId
    }

    fun toggleBookmark(question: StudyQuestion) {
        viewModelScope.launch {
            repository.toggleBookmark(question.id, question.subjectId)
        }
    }

    fun toggleCompleted(question: StudyQuestion) {
        viewModelScope.launch {
            repository.toggleCompleted(question.id, question.subjectId)
        }
    }

    fun selectMcqOption(question: StudyQuestion, optionIndex: Int) {
        viewModelScope.launch {
            val isCorrect = question.correctOptionIndex == optionIndex
            repository.recordMcqSelection(
                questionId = question.id,
                subjectId = question.subjectId,
                selectedIndex = optionIndex,
                isCorrect = isCorrect
            )
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
        }
    }

    fun importSocialPdf(slot: SocialPdfSlot, uri: Uri) {
        viewModelScope.launch {
            val result = repository.importSocialPdfFromUri(slot, uri)
            result.onSuccess { doc ->
                _pdfStatusMessage.value = "Loaded ${doc.displayName} (${doc.totalPages} pages) offline."
            }.onFailure { err ->
                _pdfStatusMessage.value = err.message ?: "Could not open PDF file."
            }
        }
    }

    fun removeSocialPdf(slot: SocialPdfSlot) {
        viewModelScope.launch {
            repository.removeImportedSocialPdf(slot)
            _pdfStatusMessage.value = "${slot.label} removed."
        }
    }

    fun clearPdfStatusMessage() {
        _pdfStatusMessage.value = null
    }

    fun updateSocialPdfLastPage(slot: SocialPdfSlot, pageIndex: Int) {
        viewModelScope.launch {
            repository.updateSocialPdfLastPage(slot, pageIndex)
        }
    }

    suspend fun renderPdfPage(
        doc: SocialPdfDocument,
        pageIndex: Int,
        targetWidthPx: Int
    ): Bitmap? = repository.renderPdfPage(doc, pageIndex, targetWidthPx)

    fun filterQuestions(
        questions: List<StudyQuestion>,
        subjectId: SubjectId? = null,
        chapterId: String? = null,
        typeFilter: QuestionType? = null,
        query: String = ""
    ): List<StudyQuestion> {
        val trimmed = query.trim().lowercase()
        return questions.filter { q ->
            (subjectId == null || q.subjectId == subjectId) &&
                (chapterId == null || q.chapterId == chapterId) &&
                (typeFilter == null || q.type == typeFilter) &&
                (trimmed.isEmpty() ||
                    q.question.lowercase().contains(trimmed) ||
                    q.answer.lowercase().contains(trimmed) ||
                    q.chapterTitle.lowercase().contains(trimmed) ||
                    q.subjectId.displayName.lowercase().contains(trimmed))
        }
    }
}
