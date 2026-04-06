package ca.uwaterloo.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.uwaterloo.ui.theme.AppColors
import ca.uwaterloo.ui.viewmodel.CategoriesViewModel
import ca.uwaterloo.ui.viewmodel.Category
import ca.uwaterloo.ui.viewmodel.RecentExpense
import ca.uwaterloo.utils.formatCurrency

@Composable
fun CategoriesScreen(
    onNavigateToAiTaxAdvisor: () -> Unit = {},
    viewModel: CategoriesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val total = uiState.categories.sumOf { it.total }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Gray50)
    ) {

        // Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.Blue600)
                    .padding(24.dp)
            ) {
                Column {
                    Text(
                        text = "Categories",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Track expenses by category",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Summary Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-16).dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = "Total Categorized",
                        fontSize = 14.sp,
                        color = AppColors.Gray500
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$${formatCurrency(total)}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Categories
        items(uiState.categories) { category ->
            val expanded = uiState.expandedCategoryId == category.id

            CategoryRow(
                category = category,
                expanded = expanded,
                onClick = { viewModel.toggleCategory(category.id) }
            )

            if (expanded) {
                val expenses = uiState.recentByCategory[category.id].orEmpty()
                if (expenses.isNotEmpty()) {
                    RecentExpenses(expenses)
                }
            }
        }

        // Tax Tips (modified)
        item {
            Spacer(modifier = Modifier.height(12.dp))
            AITaxAdvisorCard(onClick = onNavigateToAiTaxAdvisor)
            Spacer(modifier = Modifier.height(12.dp))
            TaxTipsCard()
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CategoryRow(
    category: Category,
    expanded: Boolean,
    onClick: () -> Unit
) {
    val rotation = if (expanded) 90f else 0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBox(category.id)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = category.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${category.count} ${if (category.count == 1) "expense" else "expenses"}",
                        fontSize = 12.sp,
                        color = AppColors.Gray500
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$${formatCurrency(category.total)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    if (category.taxDeductible) {
                        Text(
                            text = "Tax Deductible",
                            fontSize = 12.sp,
                            color = AppColors.Green600
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = AppColors.Gray400,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { rotationZ = rotation }
                )
            }
        }
    }
}

@Composable
private fun IconBox(categoryId: String) {
    val (bg, fg, icon) = when (categoryId) {
        "business" -> Triple(AppColors.Green100, AppColors.Green700, Icons.Default.Work)
        "personal" -> Triple(AppColors.Orange100, AppColors.Orange700, Icons.Default.Person)
        "medical" -> Triple(AppColors.Red600.copy(alpha = 0.15f), AppColors.Red600, Icons.Default.Favorite)
        "charitable" -> Triple(AppColors.Purple100, AppColors.Purple600, Icons.Default.CardGiftcard)
        else -> Triple(AppColors.Gray100, AppColors.Gray700, Icons.Default.Person)
    }

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun RecentExpenses(expenses: List<RecentExpense>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Gray50)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Recent Expenses", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))

            expenses.forEach { exp ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(exp.merchant, fontSize = 14.sp)
                    Text("$${formatCurrency(exp.amount)}", fontSize = 14.sp)
                }
            }
        }
    }
}


@Composable
private fun TaxTipsCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Blue50),
        border = BorderStroke(1.dp, AppColors.Blue100)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "🇨🇦 Canadian Tax Tips",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.Gray700
            )
            Spacer(modifier = Modifier.height(10.dp))

            TipRow("Keep all business expense receipts for 7 years")
            TipRow("Keep medical receipts organized, work related ones are deductible")
            TipRow("Charitable donations get tax credits")
            TipRow("Home office expenses may be deductible")
        }
    }
}

@Composable
private fun TipRow(text: String) {
    Text(
        text = "• $text",
        fontSize = 13.sp,
        color = AppColors.Gray700
    )
}

@Composable
private fun AITaxAdvisorCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, AppColors.BorderLight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Psychology,
                    contentDescription = null,
                    tint = AppColors.Blue600
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "AI tax advisor",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = AppColors.Gray700
                    )
                    Text(
                        text = "Ask tax guidance using your exported period data",
                        fontSize = 12.sp,
                        color = AppColors.Gray500
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = AppColors.Gray400
            )
        }
    }
}
