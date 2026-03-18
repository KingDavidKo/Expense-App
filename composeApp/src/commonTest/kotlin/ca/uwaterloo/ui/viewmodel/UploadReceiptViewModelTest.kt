package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.domain.Model
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals

class UploadReceiptViewModelTest {
    @Test
    fun initialStateIsUploadInitial() {
        val viewModel = UploadReceiptViewModel(Model(scope = CoroutineScope(Dispatchers.Unconfined)))
        assertEquals(UploadState.Initial, viewModel.uiState.value.uploadState)
    }
}
