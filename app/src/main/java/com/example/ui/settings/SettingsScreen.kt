package com.example.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.domain.model.FontScaleOption
import com.example.domain.model.ThemeMode
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.theme.LocalExtraColors
import com.example.utils.PersianNumberUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = state.settings
    val usePersianDigits = settings.usePersianDigits
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var pendingClearAction by remember { mutableStateOf<String?>(null) }
    var showTimeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    var pendingReminderTarget by remember { mutableStateOf<String?>(null) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            when (pendingReminderTarget) {
                "birthday" -> viewModel.setBirthdayReminderEnabled(context, true)
                "notes" -> viewModel.setNotesReminderEnabled(context, true)
            }
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("برای فعال‌سازی یادآورها، مجوز اعلان لازم است.")
            }
        }
        pendingReminderTarget = null
    }

    fun requestOrEnableReminder(target: String, enable: Boolean) {
        if (!enable) {
            if (target == "birthday") viewModel.setBirthdayReminderEnabled(context, false)
            else viewModel.setNotesReminderEnabled(context, false)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                if (target == "birthday") viewModel.setBirthdayReminderEnabled(context, true)
                else viewModel.setNotesReminderEnabled(context, true)
            } else {
                pendingReminderTarget = target
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            if (target == "birthday") viewModel.setBirthdayReminderEnabled(context, true)
            else viewModel.setNotesReminderEnabled(context, true)
        }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val json = viewModel.generateBackupJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                }
            }.onSuccess {
                snackbarHostState.showSnackbar("فایل پشتیبان با موفقیت ذخیره شد.")
            }.onFailure {
                snackbarHostState.showSnackbar("ذخیره فایل پشتیبان ناموفق بود.")
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val content = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                }.getOrNull()
            }
            if (content != null) {
                viewModel.restoreFromBackupJson(content)
            } else {
                snackbarHostState.showSnackbar("خطا در خواندن فایل پشتیبان.")
            }
        }
    }

    val importEventsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val content = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                }.getOrNull()
            }
            if (content != null) {
                viewModel.importHistoricalEventsJson(content)
            } else {
                snackbarHostState.showSnackbar("خطا در خواندن فایل رویدادها.")
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "تنظیمات",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Theme Settings
            item {
                SettingsSectionCard(
                    icon = Icons.Filled.Palette,
                    title = "پوسته و ظاهر برنامه"
                ) {
                    Text(
                        text = "حالت نمایش",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { viewModel.setThemeMode(mode) },
                                label = { Text(mode.persianTitle, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_chip_${mode.key}")
                            )
                        }
                    }
                }
            }

            // Typography & Digits
            item {
                SettingsSectionCard(
                    icon = Icons.Filled.FontDownload,
                    title = "فونت فارسی وزیرمتن و اعداد"
                ) {
                    Text(
                        text = "اندازه فونت (وزیرمتن)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FontScaleOption.entries.forEach { option ->
                            FilterChip(
                                selected = settings.fontScale == option,
                                onClick = { viewModel.setFontScale(option) },
                                label = { Text(option.persianTitle, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("font_scale_${option.key}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("نمایش اعداد فارسی (۱۲۳)", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "استفاده از ارقام فارسی در تقویم و تبدیل تاریخ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.usePersianDigits,
                            onCheckedChange = { viewModel.setUsePersianDigits(it) },
                            modifier = Modifier.testTag("persian_digits_switch")
                        )
                    }
                }
            }

            // Reminders
            item {
                SettingsSectionCard(
                    icon = Icons.Filled.NotificationsActive,
                    title = "یادآورهای محلی"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("یادآور تولد", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "اعلان در روز تولد و ۷، ۳ و ۱ روز پیش از آن",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.birthdayReminderEnabled,
                            onCheckedChange = { requestOrEnableReminder("birthday", it) },
                            modifier = Modifier.testTag("birthday_reminder_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("یادآور یادداشت‌های شخصی", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "اعلان برای یادداشت‌های دارای یادآور در روز موعود",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.notesReminderEnabled,
                            onCheckedChange = { requestOrEnableReminder("notes", it) },
                            modifier = Modifier.testTag("notes_reminder_switch")
                        )
                    }

                    val hourStr = PersianNumberUtils.toPersianDigits(settings.reminderHour.toString().padStart(2, '0'), usePersianDigits)
                    val minStr = PersianNumberUtils.toPersianDigits(settings.reminderMinute.toString().padStart(2, '0'), usePersianDigits)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showTimeDialog = true }
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ساعت بررسی روزانه یادآور", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "$hourStr:$minStr",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Backup & Data Management
            item {
                SettingsSectionCard(
                    icon = Icons.Filled.Backup,
                    title = "پشتیبان‌گیری و مدیریت داده‌ها"
                ) {
                    Text(
                        text = "یادداشت‌ها: ${PersianNumberUtils.formatNumber(state.notesCount, usePersianDigits)}  •  رویدادهای تاریخی: ${PersianNumberUtils.formatNumber(state.eventsCount, usePersianDigits)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { exportBackupLauncher.launch("havadeth_backup.json") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_backup_button")
                        ) {
                            Icon(Icons.Filled.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("پشتیبان‌گیری")
                        }
                        OutlinedButton(
                            onClick = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("restore_backup_button")
                        ) {
                            Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("بازیابی")
                        }
                    }

                    OutlinedButton(
                        onClick = { importEventsLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("افزودن فایل JSON رویدادهای تاریخی")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { pendingClearAction = "notes" },
                            enabled = state.notesCount > 0,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("حذف یادداشت‌ها")
                        }
                        OutlinedButton(
                            onClick = { pendingClearAction = "birthday" },
                            enabled = state.hasBirthday,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("حذف تولد")
                        }
                    }
                }
            }

            // App Info & Privacy
            item {
                SettingsSectionCard(
                    icon = Icons.Filled.Info,
                    title = "درباره برنامه"
                ) {
                    Text(
                        text = "تقویم حوادث تولد",
                        style = MaterialTheme.typography.titleMedium,
                        color = LocalExtraColors.current.goldAccent
                    )
                    Text(
                        text = "نسخه ${PersianNumberUtils.toPersianDigits(BuildConfig.VERSION_NAME, usePersianDigits)} (ساخت بومی کاتلین و جتپک کامپوز)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = LocalExtraColors.current.noteAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "۱۰۰٪ آفلاین و بدون تبلیغات: تمام یادداشت‌ها و اطلاعات تولد به‌صورت محلی در دستگاه شما ذخیره می‌شوند و هیچ داده شخصی به سرور ارسال نمی‌شود.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    pendingClearAction?.let { action ->
        val (title, msg) = when (action) {
            "notes" -> "حذف تمام یادداشت‌ها" to "آیا مطمئن هستید که می‌خواهید تمام یادداشت‌های شخصی را حذف کنید؟ این عملیات قابل بازگشت نیست."
            else -> "حذف اطلاعات تولد" to "آیا از حذف تاریخ تولد ذخیره‌شده مطمئن هستید؟"
        }
        ConfirmDeleteDialog(
            title = title,
            message = msg,
            onConfirm = {
                if (action == "notes") viewModel.clearAllPersonalNotes()
                else viewModel.clearBirthdayProfile()
                pendingClearAction = null
            },
            onDismiss = { pendingClearAction = null }
        )
    }

    if (showTimeDialog) {
        var hour by remember { mutableIntStateOf(settings.reminderHour) }
        var minute by remember { mutableIntStateOf(settings.reminderMinute) }
        AlertDialog(
            onDismissRequest = { showTimeDialog = false },
            title = { Text("تنظیم ساعت یادآور") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ساعت:")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(onClick = { hour = (hour + 23) % 24 }) { Text("-") }
                            Text(PersianNumberUtils.toPersianDigits(hour.toString().padStart(2, '0'), usePersianDigits))
                            OutlinedButton(onClick = { hour = (hour + 1) % 24 }) { Text("+") }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("دقیقه:")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(onClick = { minute = (minute + 55) % 60 }) { Text("-") }
                            Text(PersianNumberUtils.toPersianDigits(minute.toString().padStart(2, '0'), usePersianDigits))
                            OutlinedButton(onClick = { minute = (minute + 5) % 60 }) { Text("+") }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.setReminderTime(context, hour, minute)
                    showTimeDialog = false
                }) {
                    Text("تایید")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimeDialog = false }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            content()
        }
    }
}
