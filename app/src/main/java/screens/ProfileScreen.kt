
package com.example.a212411_nurainanabiha_norizal_Project2.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import androidx.compose.material3.LocalTextStyle
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.stayMateSemiBold
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateText12
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateText13
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateText15
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold12
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold14
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold15
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold16
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateBold19
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateBold20
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateBold30

// =====================================
// PROFILE SCREEN
// =====================================

@Composable
fun ProfileScreen(
    viewModel: StayMateViewModel,
    onMyRentalClick: (() -> Unit)? = null
) {
    var username by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    var loginError by remember {
        mutableStateOf("")
    }

    var loginAttempted by remember {
        mutableStateOf(false)
    }

    var showLogoutConfirmation by remember {
        mutableStateOf(false)
    }

    // =====================================
    // LOGIN ACTION
    // =====================================

    val attemptLogin: () -> Unit = {
        loginAttempted = true

        when {
            username.isBlank() && password.isBlank() -> {
                loginError = "Please enter your username and password."
            }

            username.isBlank() -> {
                loginError = "Please enter your username."
            }

            password.isBlank() -> {
                loginError = "Please enter your password."
            }

            viewModel.login(
                username.trim(),
                password
            ) -> {
                username = ""
                password = ""
                loginError = ""
                loginAttempted = false
                passwordVisible = false
            }

            else -> {
                loginError =
                    "Invalid username or password. Please try again."
            }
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
                    "Are you sure you want to log out " +
                            "of your account?"
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.logout()

                        username = ""
                        password = ""
                        loginError = ""
                        loginAttempted = false
                        passwordVisible = false

                        showLogoutConfirmation = false
                    }
                ) {
                    Text(
                        text = "Logout",
                        color = MaterialTheme.colorScheme.error,
                        style = LocalTextStyle.current.stayMateSemiBold()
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
    // MAIN SCREEN LAYOUT
    // =====================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // =====================================
        // PAGE HEADER
        // =====================================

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

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        // =====================================
        // GUEST LOGIN VIEW
        // =====================================

        if (viewModel.userName == "Guest") {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),

                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    // =====================================
                    // GUEST ICON
                    // =====================================

                    Surface(
                        modifier = Modifier.size(72.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }

                    // =====================================
                    // WELCOME MESSAGE
                    // =====================================

                    Text(
                        text = "Welcome to StayMate",
                        style = StayMateBold19,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Log in to manage your rentals " +
                                "and save your favorite listings.",
                        style = StayMateText15,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    // =====================================
                    // USERNAME FIELD
                    // =====================================

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {

                        Text(
                            text = "Username",
                            style = StayMateSemiBold14,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        OutlinedTextField(
                            value = username,

                            onValueChange = {
                                username = it
                                loginError = ""
                            },

                            placeholder = {
                                Text("Enter your username")
                            },

                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            },

                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),

                            isError = loginAttempted &&
                                    username.isBlank(),

                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor =
                                    MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor =
                                    MaterialTheme.colorScheme.outline
                            )
                        )
                    }

                    // =====================================
                    // PASSWORD FIELD
                    // =====================================

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {

                        Text(
                            text = "Password",
                            style = StayMateSemiBold14,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        OutlinedTextField(
                            value = password,

                            onValueChange = {
                                password = it
                                loginError = ""
                            },

                            placeholder = {
                                Text("Enter your password")
                            },

                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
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

                                        contentDescription =
                                            if (passwordVisible) {
                                                "Hide password"
                                            } else {
                                                "Show password"
                                            },

                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            },

                            visualTransformation =
                                if (passwordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },

                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password
                            ),

                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),

                            isError = loginAttempted &&
                                    password.isBlank(),

                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor =
                                    MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor =
                                    MaterialTheme.colorScheme.outline
                            )
                        )
                    }

                    // =====================================
                    // LOGIN ERROR MESSAGE
                    // =====================================

                    if (loginError.isNotBlank()) {
                        Text(
                            text = loginError,
                            style = StayMateText13,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // =====================================
                    // LOGIN BUTTON
                    // =====================================

                    Button(
                        onClick = attemptLogin,
                        modifier = Modifier.fillMaxWidth(),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),

                        contentPadding = PaddingValues(
                            vertical = 13.dp
                        )
                    ) {
                        Text(
                            text = "Login",
                            style = StayMateSemiBold15
                        )
                    }
                }
            }

            // =====================================
            // DEMO ACCOUNT NOTICE
            // =====================================

            Text(
                text = "Demo accounts only. " +
                        "This prototype does not use " +
                        "real account authentication.",
                style = StayMateText12,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

        } else {

            // =====================================
            // LOGGED IN PROFILE VIEW
            // =====================================

            val currentUsername = viewModel.userName

            val initial = currentUsername
                .trim()
                .firstOrNull()
                ?.uppercaseChar()
                ?.toString()
                ?: "?"

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),

                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    // =====================================
                    // USER AVATAR INITIAL
                    // =====================================

                    Surface(
                        modifier = Modifier.size(76.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = CircleShape
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initial,
                                style = StayMateBold30,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // =====================================
                    // USERNAME
                    // =====================================

                    Text(
                        text = currentUsername,
                        style = StayMateBold20,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    // =====================================
                    // LOGGED IN STATUS
                    // =====================================

                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "✓ Logged In",
                            style = StayMateSemiBold12,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 7.dp
                            )
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    // =====================================
                    // ACCOUNT INFORMATION
                    // =====================================

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {

                        Text(
                            text = "Username",
                            style = StayMateText12,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Text(
                            text = currentUsername,
                            style = StayMateSemiBold16,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // =====================================
            // OPTIONAL MY RENTAL SHORTCUT
            // =====================================

            if (onMyRentalClick != null) {
                Button(
                    onClick = onMyRentalClick,
                    modifier = Modifier.fillMaxWidth(),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = "Open My Rental & Invitations",
                        style = LocalTextStyle.current.stayMateSemiBold()
                    )
                }
            }

            // =====================================
            // LOGOUT BUTTON
            // =====================================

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

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(
                    text = "Logout",
                    style = StayMateSemiBold15
                )
            }

            // =====================================
            // ACCOUNT NOTICE
            // =====================================

            Text(
                text = "You are using a StayMate demo account. " +
                        "Your rental activities are stored " +
                        "locally for this app session.",
                style = StayMateText12,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
