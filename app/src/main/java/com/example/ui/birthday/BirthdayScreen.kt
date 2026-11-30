package com.example.ui.birthday

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.BirthdayCalculation
import com.example.domain.model.BirthdayProfile
import com.example.domain.model.PersianDate
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HistoricalEventCard
import com.example.ui.components.PersianDateSelectorRow
import com.example.ui.theme.LocalExtraColors
import com.example.utils.PersianCalendarEngine
import com.example.utils.PersianNumberUtils

@Composable
fun BirthdayScreen(
    viewModel: BirthdayViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val usePersianDigits = state.settings.usePersianDigits

    var isEditing by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val profile = state.profile
    val calculation = state.calculation

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!state.isLoaded) return@LazyColumn

        if (profile == null || isEditing) {
            item {
                BirthdayFormCard(
                    initialProfile = profile,
                    today = state.todayPersian,
                    usePersianDigits = usePersianDigits,
                    showCancel = profile != null,
                    onCancel = { isEditing = false },
                    onSave = { name, date ->
                        viewModel.saveBirthday(name, date)
                        isEditing = false
                    }
                )
            }
        } else if (calculation != null) {
            item {
                BirthdayCountdownHeroCard(
                    profile = profile,
                    calculation = calculation,
                    usePersianDigits = usePersianDigits,
                    onEdit = { isEditing = true },
                    onDelete = { showDeleteConfirm = true }
                )
            }

            item {
                AgeBreakdownRow(
                    calculation = calculation,
                    usePersianDigits = usePersianDigits
                )
            }

            item {
                BirthdayDetailsCard(
                    profile = profile,
                    calculation = calculation,
                    usePersianDigits = usePersianDigits
                )
            }

            item {
                Text(
                    text = "حوادث تاریخی روز تولد شما",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (state.birthdayEvents.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.HistoryEdu,
                        title = "حادثه تاریخی ثبت‌شده‌ای برای روز تولد شما یافت نشد",
                        subtitle = "در حال حاضر رویدادی برای ${PersianCalendarEngine.formatPersianDate(PersianDate(profile.birthYear, profile.birthMonth, profile.birthDay), usePersianDigits, includeYear = false)} در پایگاه‌داده ثبت نشده است."
                    )
                }
            } else {
                items(state.birthdayEvents, key = { it.id }) { event ->
                    HistoricalEventCard(
                        event = event,
                        usePersianDigits = usePersianDigits
                    )
                }
            }
        }
    }

    if (showDeleteConfirm) {
        ConfirmDeleteDialog(
            title = "حذف اطلاعات تولد",
            message = "آیا از حذف اطلاعات تولد و شمارش معکوس مطمئن هستید؟",
            onConfirm = {
                viewModel.deleteBirthday()
                showDeleteConfirm = false
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@Composable
private fun BirthdayFormCard(
    initialProfile: BirthdayProfile?,
    today: PersianDate,
    usePersianDigits: Boolean,
    showCancel: Boolean,
    onCancel: () -> Unit,
    onSave: (String, PersianDate) -> Unit
) {
    var name by remember(initialProfile) { mutableStateOf(initialProfile?.name ?: "") }
    var year by remember(initialProfile) { mutableIntStateOf(initialProfile?.birthYear ?: (today.year - 25).coerceAtLeast(1300)) }
    var month by remember(initialProfile) { mutableIntStateOf(initialProfile?.birthMonth ?: 1) }
    var day by remember(initialProfile) { mutableIntStateOf(initialProfile?.birthDay ?: 1) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Cake,
                    contentDescription = null,
                    tint = LocalExtraColors.current.goldAccent,
                    modifier = Modifier.size(28.dp)
                )
                Column {
                    Text(
                        text = if (initialProfile == null) "ثبت تاریخ تولد" else "ویرایش اطلاعات تولد",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "محاسبه دقیق سن، روز تولد و حوادث تاریخی هم‌زمان با زادروز شما",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorMessage = null
                },
                label = { Text("نام شما *") },
                placeholder = { Text("مثلاً: سارا یا علی") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("birthday_name_input")
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "تاریخ تولد (هجری شمسی)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PersianDateSelectorRow(
                        year = year,
                        month = month,
                        day = day,
                        usePersianDigits = usePersianDigits,
                        minYear = 1280,
                        maxYear = today.year,
                        onDateChanged = { y, m, d ->
                            year = y
                            month = m
                            day = d
                            errorMessage = null
                        }
                    )
                }
            }

            errorMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (showCancel) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("انصراف")
                    }
                }
                Button(
                    onClick = {
                        val trimmed = name.trim()
                        val selected = PersianDate(year, month, day)
                        when {
                            trimmed.isEmpty() -> errorMessage = "لطفاً نام خود را وارد کنید."
                            !PersianCalendarEngine.isValidPersianDate(year, month, day) ->
                                errorMessage = "تاریخ انتخاب‌شده معتبر نیست."
                            PersianCalendarEngine.persianToJdn(selected) > PersianCalendarEngine.persianToJdn(today) ->
                                errorMessage = "تاریخ تولد نمی‌تواند در آینده باشد."
                            else -> onSave(trimmed, selected)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_birthday_button")
                ) {
                    Text("ذخیره و محاسبه")
                }
            }
        }
    }
}

