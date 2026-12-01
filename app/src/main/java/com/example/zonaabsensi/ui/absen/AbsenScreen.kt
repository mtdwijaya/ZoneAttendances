package com.example.zonaabsensi.ui.absen

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.zonaabsensi.R
import com.example.zonaabsensi.config.CampusConfig
import com.example.zonaabsensi.ui.util.Formatters

@Composable
fun AbsenScreen(
    viewModel: AbsenViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var dropdownExpanded by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshLocation()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearMessage()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.tab_absen),
            style = MaterialTheme.typography.headlineSmall
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { dropdownExpanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.selectedMataKuliah
                        ?: stringResource(R.string.pilih_mata_kuliah)
                )
            }
            DropdownMenu(
                expanded = dropdownExpanded,
                onDismissRequest = { dropdownExpanded = false }
            ) {
                state.mataKuliahOptions.forEach { course ->
                    DropdownMenuItem(
                        text = { Text(course) },
                        onClick = {
                            viewModel.selectMataKuliah(course)
                            dropdownExpanded = false
                        }
                    )
                }
            }
        }

        when (state.locationError) {
            LocationError.PermissionDenied -> {
                Text(
                    text = stringResource(R.string.izin_lokasi_ditolak),
                    color = MaterialTheme.colorScheme.error
                )
                TextButton(
                    onClick = {
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                        context.startActivity(intent)
                    }
                ) {
                    Text(stringResource(R.string.buka_pengaturan))
                }
            }
            LocationError.GpsDisabled -> {
                Text(
                    text = stringResource(R.string.gps_mati),
                    color = MaterialTheme.colorScheme.error
                )
            }
            LocationError.Unavailable -> {
                Text(
                    text = "Lokasi belum tersedia. Coba perbarui lokasi.",
                    color = MaterialTheme.colorScheme.error
                )
            }
            null -> Unit
        }

        if (state.isLoadingLocation) {
            CircularProgressIndicator()
            Text(stringResource(R.string.mengambil_lokasi))
        } else if (state.jarakMeter != null) {
            Text(
                text = "${stringResource(R.string.jarak_ke_kampus)}: ${Formatters.formatDistance(state.jarakMeter!!)}"
            )
            Text(
                text = "${stringResource(R.string.status_area)}: " +
                    if (state.dalamArea) {
                        stringResource(R.string.dalam_area)
                    } else {
                        stringResource(R.string.di_luar_area)
                    },
                color = if (state.dalamArea) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Radius absensi ${CampusConfig.RADIUS_METERS.toInt()} m",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        OutlinedButton(
            onClick = { viewModel.refreshLocation() },
            enabled = !state.isLoadingLocation,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.perbarui_lokasi))
        }

        Spacer(modifier = Modifier.height(8.dp))

        val canCheckIn = state.selectedMataKuliah != null &&
            state.dalamArea &&
            state.latitude != null &&
            !state.isLoadingLocation &&
            !state.isCheckingIn

        Button(
            onClick = { viewModel.checkIn() },
            enabled = canCheckIn,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            if (state.isCheckingIn) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.height(22.dp)
                )
            } else {
                Text(stringResource(R.string.check_in))
            }
        }

        SnackbarHost(hostState = snackbarHostState)
    }
}
