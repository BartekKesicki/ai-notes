package com.sek.bar.ai_notes.presentation.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sek.bar.ai_notes.SyncWorkScheduler
import com.sek.bar.ai_notes.core.result.AppResult
import com.sek.bar.ai_notes.core.result.ErrorCode
import com.sek.bar.ai_notes.core.result.SyncResult
import com.sek.bar.ai_notes.data.repository.AiSummaryRepository
import com.sek.bar.ai_notes.data.repository.NotesRepository
import com.sek.bar.ai_notes.presentation.model.AiSummaryStatus
import com.sek.bar.ai_notes.presentation.model.PollingResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotesViewModel @Inject constructor(
    private val repository: NotesRepository,
    private val aiSummaryRepository: AiSummaryRepository,
    private val syncWorkScheduler: SyncWorkScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotesUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<NotesUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val _aiSummaryStates =
        MutableStateFlow<Map<Long, AiSummaryUiState>>(emptyMap())

    val aiSummaryStates = _aiSummaryStates.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeLocalNotes().collect { notes ->
                _uiState.update { currentState ->
                    currentState.copy(notes = notes)
                }
            }
        }
    }

    fun syncPendingNotes() {
        viewModelScope.launch {
            clearSaveFeedback()
            val message = when (val result = repository.syncPendingNotes()) {
                is SyncResult.Completed ->
                    "Synchronization completed: ${result.syncedCount} notes"

                is SyncResult.CompletedWithErrors ->
                    "Synchronized: ${result.syncedCount}. " +
                            "Temporary errors: ${result.transientErrorCount}. " +
                            "Permanent errors: ${result.permanentErrorCount}."

                SyncResult.AuthError ->
                    "Authentication required. Please log in again."

                SyncResult.UnexpectedError ->
                    "Unexpected synchronization error."
            }


            _events.send(NotesUiEvent.ShowSnackbar(message))
        }
    }

    fun createNote(title: String, content: String) {
        val normalizedTitle = title.trim()
        val normalizedContent = content.trim()

        if (normalizedTitle.isBlank() || normalizedContent.isBlank()) {
            _uiState.update {
                it.copy(
                    saveError = ErrorCode.UNKNOWN,
                    saveMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    saveError = null,
                    saveMessage = null
                )
            }

            try {
                when (
                    val result = repository.createNote(
                        title = normalizedTitle,
                        content = normalizedContent
                    )
                ) {
                    is AppResult.Success -> {
                        syncWorkScheduler.scheduleSync()
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                saveError = null,
                                saveMessage = "Note saved locally (not yet synchronized with server)."
                            )
                        }
                    }

                    is AppResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                saveError = result.errorCode,
                                saveMessage = null
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isRefreshing = false,
                        saveError = ErrorCode.INTERNAL_ERROR,
                        saveMessage = null
                    )
                }
            }
        }
    }


    fun refreshRemoteNotes() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRefreshing = true,
                    refreshError = null,
                    saveMessage = null,
                    saveError = null
                )
            }

            try {
                when (val result = repository.getNotes()) {
                    is AppResult.Success -> {
                        _uiState.update {
                            it.copy(
                                isRefreshing = false,
                                refreshError = null
                            )
                        }
                    }

                    is AppResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isRefreshing = false,
                                refreshError = result.errorCode
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        refreshError = ErrorCode.INTERNAL_ERROR
                    )
                }
            }
        }
    }

    fun startPolling(summaryId: Long, noteLocalId: Long) {
        viewModelScope.launch {
            updateSummaryState(
                noteLocalId,
                AiSummaryUiState.Processing
            )
            try {
                when (val pollResult = aiSummaryRepository.pollSummary(
                    summaryId = summaryId,
                    noteLocalId = noteLocalId,
                    onStatusChanged = { status ->
                        when (status) {
                            AiSummaryStatus.PENDING -> {
                                updateSummaryState(
                                    noteLocalId,
                                    AiSummaryUiState.Pending
                                )
                            }

                            AiSummaryStatus.PROCESSING -> {
                                updateSummaryState(
                                    noteLocalId,
                                    AiSummaryUiState.Processing
                                )
                            }

                            else -> Unit
                        }
                    })) {
                    is PollingResult.Completed -> {
                        updateSummaryState(
                            noteLocalId,
                            AiSummaryUiState.Completed(pollResult.text)
                        )
                    }

                    is PollingResult.Failed -> {
                        updateSummaryState(
                            noteLocalId,
                            AiSummaryUiState.Failed(message = pollResult.message)
                        )
                    }

                    PollingResult.TimedOut -> {
                        updateSummaryState(
                            noteLocalId,
                            AiSummaryUiState.TimeOut
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                updateSummaryState(
                    noteLocalId,
                    AiSummaryUiState.Failed(
                        e.message ?: "Something went wrong"
                    )
                )
            }
        }
    }

    fun clearSaveFeedback() {
        _uiState.update {
            it.copy(
                saveError = null,
                saveMessage = null
            )
        }
    }

    private fun updateSummaryState(
        noteLocalId: Long,
        state: AiSummaryUiState
    ) {
        _aiSummaryStates.update { current ->
            current + (noteLocalId to state)
        }
    }
}