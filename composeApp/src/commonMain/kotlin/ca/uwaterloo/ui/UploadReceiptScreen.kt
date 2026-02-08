package ca.uwaterloo.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ca.uwaterloo.ui.theme.AppColors
import kotlinx.coroutines.delay
import kotlin.math.round

// Scanned receipt data
data class ScannedReceipt(
    var merchant: String,
    var amount: Double,
    var date: String,
    var category: String,
    var creditCard: String,
    val items: List<ReceiptItem>
)

data class ReceiptItem(
    val name: String,
    val price: Double
)

// Screen states
private enum class UploadState {
    Initial,
    Scanning,
    Scanned
}

// Helper function for formatting currency
private fun formatCurrency(amount: Double): String {
    val rounded = round(amount * 100) / 100
    val intPart = rounded.toLong()
    val decPart = ((rounded - intPart) * 100).toInt()
    return "$intPart.${decPart.toString().padStart(2, '0')}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadReceiptScreen(
    onBack: () -> Unit,
    onSaveExpense: () -> Unit = {}
) {
    var uploadState by remember { mutableStateOf(UploadState.Initial) }
    var scannedData by remember { mutableStateOf<ScannedReceipt?>(null) }

    // Mock scanning process
    LaunchedEffect(uploadState) {
        if (uploadState == UploadState.Scanning) {
            delay(2000) // Simulate AI processing
            scannedData = ScannedReceipt(
                merchant = "Canadian Tire",
                amount = 157.89,
                date = "2026-01-26",
                category = "Business",
                creditCard = "**** 4532",
                items = listOf(
                    ReceiptItem("Winter Tires", 139.99),
                    ReceiptItem("Installation", 15.00),
                    ReceiptItem("Tax", 2.90)
                )
            )
            uploadState = UploadState.Scanned
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Upload Receipt", fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                ),
                windowInsets = WindowInsets(0.dp)
            )
        },
        containerColor = AppColors.Gray50
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (uploadState) {
                UploadState.Initial -> {
                    InitialUploadContent(
                        onCameraClick = { uploadState = UploadState.Scanning },
                        onFileClick = { uploadState = UploadState.Scanning }
                    )
                }
                UploadState.Scanning -> {
                    ScanningContent()
                }
                UploadState.Scanned -> {
                    scannedData?.let { data ->
                        ScannedContent(
                            data = data,
                            onDataChange = { scannedData = it },
                            onRescan = {
                                scannedData = null
                                uploadState = UploadState.Initial
                            },
                            onSave = onSaveExpense
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InitialUploadContent(
    onCameraClick: () -> Unit,
    onFileClick: () -> Unit
) {
    // Camera Capture Card
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Blue100)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 2.dp,
                    color = AppColors.Blue600.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(AppColors.Blue600),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Take a Photo",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Capture your receipt with your camera",
                    fontSize = 14.sp,
                    color = AppColors.Gray600
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onCameraClick,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Blue600)
                ) {
                    Text("Open Camera")
                }
            }
        }
    }

    // OR Divider
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "OR",
            fontSize = 14.sp,
            color = AppColors.Gray500
        )
    }

    // File Upload Card
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 2.dp,
                    color = AppColors.Gray400.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(AppColors.Gray100),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Upload,
                        contentDescription = null,
                        tint = AppColors.Gray600,
                        modifier = Modifier.size(48.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Upload from Gallery",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Select a receipt image from your device",
                    fontSize = 14.sp,
                    color = AppColors.Gray600
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = onFileClick,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Choose File")
                }
            }
        }
    }
}

@Composable
private fun ScanningContent() {
    val infiniteTransition = rememberInfiniteTransition(label = "scanning")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(AppColors.Blue100.copy(alpha = alpha)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    tint = AppColors.Blue600,
                    modifier = Modifier.size(48.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Scanning Receipt...",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "AI is detecting purchase details",
                fontSize = 14.sp,
                color = AppColors.Gray600
            )
            Spacer(modifier = Modifier.height(24.dp))

            // Progress bar
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = AppColors.Blue600,
                trackColor = AppColors.Gray100
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Analyzing receipt data...",
                fontSize = 12.sp,
                color = AppColors.Gray500
            )
        }
    }
}

@Composable
private fun ScannedContent(
    data: ScannedReceipt,
    onDataChange: (ScannedReceipt) -> Unit,
    onRescan: () -> Unit,
    onSave: () -> Unit
) {
    // Success Banner
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Green100)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = AppColors.Green700
            )
            Text(
                text = "Receipt scanned successfully!",
                fontWeight = FontWeight.Medium,
                color = AppColors.Green700
            )
        }
    }

    // Detected Information Card
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Detected Information",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )

            // Merchant
            FormField(
                label = "Merchant",
                value = data.merchant,
                onValueChange = { onDataChange(data.copy(merchant = it)) }
            )

            // Amount
            FormField(
                label = "Amount (CAD)",
                value = formatCurrency(data.amount),
                onValueChange = {
                    val newAmount = it.toDoubleOrNull() ?: data.amount
                    onDataChange(data.copy(amount = newAmount))
                }
            )

            // Date
            FormField(
                label = "Date",
                value = data.date,
                onValueChange = { onDataChange(data.copy(date = it)) }
            )

            // Category Dropdown
            Column {
                Text(
                    text = "Category",
                    fontSize = 14.sp,
                    color = AppColors.Gray600
                )
                Spacer(modifier = Modifier.height(4.dp))
                CategoryDropdown(
                    selectedCategory = data.category,
                    onCategoryChange = { onDataChange(data.copy(category = it)) }
                )
            }

            // Credit Card (read-only)
            FormField(
                label = "Credit Card",
                value = data.creditCard,
                onValueChange = {},
                readOnly = true
            )

            // Items
            Column {
                Text(
                    text = "Items",
                    fontSize = 14.sp,
                    color = AppColors.Gray600
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.Gray50)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        data.items.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = item.name,
                                    fontSize = 14.sp,
                                    color = AppColors.Gray700
                                )
                                Text(
                                    text = "$${formatCurrency(item.price)}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onRescan,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Rescan")
                }
                Button(
                    onClick = onSave,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Blue600)
                ) {
                    Text("Save Expense")
                }
            }
        }
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    readOnly: Boolean = false
) {
    Column {
        Text(
            text = label,
            fontSize = 14.sp,
            color = AppColors.Gray600
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            readOnly = readOnly,
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = if (readOnly) AppColors.Gray50 else Color.White,
                focusedContainerColor = if (readOnly) AppColors.Gray50 else Color.White
            ),
            singleLine = true
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryDropdown(
    selectedCategory: String,
    onCategoryChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val categories = listOf("Business", "Personal", "Medical", "Charitable")

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = when (selectedCategory) {
                "Business" -> "Business Expense"
                "Personal" -> "Personal Expense"
                else -> selectedCategory
            },
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = RoundedCornerShape(8.dp)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            categories.forEach { category ->
                DropdownMenuItem(
                    text = {
                        Text(
                            when (category) {
                                "Business" -> "Business Expense"
                                "Personal" -> "Personal Expense"
                                "Medical" -> "Medical"
                                "Charitable" -> "Charitable Donation"
                                else -> category
                            }
                        )
                    },
                    onClick = {
                        onCategoryChange(category)
                        expanded = false
                    }
                )
            }
        }
    }
}
