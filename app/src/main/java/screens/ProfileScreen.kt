package com.example.a212411_nurainanabiha_norizal_Project2.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.graphics.Color

import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.*
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel


// ============================================================
// PROFILE SCREEN
// ============================================================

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

    // ========================================================
    // LOGOUT CONFIRMATION
    // ========================================================

    if (showLogoutConfirmation) {

        ProfileLogoutDialog(
            onDismiss = {
                showLogoutConfirmation = false
            },
            onConfirm = {

                viewModel.logout()

                username = ""
                email = ""
                password = ""
                confirmPassword = ""
                tenantPreference = ""
                isRegistering = false

                showLogoutConfirmation = false
            }
        )
    }

    // ========================================================
    // MAIN SCREEN
    // ========================================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 4.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(
            space = 12.dp,
            alignment = if (profile == null && !isRegistering) {
                Alignment.CenterVertically
            } else {
                Alignment.Top
            }
        )
    ) {

        // ====================================================
        // DYNAMIC PAGE HEADING
        // ====================================================

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = if (profile == null) {
                Alignment.CenterHorizontally
            } else {
                Alignment.Start
            },
            verticalArrangement = Arrangement.spacedBy(
                space = 12.dp,
                alignment = Alignment.CenterVertically
            )
        ) {

            Text(
                text = when {
                    profile != null -> "My Profile"
                    isRegistering -> "Create Your Account"
                    else -> "Welcome Back"
                },
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = when {
                    profile != null ->
                        "Manage your account information."

                    isRegistering ->
                        "Join StayMate and find your next home."

                    else ->
                        "Log in to your StayMate account."
                },
                style = StayMateText15,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = if (profile == null) {
                    TextAlign.Center
                } else {
                    TextAlign.Start
                }
            )
        }

        if (profile == null) {

            // ================================================
            // LOGIN AND REGISTER CARD
            // ================================================

            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isRegistering) {
                        Color.Transparent
                    } else {
                        MaterialTheme.colorScheme.outline
                    }
                ),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = if (isRegistering) {
                        Color.Transparent
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    }
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            if (isRegistering) 0.dp else 14.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    // ACCOUNT ICON

                    Surface(
                        modifier = Modifier.size(
                            if (isRegistering) {
                                52.dp
                            } else {
                                64.dp
                            }
                        ),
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
                                modifier = Modifier.size(
                                    if (isRegistering) {
                                        28.dp
                                    } else {
                                        34.dp
                                    }
                                )
                            )
                        }
                    }

                    // ========================================
                    // USERNAME — REGISTER ONLY
                    // ========================================

                    if (isRegistering) {

                        ProfileInputField(
                            value = username,
                            onValueChange = {
                                username = it
                                viewModel.clearAuthError()
                            },
                            label = "Username",
                            placeholder = "Enter your username",
                            icon = Icons.Default.Person,
                            enabled = !loading
                        )
                    }

                    // ========================================
                    // EMAIL
                    // ========================================

                    ProfileInputField(
                        value = email,
                        onValueChange = {
                            email = it
                            viewModel.clearAuthError()
                        },
                        label = "Email",
                        placeholder = "Enter your email",
                        icon = Icons.Default.Email,
                        keyboardType = KeyboardType.Email,
                        enabled = !loading
                    )

                    // ========================================
                    // PASSWORD
                    // ========================================

                    key(isRegistering) {

                        StayMatePasswordField(
                            value = password,
                            onValueChange = {
                                password = it
                                viewModel.clearAuthError()
                            },
                            label = "Password",
                            placeholder = "Enter your password",
                            enabled = !loading
                        )
                    }

                    if (isRegistering) {

                        // ====================================
                        // CONFIRM PASSWORD
                        // ====================================

                        StayMatePasswordField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                viewModel.clearAuthError()
                            },
                            label = "Confirm Password",
                            placeholder = "Confirm your password",
                            enabled = !loading
                        )

                        // ====================================
                        // TENANT PREFERENCE
                        // ====================================

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement =
                                Arrangement.spacedBy(6.dp)
                        ) {

                            Text(
                                text = "Tenant Preference",
                                style = StayMateSemiBold14,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectableGroup(),
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                ProfilePreferenceOption(
                                    label = "Female Only",
                                    selected =
                                        tenantPreference == "Female Only",
                                    enabled = !loading,
                                    onClick = {
                                        tenantPreference = "Female Only"
                                        viewModel.clearAuthError()
                                    },
                                    modifier = Modifier.weight(1f)
                                )

                                ProfilePreferenceOption(
                                    label = "Male Only",
                                    selected =
                                        tenantPreference == "Male Only",
                                    enabled = !loading,
                                    onClick = {
                                        tenantPreference = "Male Only"
                                        viewModel.clearAuthError()
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // ========================================
                    // AUTHENTICATION ERROR
                    // ========================================

                    if (viewModel.authError.isNotBlank()) {

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color =
                                MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {

                            Text(
                                text = viewModel.authError,
                                style = StayMateText13,
                                color =
                                    MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    // ========================================
                    // LOGIN / REGISTER BUTTON
                    // ========================================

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
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(
                            horizontal = 16.dp,
                            vertical = 10.dp
                        )
                    ) {

                        if (loading) {

                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(
                                modifier = Modifier.width(8.dp)
                            )

                            Text(
                                text = "Please wait...",
                                style = StayMateSemiBold15
                            )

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

                    // ========================================
                    // SWITCH LOGIN / REGISTER
                    // ========================================

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = if (isRegistering) {
                                "Already have an account?"
                            } else {
                                "Don't have an account?"
                            },
                            style = StayMateText13,
                            color = MaterialTheme.colorScheme.secondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(
                                weight = 1f,
                                fill = false
                            )
                        )

                        TextButton(
                            onClick = {

                                isRegistering = !isRegistering

                                password = ""
                                confirmPassword = ""

                                viewModel.clearAuthError()
                            },
                            enabled = !loading,
                            contentPadding = PaddingValues(
                                horizontal = 6.dp,
                                vertical = 4.dp
                            )
                        ) {

                            Text(
                                text = if (isRegistering) {
                                    "Login"
                                } else {
                                    "Register"
                                },
                                style = StayMateSemiBold14
                            )
                        }
                    }
                }
            }

        } else {

            // ================================================
            // AUTHENTICATED PROFILE
            // ================================================

                val initial = profile.username
                    .firstOrNull()
                    ?.uppercaseChar()
                    ?.toString()
                    ?: "?"

// ========================================
// PROFILE IDENTITY
// ========================================

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Surface(
                        modifier = Modifier.size(96.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary
                    ) {

                        Box(
                            contentAlignment = Alignment.Center
                        ) {

                            Text(
                                text = initial,
                                style = StayMateBold30,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    Text(
                        text = profile.username,
                        style = StayMateBold21,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = profile.email,
                        style = StayMateText15,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {

                        Text(
                            text = "✓ Logged In",
                            style = StayMateSemiBold13,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 5.dp
                            )
                        )
                    }
                }

// ========================================
// ACCOUNT INFORMATION CARD
// ========================================

                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline
                    ),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor =
                            MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "Account Information",
                            style = StayMateBold18,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        ProfileInformation(
                            icon = Icons.Default.Person,
                            label = "Username",
                            value = profile.username
                        )

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        ProfileInformation(
                            icon = Icons.Default.Email,
                            label = "Email",
                            value = profile.email
                        )

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        ProfileInformation(
                            icon = Icons.Default.Group,
                            label = "Tenant Preference",
                            value = profile.tenantPreference
                        )
                    }
                }

            // ================================================
            // MY RENTAL SHORTCUT
            // ================================================

            if (onMyRentalClick != null) {

                Button(
                    onClick = onMyRentalClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {

                    Text(
                        text = "Open My Rental & Invitations",
                        style = StayMateSemiBold15
                    )
                }
            }

            // ================================================
            // LOGOUT BUTTON
            // ================================================

            OutlinedButton(
                onClick = {
                    showLogoutConfirmation = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.error
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                contentPadding = PaddingValues(
                    horizontal = 16.dp,
                    vertical = 10.dp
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
        }
    }
}


// ============================================================
// REUSABLE PROFILE INPUT FIELD
// ============================================================

@Composable
private fun ProfileInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    enabled: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = label,
            style = StayMateSemiBold14,
            color = MaterialTheme.colorScheme.onSurface
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {

                Text(
                    text = placeholder,
                    style = StayMateText15,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            leadingIcon = {

                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
            },
            textStyle = StayMateText15,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType
            ),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = enabled,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor =
                    MaterialTheme.colorScheme.primary,
                unfocusedBorderColor =
                    MaterialTheme.colorScheme.outline,
                focusedContainerColor =
                    MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor =
                    MaterialTheme.colorScheme.surfaceContainerLowest
            )
        )
    }
}


// ============================================================
// REUSABLE PASSWORD FIELD
// ============================================================

@Composable
private fun StayMatePasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    enabled: Boolean
) {

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = label,
            style = StayMateSemiBold14,
            color = MaterialTheme.colorScheme.onSurface
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {

                Text(
                    text = placeholder,
                    style = StayMateText15,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            leadingIcon = {

                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {

                IconButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    },
                    enabled = enabled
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
                        },
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            textStyle = StayMateText15,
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
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor =
                    MaterialTheme.colorScheme.primary,
                unfocusedBorderColor =
                    MaterialTheme.colorScheme.outline,
                focusedContainerColor =
                    MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor =
                    MaterialTheme.colorScheme.surfaceContainerLowest
            )
        )
    }
}


