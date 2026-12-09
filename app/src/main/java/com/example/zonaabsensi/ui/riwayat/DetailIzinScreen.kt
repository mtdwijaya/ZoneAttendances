package com.example.zonaabsensi.ui.riwayat

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.zonaabsensi.R
import com.example.zonaabsensi.data.local.JenisIzin
import com.example.zonaabsensi.data.local.StatusIzin
import com.example.zonaabsensi.data.repository.RiwayatItem
import com.example.zonaabsensi.ui.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailIzinScreen(
    izinId: Long,
    onBack: () -> Unit,
    viewModel: RiwayatViewModel = viewModel()
) {
    val list by viewModel.riwayatList.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val item = list.filterIsInstance<RiwayatItem.Izin>()
        .firstOrNull { it.entity.id == izinId }
        ?.entity
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearMessage()
    }

    val preview = remember(item?.buktiUri) {
        item?.buktiUri?.let { BitmapFactory.decodeFile(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_izin)) },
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
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetailRow(stringResource(R.string.mata_kuliah), item.mataKuliah)
                DetailRow(
                    stringResource(R.string.jenis_pengajuan),
                    when (item.jenisEnum) {
                        JenisIzin.IZIN -> stringResource(R.string.jenis_izin)
                        JenisIzin.SAKIT -> stringResource(R.string.jenis_sakit)
                    }
                )
                DetailRow(
                    stringResource(R.string.tanggal),
                    Formatters.formatDate(item.tanggalMillis)
                )
                DetailRow(stringResource(R.string.alasan), item.alasan)
                DetailRow(
                    stringResource(R.string.status),
                    when (item.statusEnum) {
                        StatusIzin.MENUNGGU -> stringResource(R.string.status_menunggu)
                        StatusIzin.DISETUJUI -> stringResource(R.string.status_disetujui)
                        StatusIzin.DITOLAK -> stringResource(R.string.status_ditolak)
                    }
                )

                if (preview != null) {
                    Text(
                        text = stringResource(R.string.bukti_opsional),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Image(
                        bitmap = preview.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }

                if (item.statusEnum == StatusIzin.MENUNGGU) {
                    Text(
                        text = stringResource(R.string.simulasi_admin_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { viewModel.setujuiIzin(item.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.simulasi_setujui))
                    }
                    OutlinedButton(
                        onClick = { viewModel.tolakIzin(item.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.simulasi_tolak))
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
