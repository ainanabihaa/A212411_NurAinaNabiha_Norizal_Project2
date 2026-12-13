
package com.example.a212411_nurainanabiha_norizal_Project2.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.*
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel

@Composable
fun ProfileScreen(
    viewModel: StayMateViewModel,
    onMyRentalClick: (() -> Unit)? = null
) {

    var isRegistering by rememberSaveable {
        mutableStateOf(false)
    }

    var username by rememberSaveable {
        mutableStateOf("")
    }

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var confirmPassword by remember {
        mutableStateOf("")
    }

    var tenantPreference by rememberSaveable {
        mutableStateOf("")
    }

    var showLogoutConfirmation by remember {
        mutableStateOf(false)
    }

    val profile = viewModel.currentUserProfile
    val loading = viewModel.isAuthLoading

    // Clear sensitive input after successful authentication.
    LaunchedEffect(profile?.uid) {
        if (profile != null) {
            password = ""
            confirmPassword = ""
            username = ""
            email = ""
            isRegistering = false
        }
    }

    // =====================================
    // LOGOUT CONFIRMATION
    // =====================================

    if (showLogoutConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showLogoutConfirmation = false
            },
            title = {
                Text("Logout from StayMate?")
            },
            text = {
                Text(
                    "Are you sure you want to log out of your account?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.logout()

                        username = ""
                        email = ""
                        password = ""
                        confirmPassword = ""
                        tenantPreference = ""
                        isRegistering = false

                        showLogoutConfirmation = false
                    }
                ) {
                    Text(
                        text = "Logout",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirmation = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // =====================================
    // MAIN SCREEN
    // =====================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "My Profile",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = "Manage your account and rental activities.",
            style = StayMateText15,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(Modifier.height(4.dp))

        if (profile == null) {

            // =====================================
            // LOGIN & REGISTRATION CARD
            // =====================================

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.secondaryContainer
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    Surface(
                        modifier = Modifier.size(72.dp),
                        shape = CircleShape,
                        color =
                            MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint =
                                    MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }

                    Text(
                        text = if (isRegistering) {
                            "Create Your Account"
                        } else {
                            "Welcome to StayMate"
                        },
                        style = StayMateBold19,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = if (isRegistering) {
                            "Join StayMate and find your next home."
                        } else {
                            "Log in to manage your rentals and " +
                                    "save your favorite listings."
                        },
                        style = StayMateText15,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )

                    // USERNAME

                    if (isRegistering) {

                        OutlinedTextField(
                            value = username,
                            onValueChange = {
                                username = it
                                viewModel.clearAuthError()
                            },
                            label = { Text("Username") },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = null
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            enabled = !loading,
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    // EMAIL

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            viewModel.clearAuthError()
                        },
                        label = { Text("Email") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Email,
                                contentDescription = null
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !loading,
                        shape = RoundedCornerShape(10.dp)
                    )

                    // PASSWORD

                    StayMatePasswordField(
                        value = password,
                        onValueChange = {
                            password = it
                            viewModel.clearAuthError()
                        },
                        label = "Password",
                        enabled = !loading
                    )

                    if (isRegistering) {

                        // CONFIRM PASSWORD

                        StayMatePasswordField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                viewModel.clearAuthError()
                            },
                            label = "Confirm Password",
                            enabled = !loading
                        )

                        // TENANT PREFERENCE

                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                text = "Tenant Preference",
                                style = StayMateSemiBold14
                            )

                            listOf(
                                "Female Only",
                                "Male Only"
                            ).forEach { option ->

                                Row(
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    RadioButton(
                                        selected =
                                            tenantPreference == option,
                                        onClick = {
                                            tenantPreference = option
                                            viewModel.clearAuthError()
                                        },
                                        enabled = !loading
                                    )

                                    Text(
                                        text = option,
                                        style = StayMateText15
                                    )
                                }
                            }
                        }
                    }

                    // ERROR MESSAGE

                    if (viewModel.authError.isNotBlank()) {

                        Text(
                            text = viewModel.authError,
                            style = StayMateText13,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // LOGIN / REGISTER BUTTON

                    Button(
                        onClick = {

                            if (isRegistering) {
                                viewModel.register(
                                    username = username,
                                    email = email,
                                    password = password,
                                    confirmPassword = confirmPassword,
                                    tenantPreference = tenantPreference
                                )
                            } else {
                                viewModel.login(
                                    email = email,
                                    password = password
                                )
                            }
                        },
                        enabled = !loading,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(
                            vertical = 13.dp
                        )
                    ) {

                        if (loading) {

                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )

                            Spacer(Modifier.width(10.dp))

                            Text("Please wait...")

                        } else {

                            Text(
                                text = if (isRegistering) {
                                    "Register"
                                } else {
                                    "Login"
                                },
                                style = StayMateSemiBold15
                            )
                        }
                    }

                    // SWITCH LOGIN / REGISTER

                    TextButton(
                        onClick = {
                            isRegistering = !isRegistering

                            password = ""
                            confirmPassword = ""

                            viewModel.clearAuthError()
                        },
                        enabled = !loading
                    ) {

                        Text(
                            text = if (isRegistering) {
                                "Already have an account? Login"
                            } else {
                                "Don't have an account? Register"
                            },
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Text(
                text = "Your account is protected by Firebase Authentication.",
                style = StayMateText12,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

        } else {

            // =====================================
            // AUTHENTICATED PROFILE
            // =====================================

            val initial = profile.username
                .firstOrNull()
                ?.uppercaseChar()
                ?.toString()
                ?: "?"

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    Surface(
                        modifier = Modifier.size(76.dp),
                        color =
                            MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = CircleShape
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initial,
                                style = StayMateBold30,
                                color =
                                    MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Text(
                        text = profile.username,
                        style = StayMateBold20,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        color =
                            MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "✓ Logged In",
                            style = StayMateSemiBold12,
                            color =
                                MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 7.dp
                            )
                        )
                    }

                    HorizontalDivider(
                        color =
                            MaterialTheme.colorScheme.outlineVariant
                    )

                    ProfileInformation(
                        label = "Username",
                        value = profile.username
                    )

                    ProfileInformation(
                        label = "Email",
                        value = profile.email
                    )

                    ProfileInformation(
                        label = "Tenant Preference",
                        value = profile.tenantPreference
                    )
                }
            }

            if (onMyRentalClick != null) {

                Button(
                    onClick = onMyRentalClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open My Rental & Invitations")
                }
            }

            // LOGOUT BUTTON

            OutlinedButton(
                onClick = {
                    showLogoutConfirmation = true
                },
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.error
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                contentPadding = PaddingValues(
                    vertical = 12.dp
                )
            ) {

                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "Logout",
                    style = StayMateSemiBold15
                )
            }

            Text(
                text = "Your profile is connected to your StayMate account.",
                style = StayMateText12,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// =====================================
// REUSABLE PASSWORD FIELD
// =====================================

@Composable
private fun StayMatePasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    enabled: Boolean
) {

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                Icons.Default.Lock,
                contentDescription = null
            )
        },
        trailingIcon = {
            IconButton(
                onClick = {
                    passwordVisible = !passwordVisible
                }
            ) {
                Icon(
                    imageVector = if (passwordVisible) {
                        Icons.Default.VisibilityOff
                    } else {
                        Icons.Default.Visibility
                    },
                    contentDescription = if (passwordVisible) {
                        "Hide password"
                    } else {
                        "Show password"
                    }
                )
            }
        },
        visualTransformation = if (passwordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password
        ),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp)
    )
}

// =====================================
// REUSABLE PROFILE INFORMATION
// =====================================

@Composable
private fun ProfileInformation(
    label: String,
    value: String
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        Text(
            text = label,
            style = StayMateText12,
            color = MaterialTheme.colorScheme.secondary
        )

        Text(
            text = value,
            style = StayMateSemiBold16,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
