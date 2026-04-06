package ca.uwaterloo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.uwaterloo.ui.theme.AppColors
import ca.uwaterloo.ui.viewmodel.ResetPasswordViewModel
import ca.uwaterloo.ui.viewmodel.ResetStep

@Composable
fun ResetPasswordScreen( // enter screen and navigation
    onBackToLogin: () -> Unit,
    viewModel: ResetPasswordViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.resetToInitialStep()
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onBackToLogin()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(AppColors.Blue600, AppColors.Blue800, AppColors.Indigo600)
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Receipt,
                    contentDescription = null,
                    tint = AppColors.Blue600,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Expense Tracker",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "🍁 For Canadian Taxpayers",
                style = MaterialTheme.typography.bodyMedium,
                color = AppColors.Blue100
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable { onBackToLogin() }
                            .padding(vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = null,
                            tint = AppColors.Gray500,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Back to Sign In",
                            color = AppColors.Gray500,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = when (uiState.step) {
                            ResetStep.EMAIL -> "Reset your password"
                            ResetStep.VERIFY -> "Verify Code"
                            ResetStep.NEW_PASSWORD -> "New Password"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = when (uiState.step) {
                            ResetStep.EMAIL -> "Enter your email to receive a code"
                            ResetStep.VERIFY -> "Enter the code sent to ${uiState.email}"
                            ResetStep.NEW_PASSWORD -> "Choose a new strong password"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppColors.Gray500
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    when (uiState.step) {
                        ResetStep.EMAIL -> {
                            OutlinedTextField(
                                value = uiState.email,
                                onValueChange = viewModel::updateEmail,
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Email Address") },
                                placeholder = { Text("your@email.com") },
                                singleLine = true,
                                leadingIcon = {
                                    Icon(Icons.Default.Email, contentDescription = null, tint = AppColors.Gray400)
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    autoCorrectEnabled = false,
                                    imeAction = ImeAction.Done
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AppColors.Blue600,
                                    focusedLabelColor = AppColors.Blue600,
                                    cursorColor = AppColors.Blue600
                                )
                            )
                        }
                        ResetStep.VERIFY -> {
                            OutlinedTextField(
                                value = uiState.otpCode,
                                onValueChange = viewModel::updateOtpCode,
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Verification Code") },
                                placeholder = { Text("123456") },
                                singleLine = true,
                                leadingIcon = {
                                    Icon(Icons.Default.Numbers, contentDescription = null, tint = AppColors.Gray400)
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AppColors.Blue600,
                                    focusedLabelColor = AppColors.Blue600,
                                    cursorColor = AppColors.Blue600
                                )
                            )
                        }
                        ResetStep.NEW_PASSWORD -> {
                            OutlinedTextField(
                                value = uiState.newPassword,
                                onValueChange = viewModel::updateNewPassword,
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("New Password") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                leadingIcon = {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = AppColors.Gray400)
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AppColors.Blue600,
                                    focusedLabelColor = AppColors.Blue600,
                                    cursorColor = AppColors.Blue600
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    uiState.errorMessage?.let {
                        Text(
                            text = it,
                            color = AppColors.Red600,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AppColors.Red600.copy(alpha = 0.08f), MaterialTheme.shapes.small)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Button(
                        onClick = {
                            when (uiState.step) {
                                ResetStep.EMAIL -> viewModel.sendResetCode()
                                ResetStep.VERIFY -> viewModel.verifyCode()
                                ResetStep.NEW_PASSWORD -> viewModel.updatePassword()
                            }
                        },
                        enabled = !uiState.isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.Blue600,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = if (uiState.isLoading) "Processing..."
                            else when (uiState.step) {
                                ResetStep.EMAIL -> "Send Code"
                                ResetStep.VERIFY -> "Verify Code"
                                ResetStep.NEW_PASSWORD -> "Reset Password"
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Remember your password? ",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Sign In",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onBackToLogin() }
                )
            }
        }
    }
}