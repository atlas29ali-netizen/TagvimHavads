package com.example.ui.explorer

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterAltOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.EventCategory
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HistoricalEventCard
import com.example.utils.PersianCalendarEngine
import com.example.utils.PersianNumberUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsExplorerScreen(
    viewModel: ExplorerViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val usePersianDigits = state.settings.usePersianDigits
    val filter = state.filter

    var monthMenuExpanded by remember { mutableStateOf(false) }
    var dayMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("کاوشگر حوادث تاریخی", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("explorer_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت"
                        )
                    }
                },
                actions = {
                    if (filter.query.isNotEmpty() || filter.month != null || filter.day != null || filter.category != null) {
                        IconButton(
                            onClick = { viewModel.clearFilters() },
                            modifier = Modifier.testTag("explorer_clear_filters")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FilterAltOff,
                                contentDescription = "پاک کردن فیلترها"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = filter.query,
                    onValueChange = { viewModel.setQuery(it) },
                    placeholder = { Text("جستجو در عنوان یا شرح واقعه (مثلاً: نوروز، آپولو، فردوسی)") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (filter.query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setQuery("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = "پاک کردن جستجو")
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("explorer_search_input")
                )

                // Month & Day Filters
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { monthMenuExpanded = true }
                                .testTag("explorer_month_filter")
                        ) {
                            Text(
                                text = filter.month?.let {
                                    "ماه: ${PersianCalendarEngine.persianMonthNames[it - 1]}"
                                } ?: "ماه: همه ماه‌ها",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = monthMenuExpanded,
                            onDismissRequest = { monthMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("همه ماه‌ها") },
                                onClick = {
                                    viewModel.setMonth(null)
                                    monthMenuExpanded = false
                                }
                            )
                            PersianCalendarEngine.persianMonthNames.forEachIndexed { idx, name ->
                                val m = idx + 1
                                DropdownMenuItem(
                                    text = { Text("${PersianNumberUtils.formatNumber(m, usePersianDigits)} - $name") },
                                    onClick = {
                                        viewModel.setMonth(m)
                                        monthMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        val maxDays = if (filter.month != null && filter.month in 7..12) 30 else 31
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { dayMenuExpanded = true }
                                .testTag("explorer_day_filter")
                        ) {
                            Text(
                                text = filter.day?.let {
                                    "روز: ${PersianNumberUtils.formatNumber(it, usePersianDigits)}"
                                } ?: "روز: همه روزها",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = dayMenuExpanded,
                            onDismissRequest = { dayMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("همه روزها") },
                                onClick = {
                                    viewModel.setDay(null)
                                    dayMenuExpanded = false
                                }
                            )
                            for (d in 1..maxDays) {
                                DropdownMenuItem(
                                    text = { Text(PersianNumberUtils.formatNumber(d, usePersianDigits)) },
                                    onClick = {
                                        viewModel.setDay(d)
                                        dayMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Category chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = filter.category == null,
                        onClick = { viewModel.setCategory(null) },
                        label = { Text("همه دسته‌ها") }
                    )
                }
                items(EventCategory.entries) { category ->
                    FilterChip(
                        selected = filter.category == category,
                        onClick = {
                            viewModel.setCategory(if (filter.category == category) null else category)
                        },
                        label = { Text(category.persianTitle) },
                        modifier = Modifier.testTag("category_chip_${category.key}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${PersianNumberUtils.formatNumber(state.results.size, usePersianDigits)} واقعه تاریخی یافت شد",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            if (state.results.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    EmptyStateCard(
                        icon = Icons.Filled.SearchOff,
                        title = "رویدادی با این مشخصات یافت نشد",
                        subtitle = "عبارت جستجو یا فیلتر ماه، روز و دسته‌بندی را تغییر دهید.",
                        actionLabel = "پاک کردن فیلترها",
                        onAction = { viewModel.clearFilters() }
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.results, key = { it.id }) { event ->
                        HistoricalEventCard(
                            event = event,
                            usePersianDigits = usePersianDigits,
                            showFullDate = true
                        )
                    }
                }
            }
        }
    }
}
