package com.example.a212411_nurainanabiha_norizal_Project2.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel

@Composable
fun LocationControls(
    viewModel: StayMateViewModel,
    modifier: Modifier = Modifier
) {

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.RequestMultiplePermissions()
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

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        OutlinedButton(
            onClick = {

                if (viewModel.hasLocationPermission()) {

                    viewModel.refreshCurrentLocation()

                } else {

                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },
            enabled = !viewModel.isLocationLoading,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                if (viewModel.isLocationLoading) {
                    "Getting location..."
                } else if (viewModel.currentLocation != null) {
                    "Refresh My Location"
                } else {
                    "Use My Current Location"
                }
            )
        }

        if (viewModel.isLocationLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (viewModel.currentLocation != null) {

            Text(
                text = "Current location detected",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (viewModel.locationError.isNotBlank()) {

            Text(
                text = viewModel.locationError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}