// ============================================================
// TENANT PREFERENCE OPTION
// ============================================================

@Composable
private fun ProfilePreferenceOption(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        border = BorderStroke(
            width = if (selected) {
                2.dp
            } else {
                1.dp
            },
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline
            }
        )
    ) {

        Row(
            modifier = Modifier
                .selectable(
                    selected = selected,
                    onClick = onClick,
                    enabled = enabled,
                    role = Role.RadioButton
                )
                .heightIn(min = 50.dp)
                .padding(
                    horizontal = 8.dp,
                    vertical = 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement =
                Arrangement.spacedBy(7.dp)
        ) {

            RadioButton(
                selected = selected,
                onClick = null,
                enabled = enabled,
                colors = RadioButtonDefaults.colors(
                    selectedColor =
                        MaterialTheme.colorScheme.primary,
                    unselectedColor =
                        MaterialTheme.colorScheme.secondary
                )
            )

            Text(
                text = label,
                style = if (selected) {
                    StayMateSemiBold14
                } else {
                    StayMateMedium14
                },
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}


// ============================================================
// REUSABLE PROFILE INFORMATION ROW
// ============================================================

@Composable
private fun ProfileInformation(
    icon: ImageVector,
    label: String,
    value: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {

            Text(
                text = label,
                style = StayMateText13,
                color = MaterialTheme.colorScheme.secondary
            )

            Text(
                text = value,
                style = StayMateSemiBold16,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}


// ============================================================
// LOGOUT CONFIRMATION DIALOG
// ============================================================

@Composable
private fun ProfileLogoutDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {

    Dialog(
        onDismissRequest = onDismiss
    ) {

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                // LOGOUT ICON

                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer
                ) {

                    Box(
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // DIALOG TITLE

                Text(
                    text = "Logout from StayMate?",
                    style = StayMateBold20,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // DIALOG DESCRIPTION

                Text(
                    text = "Are you sure you want to log out of your account?",
                    style = StayMateText15,
                    color = MaterialTheme.colorScheme.secondary
                )

                // ACTION BUTTONS

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    ) {

                        Text(
                            text = "Cancel",
                            style = StayMateSemiBold14
                        )
                    }

                    Button(
                        onClick = onConfirm,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                MaterialTheme.colorScheme.error,
                            contentColor =
                                MaterialTheme.colorScheme.onError
                        )
                    ) {

                        Text(
                            text = "Logout",
                            style = StayMateSemiBold14
                        )
                    }
                }
            }
        }
    }
}