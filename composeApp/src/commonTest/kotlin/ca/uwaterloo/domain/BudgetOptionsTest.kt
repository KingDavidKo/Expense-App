package ca.uwaterloo.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class BudgetOptionsTest {
    @Test
    fun budgetCategoryOptionInstantiationTest() {
        val option = BudgetCategoryOption(
            id = "fuel",
            name = "Fuel & Transport",
            color = "#2563EB",
            icon = "local_gas_station"
        )

        assertEquals("fuel", option.id)
        assertEquals("Fuel & Transport", option.name)
        assertEquals("#2563EB", option.color)
        assertEquals("local_gas_station", option.icon)
    }

    @Test
    fun budgetPeriodOptionInstantiationTest() {
        val option = BudgetPeriodOption(
            id = "monthly",
            label = "Monthly"
        )

        assertEquals("monthly", option.id)
        assertEquals("Monthly", option.label)
    }
}
