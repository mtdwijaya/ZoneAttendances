package com.example.zonaabsensi.ui.absen

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.zonaabsensi.R
import com.example.zonaabsensi.config.CampusConfig
import com.example.zonaabsensi.ui.theme.MapCircleFill
import com.example.zonaabsensi.ui.theme.MapCircleStroke
import com.example.zonaabsensi.ui.theme.SuccessGreen
import com.example.zonaabsensi.ui.theme.appGradientColors
import com.example.zonaabsensi.ui.util.Formatters
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun AbsenScreen(
    onAjukanIzin: () -> Unit = {},
    viewModel: AbsenViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var dropdownExpanded by remember { mutableStateOf(false) }

    val campusLatLng = remember {
        LatLng(CampusConfig.LATITUDE, CampusConfig.LONGITUDE)
    }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(campusLatLng, 16.5f)
    }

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
        viewModel.refreshLocation()
    }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearMessage()
    }

    LaunchedEffect(state.latitude, state.longitude) {
        val lat = state.latitude ?: return@LaunchedEffect
        val lng = state.longitude ?: return@LaunchedEffect
        cameraPositionState.animate(
            CameraUpdateFactory.newLatLngZoom(LatLng(lat, lng), 16.8f)
        )
    }

    val hasActiveSession = activeSession != null
    val canCheckIn = state.selectedMataKuliah != null &&
        state.dalamArea &&
        state.latitude != null &&
        !state.isLoadingLocation &&
        !state.isCheckingIn &&
        !state.isCheckingOut &&
        !hasActiveSession

    val canCheckOut = hasActiveSession &&
        state.dalamArea &&
        state.latitude != null &&
        !state.isLoadingLocation &&
        !state.isCheckingIn &&
        !state.isCheckingOut

    val (gradientStart, gradientEnd) = appGradientColors()
    val primary = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(gradientStart, gradientEnd)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.tab_absen),
                style = MaterialTheme.typography.headlineSmall,
                color = primary
            )
            if (state.kelas.isNotBlank()) {
                Text(
                    text = stringResource(R.string.kelas_value, state.kelas),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            StatusBanner(
                dalamArea = state.dalamArea,
                isLoading = state.isLoadingLocation,
                jarakMeter = state.jarakMeter
            )

            if (hasActiveSession) {
                ActiveSessionBanner(mataKuliah = activeSession!!.mataKuliah)
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { dropdownExpanded = true },
                    enabled = !hasActiveSession,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when {
                            hasActiveSession -> activeSession!!.mataKuliah
                            state.selectedMataKuliah != null -> state.selectedMataKuliah!!
                            else -> stringResource(R.string.pilih_mata_kuliah)
                        }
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
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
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
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                LocationError.Unavailable -> {
                    Text(
                        text = stringResource(R.string.lokasi_belum_tersedia),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                null -> Unit
            }

            Text(
                text = stringResource(R.string.lokasi_saat_ini),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        properties = MapProperties(isMyLocationEnabled = false),
                        uiSettings = MapUiSettings(
                            zoomControlsEnabled = false,
                            myLocationButtonEnabled = false,
                            mapToolbarEnabled = false,
                            compassEnabled = false
                        )
                    ) {
                        Circle(
                            center = campusLatLng,
                            radius = CampusConfig.RADIUS_METERS.toDouble(),
                            fillColor = MapCircleFill,
                            strokeColor = MapCircleStroke,
                            strokeWidth = 3f
                        )
                        Marker(
                            state = MarkerState(position = campusLatLng),
                            title = stringResource(R.string.lokasi_kampus)
                        )
                        val userLat = state.latitude
                        val userLng = state.longitude
                        if (userLat != null && userLng != null) {
                            Marker(
                                state = MarkerState(position = LatLng(userLat, userLng)),
                                title = stringResource(R.string.lokasi_anda)
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.refreshLocation() },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .background(surface, CircleShape)
                    ) {
                        if (state.isLoadingLocation) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = primary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.MyLocation,
                                contentDescription = stringResource(R.string.perbarui_lokasi),
                                tint = primary
                            )
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(12.dp)
                            .fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(primary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Apartment,
                                    contentDescription = null,
                                    tint = primary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.lokasi_kampus),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (state.jarakMeter != null) {
                                        stringResource(
                                            R.string.dalam_radius,
                                            CampusConfig.RADIUS_METERS.toInt()
                                        ) + " · " + Formatters.formatDistance(state.jarakMeter!!)
                                    } else {
                                        stringResource(
                                            R.string.dalam_radius,
                                            CampusConfig.RADIUS_METERS.toInt()
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { viewModel.checkIn() },
                enabled = canCheckIn,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primary,
                    disabledContainerColor = primary.copy(alpha = 0.35f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (state.isCheckingIn) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(stringResource(R.string.check_in))
                }
            }

            OutlinedButton(
                onClick = { viewModel.checkOut() },
                enabled = canCheckOut,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (state.isCheckingOut) {
                    CircularProgressIndicator(
                        color = primary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(stringResource(R.string.check_out))
                }
            }

            OutlinedButton(
                onClick = onAjukanIzin,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(stringResource(R.string.ajukan_izin_sakit))
            }

            Spacer(modifier = Modifier.height(8.dp))
            SnackbarHost(hostState = snackbarHostState)
        }
    }
}

@Composable
private fun StatusBanner(
    dalamArea: Boolean,
    isLoading: Boolean,
    jarakMeter: Float?
) {
    val background = when {
        isLoading -> MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
        dalamArea -> SuccessGreen
        else -> MaterialTheme.colorScheme.error
    }
    val text = when {
        isLoading -> stringResource(R.string.mengambil_lokasi)
        dalamArea -> stringResource(R.string.dalam_area_banner)
        else -> stringResource(R.string.di_luar_area_banner)
    }
    val icon = if (dalamArea && !isLoading) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(background)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Color.White)
        Column {
            Text(
                text = text,
                color = Color.White,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            if (!isLoading && jarakMeter != null) {
                Text(
                    text = stringResource(
                        R.string.jarak_ke_kampus_value,
                        Formatters.formatDistance(jarakMeter)
                    ),
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun ActiveSessionBanner(mataKuliah: String) {
    val primary = MaterialTheme.colorScheme.primary
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = primary.copy(alpha = 0.12f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = stringResource(R.string.sedang_check_in),
                style = MaterialTheme.typography.labelMedium,
                color = primary
            )
            Text(
                text = mataKuliah,
                style = MaterialTheme.typography.titleMedium,
                color = primary
            )
            Text(
                text = stringResource(R.string.checkout_sebelum_lanjut),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
