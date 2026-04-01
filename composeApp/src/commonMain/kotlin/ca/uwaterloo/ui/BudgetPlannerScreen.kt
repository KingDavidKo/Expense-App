package ca.uwaterloo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.*
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import ca.uwaterloo.ui.theme.AppColors
import ca.uwaterloo.domain.Budget
import ca.uwaterloo.domain.BudgetCategoryOption
import ca.uwaterloo.ui.viewmodel.BudgetPlannerViewModel
import kotlin.math.abs
import kotlin.math.min
import ca.uwaterloo.utils.formatCurrency

data class BudgetStatus( // budget status model
    val status: String,
    val color: Color
)
// UI and domain
@Composable
fun BudgetPlannerScreen(
    onNavigateToCreateBudget: () -> Unit = {},
    viewModel: BudgetPlannerViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    var budgetBeingEdited by remember { mutableStateOf<Budget?>(null) }  // edit button per budget card
    var editedBudgetName by remember { mutableStateOf("") }//Edit dialog (name + limit)
    var editedBudgetLimit by remember { mutableStateOf("") } // save updates persisted thru latest update flow

    LazyColumn( // layout container
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Gray50)
    ) {
        // header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient( // creates a gradient background
                            colors = listOf(
                                AppColors.Purple600,
                                AppColors.Purple800
                            )
                        )
                    )
                    .padding(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 24.dp)
            ) {
                Column {
                    Text(
                        text = "Budget Tracker",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Monitor your spending limits",
                        fontSize = 14.sp,
                        color = AppColors.Purple100
                    )
                }
            }
        }
        // budget card (overlapping header)
        item {
            Card(
                modifier = Modifier // overlaoping with the header for visual effects
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-24).dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Total Budget",
                                fontSize = 12.sp,
                                color = AppColors.Gray500
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$${formatCurrency(uiState.totalBudget)}",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Spent",
                                fontSize = 12.sp,
                                color = AppColors.Gray500
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$${formatCurrency(uiState.totalSpent)}",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.Purple600
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // custom progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .background(
                                color = AppColors.Purple100,
                                shape = RoundedCornerShape(6.dp)
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((uiState.overallPercentage / 100).toFloat())
                                .fillMaxHeight()
                                .background(
                                    color = AppColors.Purple600,
                                    shape = RoundedCornerShape(6.dp)
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${uiState.overallPercentage.toInt()}% used",
                            fontSize = 12.sp,
                            color = AppColors.Gray600
                        )
                        Text(
                            text = "$${formatCurrency(uiState.totalBudget - uiState.totalSpent)} remaining",
                            fontSize = 12.sp,
                            color = AppColors.Gray600
                        )
                    }
                }
            }
        }
        // custom budget button
        item {
            Button(
                onClick = onNavigateToCreateBudget,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.Purple600
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create New Budget", fontWeight = FontWeight.Medium)
            }
        }

        // budget categories header
        item {
            Text(
                text = "Budget Categories",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
            )
        }
        //  Iterates over all budget categories
        //
        //Renders one card per category
        items(uiState.budgets) { budget ->
            BudgetCategoryCard(
                budget = budget,
                categoryOptions = uiState.availableCategories,
                onEdit = {
                    budgetBeingEdited = budget
                    editedBudgetName = budget.name
                    editedBudgetLimit = budget.limit.toString()
                },
                onDelete = { viewModel.deleteBudget(budget) }
            )
        }

        // Insights Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = AppColors.Blue50
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "💡 Budget Insights",
                        fontWeight = FontWeight.Medium
                    )

                    if (uiState.totalBudget > 0 && uiState.totalSpent <= uiState.totalBudget) {
                        InsightRow(
                            bullet = "✓",
                            bulletColor = AppColors.Green600,
                            text = "You're ${((uiState.totalBudget - uiState.totalSpent) / uiState.totalBudget * 100).toInt()}% under your total budget - nicely done!"
                        )
                    } else if (uiState.totalBudget > 0) {
                        InsightRow(
                            bullet = "⚠",
                            bulletColor = AppColors.Red600,
                            text = "You've exceeded your total budget by ${((uiState.totalSpent - uiState.totalBudget) / uiState.totalBudget * 100).toInt()}% - consider reviewing your spending."
                        )
                    }

                    InsightRow(
                        bullet = "•",
                        bulletColor = AppColors.Blue600,
                        text = "Business expenses are on track for tax deductions"
                    )

                    if (uiState.totalBudget > uiState.totalSpent) {
                        InsightRow(
                            bullet = "•",
                            bulletColor = AppColors.Purple600,
                            text = "Consider setting aside $${formatCurrency((uiState.totalBudget - uiState.totalSpent) * 0.3)} CAD for your 2026 tax year"
                        )
                    }
                }
            }
        }

        // YTD summary
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Year-to-Date Summary",
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SummaryItem(
                            label = "Total Expenses",
                            value = "$${formatCurrency(uiState.ytdTotalExpenses)}",
                            modifier = Modifier.weight(1f)
                        )
                        SummaryItem(
                            label = "Business Exp.",
                            value = "$${formatCurrency(uiState.ytdBusinessExpenses)}",
                            valueColor = AppColors.Green600,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SummaryItem(
                            label = "Tax Savings",
                            value = "$${formatCurrency(uiState.ytdTaxSavings)}",
                            valueColor = AppColors.Blue600,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryItem(
                            label = "Avg/Month",
                            value = "$${formatCurrency(uiState.ytdAvgPerMonth)}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        //bottom spacing for navigation bar
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
// edit check
    if (budgetBeingEdited != null) {
        AlertDialog(
            onDismissRequest = { budgetBeingEdited = null },
            title = { Text("Edit Budget") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editedBudgetName,
                        onValueChange = { editedBudgetName = it },
                        label = { Text("Budget Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editedBudgetLimit,
                        onValueChange = { value ->
                            if (value.isEmpty() || value.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                editedBudgetLimit = value
                            }
                        },
                        label = { Text("Budget Limit") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                val parsedLimit = editedBudgetLimit.toDoubleOrNull()
                TextButton(
                    enabled = budgetBeingEdited != null && editedBudgetName.isNotBlank() && parsedLimit != null && parsedLimit > 0,
                    onClick = {
                        val currentBudget = budgetBeingEdited ?: return@TextButton
                        val newLimit = editedBudgetLimit.toDoubleOrNull() ?: return@TextButton

                        viewModel.updateBudget(
                            currentBudget.copy(
                                name = editedBudgetName.trim(),
                                limit = newLimit
                            )
                        )
                        budgetBeingEdited = null
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { budgetBeingEdited = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun BudgetCategoryCard(
    budget: Budget,
    categoryOptions: List<BudgetCategoryOption>,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val percentage = (budget.spent / budget.limit) * 100
    val budgetStatus = getBudgetStatus(budget.spent, budget.limit)
    val remaining = budget.limit - budget.spent
    val isExceeded = budgetStatus.status == "exceeded"

    val alertAlpha by rememberInfiniteTransition(label = "budgetAlertTransition").animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "budgetAlertAlpha"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = budget.name,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = budget.period,
                        fontSize = 12.sp,
                        color = AppColors.Gray500
                    )

                    val selectedCategoryIds = budget.categoryId
                        .split(",")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                    val categoriesById = categoryOptions.associateBy { it.id }
                    val selectedCategories = selectedCategoryIds.mapNotNull { categoriesById[it] }

                    if (selectedCategories.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            selectedCategories.forEach { category ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(getCategoryColor(category.color)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = getCategoryIcon(category.icon),
                                            contentDescription = null,
                                            tint = getCategoryIconColor(category.color),
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                    Text(
                                        text = category.name,
                                        fontSize = 11.sp,
                                        color = AppColors.Gray600
                                    )
                                }
                            }
                        }
                    }
                }

                when (budgetStatus.status) { // status icon logic, shows visual feedback based on budget health
                    "exceeded" -> Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = AppColors.Red600,
                        modifier = Modifier.size(20.dp)
                    )
                    "good" -> Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = AppColors.Green600,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (isExceeded) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = AppColors.Red600.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .alpha(alertAlpha),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = AppColors.Red600,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Alert: Budget limit exceeded",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = AppColors.Red600
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TextButton(
                    onClick = onEdit,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Budget",
                        tint = AppColors.Purple600,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Edit",
                        color = AppColors.Purple600,
                        fontSize = 12.sp
                    )
                }

                TextButton(
                    onClick = onDelete,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Budget",
                        tint = AppColors.Red600,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Delete",
                        color = AppColors.Red600,
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$${formatCurrency(budget.spent)} of $${formatCurrency(budget.limit)}",
                    fontSize = 12.sp,
                    color = AppColors.Gray500
                )
                Text(
                    text = "${percentage.toInt()}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = budgetStatus.color
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Custom progress bar (sprint 1)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(
                        color = budgetStatus.color.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(4.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(min(percentage / 100, 1.0).toFloat())
                        .fillMaxHeight()
                        .background(
                            color = budgetStatus.color,
                            shape = RoundedCornerShape(4.dp)
                        )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) { // remaining vs over-budget message
                if (remaining > 0) {
                    Icon(
                        imageVector = Icons.Default.TrendingDown,
                        contentDescription = null,
                        tint = AppColors.Green600,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$${formatCurrency(remaining)} remaining",
                        fontSize = 12.sp,
                        color = AppColors.Gray600
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = AppColors.Red600,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$${formatCurrency(abs(remaining))} over budget",
                        fontSize = 12.sp,
                        color = AppColors.Red600
                    )
                }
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

@Composable
fun InsightRow(bullet: String, bulletColor: Color, text: String) {
    Row( // for consistent bullet formating
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = bullet,
            color = bulletColor,
            modifier = Modifier.padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 14.sp,
            color = AppColors.Gray700
        )
    }
}

@Composable
fun SummaryItem(
    label: String,
    value: String,
    valueColor: Color = Color.Black,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) { // modify heigh and size
        Text(
            text = label,
            fontSize = 12.sp,
            color = AppColors.Gray500
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 20.sp,
            color = valueColor
        )
    }
}

fun getBudgetStatus(spent: Double, limit: Double): BudgetStatus {
    // budget status logic for centralizing business logic and produces clean UI code
    val percentage = (spent / limit) * 100
    return when {
        percentage >= 100 -> BudgetStatus("exceeded", AppColors.Red600)
        percentage >= 80 -> BudgetStatus("warning", AppColors.Orange600)
        else -> BudgetStatus("good", AppColors.Green600)
    }
}
