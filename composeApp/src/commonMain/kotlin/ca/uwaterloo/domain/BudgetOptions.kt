package ca.uwaterloo.domain

data class BudgetCategoryOption(
    val id: String,
    val name: String,
    val color: String,
    val icon: String
)

data class BudgetPeriodOption(
    val id: String,
    val label: String
) // budget period and budget categories are separated fo better dependency management
