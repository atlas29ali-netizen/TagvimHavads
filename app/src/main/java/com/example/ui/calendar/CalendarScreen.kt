package com.example.ui.calendar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.PersianDate
import com.example.domain.model.PersonalNote
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HistoricalEventCard
import com.example.ui.components.NoteEditorDialog
import com.example.ui.components.PersianDateSelectorRow
import com.example.ui.components.PersonalNoteCard
import com.example.ui.theme.LocalExtraColors
import com.example.utils.PersianCalendarEngine
import com.example.utils.PersianNumberUtils

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    onOpenExplorer: () -> Unit,
    onOpenNotesList: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val usePersianDigits = state.settings.usePersianDigits

    var showNoteDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<PersonalNote?>(null) }
    var notePendingDelete by remember { mutableStateOf<PersonalNote?>(null) }
    var showJumpMonthDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        TodayHeroHeader(
                            state = state,
                            usePersianDigits = usePersianDigits,
                            onGoToday = { viewModel.goToToday() }
                        )
                    }
                    item {
                        QuickActionsRow(
                            onOpenExplorer = onOpenExplorer,
                            onOpenNotesList = onOpenNotesList
                        )
                    }
                    item {
                        PersianMonthGridCard(
                            state = state,
                            usePersianDigits = usePersianDigits,
                            onPreviousMonth = { viewModel.goToPreviousMonth() },
                            onNextMonth = { viewModel.goToNextMonth() },
                            onSelectDate = { viewModel.selectDate(it) },
                            onHeaderClick = { showJumpMonthDialog = true }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SelectedDateSummaryCard(
                            state = state,
                            usePersianDigits = usePersianDigits,
                            onAddNote = {
                                editingNote = null
                                showNoteDialog = true
                            }
                        )
                    }
                    selectedDayListItems(
                        state = state,
                        usePersianDigits = usePersianDigits,
                        onAddNote = {
                            editingNote = null
                            showNoteDialog = true
                        },
                        onEditNote = {
                            editingNote = it
                            showNoteDialog = true
                        },
                        onDeleteNote = { notePendingDelete = it }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    TodayHeroHeader(
                        state = state,
                        usePersianDigits = usePersianDigits,
                        onGoToday = { viewModel.goToToday() }
                    )
                }
                item {
                    QuickActionsRow(
                        onOpenExplorer = onOpenExplorer,
                        onOpenNotesList = onOpenNotesList
                    )
                }
                item {
                    PersianMonthGridCard(
                        state = state,
                        usePersianDigits = usePersianDigits,
                        onPreviousMonth = { viewModel.goToPreviousMonth() },
                        onNextMonth = { viewModel.goToNextMonth() },
                        onSelectDate = { viewModel.selectDate(it) },
                        onHeaderClick = { showJumpMonthDialog = true }
                    )
                }
                item {
                    SelectedDateSummaryCard(
                        state = state,
                        usePersianDigits = usePersianDigits,
                        onAddNote = {
                            editingNote = null
                            showNoteDialog = true
                        }
                    )
                }
                selectedDayListItems(
                    state = state,
                    usePersianDigits = usePersianDigits,
                    onAddNote = {
                        editingNote = null
                        showNoteDialog = true
                    },
                    onEditNote = {
                        editingNote = it
                        showNoteDialog = true
                    },
                    onDeleteNote = { notePendingDelete = it }
                )
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }

    if (showNoteDialog) {
        NoteEditorDialog(
            initialNote = editingNote,
            defaultDate = state.selectedDate,
            usePersianDigits = usePersianDigits,
            onDismiss = { showNoteDialog = false },
            onSave = { title, desc, date, reminder ->
                viewModel.saveNote(
                    existingId = editingNote?.id ?: 0L,
                    existingCreatedAt = editingNote?.createdAt ?: 0L,
                    title = title,
                    description = desc,
                    date = date,
                    reminderEnabled = reminder
                )
                showNoteDialog = false
            }
        )
    }

    notePendingDelete?.let { note ->
        ConfirmDeleteDialog(
            title = "حذف یادداشت",
            message = "آیا از حذف یادداشت «${note.title}» مطمئن هستید؟",
            onConfirm = {
                viewModel.deleteNote(note)
                notePendingDelete = null
            },
            onDismiss = { notePendingDelete = null }
        )
    }

    if (showJumpMonthDialog) {
        JumpMonthDialog(
            currentMonth = state.visibleMonth,
            usePersianDigits = usePersianDigits,
            onConfirm = { year, month ->
                viewModel.jumpToMonth(year, month)
                showJumpMonthDialog = false
            },
            onDismiss = { showJumpMonthDialog = false }
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.selectedDayListItems(
    state: CalendarUiState,
    usePersianDigits: Boolean,
    onAddNote: () -> Unit,
    onEditNote: (PersonalNote) -> Unit,
    onDeleteNote: (PersonalNote) -> Unit
) {
    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "یادداشت‌های شخصی این روز",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(
                onClick = onAddNote,
                modifier = Modifier.testTag("add_note_inline_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("افزودن یادداشت")
            }
        }
    }

    if (state.selectedDayNotes.isEmpty()) {
        item {
            EmptyStateCard(
                icon = Icons.Filled.EventNote,
                title = "یادداشتی برای این روز ثبت نشده است",
                subtitle = "می‌توانید برای این تاریخ یک یادداشت یا رویداد شخصی اضافه کنید.",
                actionLabel = "ثبت یادداشت جدید",
                onAction = onAddNote
            )
        }
    } else {
        items(state.selectedDayNotes, key = { "note_${it.id}" }) { note ->
            PersonalNoteCard(
                note = note,
                usePersianDigits = usePersianDigits,
                onEdit = { onEditNote(note) },
                onDelete = { onDeleteNote(note) }
            )
        }
    }

    item {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "حوادث تاریخی این روز",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }

    if (state.selectedDayEvents.isEmpty()) {
        item {
            EmptyStateCard(
                icon = Icons.Filled.HistoryEdu,
                title = "واقعه تاریخی ثبت‌شده‌ای برای این روز یافت نشد",
                subtitle = "برای جستجو در سایر روزها و ماه‌ها از کاوشگر حوادث تاریخی استفاده کنید."
            )
        }
    } else {
        items(state.selectedDayEvents, key = { "event_${it.id}" }) { event ->
            HistoricalEventCard(
                event = event,
                usePersianDigits = usePersianDigits
            )
        }
    }
}

@Composable
private fun TodayHeroHeader(
    state: CalendarUiState,
    usePersianDigits: Boolean,
    onGoToday: () -> Unit
) {
    val extraColors = LocalExtraColors.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val goldColor = extraColors.goldAccent
    val showTodayBtn = state.selectedDate != state.todayPersian ||
        state.visibleMonth.year != state.todayPersian.year ||
        state.visibleMonth.month != state.todayPersian.month

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(primaryColor.copy(alpha = 0.22f), Color.Transparent),
                            center = Offset(size.width * 0.15f, size.height * 0.2f),
                            radius = size.maxDimension * 0.65f
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(goldColor.copy(alpha = 0.14f), Color.Transparent),
                            center = Offset(size.width * 0.88f, size.height * 0.85f),
                            radius = size.maxDimension * 0.5f
                        )
                    )
                }
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "امروز • ${state.todayWeekday}",
                            style = MaterialTheme.typography.labelLarge,
                            color = extraColors.goldAccent
                        )
                        Text(
                            text = PersianCalendarEngine.formatPersianDate(state.todayPersian, usePersianDigits),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (showTodayBtn) {
                        FilledTonalButton(
                            onClick = onGoToday,
                            modifier = Modifier.testTag("today_button")
                        ) {
                            Icon(Icons.Filled.Today, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("امروز")
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = "میلادی",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = PersianCalendarEngine.formatGregorianDate(state.todayGregorian, usePersianDigits),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = "هجری قمری",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = PersianCalendarEngine.formatIslamicDate(state.todayIslamic, usePersianDigits),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionsRow(
    onOpenExplorer: () -> Unit,
    onOpenNotesList: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FilledTonalButton(
            onClick = onOpenExplorer,
            modifier = Modifier
                .weight(1f)
                .testTag("open_explorer_button"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Icon(Icons.Filled.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("کاوشگر حوادث", style = MaterialTheme.typography.labelLarge)
        }

        OutlinedButton(
            onClick = onOpenNotesList,
            modifier = Modifier
                .weight(1f)
                .testTag("open_notes_button"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Icon(Icons.Filled.EventNote, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("همه یادداشت‌ها", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun PersianMonthGridCard(
    state: CalendarUiState,
    usePersianDigits: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (PersianDate) -> Unit,
    onHeaderClick: () -> Unit
) {
    val extraColors = LocalExtraColors.current
    val visibleMonth = state.visibleMonth

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Month Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPreviousMonth,
                    modifier = Modifier.testTag("prev_month_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "ماه قبل"
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onHeaderClick)
                        .testTag("month_year_header")
                ) {
                    val monthName = PersianCalendarEngine.persianMonthNames[visibleMonth.month - 1]
                    val yearStr = PersianNumberUtils.formatNumber(visibleMonth.year, usePersianDigits)
                    Text(
                        text = "$monthName $yearStr",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }

                IconButton(
                    onClick = onNextMonth,
                    modifier = Modifier.testTag("next_month_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "ماه بعد"
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Weekday Header (Saturday .. Friday)
            Row(modifier = Modifier.fillMaxWidth()) {
                PersianCalendarEngine.weekdayShortNamesPersian.forEachIndexed { idx, label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (idx == 6) extraColors.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            AnimatedContent(
                targetState = visibleMonth,
                transitionSpec = {
                    (fadeIn() + slideInHorizontally { if (targetState > initialState) -it / 4 else it / 4 })
                        .togetherWith(fadeOut() + slideOutHorizontally { if (targetState > initialState) it / 4 else -it / 4 })
                },
                label = "calendar_month_transition"
            ) { monthDate ->
                val firstDayJdn = PersianCalendarEngine.persianToJdn(PersianDate(monthDate.year, monthDate.month, 1))
                val startOffset = PersianCalendarEngine.weekdayIndexFromJdn(firstDayJdn) // 0=Sat..6=Fri
                val daysInMonth = PersianCalendarEngine.persianMonthLength(monthDate.year, monthDate.month)
                val totalCells = startOffset + daysInMonth
                val rowCount = (totalCells + 6) / 7

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (row in 0 until rowCount) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (col in 0 until 7) {
                                val cellIndex = row * 7 + col
                                val dayNumber = cellIndex - startOffset + 1
                                if (dayNumber in 1..daysInMonth) {
                                    val cellDate = PersianDate(monthDate.year, monthDate.month, dayNumber)
                                    val isToday = cellDate == state.todayPersian
                                    val isSelected = cellDate == state.selectedDate
                                    val isBirthday = state.birthdayMonthDay?.let {
                                        it.first == monthDate.month && it.second == dayNumber
                                    } ?: false
                                    val hasEvent = dayNumber in state.monthEventDays
                                    val hasNote = dayNumber in state.monthNoteDays
                                    val isFriday = col == 6

                                    val bgColor = when {
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        isBirthday -> MaterialTheme.colorScheme.secondaryContainer
                                        isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                        else -> Color.Transparent
                                    }
                                    val borderColor = when {
                                        isBirthday && !isSelected -> extraColors.goldAccent
                                        isToday && !isSelected -> MaterialTheme.colorScheme.primary
                                        else -> Color.Transparent
                                    }
                                    val textColor = when {
                                        isSelected -> MaterialTheme.colorScheme.onPrimary
                                        isBirthday -> extraColors.goldAccent
                                        isFriday -> extraColors.goldAccent
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(bgColor)
                                            .then(
                                                if (borderColor != Color.Transparent) {
                                                    Modifier.border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
                                                } else Modifier
                                            )
                                            .clickable { onSelectDate(cellDate) }
                                            .testTag("calendar_day_$dayNumber"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = PersianNumberUtils.formatNumber(dayNumber, usePersianDigits),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSelected || isToday || isBirthday) FontWeight.Bold else FontWeight.Normal,
                                                color = textColor
                                            )
                                            if (hasEvent || hasNote || isBirthday) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    if (isBirthday) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Cake,
                                                            contentDescription = "روز تولد",
                                                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else extraColors.goldAccent,
                                                            modifier = Modifier.size(10.dp)
                                                        )
                                                    }
                                                    if (hasEvent) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                                    else extraColors.goldAccent
                                                                )
                                                        )
                                                    }
                                                    if (hasNote) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                                    else extraColors.noteAccent
                                                                )
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Legend Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(color = extraColors.goldAccent, label = "حادثه تاریخی")
                LegendItem(color = extraColors.noteAccent, label = "یادداشت شخصی")
                LegendItem(color = MaterialTheme.colorScheme.primary, label = "روز انتخابی")
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SelectedDateSummaryCard(
    state: CalendarUiState,
    usePersianDigits: Boolean,
    onAddNote: () -> Unit
) {
    val extraColors = LocalExtraColors.current
    val isBirthday = state.birthdayMonthDay?.let {
        it.first == state.selectedDate.month && it.second == state.selectedDate.day
    } ?: false

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "تاریخ انتخاب‌شده • ${state.selectedWeekday}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = PersianCalendarEngine.formatPersianDate(state.selectedDate, usePersianDigits),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (isBirthday) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Filled.Cake,
                                contentDescription = null,
                                tint = extraColors.goldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "روز تولد",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            Text(
                text = "میلادی: ${PersianCalendarEngine.formatGregorianDate(state.selectedGregorian, usePersianDigits)}  |  قمری: ${PersianCalendarEngine.formatIslamicDate(state.selectedIslamic, usePersianDigits)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun JumpMonthDialog(
    currentMonth: PersianDate,
    usePersianDigits: Boolean,
    onConfirm: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var year by remember { mutableIntStateOf(currentMonth.year) }
    var month by remember { mutableIntStateOf(currentMonth.month) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("پرش به ماه و سال", style = MaterialTheme.typography.titleLarge) },
        text = {
            PersianDateSelectorRow(
                year = year,
                month = month,
                day = 1,
                usePersianDigits = usePersianDigits,
                onDateChanged = { y, m, _ ->
                    year = y
                    month = m
                }
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(year, month) }) {
                Text("نمایش")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        }
    )
}
