package com.example.a212411_nurainanabiha_norizal_Project2.screens

import android.Manifest

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel

// =====================================
// LOCATION COLOUR PALETTE
// =====================================

private val LocationBlue = Color(0xFF345582)
private val LocationGreen = Color(0xFF17643B)
private val LocationGreenBackground = Color(0xFFDDEFE3)
private val LocationRed = Color(0xFFA32626)
private val LocationRedBackground = Color(0xFFFBE2E2)

// =====================================
// GPS LOCATION CONTROLS
// =====================================

@Composable
fun LocationControls(
    viewModel: StayMateViewModel,
    modifier: Modifier = Modifier
) {

    // =====================================
    // LOCATION PERMISSION LAUNCHER
    // =====================================

    val permissionLauncher =
        rememberLauncherForActivityResult(

            contract =
                ActivityResultContracts
                    .RequestMultiplePermissions()

        ) { permissions ->

            val fineGranted =
                permissions[
                    Manifest.permission.ACCESS_FINE_LOCATION
                ] == true

            val coarseGranted =
                permissions[
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ] == true

            if (fineGranted || coarseGranted) {

                viewModel.refreshCurrentLocation()

            } else {

                viewModel.showLocationPermissionError()
            }
        }

    // =====================================
    // LOCATION STATE
    // =====================================

    val isLoading =
        viewModel.isLocationLoading

    val hasLocation =
        viewModel.currentLocation != null

    val locationError =
        viewModel.locationError

    Column(
        modifier = modifier,

        verticalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {

        // =====================================
        // LOCATION BUTTON
        // =====================================

        OutlinedButton(

            onClick = {

                if (
                    viewModel.hasLocationPermission()
                ) {

                    viewModel.refreshCurrentLocation()

                } else {

                    permissionLauncher.launch(

                        arrayOf(

                            Manifest.permission
                                .ACCESS_FINE_LOCATION,

                            Manifest.permission
                                .ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },

            enabled = !isLoading,

            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),

            shape = RoundedCornerShape(14.dp),

            border = BorderStroke(
                width = 1.5.dp,
                color = LocationBlue
            ),

            colors = ButtonDefaults.outlinedButtonColors(

                containerColor = Color.White,

                contentColor = LocationBlue,

                disabledContainerColor =
                    Color(0xFFE8EFF9),

                disabledContentColor =
                    LocationBlue.copy(alpha = 0.75f)
            )
        ) {

            if (isLoading) {

                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),

                    color = LocationBlue,

                    strokeWidth = 2.dp
                )

            } else {

                Icon(
                    imageVector = if (hasLocation) {

                        Icons.Default.Refresh

                    } else {

                        Icons.Default.MyLocation
                    },

                    contentDescription = null,

                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Text(
                text = when {

                    isLoading ->
                        "Getting location..."

                    hasLocation ->
                        "Refresh My Location"

                    else ->
                        "Use My Current Location"
                },

                style = MaterialTheme.typography
                    .bodyMedium.copy(
                        fontSize = 14.sp,

                        fontWeight =
                            FontWeight.SemiBold
                    )
            )
        }

        // =====================================
        // LOCATION LOADING INDICATOR
        // =====================================

        if (isLoading) {

            LinearProgressIndicator(

                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),

                color = LocationBlue,

                trackColor = Color(0xFFDCE5F2)
            )
        }

        // =====================================
        // LOCATION SUCCESS STATUS
        // =====================================

        if (
            hasLocation &&
            !isLoading &&
            locationError.isBlank()
        ) {

            Surface(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(10.dp),

                color = LocationGreenBackground,

                border = BorderStroke(
                    width = 1.dp,

                    color = LocationGreen.copy(
                        alpha = 0.35f
                    )
                )
            ) {

                Row(
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 10.dp
                    ),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.CheckCircle,

                        contentDescription = null,

                        tint = LocationGreen,

                        modifier = Modifier.size(18.dp)
                    )

                    Text(
                        text = "Current location detected",

                        color = LocationGreen,

                        style = MaterialTheme.typography
                            .bodySmall.copy(
                                fontSize = 13.sp,

                                fontWeight =
                                    FontWeight.Medium
                            )
                    )
                }
            }
        }

        // =====================================
        // LOCATION ERROR STATUS
        // =====================================

        if (locationError.isNotBlank()) {

            Surface(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(10.dp),

                color = LocationRedBackground,

                border = BorderStroke(
                    width = 1.dp,

                    color = LocationRed.copy(
                        alpha = 0.35f
                    )
                )
            ) {

                Row(
                    modifier = Modifier.padding(12.dp),

                    verticalAlignment =
                        Alignment.Top,

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.ErrorOutline,

                        contentDescription = null,

                        tint = LocationRed,

                        modifier = Modifier.size(20.dp)
                    )

                    Text(
                        text = locationError,

                        color = LocationRed,

                        style = MaterialTheme.typography
                            .bodySmall.copy(
                                fontSize = 13.sp
                            ),

                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}