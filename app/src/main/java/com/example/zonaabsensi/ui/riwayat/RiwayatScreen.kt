package com.example.zonaabsensi.ui.riwayat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.zonaabsensi.R
import com.example.zonaabsensi.data.local.AbsensiEntity
import com.example.zonaabsensi.data.local.IzinEntity
import com.example.zonaabsensi.data.local.JenisIzin
import com.example.zonaabsensi.data.local.StatusIzin
import com.example.zonaabsensi.data.repository.RekapMk
import com.example.zonaabsensi.data.repository.RiwayatItem
import com.example.zonaabsensi.ui.util.Formatters

@Composable
fun RiwayatScreen(
    onOpenAbsensiDetail: (Long) -> Unit,
    onOpenIzinDetail: (Long) -> Unit,
    viewModel: RiwayatViewModel = viewModel()
) {
    val list by viewModel.riwayatList.collectAsStateWithLifecycle()
    val rekap by viewModel.rekapList.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearMessage()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text(
            text = stringResource(R.string.tab_riwayat),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(16.dp)
        )

        if (list.isEmpty() && rekap.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.riwayat_kosong),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(R.string.riwayat_kosong_hint),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (rekap.isNotEmpty()) {
                    item {
                        RekapCard(rekap)
                    }
                }
                items(list, key = { it.key }) { item ->
                    when (item) {
                        is RiwayatItem.Absensi -> {
                            AbsensiListItem(
                                item = item.entity,
                                isRetrying = state.isRetryingId == item.entity.id,
                                onClick = { onOpenAbsensiDetail(item.entity.id) },
                                onRetry = { viewModel.kirimUlang(item.entity.id) }
                            )
                        }
                        is RiwayatItem.Izin -> {
                            IzinListItem(
                                item = item.entity,
                                onClick = { onOpenIzinDetail(item.entity.id) }
                            )
                        }
                    }
                    HorizontalDivider()
                }
            }
        }

        SnackbarHost(hostState = snackbarHostState)
    }
}

@Composable
private fun RekapCard(rekap: List<RekapMk>) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.rekap_kehadiran),
                style = MaterialTheme.typography.titleMedium
            )
            rekap.forEach { row ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(row.mataKuliah, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = stringResource(
                            R.string.rekap_mk_value,
                            row.hadir,
                            row.izin,
                            row.sakit
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AbsensiListItem(
    item: AbsensiEntity,
    isRetrying: Boolean,
    onClick: () -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.mataKuliah,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            StatusBadge(
                label = stringResource(R.string.badge_hadir),
                container = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                content = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text = Formatters.formatDateTime(item.waktu),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = if (item.isCheckedIn) {
                stringResource(R.string.sedang_check_in)
            } else {
                stringResource(R.string.waktu_checkout) + ": " +
                    Formatters.formatDateTime(item.checkOutWaktu!!)
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (item.terkirim) {
                    stringResource(R.string.terkirim)
                } else {
                    stringResource(R.string.belum_terkirim)
                },
                color = if (item.terkirim) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
            if (!item.terkirim) {
                OutlinedButton(onClick = onRetry, enabled = !isRetrying) {
                    Text(stringResource(R.string.kirim_ulang))
                }
            }
        }
    }
}

@Composable
private fun IzinListItem(
    item: IzinEntity,
    onClick: () -> Unit
) {
    val jenisLabel = when (item.jenisEnum) {
        JenisIzin.IZIN -> stringResource(R.string.jenis_izin)
        JenisIzin.SAKIT -> stringResource(R.string.jenis_sakit)
    }
    val (statusLabel, statusContainer, statusContent) = when (item.statusEnum) {
        StatusIzin.MENUNGGU -> Triple(
            stringResource(R.string.status_menunggu),
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f),
            MaterialTheme.colorScheme.tertiary
        )
        StatusIzin.DISETUJUI -> Triple(
            stringResource(R.string.status_disetujui),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
            MaterialTheme.colorScheme.primary
        )
        StatusIzin.DITOLAK -> Triple(
            stringResource(R.string.status_ditolak),
            MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
            MaterialTheme.colorScheme.error
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.mataKuliah,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            StatusBadge(
                label = jenisLabel,
                container = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                content = MaterialTheme.colorScheme.secondary
            )
        }
        Text(
            text = Formatters.formatDate(item.tanggalMillis),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = item.alasan,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp)
        )
        Row(modifier = Modifier.padding(top = 8.dp)) {
            StatusBadge(
                label = statusLabel,
                container = statusContainer,
                content = statusContent
            )
        }
    }
}

@Composable
private fun StatusBadge(
    label: String,
    container: androidx.compose.ui.graphics.Color,
    content: androidx.compose.ui.graphics.Color
) {
    AssistChip(
        onClick = {},
        enabled = false,
        label = { Text(label) },
        colors = AssistChipDefaults.assistChipColors(
            disabledContainerColor = container,
            disabledLabelColor = content
        )
    )
}
