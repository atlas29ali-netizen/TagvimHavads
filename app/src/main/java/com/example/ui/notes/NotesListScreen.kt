package com.example.ui.notes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.PersonalNote
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NoteEditorDialog
import com.example.ui.components.PersonalNoteCard
import com.example.utils.PersianCalendarEngine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesListScreen(
    viewModel: NotesViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val usePersianDigits = state.settings.usePersianDigits

    var showEditor by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<PersonalNote?>(null) }
    var pendingDelete by remember { mutableStateOf<PersonalNote?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("یادداشت‌های شخصی", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("notes_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingNote = null
                    showEditor = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("notes_fab_add")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "افزودن یادداشت")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = { viewModel.setQuery(it) },
                placeholder = { Text("جستجو در یادداشت‌های شخصی...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setQuery("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "پاک کردن جستجو")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("notes_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (state.notes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    EmptyStateCard(
                        icon = Icons.Filled.EventNote,
                        title = "هنوز یادداشتی ثبت نکرده‌اید",
                        subtitle = "یادداشت‌ها و مناسبت‌های شخصی خود را با تاریخ شمسی در حافظه امن دستگاه ذخیره کنید.",
                        actionLabel = "افزودن اولین یادداشت",
                        onAction = {
                            editingNote = null
                            showEditor = true
                        }
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.notes, key = { it.id }) { note ->
                        PersonalNoteCard(
                            note = note,
                            usePersianDigits = usePersianDigits,
                            onEdit = {
                                editingNote = note
                                showEditor = true
                            },
                            onDelete = { pendingDelete = note }
                        )
                    }
                }
            }
        }
    }

    if (showEditor) {
        NoteEditorDialog(
            initialNote = editingNote,
            defaultDate = PersianCalendarEngine.todayPersian(),
            usePersianDigits = usePersianDigits,
            onDismiss = { showEditor = false },
            onSave = { title, desc, date, reminder ->
                viewModel.saveNote(
                    existingId = editingNote?.id ?: 0L,
                    existingCreatedAt = editingNote?.createdAt ?: 0L,
                    title = title,
                    description = desc,
                    date = date,
                    reminderEnabled = reminder
                )
                showEditor = false
            }
        )
    }

    pendingDelete?.let { note ->
        ConfirmDeleteDialog(
            title = "حذف یادداشت",
            message = "آیا از حذف یادداشت «${note.title}» اطمینان دارید؟",
            onConfirm = {
                viewModel.deleteNote(note)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}
