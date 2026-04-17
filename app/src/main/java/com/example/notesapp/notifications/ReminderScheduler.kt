package com.example.notesapp.notifications

import com.example.notesapp.notifications.ReminderWorker

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.notesapp.data.NoteEntity
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    fun schedule(context: Context, note: NoteEntity) {
        val delayMs = (note.notificationTimeMillis ?: return) - System.currentTimeMillis()
        if (delayMs <= 0) return  // time is already past

        val data = workDataOf(
            "noteId"      to note.id,
            "noteTitle"   to note.title,
            "noteContent" to note.content
        )
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("note_${note.id}")
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork("note_${note.id}", ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(context: Context, noteId: Int) {
        WorkManager.getInstance(context).cancelAllWorkByTag("note_$noteId")
    }
}