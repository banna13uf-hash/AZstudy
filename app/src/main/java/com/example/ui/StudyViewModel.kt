package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiDoubtRepository
import com.example.data.local.QuestionStateEntity
import com.example.data.local.SocialPdfStateEntity
import com.example.data.local.StudyDatabase
import com.example.data.repository.LoadedQuestionBank
import com.example.data.repository.StudyRepository
import com.example.model.ChapterInfo
import com.example.model.DoubtMarksOption
import com.example.model.DoubtMessage
import com.example.model.DoubtRole
import com.example.model.DoubtSession
import com.example.model.QuestionType
import com.example.model.SocialPdfDocument
import com.example.model.SocialPdfSlot
import com.example.model.StudyQuestion
import com.example.model.StudyResumeState
import com.example.model.SubjectId
import com.example.model.SubjectOverview
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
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

sealed interface DoubtSolverUiState {
    data object Idle : DoubtSolverUiState
    data object Loading : DoubtSolverUiState
    data class Streaming(val partialText: String) : DoubtSolverUiState
    data class Error(
        val message: String,
        val retryQuestionText: String? = null
    ) : DoubtSolverUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class StudyViewModel(application: Application) : AndroidViewModel(application) {
    private val database = StudyDatabase.getInstance(application)
    private val repository = StudyRepository(application, database.studyDao())
    private val aiDoubtRepository = AiDoubtRepository(application)

    private val rawBank = MutableStateFlow<LoadedQuestionBank?>(null)
    private val loadError = MutableStateFlow<String?>(null)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchSubjectFilter = MutableStateFlow<SubjectId?>(null)
    val searchSubjectFilter: StateFlow<SubjectId?> = _searchSubjectFilter

    private val _pdfStatusMessage = MutableStateFlow<String?>(null)
    val pdfStatusMessage: StateFlow<String?> = _pdfStatusMessage

    val resumeState: StateFlow<StudyResumeState?> = repository.observeResumeState().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // AI Doubt Solver States
    private val _activeDoubtSessionId = MutableStateFlow(UUID.randomUUID().toString())
    val activeDoubtSessionId: StateFlow<String> = _activeDoubtSessionId

    val doubtSessions: StateFlow<List<DoubtSession>> = repository.observeDoubtSessions().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val activeDoubtMessages: StateFlow<List<DoubtMessage>> = _activeDoubtSessionId
        .flatMapLatest { sessionId -> repository.observeDoubtMessages(sessionId) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _doubtUiState = MutableStateFlow<DoubtSolverUiState>(DoubtSolverUiState.Idle)
    val doubtUiState: StateFlow<DoubtSolverUiState> = _doubtUiState

    private val _selectedDoubtSubject = MutableStateFlow(SubjectId.MATHS_STANDARD)
    val selectedDoubtSubject: StateFlow<SubjectId> = _selectedDoubtSubject

    private val _selectedMarksOption = MutableStateFlow(DoubtMarksOption.AUTO)
    val selectedMarksOption: StateFlow<DoubtMarksOption> = _selectedMarksOption

    private val _hinglishMode = MutableStateFlow(false)
    val hinglishMode: StateFlow<Boolean> = _hinglishMode

    private val _pendingPhotoBitmap = MutableStateFlow<Bitmap?>(null)
    val pendingPhotoBitmap: StateFlow<Bitmap?> = _pendingPhotoBitmap

    private var activeDoubtJob: Job? = null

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

    fun recordStudyPosition(question: StudyQuestion) {
        viewModelScope.launch {
            repository.saveResumeState(question)
        }
    }

    fun toggleBookmark(question: StudyQuestion) {
        viewModelScope.launch {
            repository.toggleBookmark(question.id, question.subjectId)
            repository.saveResumeState(question)
        }
    }

    fun toggleCompleted(question: StudyQuestion) {
        viewModelScope.launch {
            repository.toggleCompleted(question.id, question.subjectId)
            repository.saveResumeState(question)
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
            repository.saveResumeState(question)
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

    // --- AI Doubt Solver Actions ---

    fun selectDoubtSubject(subject: SubjectId) {
        _selectedDoubtSubject.value = subject
    }

    fun selectDoubtMarks(option: DoubtMarksOption) {
        _selectedMarksOption.value = option
    }

    fun setHinglishMode(enabled: Boolean) {
        _hinglishMode.value = enabled
    }

    fun attachPhotoFromUri(uri: Uri) {
        viewModelScope.launch {
            val bmp = repository.decodeScaledBitmapFromUri(uri)
            if (bmp != null) {
                _pendingPhotoBitmap.value = bmp
            } else {
                _doubtUiState.value = DoubtSolverUiState.Error(
                    message = "Could not load the selected image. Please try another photo."
                )
            }
        }
    }

    fun attachCapturedBitmap(bitmap: Bitmap) {
        _pendingPhotoBitmap.value = repository.scaleBitmapForAi(bitmap, maxDimPx = 1280)
    }

    fun clearPendingPhoto() {
        _pendingPhotoBitmap.value = null
    }

    fun dismissDoubtError() {
        if (_doubtUiState.value is DoubtSolverUiState.Error) {
            _doubtUiState.value = DoubtSolverUiState.Idle
        }
    }

    fun newDoubtChat() {
        activeDoubtJob?.cancel()
        _activeDoubtSessionId.value = UUID.randomUUID().toString()
        _pendingPhotoBitmap.value = null
        _doubtUiState.value = DoubtSolverUiState.Idle
    }

    fun openDoubtSession(session: DoubtSession) {
        activeDoubtJob?.cancel()
        _activeDoubtSessionId.value = session.id
        _selectedDoubtSubject.value = session.subjectId
        _pendingPhotoBitmap.value = null
        _doubtUiState.value = DoubtSolverUiState.Idle
    }

    fun clearActiveDoubtChat() {
        activeDoubtJob?.cancel()
        val sessionId = _activeDoubtSessionId.value
        _pendingPhotoBitmap.value = null
        _doubtUiState.value = DoubtSolverUiState.Idle
        viewModelScope.launch {
            repository.clearSessionMessages(sessionId)
        }
    }

    fun deleteDoubtSession(sessionId: String) {
        viewModelScope.launch {
            if (_activeDoubtSessionId.value == sessionId) {
                activeDoubtJob?.cancel()
                _activeDoubtSessionId.value = UUID.randomUUID().toString()
                _doubtUiState.value = DoubtSolverUiState.Idle
            }
            repository.deleteDoubtSession(sessionId)
        }
    }

    suspend fun loadDoubtMessageBitmap(imagePath: String): Bitmap? =
        repository.loadDoubtBitmap(imagePath)

    fun sendDoubt(rawQuestionText: String, onMessageAccepted: () -> Unit = {}) {
        val cleanText = rawQuestionText.trim()
        val attachedBitmap = _pendingPhotoBitmap.value
        if (cleanText.isEmpty() && attachedBitmap == null) return
        if (_doubtUiState.value is DoubtSolverUiState.Loading ||
            _doubtUiState.value is DoubtSolverUiState.Streaming
        ) {
            return
        }

        val sessionId = _activeDoubtSessionId.value
        val subject = _selectedDoubtSubject.value
        val marksOption = _selectedMarksOption.value
        val hinglish = _hinglishMode.value

        onMessageAccepted()
        _pendingPhotoBitmap.value = null
        _doubtUiState.value = DoubtSolverUiState.Loading

        activeDoubtJob = viewModelScope.launch {
            try {
                val priorHistory = repository.getDoubtMessagesOnce(sessionId)
                val savedImagePath = attachedBitmap?.let { repository.saveDoubtBitmap(it) }
                val sessionTitle = when {
                    cleanText.isNotBlank() -> cleanText.take(48)
                    else -> "Photo Doubt • ${subject.shortTitle}"
                }

                repository.ensureDoubtSession(
                    sessionId = sessionId,
                    title = sessionTitle,
                    subjectId = subject
                )

                val displayUserText = cleanText.ifBlank {
                    "Solved question from uploaded/captured image (${subject.displayName})."
                }

                repository.appendDoubtMessage(
                    sessionId = sessionId,
                    role = DoubtRole.USER,
                    text = displayUserText,
                    subjectId = subject,
                    marksLabel = marksOption.label,
                    hinglishMode = hinglish,
                    imagePath = savedImagePath
                )

                val reply = aiDoubtRepository.streamDoubtReply(
                    historyMessages = priorHistory,
                    userQuestionText = cleanText,
                    questionBitmap = attachedBitmap,
                    subject = subject,
                    marksOption = marksOption,
                    hinglishMode = hinglish,
                    onPartialResponse = { partial ->
                        _doubtUiState.value = DoubtSolverUiState.Streaming(partial)
                    }
                )

                repository.appendDoubtMessage(
                    sessionId = sessionId,
                    role = DoubtRole.MODEL,
                    text = reply,
                    subjectId = subject,
                    marksLabel = marksOption.label,
                    hinglishMode = hinglish
                )
                repository.ensureDoubtSession(
                    sessionId = sessionId,
                    title = sessionTitle,
                    subjectId = subject
                )

                _doubtUiState.value = DoubtSolverUiState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e("StudyViewModel", "AI doubt timed out", e)
                _doubtUiState.value = DoubtSolverUiState.Error(
                    message = aiDoubtRepository.formatReadableError(e),
                    retryQuestionText = cleanText
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("StudyViewModel", "AI doubt failed", e)
                _doubtUiState.value = DoubtSolverUiState.Error(
                    message = aiDoubtRepository.formatReadableError(e),
                    retryQuestionText = cleanText
                )
            }
        }
    }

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
