package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import ca.uwaterloo.domain.Expense
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ExpenseDetailViewModel : ViewModel() {

    private val _selectedExpense = MutableStateFlow<Expense?>(null)
    val selectedExpense: StateFlow<Expense?> = _selectedExpense.asStateFlow()

    fun selectExpense(expense: Expense) {
        _selectedExpense.value = expense
    }
}
