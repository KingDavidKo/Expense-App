package ca.uwaterloo.ui

import androidx.compose.foundation.background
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
import ca.uwaterloo.domain.Expense
import ca.uwaterloo.ui.theme.AppColors
import ca.uwaterloo.ui.viewmodel.ExpenseDetailViewModel
import kotlin.math.round

private fun formatCurrency(amount: Double): String {
    val rounded = round(amount * 100) / 100
    val intPart = rounded.toLong()
    val decPart = ((rounded - intPart) * 100).toInt()
    return "$intPart.${decPart.toString().padStart(2, '0')}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseDetailScreen(
    onBack: () -> Unit,
    viewModel: ExpenseDetailViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val isEditing = uiState.isEditing
    val expense = if (isEditing) uiState.editingExpense else uiState.expense
    var showDeleteDialog by remember { mutableStateOf(false) }

    val imagePicker = rememberImagePickerLauncher { result ->
        viewModel.onImageCaptured(result.bytes)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditing) "Edit Expense" else "Expense Details",
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (isEditing) {
                            viewModel.cancelEditing()
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(
                            if (isEditing) Icons.Default.Close else Icons.Default.ArrowBack,
                            contentDescription = if (isEditing) "Cancel" else "Back"
                        )
                    }
                },
                actions = {
                    if (!isEditing) {
                        IconButton(onClick = { viewModel.startEditing() }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = AppColors.Red600
                            )
                        }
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
        expense?.let { exp ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (isEditing) {
                    EditModeContent(
                        expense = exp,
                        taxCategories = uiState.taxCategories,
                        budgetCategories = uiState.budgetCategories,
                        onExpenseChange = { viewModel.updateEditingExpense(it) },
                        onCameraClick = { imagePicker.launchCamera() },
                        onGalleryClick = { imagePicker.launchGallery() },
                        onCancel = { viewModel.cancelEditing() },
                        onSave = { viewModel.saveEdits() }
                    )
                } else {
                    ViewModeContent(expense = exp)
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Expense") },
            text = { Text("Are you sure you want to delete this expense? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteExpense { onBack() }
                    }
                ) {
                    Text("Delete", color = AppColors.Red600)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ViewModeContent(expense: Expense) {
    // Amount Header Card
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(AppColors.Blue100),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Receipt,
                    contentDescription = null,
                    tint = AppColors.Blue600,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = expense.merchant,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$${formatCurrency(expense.amount)}",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.Blue600
            )
            Spacer(modifier = Modifier.height(8.dp))
            CategoryBadge(category = expense.taxCategory)
        }
    }

    // Details Card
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
                text = "Details",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )

            DetailRow(label = "Date", value = expense.date)
            DetailRow(label = "Merchant", value = expense.merchant)
            DetailRow(
                label = "Tax Category",
                value = expense.taxCategory.replaceFirstChar { it.uppercase() }
            )
            if (expense.budgetCategory.isNotBlank()) {
                DetailRow(label = "Budget Category", value = expense.budgetCategory)
            }
            DetailRow(label = "Description", value = expense.description)
        }
    }

    // Receipt Image Card
    ReceiptImageCard(imagePath = expense.receiptImagePath)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditModeContent(
    expense: Expense,
    taxCategories: List<String>,
    budgetCategories: List<String>,
    onExpenseChange: (Expense) -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit
) {
    // Editable Fields Card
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
                text = "Expense Information",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )

            // Merchant
            EditField(
                label = "Merchant",
                value = expense.merchant,
                onValueChange = { onExpenseChange(expense.copy(merchant = it)) }
            )

            // Amount
            EditField(
                label = "Amount (CAD)",
                value = formatCurrency(expense.amount),
                onValueChange = {
                    val newAmount = it.toDoubleOrNull() ?: expense.amount
                    onExpenseChange(expense.copy(amount = newAmount))
                }
            )

            // Date
            EditField(
                label = "Date",
                value = expense.date,
                onValueChange = { onExpenseChange(expense.copy(date = it)) }
            )

            // Tax Category Dropdown
            Column {
                Text(
                    text = "Tax Category",
                    fontSize = 14.sp,
                    color = AppColors.Gray600
                )
                Spacer(modifier = Modifier.height(4.dp))
                EditCategoryDropdown(
                    selectedCategory = expense.taxCategory,
                    categories = taxCategories,
                    onCategoryChange = { onExpenseChange(expense.copy(taxCategory = it)) }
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
                EditCategoryDropdown(
                    selectedCategory = expense.budgetCategory,
                    categories = budgetCategories,
                    onCategoryChange = { onExpenseChange(expense.copy(budgetCategory = it)) }
                )
            }

            // Description
            EditField(
                label = "Description",
                value = expense.description,
                onValueChange = { onExpenseChange(expense.copy(description = it)) }
            )
        }
    }

    // Receipt Image Card with replace options
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Receipt Image",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )

            if (expense.receiptImagePath != null) {
                ReceiptImageThumbnail(
                    imagePath = expense.receiptImagePath,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ImageNotSupported,
                            contentDescription = null,
                            tint = AppColors.Gray400,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "No image attached",
                            fontSize = 14.sp,
                            color = AppColors.Gray500
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCameraClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Retake Photo", fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = onGalleryClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        Icons.Default.Image,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("From Gallery", fontSize = 13.sp)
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
            onClick = onCancel,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Cancel")
        }
        Button(
            onClick = onSave,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Blue600)
        ) {
            Text("Save")
        }
    }
}

@Composable
private fun ReceiptImageCard(imagePath: String?) {
    if (imagePath != null) {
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
                    text = "Receipt Image",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                ReceiptImageThumbnail(
                    imagePath = imagePath,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    } else {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.ImageNotSupported,
                    contentDescription = null,
                    tint = AppColors.Gray400,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No receipt image available",
                    fontSize = 14.sp,
                    color = AppColors.Gray500
                )
            }
        }
    }
}

@Composable
private fun EditField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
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
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White
            ),
            singleLine = true
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditCategoryDropdown(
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

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = AppColors.Gray500
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
