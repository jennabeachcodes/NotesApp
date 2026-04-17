package com.example.notesapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.notesapp.data.NoteDatabase
import com.example.notesapp.data.NoteEntity
import com.example.notesapp.data.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = NoteRepository(
        NoteDatabase.getDatabase(application).noteDao(),
        application
    )

    val notes: StateFlow<List<NoteEntity>> =
        repo.allNotes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _selectedNote = MutableStateFlow<NoteEntity?>(null)
    val selectedNote: StateFlow<NoteEntity?> = _selectedNote

    fun loadNote(id: Int) = viewModelScope.launch {
        _selectedNote.value = repo.getNoteById(id)
    }

    fun saveNote(note: NoteEntity) = viewModelScope.launch {
        repo.saveNote(note)
    }

    fun deleteNote(note: NoteEntity) = viewModelScope.launch {
        repo.deleteNote(note)
    }
}