@Composable
private fun BirthdayCountdownHeroCard(
    profile: BirthdayProfile,
    calculation: BirthdayCalculation,
    usePersianDigits: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val extraColors = LocalExtraColors.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val goldColor = extraColors.goldAccent

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (calculation.isBirthdayToday) Icons.Filled.Celebration else Icons.Filled.Cake,
                        contentDescription = null,
                        tint = goldColor
                    )
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.headlineSmall
                    )
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_birthday_button")) {
                        Icon(Icons.Filled.Edit, contentDescription = "ویرایش تولد", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_birthday_button")) {
                        Icon(Icons.Filled.Delete, contentDescription = "حذف تولد", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier.size(190.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 14.dp.toPx()
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(primaryColor, goldColor, primaryColor)
                        ),
                        startAngle = -90f,
                        sweepAngle = 360f * calculation.yearProgressFraction.coerceIn(0.03f, 1f),
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (calculation.isBirthdayToday) {
                        Text(
                            text = "تولدت مبارک!",
                            style = MaterialTheme.typography.titleLarge,
                            color = goldColor,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${PersianNumberUtils.formatNumber(calculation.ageYears, usePersianDigits)} سالگی",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    } else {
                        Text(
                            text = PersianNumberUtils.formatNumber(calculation.daysUntilNextBirthday, usePersianDigits),
                            style = MaterialTheme.typography.displaySmall,
                            color = goldColor,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "روز تا تولد بعدی",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (calculation.adjustedFromLeapDay) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "به دلیل غیرکبیسه بودن سال هدف، جشن ۳۰ اسفند در ۲۹ اسفند محاسبه شده است.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AgeBreakdownRow(
    calculation: BirthdayCalculation,
    usePersianDigits: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AgeMetricCard(
            value = PersianNumberUtils.formatNumber(calculation.ageYears, usePersianDigits),
            label = "سال",
            modifier = Modifier.weight(1f)
        )
        AgeMetricCard(
            value = PersianNumberUtils.formatNumber(calculation.ageMonths, usePersianDigits),
            label = "ماه",
            modifier = Modifier.weight(1f)
        )
        AgeMetricCard(
            value = PersianNumberUtils.formatNumber(calculation.ageDays, usePersianDigits),
            label = "روز",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AgeMetricCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BirthdayDetailsCard(
    profile: BirthdayProfile,
    calculation: BirthdayCalculation,
    usePersianDigits: Boolean
) {
    val birthDate = PersianDate(profile.birthYear, profile.birthMonth, profile.birthDay)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DetailRow(
                label = "تاریخ تولد",
                value = PersianCalendarEngine.formatPersianDate(birthDate, usePersianDigits)
            )
            DetailRow(
                label = "روز هفته تولد",
                value = calculation.birthWeekdayName
            )
            DetailRow(
                label = "تاریخ تولد بعدی",
                value = PersianCalendarEngine.formatPersianDate(calculation.nextBirthday, usePersianDigits)
            )
            DetailRow(
                label = "کل روزهای زندگی",
                value = "${PersianNumberUtils.formatNumber(calculation.totalDaysLived, usePersianDigits)} روز"
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
