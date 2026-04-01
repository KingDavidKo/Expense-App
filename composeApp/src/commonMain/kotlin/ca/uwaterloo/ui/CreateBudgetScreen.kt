package ca.uwaterloo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import ca.uwaterloo.domain.BudgetCategoryOption
import ca.uwaterloo.domain.BudgetPeriodOption
import ca.uwaterloo.ui.viewmodel.CreateBudgetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateBudgetScreen(
    onBack: () -> Unit,
    onBudgetCreated: () -> Unit = {},
    viewModel: CreateBudgetViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Budget", fontSize = 20.sp, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppColors.Purple600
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
            // here we create the budget detail card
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
                        text = "Budget Details",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )

                    // budget name
                    FormField(
                        label = "Budget Name",
                        value = uiState.name,
                        onValueChange = { viewModel.updateName(it) },
                        placeholder = "e.g., Monthly Groceries",
                        error = uiState.nameError
                    )

                    // budget limit
                    FormField(
                        label = "Budget Limit (CAD)",
                        value = uiState.limit,
                        onValueChange = { viewModel.updateLimit(it) },
                        placeholder = "0.00",
                        leadingIcon = {
                            Text(
                                text = "$",
                                fontSize = 16.sp,
                                color = AppColors.Gray500,
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }
                    )

                    PeriodDropdown(
                        selectedPeriod = uiState.selectedPeriod,
                        periods = uiState.availablePeriods,
                        onPeriodChange = { viewModel.selectPeriod(it) }
                    )
                }
            }

            // category selection card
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
                        text = "Select Categories",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )

                    uiState.availableCategories.forEach { category ->
                        CategoryItem(
                            category = category,
                            isSelected = uiState.selectedCategories.any { it.id == category.id },
                            onClick = { viewModel.toggleCategory(category) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // create the budget button
            Button(
                onClick = { viewModel.saveBudget(onSuccess = { onBack() }) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = uiState.isFormValid && !uiState.isSaving,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.Purple600,
                    disabledContainerColor = AppColors.Gray300
                )
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Create Budget",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    leadingIcon: @Composable (() -> Unit)? = null,
    error: String? = null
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
            placeholder = {
                Text(
                    text = placeholder,
                    color = AppColors.Gray400
                )
            },
            leadingIcon = leadingIcon,
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = AppColors.Gray300,
                focusedBorderColor = AppColors.Purple600
            ),
            singleLine = true
        )

        if (error != null) {
            Text(
                text = error,
                color = AppColors.Red600,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)

            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PeriodDropdown(
    selectedPeriod: BudgetPeriodOption?,
    periods: List<BudgetPeriodOption>,
    onPeriodChange: (BudgetPeriodOption) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(
            text = "Budget Period",
            fontSize = 14.sp,
            // assign color
            color = AppColors.Gray600

        )
        Spacer(modifier = Modifier.height(4.dp))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedPeriod?.label ?: "Select period",
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = AppColors.Gray300,
                    focusedBorderColor = AppColors.Purple600
                )
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                periods.forEach { period ->
                    DropdownMenuItem(
                        text = { Text(period.label) },
                        onClick = {
                            onPeriodChange(period)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryItem(
    category: BudgetCategoryOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = getCategoryColor(category.color)
    val iconTint = getCategoryIconColor(category.color)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .then(
                if (isSelected) {
                    Modifier.border(
                        width = 2.dp,
                        color = AppColors.Purple600,
                        shape = RoundedCornerShape(12.dp)
                    )
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) AppColors.Purple100.copy(alpha = 0.3f) else AppColors.Gray50
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(backgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getCategoryIcon(category.icon),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = category.name,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                color = if (isSelected) AppColors.Purple600 else AppColors.Gray700,
                modifier = Modifier.weight(1f)
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = AppColors.Purple600,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
private fun getCategoryColor(color: String): Color {
    return when (color) {
        "blue" -> AppColors.Blue100
        "orange" -> AppColors.Orange100
        "green" -> AppColors.Green100
        "purple" -> AppColors.Purple100
        "teal" -> Color(0xFFCCFBF1)
        "pink" -> Color(0xFFFCE7F3)
        "gray" -> AppColors.Gray100
        "red" -> Color(0xFFFEE2E2)
        else -> AppColors.Gray100
    }
}
private fun getCategoryIconColor(color: String): Color {
    return when (color) {
        "orange" -> AppColors.Orange600
        "blue" -> AppColors.Blue600
        "green" -> AppColors.Green600
        "purple" -> AppColors.Purple600
        "teal" -> Color(0xFF0D9488)
        "pink" -> Color(0xFFDB2777)
        "gray" -> AppColors.Gray600
        "red" -> AppColors.Red600
        else -> AppColors.Gray600
    }
}

private fun getCategoryIcon(icon: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (icon) {
        "car" -> Icons.Default.DirectionsCar
        "cart" -> Icons.Default.ShoppingCart
        "movie" -> Icons.Default.Movie
        "briefcase" -> Icons.Default.Work
        "wallet" -> Icons.Default.AccountBalanceWallet
        "restaurant" -> Icons.Default.Restaurant
        "bolt" -> Icons.Default.Bolt
        "medical" -> Icons.Default.LocalHospital
        else -> Icons.Default.Category
    }
}
