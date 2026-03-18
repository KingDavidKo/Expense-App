package ca.uwaterloo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.uwaterloo.ui.theme.AppColors
import ca.uwaterloo.ui.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Gray50)
            .padding(24.dp)
    ) {
        Text(
            text = "Expense Tracker",
            modifier = Modifier.padding(top = 72.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Log in to continue"
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = uiState.username,
            onValueChange = viewModel::updateUsername,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                autoCorrect = false,
                imeAction = ImeAction.Next
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AppColors.Blue600,
                focusedLabelColor = AppColors.Blue600,
                cursorColor = AppColors.Blue600
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = uiState.password,
            onValueChange = viewModel::updatePassword,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                autoCorrect = false,
                imeAction = ImeAction.Done
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AppColors.Blue600,
                focusedLabelColor = AppColors.Blue600,
                cursorColor = AppColors.Blue600
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        uiState.errorMessage?.let {
            Text(
                text = it,
                color = Color.Red
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        uiState.successMessage?.let {
            Text(
                text = it,
                color = Color(0xFF2E7D32)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = { viewModel.login(onLoginSuccess) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = uiState.username.isNotBlank() &&
                    uiState.password.isNotBlank() &&
                    !uiState.isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.Blue600,
                contentColor = Color.White
            )
        ) {
            Text(if (uiState.isLoading) "Logging In..." else "Log In")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { viewModel.signUp() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = uiState.username.isNotBlank() &&
                    uiState.password.isNotBlank() &&
                    !uiState.isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.Gray500,
                contentColor = Color.White
            )
        ) {
            Text("Create Account")
        }
    }
}