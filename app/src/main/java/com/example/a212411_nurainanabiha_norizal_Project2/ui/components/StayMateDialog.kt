package com.example.a212411_nurainanabiha_norizal_Project2.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateTheme

enum class StayMateDialogType {
    DEFAULT,
    SUCCESS,
    WARNING,
    DESTRUCTIVE
}

// =====================================
// REUSABLE STAYMATE DIALOG
// =====================================

@Composable
fun StayMateDialog(
    title: String,
    onDismissRequest: () -> Unit,
    confirmText: String,
    onConfirm: () -> Unit,
    dismissText: String = "Cancel",
    icon: ImageVector? = null,
    type: StayMateDialogType = StayMateDialogType.DEFAULT,
    confirmEnabled: Boolean = true,
    isBusy: Boolean = false,
    tertiaryText: String? = null,
    onTertiaryClick: (() -> Unit)? = null,
    destructiveConfirm: Boolean =
        type == StayMateDialogType.DESTRUCTIVE,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes
    val semanticColors = StayMateTheme.colors

    val iconColor = when (type) {
        StayMateDialogType.DEFAULT -> colors.primary
        StayMateDialogType.SUCCESS -> colors.tertiary
        StayMateDialogType.WARNING -> semanticColors.warning
        StayMateDialogType.DESTRUCTIVE -> colors.error
    }

    val iconBackground = when (type) {
        StayMateDialogType.DEFAULT -> colors.secondaryContainer
        StayMateDialogType.SUCCESS -> colors.tertiaryContainer
        StayMateDialogType.WARNING -> semanticColors.warningContainer
        StayMateDialogType.DESTRUCTIVE -> colors.errorContainer
    }

    val confirmColor = if (destructiveConfirm) {
        colors.error
    } else {
        colors.primary
    }

    val confirmContentColor = if (destructiveConfirm) {
        colors.onError
    } else {
        colors.onPrimary
    }

    Dialog(
        onDismissRequest = {
            if (!isBusy) {
                onDismissRequest()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !isBusy,
            dismissOnClickOutside = !isBusy
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = shapes.Dialog,
            color = colors.surface,
            contentColor = colors.onSurface,
            border = BorderStroke(
                dimensions.BorderWidth,
                colors.outlineVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(
                    dimensions.Space20
                ),
                verticalArrangement = Arrangement.spacedBy(
                    dimensions.SectionSpacing
                )
            ) {

                // DIALOG ICON

                if (icon != null) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .size(dimensions.EmptyStateIconContainer),
                        shape = shapes.Circle,
                        color = iconBackground
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = iconColor,
                                modifier = Modifier.size(
                                    dimensions.ExtraLargeIcon
                                )
                            )
                        }
                    }
                }

                // DIALOG TITLE

                Text(
                    text = title,
                    style = typography.SectionTitle,
                    color = colors.onSurface,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = if (icon != null) {
                        TextAlign.Center
                    } else {
                        TextAlign.Start
                    }
                )

                // DIALOG CONTENT

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensions.Space8
                    ),
                    content = content
                )

                // ACTION BUTTONS

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        dimensions.Space8
                    )
                ) {
                    OutlinedButton(
                        onClick = onDismissRequest,
                        enabled = !isBusy,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(
                                min = dimensions.ButtonMinHeight
                            ),
                        shape = shapes.Button,
                        border = BorderStroke(
                            dimensions.BorderWidth,
                            if (isBusy) {
                                colors.outlineVariant
                            } else {
                                colors.primary
                            }
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = colors.primary
                        ),
                        contentPadding = PaddingValues(
                            horizontal = dimensions.Space8,
                            vertical = dimensions.Space8
                        )
                    ) {
                        Text(
                            text = dismissText,
                            style = typography.CompactButton,
                            textAlign = TextAlign.Center
                        )
                    }

                    Button(
                        onClick = onConfirm,
                        enabled = confirmEnabled && !isBusy,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(
                                min = dimensions.ButtonMinHeight
                            ),
                        shape = shapes.Button,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = confirmColor,
                            contentColor = confirmContentColor,
                            disabledContainerColor =
                                colors.surfaceContainerHighest,
                            disabledContentColor =
                                colors.onSurfaceVariant.copy(
                                    alpha = 0.5f
                                )
                        ),
                        contentPadding = PaddingValues(
                            horizontal = dimensions.Space8,
                            vertical = dimensions.Space8
                        )
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(
                                    dimensions.MediumIcon
                                ),
                                strokeWidth = dimensions.Space2,
                                color = colors.primary
                            )
                        } else {
                            Text(
                                text = confirmText,
                                style = typography.CompactButton,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // OPTIONAL THIRD ACTION

                if (
                    tertiaryText != null &&
                    onTertiaryClick != null
                ) {
                    TextButton(
                        onClick = onTertiaryClick,
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(
                            vertical = dimensions.Space4
                        )
                    ) {
                        Text(
                            text = tertiaryText,
                            style = typography.CompactButton,
                            color = colors.primary
                        )
                    }
                }
            }
        }
    }
}

// =====================================
// REUSABLE CONFIRMATION DIALOG
// =====================================

@Composable
fun StayMateConfirmationDialog(
    title: String,
    description: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    dismissText: String = "Cancel",
    icon: ImageVector? = null,
    type: StayMateDialogType = StayMateDialogType.DEFAULT,
    confirmEnabled: Boolean = true,
    isBusy: Boolean = false,
    destructiveConfirm: Boolean =
        type == StayMateDialogType.DESTRUCTIVE
) {
    StayMateDialog(
        title = title,
        onDismissRequest = onDismissRequest,
        confirmText = confirmText,
        onConfirm = onConfirm,
        dismissText = dismissText,
        icon = icon,
        type = type,
        confirmEnabled = confirmEnabled,
        isBusy = isBusy,
        destructiveConfirm = destructiveConfirm
    ) {
        Text(
            text = description,
            style = StayMateTheme.typography.Body,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = if (icon != null) {
                TextAlign.Center
            } else {
                TextAlign.Start
            }
        )
    }
}