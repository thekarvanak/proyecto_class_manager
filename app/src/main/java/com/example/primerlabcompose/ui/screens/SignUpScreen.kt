package com.example.primerlabcompose.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.primerlabcompose.PrimerLabComposeApp
import com.example.primerlabcompose.ui.navigation.Screen
import com.example.primerlabcompose.ui.theme.AppColors
import com.example.primerlabcompose.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    navController: NavController,
    viewModel: AuthViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as PrimerLabComposeApp).appViewModelFactory
    )
) {
    val uiState by viewModel.signUpState.collectAsState()
    val focusManager = LocalFocusManager.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    navigationIconContentColor = AppColors.TextDark
                )
            )
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFF1F5F9), Color(0xFFE8EDF5), Color(0xFFF1F5F9))
                    )
                )
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Crear cuenta",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextDark
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Completa tus datos para registrarte",
                    fontSize = 14.sp,
                    color = AppColors.SlateGray
                )

                Spacer(Modifier.height(28.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {

                        // ── Nombre ────────────────────────────────────────────
                        FieldLabel("Nombre")
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = uiState.name,
                            onValueChange = viewModel::onSignUpNameChanged,
                            placeholder = { Text("Tu nombre", color = Color(0xFFADB5BD)) },
                            leadingIcon = {
                                Icon(Icons.Default.Person, contentDescription = null, tint = AppColors.SlateGray)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = authFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(16.dp))

                        // ── Apellido ──────────────────────────────────────────
                        FieldLabel("Apellido")
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = uiState.lastName,
                            onValueChange = viewModel::onSignUpLastNameChanged,
                            placeholder = { Text("Tu apellido", color = Color(0xFFADB5BD)) },
                            leadingIcon = {
                                Icon(Icons.Default.Person, contentDescription = null, tint = AppColors.SlateGray)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = authFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(16.dp))

                        // ── Correo electrónico ────────────────────────────────
                        FieldLabel("Correo electrónico")
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = uiState.email,
                            onValueChange = viewModel::onSignUpEmailChanged,
                            placeholder = { Text("nombre@correo.com", color = Color(0xFFADB5BD)) },
                            leadingIcon = {
                                Icon(Icons.Default.Email, contentDescription = null, tint = AppColors.SlateGray)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = authFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(16.dp))

                        // ── Contraseña ────────────────────────────────────────
                        FieldLabel("Contraseña")
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = uiState.password,
                            onValueChange = viewModel::onSignUpPasswordChanged,
                            placeholder = { Text("Mínimo 6 caracteres", color = Color(0xFFADB5BD)) },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = AppColors.SlateGray)
                            },
                            trailingIcon = {
                                IconButton(onClick = viewModel::onToggleSignUpPasswordVisibility) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = AppColors.SlateGray)
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (uiState.isPasswordVisible)
                                VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = authFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(16.dp))

                        // ── Confirmar contraseña ──────────────────────────────
                        FieldLabel("Confirmar contraseña")
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = uiState.confirmPassword,
                            onValueChange = viewModel::onSignUpConfirmPasswordChanged,
                            placeholder = { Text("Repite tu contraseña", color = Color(0xFFADB5BD)) },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = AppColors.SlateGray)
                            },
                            trailingIcon = {
                                IconButton(onClick = viewModel::onToggleSignUpConfirmPasswordVisibility) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = AppColors.SlateGray)
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (uiState.isConfirmPasswordVisible)
                                VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = authFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Error
                        if (uiState.errorMessage != null) {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = uiState.errorMessage!!,
                                fontSize = 13.sp,
                                color = Color(0xFFEF4444),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(Modifier.height(24.dp))

                        // Botón Registrarse
                        Button(
                            onClick = {
                                if (viewModel.onSignUp()) {
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Indigo600)
                        ) {
                            Text(
                                "Registrarse",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Link a login
                val loginText = buildAnnotatedString {
                    withStyle(SpanStyle(color = AppColors.SlateGray, fontSize = 14.sp)) {
                        append("¿Ya tienes cuenta? ")
                    }
                    withStyle(
                        SpanStyle(
                            color = AppColors.Indigo600,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    ) {
                        append("Inicia sesión")
                    }
                }
                Text(
                    text = loginText,
                    modifier = Modifier.clickable { navController.popBackStack() }
                )

                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = AppColors.TextDark
    )
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AppColors.Indigo600,
    unfocusedBorderColor = Color(0xFFE2E8F0),
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color(0xFFF8F9FC)
)
