package com.example.notesapp.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class ReminderWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val noteId      = inputData.getInt("noteId", -1)
        val noteTitle   = inputData.getString("noteTitle") ?: return Result.failure()
        val noteContent = inputData.getString("noteContent") ?: ""

        if (noteId == -1) return Result.failure()

        NotificationHelper.showNotification(applicationContext, noteId, noteTitle, noteContent)
        return Result.success()
    }
}