package com.nithyan.dailytasks.feature.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nithyan.dailytasks.core.speech.SpeechState
import com.nithyan.dailytasks.core.speech.SpeechToTextController
import com.nithyan.dailytasks.domain.model.Note
import com.nithyan.dailytasks.domain.usecase.CreateNoteUseCase
import com.nithyan.dailytasks.domain.usecase.DeleteNoteUseCase
import com.nithyan.dailytasks.domain.usecase.GetNotesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class NotesViewModel @Inject constructor(
    private val getNotesUseCase: GetNotesUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotesUiState())
    val uiState: StateFlow<NotesUiState> = _uiState.asStateFlow()

    init {
        loadNotes()
    }

    fun handleIntent(intent: NotesUiIntent) {
        when (intent) {
            is NotesUiIntent.SearchQueryChanged -> {
                _uiState.update { it.copy(searchQuery = intent.query) }
                loadNotes(intent.query)
            }
            is NotesUiIntent.DeleteNote -> deleteNote(intent.noteId)
        }
    }

    private fun loadNotes(query: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getNotesUseCase(query).collect { notes ->
                _uiState.update { it.copy(notes = notes, isLoading = false) }
            }
        }
    }

    private fun deleteNote(id: String) {
        viewModelScope.launch {
            deleteNoteUseCase(id)
        }
    }
}

@HiltViewModel
class AddEditNoteViewModel @Inject constructor(
    private val getNotesUseCase: GetNotesUseCase,
    private val createNoteUseCase: CreateNoteUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase,
    private val speechToTextController: SpeechToTextController
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditNoteUiState())
    val uiState: StateFlow<AddEditNoteUiState> = _uiState.asStateFlow()

    init {
        observeSpeechState()
    }

    fun handleIntent(intent: AddEditNoteUiIntent) {
        when (intent) {
            is AddEditNoteUiIntent.LoadNote -> loadNote(intent.noteId)
            is AddEditNoteUiIntent.UpdateTitle -> _uiState.update { it.copy(title = intent.title) }
            is AddEditNoteUiIntent.UpdateContent -> _uiState.update { it.copy(content = intent.content) }
            is AddEditNoteUiIntent.ToggleVoiceInput -> toggleVoiceInput()
            is AddEditNoteUiIntent.SaveNote -> saveNote()
            is AddEditNoteUiIntent.DeleteNote -> deleteNote()
        }
    }

    private fun loadNote(noteId: String) {
        viewModelScope.launch {
            getNotesUseCase.getById(noteId).collect { note ->
                if (note != null) {
                    _uiState.update {
                        it.copy(
                            noteId = note.id,
                            title = note.title,
                            content = note.content
                        )
                    }
                }
            }
        }
    }

    private fun toggleVoiceInput() {
        if (_uiState.value.isListening) {
            speechToTextController.stopListening()
        } else {
            speechToTextController.startListening()
        }
    }

    private fun observeSpeechState() {
        viewModelScope.launch {
            speechToTextController.state.collect { speechState ->
                when (speechState) {
                    is SpeechState.Listening -> _uiState.update { it.copy(isListening = true) }
                    is SpeechState.Success -> {
                        _uiState.update {
                            it.copy(
                                isListening = false,
                                content = if (it.content.isBlank()) speechState.spokenText else "${it.content}\n${speechState.spokenText}"
                            )
                        }
                    }
                    is SpeechState.Error -> _uiState.update { it.copy(isListening = false, error = speechState.message) }
                    else -> _uiState.update { it.copy(isListening = false) }
                }
            }
        }
    }

    private fun saveNote() {
        val state = _uiState.value
        if (state.title.isBlank() && state.content.isBlank()) {
            _uiState.update { it.copy(error = "Note cannot be empty") }
            return
        }

        viewModelScope.launch {
            val note = Note(
                id = state.noteId ?: UUID.randomUUID().toString(),
                title = state.title.trim(),
                content = state.content.trim(),
                updatedAt = System.currentTimeMillis()
            )
            createNoteUseCase(note)
            _uiState.update { it.copy(isSaved = true) }
        }
    }

    private fun deleteNote() {
        val id = _uiState.value.noteId
        if (id != null) {
            viewModelScope.launch {
                deleteNoteUseCase(id)
                _uiState.update { it.copy(isSaved = true) }
            }
        }
    }
}
