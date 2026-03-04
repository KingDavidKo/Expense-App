package ca.uwaterloo.ui.viewmodel

import ca.uwaterloo.domain.Model
import kotlin.test.Test
import kotlin.test.assertEquals

class UploadReceiptViewModelTest {
    @Test
    fun initialStateIsUploadInitial() {
        val viewModel = UploadReceiptViewModel(Model())
        assertEquals(UploadState.Initial, viewModel.uiState.value.uploadState)
    }
}
