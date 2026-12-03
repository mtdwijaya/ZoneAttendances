package com.example.zonaabsensi.ui.riwayat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.zonaabsensi.R
import com.example.zonaabsensi.ui.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailAbsensiScreen(
    absensiId: Long,
    onBack: () -> Unit,
    viewModel: RiwayatViewModel = viewModel()
) {
    val list by viewModel.absensiList.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val item = list.firstOrNull { it.id == absensiId }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearMessage()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_absensi)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (item == null) {
            Text(
                text = stringResource(R.string.riwayat_kosong),
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetailRow(stringResource(R.string.mata_kuliah), item.mataKuliah)
                DetailRow(stringResource(R.string.waktu), Formatters.formatDateTime(item.waktu))
                DetailRow(
                    stringResource(R.string.waktu_checkout),
                    item.checkOutWaktu?.let { Formatters.formatDateTime(it) }
                        ?: stringResource(R.string.belum_checkout)
                )
                DetailRow(
                    stringResource(R.string.status_sesi),
                    if (item.isCheckedIn) {
                        stringResource(R.string.sedang_check_in)
                    } else {
                        stringResource(R.string.check_out)
                    }
                )
                DetailRow(
                    stringResource(R.string.koordinat),
                    "${Formatters.formatCoordinate(item.latitude)}, ${Formatters.formatCoordinate(item.longitude)}"
                )
                DetailRow(stringResource(R.string.jarak), Formatters.formatDistance(item.jarak))
                DetailRow(
                    stringResource(R.string.status_kirim),
                    if (item.terkirim) {
                        stringResource(R.string.terkirim)
                    } else {
                        stringResource(R.string.belum_terkirim)
                    }
                )

                if (!item.terkirim) {
                    OutlinedButton(
                        onClick = { viewModel.kirimUlang(item.id) },
                        enabled = state.isRetryingId != item.id,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.kirim_ulang))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}
