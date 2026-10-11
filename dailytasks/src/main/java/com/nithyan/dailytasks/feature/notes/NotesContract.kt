package com.nithyan.dailytasks.feature.notes

import com.nithyan.dailytasks.domain.model.Note

data class NotesUiState(
    val notes: List<Note> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false
)

sealed interface NotesUiIntent {
    data class SearchQueryChanged(val query: String) : NotesUiIntent
    data class DeleteNote(val noteId: String) : NotesUiIntent
}

data class AddEditNoteUiState(
    val noteId: String? = null,
    val title: String = "",
    val content: String = "",
    val isListening: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

sealed interface AddEditNoteUiIntent {
    data class LoadNote(val noteId: String) : AddEditNoteUiIntent
    data class UpdateTitle(val title: String) : AddEditNoteUiIntent
    data class UpdateContent(val content: String) : AddEditNoteUiIntent
    data object ToggleVoiceInput : AddEditNoteUiIntent
    data object SaveNote : AddEditNoteUiIntent
    data object DeleteNote : AddEditNoteUiIntent
}
