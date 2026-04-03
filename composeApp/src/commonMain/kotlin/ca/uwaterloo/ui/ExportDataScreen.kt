package ca.uwaterloo.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.uwaterloo.ui.theme.AppColors
import ca.uwaterloo.ui.viewmodel.ExportDataViewModel
import ca.uwaterloo.domain.TaxLine
import ca.uwaterloo.utils.formatCurrency

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportDataScreen(
    onBack: () -> Unit,
    viewModel: ExportDataViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Export Data", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.Blue600),
                windowInsets = WindowInsets(0.dp)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Total Deductible Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, AppColors.BorderLight),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Total Deductible", fontSize = 14.sp, color = AppColors.Gray500)
                            Text(
                                uiState.totalDeductible,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.Green600
                            )
                            Text(
                                "From ${uiState.totalReceipts} receipts",
                                fontSize = 12.sp,
                                color = AppColors.Gray500
                            )
                        }
                    }
                }

                // Date Picker Row
                item {
                    var showStartPicker by remember { mutableStateOf(false) }
                    var showEndPicker by remember { mutableStateOf(false) }

                    Text("Export Period", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DateBox(
                            date = uiState.startDate,
                            onClick = { showStartPicker = true },
                            modifier = Modifier.weight(1f)
                        )
                        Text("to", fontSize = 14.sp, color = AppColors.Gray500)
                        DateBox(
                            date = uiState.endDate,
                            onClick = { showEndPicker = true },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (showStartPicker) {
                        DatePickerModal(
                            onDateSelected = { millis ->
                                millis?.let {
                                    viewModel.updateDateRange(
                                        startDate = formatDateFromMillis(it),
                                        endDate = uiState.endDate
                                    )
                                }
                            },
                            onDismiss = { showStartPicker = false }
                        )
                    }

                    if (showEndPicker) {
                        DatePickerModal(
                            onDateSelected = { millis ->
                                millis?.let {
                                    viewModel.updateDateRange(
                                        startDate = uiState.startDate,
                                        endDate = formatDateFromMillis(it)
                                    )
                                }
                            },
                            onDismiss = { showEndPicker = false }
                        )
                    }
                }

                item {
                    Text("Aggregated by CRA Tax Lines", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                // Tax Line Items
                items(uiState.taxLines) { line ->
                    TaxLineCard(line)
                }
            }

            // Export CSV and PDF Buttons
            Column(
                modifier = Modifier.padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Export CSV Button
                Button(
                    onClick = { viewModel.exportCsv() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Blue600),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Download, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Export CSV (By Tax Line)", fontWeight = FontWeight.SemiBold)
                }

                // Export PDF button
                OutlinedButton(
                    onClick = { viewModel.exportPdf() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    border = BorderStroke(1.dp, AppColors.Blue600),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Download, null, tint = AppColors.Blue600, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Export PDF Summary", color = AppColors.Blue600, fontWeight = FontWeight.SemiBold)
                }
                FilledTonalButton(
                    onClick = { viewModel.exportImages() },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = AppColors.Blue600.copy(alpha = 0.12f),
                        contentColor = AppColors.Blue600
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Download, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Export All Receipt Images (.zip)", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// Tax Line Card
@Composable
fun TaxLineCard(line: TaxLine) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, AppColors.Gray100),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Line ${line.lineNumber}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(line.title, fontSize = 12.sp, color = AppColors.Gray500)
                }
                val displayAmount = "$${formatCurrency(line.amount)}"
                Text(displayAmount, fontWeight = FontWeight.Bold, color = AppColors.Green600)
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 0.5.dp,
                color = AppColors.Gray100
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    Modifier.size(6.dp),
                    shape = RoundedCornerShape(3.dp),
                    color = AppColors.Blue600
                ) {}
                Spacer(Modifier.width(8.dp))
                Text("${line.receiptCount} receipts aggregated", fontSize = 12.sp, color = AppColors.Gray500)
            }
        }
    }
}

// Date Boxes for filtering
@Composable
fun DateBox(date: String, onClick: () -> Unit = {}, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        border = BorderStroke(1.dp, AppColors.BorderLight),
        shape = RoundedCornerShape(8.dp),
        color = Color.White
    ) {
        Row(
            Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(date, fontSize = 14.sp, color = Color.Black)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.CalendarMonth, null, modifier = Modifier.size(18.dp), tint = AppColors.Gray500)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerModal(
    onDateSelected: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState()

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onDateSelected(datePickerState.selectedDateMillis)
                onDismiss()
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

private fun formatDateFromMillis(millis: Long): String {
    // convert epoch millis (UTC) to yy-MM-dd
    val totalDays = millis / 86400000
    // simple date calculation from epoch days
    var remaining = totalDays.toInt()
    var year = 1970
    while (true) {
        val daysInYear = if (isLeapYear(year)) 366 else 365
        if (remaining < daysInYear) break
        remaining -= daysInYear
        year++
    }
    val monthDays = intArrayOf(31,
        if (isLeapYear(year)) 29 else 28,
        31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
    var month = 0
    while (month < 12 && remaining >= monthDays[month]) {
        remaining -= monthDays[month]
        month++
    }
    val day = remaining + 1
    month += 1
    return "$year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
}

private fun isLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

private fun formatAmount(amount: Double): String {
    val rounded = kotlin.math.round(amount * 100) / 100
    val intPart = rounded.toLong()
    val decPart = ((rounded - intPart) * 100).toInt()
    return "$intPart.${decPart.toString().padStart(2, '0')}"
}
