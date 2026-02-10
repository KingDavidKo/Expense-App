package ca.uwaterloo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import kotlin.math.abs
import kotlin.math.min

data class Budget(
    val id: String,
    val name: String,
    val limit: Double,
    val spent: Double,
    val period: String,
    val color: String
)

data class BudgetStatus(
    val status: String,
    val color: Color
)

@Composable
fun BudgetPlannerScreen() {
    var showAddBudget by remember { mutableStateOf(false) }
    val budgetList = remember {
        listOf(
            Budget("business", "Business Expenses", 500.0, 200.99, "Monthly", "blue"),
            Budget("personal", "Personal Spending", 300.0, 135.95, "Monthly", "orange"),
            Budget("dining", "Dining Out", 150.0, 12.50, "Monthly", "green"),
            Budget("fuel", "Fuel & Transport", 200.0, 65.00, "Monthly", "purple")
        )
    }
    val totalBudget = budgetList.sumOf { it.limit }
    val totalSpent = budgetList.sumOf { it.spent }
    val overallPercentage = (totalSpent / totalBudget) * 100
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 80.dp)
        ) {
            // header box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF9333EA),
                                Color(0xFF6B21A8)
                            )
                        )
                    )
                    .padding(horizontal = 24.dp, vertical = 48.dp)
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
                        color = Color(0xFFE9D5FF)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-24).dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // rendering the overall budget card
                Card(
                    modifier = Modifier.fillMaxWidth(),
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
                                    color = Color.Gray
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$${String.format("%.2f", totalBudget)}",
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Spent",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$${String.format("%.2f", totalSpent)}",
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF9333EA)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Issue 4 addressed: Making a customized progress bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .background(
                                    color = Color(0xFFE9D5FF),
                                    shape = RoundedCornerShape(6.dp)
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((overallPercentage / 100).toFloat())
                                    .fillMaxHeight()
                                    .background(
                                        color = Color(0xFF9333EA),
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
                                text = "${overallPercentage.toInt()}% used",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = "$${String.format("%.2f", totalBudget - totalSpent)} remaining",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                // budget button
                Button(
                    onClick = { showAddBudget = !showAddBudget },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF9333EA)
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

                // the budget categories from UI prototype
                Text(
                    text = "Budget Categories",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                budgetList.forEach { budget ->
                    BudgetCategoryCard(budget)
                }

                // insights card feature implemented
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF0F9FF)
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

                        InsightRow(
                            bullet = "✓",
                            bulletColor = Color(0xFF22C55E),
                            text = "You're ${((totalBudget - totalSpent) / totalBudget * 100).toInt()}% under your total budget - nicely done!"
                        )

                        InsightRow(
                            bullet = "•",
                            bulletColor = Color(0xFF3B82F6),
                            text = "Business expenses are on track for tax deductions"
                        )

                        InsightRow(
                            bullet = "•",
                            bulletColor = Color(0xFF9333EA),
                            text = "Consider setting aside ${String.format("%.2f", (totalBudget - totalSpent) * 0.3)} CAD for your 2026 tax year"
                        )
                    }
                }

                // Year-to-Date Summary
                Card(
                    modifier = Modifier.fillMaxWidth(),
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
                                value = "$336.94",
                                modifier = Modifier.weight(1f)
                            )
                            SummaryItem(
                                label = "Business Exp.",
                                value = "$200.99",
                                valueColor = Color(0xFF22C55E),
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
                                value = "$50.25",
                                valueColor = Color(0xFF3B82F6),
                                modifier = Modifier.weight(1f)
                            )
                            SummaryItem(
                                label = "Avg/Month",
                                value = "$336.94",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BudgetCategoryCard(budget: Budget) {
    val percentage = (budget.spent / budget.limit) * 100
    val budgetStatus = getBudgetStatus(budget.spent, budget.limit)
    val remaining = budget.limit - budget.spent

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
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
                        color = Color.Gray
                    )
                }

                when (budgetStatus.status) {
                    "exceeded" -> Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(20.dp)
                    )
                    "good" -> Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF22C55E),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$${String.format("%.2f", budget.spent)} of $${String.format("%.2f", budget.limit)}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Text(
                    text = "${percentage.toInt()}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = budgetStatus.color
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            // implemented custom progress bar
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
            ) {
                if (remaining > 0) {
                    Icon(
                        imageVector = Icons.Default.TrendingDown,
                        contentDescription = null,
                        tint = Color(0xFF22C55E),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$${String.format("%.2f", remaining)} remaining",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$${String.format("%.2f", abs(remaining))} over budget",
                        fontSize = 12.sp,
                        color = Color(0xFFEF4444)
                    )
                }
            }
        }
    }
}
@Composable
fun InsightRow(bullet: String, bulletColor: Color, text: String) {
    Row(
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
            color = Color(0xFF374151)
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
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray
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
    val percentage = (spent/limit)*100
    return when { // two budget thresholds implemented
        percentage >= 100 -> BudgetStatus("exceeded", Color(0xFFEF4444))
        percentage >= 80 -> BudgetStatus("warning", Color(0xFFF97316))
        else -> BudgetStatus("good", Color(0xFF22C55E))
    }
}