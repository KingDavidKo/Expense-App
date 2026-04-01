package ca.uwaterloo.ui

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
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.uwaterloo.ui.theme.AppColors
import ca.uwaterloo.domain.ScannedReceipt
import ca.uwaterloo.ui.viewmodel.UploadReceiptViewModel
import ca.uwaterloo.ui.viewmodel.UploadState
import ca.uwaterloo.utils.formatCurrency
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadReceiptScreen(
    onBack: () -> Unit,
    onSaveExpense: () -> Unit = {},
    viewModel: UploadReceiptViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val imagePicker = rememberImagePickerLauncher { result ->
        viewModel.onImageCaptured(result.bytes)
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
            when (uiState.uploadState) {
                UploadState.Initial -> {
                    InitialUploadContent(
                        onCameraClick = { imagePicker.launchCamera() },
                        onFileClick = { imagePicker.launchGallery() }
                    )
                }
                UploadState.Scanning -> {
                    ScanningContent()
                }
                UploadState.Scanned -> {
                    uiState.scannedData?.let { data ->
                        ScannedContent(
                            data = data,
                            taxCategories = uiState.taxCategories,
                            budgetCategories = uiState.budgetCategories,
                            capturedImagePath = uiState.capturedImagePath,
                            onDataChange = { viewModel.updateScannedData(it) },
                            onRescan = { viewModel.rescan() },
                            onSave = {
                                viewModel.saveExpense()
                                onSaveExpense()
                            }
                        )
                    }
                }
                UploadState.Error -> {
                    ErrorContent(
                        errorMessage = uiState.errorMessage ?: "An unknown error occurred",
                        onRetry = { viewModel.retry() },
                        onRescan = { viewModel.rescan() }
                    )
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
    // Camera Capture Card (hidden on desktop)
    if (ca.uwaterloo.hasCamera) {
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
                    .background(AppColors.Blue100),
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
private fun ErrorContent(
    errorMessage: String,
    onRetry: () -> Unit,
    onRescan: () -> Unit
) {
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
                    .background(Color(0xFFFEE2E2)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color(0xFFDC2626),
                    modifier = Modifier.size(48.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Scanning Failed",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = errorMessage,
                fontSize = 14.sp,
                color = AppColors.Gray600
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onRescan,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Take New Photo")
                }
                Button(
                    onClick = onRetry,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Blue600)
                ) {
                    Text("Retry")
                }
            }
        }
    }
}

@Composable
private fun ScannedContent(
    data: ScannedReceipt,
    taxCategories: List<String>,
    budgetCategories: List<String>,
    capturedImagePath: String?,
    onDataChange: (ScannedReceipt) -> Unit,
    onRescan: () -> Unit,
    onSave: () -> Unit
) {
    var amountText by remember(data.merchant) { mutableStateOf(formatCurrency(data.amount)) }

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

    // Receipt Image Thumbnail (if available)
    if (capturedImagePath != null) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Captured Receipt",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                ReceiptImageThumbnail(imagePath = capturedImagePath)
            }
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
            Column {
                Text(
                    text = "Amount (CAD)",
                    fontSize = 14.sp,
                    color = AppColors.Gray600
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { newText ->
                        if (newText.isEmpty() || newText.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                            amountText = newText
                            newText.toDoubleOrNull()?.let { parsed ->
                                onDataChange(data.copy(amount = parsed))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }

            // Date
            FormField(
                label = "Date",
                value = data.date,
                onValueChange = { onDataChange(data.copy(date = it)) }
            )

            // Tax Category Dropdown
            Column {
                Text(
                    text = "Tax Category",
                    fontSize = 14.sp,
                    color = AppColors.Gray600
                )
                Spacer(modifier = Modifier.height(4.dp))
                CategoryDropdown(
                    selectedCategory = data.taxCategory,
                    categories = taxCategories,
                    onCategoryChange = { onDataChange(data.copy(taxCategory = it)) }
                )
            }

            // Budget Category Dropdown
            Column {
                Text(
                    text = "Budget Category",
                    fontSize = 14.sp,
                    color = AppColors.Gray600
                )
                Spacer(modifier = Modifier.height(4.dp))
                CategoryDropdown(
                    selectedCategory = data.budgetCategory,
                    categories = budgetCategories,
                    onCategoryChange = { onDataChange(data.copy(budgetCategory = it)) }
                )
            }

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
expect fun ReceiptImageThumbnail(imagePath: String, modifier: Modifier = Modifier)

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
    categories: List<String>,
    onCategoryChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedCategory,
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
                    text = { Text(category) },
                    onClick = {
                        onCategoryChange(category)
                        expanded = false
                    }
                )
            }
        }
    }
}
