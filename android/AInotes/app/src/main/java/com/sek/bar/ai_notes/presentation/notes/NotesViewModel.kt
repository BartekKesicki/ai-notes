package com.sek.bar.ai_notes.presentation.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sek.bar.ai_notes.core.result.AppResult
import com.sek.bar.ai_notes.core.result.ErrorCode
import com.sek.bar.ai_notes.data.repository.NotesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotesViewModel @Inject constructor(
    val repository: NotesRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.observeLocalNotes().collect { notes ->
                _uiState.update { currentState ->
                    currentState.copy(notes = notes)
                }
            }
        }
    }

    private val _uiState = MutableStateFlow(NotesUiState())
    val uiState = _uiState.asStateFlow()

    private var latestRequestId = 0L

    fun syncPendingNotes() {
        viewModelScope.launch {
            repository.syncPendingNotes()
        }
    }

    fun createNote(title: String, content: String) {
        val normalizedTitle = title.trim()
        val normalizedContent = content.trim()

        if (normalizedTitle.isBlank() || normalizedContent.isBlank()) {
            _uiState.update {
                it.copy(saveError = ErrorCode.UNKNOWN)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    saveError = null
                )
            }

            try {
                val result = repository.createNote(
                    title = normalizedTitle,
                    content = normalizedContent
                )
                when (result) {
                    is AppResult.Success -> {
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                saveError = null
                            )
                        }
                        loadNotes()
                    }

                    is AppResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                saveError = result.errorCode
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
                        saveError = ErrorCode.INTERNAL_ERROR
                    )
                }
            }
        }
    }


    fun loadNotes() {
        val requestId = ++latestRequestId

        _uiState.update {
            it.copy(
                isLoading = true,
                error = null
            )
        }

        viewModelScope.launch {
            try {
                when (val result = repository.getNotes()) {
                    is AppResult.Success -> {
                        if (requestId == latestRequestId) {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = null
                                )
                            }
                        }
                    }

                    is AppResult.Error -> {
                        if (requestId == latestRequestId) {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = result.errorCode
                                )
                            }
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            }
        }
    }
}