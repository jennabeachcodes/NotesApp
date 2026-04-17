package com.example.notesapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notesapp.data.NoteEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    viewModel: NoteViewModel,
    noteId: Int?,
    onSaved: () -> Unit
) {
    LaunchedEffect(noteId) { noteId?.let { viewModel.loadNote(it) } }
    val existing by viewModel.selectedNote.collectAsStateWithLifecycle()

    var title         by remember { mutableStateOf("") }
    var content       by remember { mutableStateOf("") }
    var scheduledTime by remember { mutableStateOf<Long?>(null) }
    var showTimePicker by remember { mutableStateOf(false) }

    LaunchedEffect(existing) {
        if (noteId != null && existing != null) {
            title         = existing!!.title
            content       = existing!!.content
            scheduledTime = existing!!.notificationTimeMillis
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (noteId == null) "New Note" else "Edit Note") },
                navigationIcon = {
                    IconButton(onClick = onSaved) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Note title input" },
                singleLine = true
            )

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Content") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .semantics { contentDescription = "Note content input" },
                maxLines = Int.MAX_VALUE
            )

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (scheduledTime != null) {
                    val label = remember(scheduledTime) {
                        SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                            .format(Date(scheduledTime!!))
                    }
                    AssistChip(
                        onClick = { showTimePicker = true },
                        label = { Text("Reminder: $label") },
                        leadingIcon = {
                            Icon(Icons.Default.Notifications, null, Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { scheduledTime = null },
                                modifier = Modifier.semantics { contentDescription = "Remove reminder" }
                            ) {
                                Icon(Icons.Default.Close, null, Modifier.size(16.dp))
                            }
                        }
                    )
                } else {
                    TextButton(
                        onClick = { showTimePicker = true },
                        modifier = Modifier.semantics { contentDescription = "Set a reminder" }
                    ) {
                        Icon(Icons.Default.Add, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Set Reminder")
                    }
                }
            }

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        viewModel.saveNote(
                            NoteEntity(
                                id = noteId ?: 0,
                                title = title.trim(),
                                content = content.trim(),
                                notificationTimeMillis = scheduledTime
                            )
                        )
                        onSaved()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Save note" },
                enabled = title.isNotBlank()
            ) {
                Text("Save Note")
            }
        }
    }

    if (showTimePicker) {
        DateTimePickerDialog(
            initialMillis = scheduledTime,
            onConfirm = { scheduledTime = it; showTimePicker = false },
            onDismiss = { showTimePicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimePickerDialog(
    initialMillis: Long?,          // fixed: was ERROR
    onConfirm: (Long) -> Unit,     // fixed: must pass back the chosen time
    onDismiss: () -> Unit
) {
    val calendar = remember {
        Calendar.getInstance().also { cal ->
            initialMillis?.let { cal.timeInMillis = it }
        }
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = calendar.timeInMillis
    )
    val timePickerState = rememberTimePickerState(
        initialHour   = calendar.get(Calendar.HOUR_OF_DAY),
        initialMinute = calendar.get(Calendar.MINUTE),
        is24Hour      = false
    )
    var showTimePicker by remember { mutableStateOf(false) }

    if (!showTimePicker) {
        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(onClick = { showTimePicker = true }) { Text("Next") }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(onClick = {
                    val selectedDate = datePickerState.selectedDateMillis
                        ?: System.currentTimeMillis()
                    val cal = Calendar.getInstance().apply {
                        timeInMillis = selectedDate
                        set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                        set(Calendar.MINUTE, timePickerState.minute)
                        set(Calendar.SECOND, 0)
                    }
                    onConfirm(cal.timeInMillis)
                }) { Text("Set Reminder") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Back") }
            },
            title = { Text("Select Time") },
            text  = { TimePicker(state = timePickerState) }
        )
    }
}