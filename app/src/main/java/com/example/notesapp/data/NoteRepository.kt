package com.example.notesapp.data

import android.content.Context
import com.example.notesapp.notifications.NotificationHelper
import com.example.notesapp.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow

class NoteRepository(
    private val dao: NoteDao,
    private val context: Context
) {
    val allNotes: Flow<List<NoteEntity>> = dao.getAllNotes()

    suspend fun getNoteById(id: Int) = dao.getNoteById(id)

    suspend fun saveNote(note: NoteEntity): NoteEntity {
        val id = if (note.id == 0) dao.insertNote(note).toInt()
        else { dao.updateNote(note); note.id }
        val saved = note.copy(id = id)

        // Immediate notification on every save
        NotificationHelper.showImmediateNotification(context, saved.title)

        // Scheduled notification if time is set
        ReminderScheduler.cancel(context, id)
        saved.notificationTimeMillis?.let { ReminderScheduler.schedule(context, saved) }
        return saved
    }

    suspend fun deleteNote(note: NoteEntity) {
        dao.deleteNote(note)
        ReminderScheduler.cancel(context, note.id)
    }
}