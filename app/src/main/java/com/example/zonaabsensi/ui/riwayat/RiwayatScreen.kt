package com.example.zonaabsensi.ui.riwayat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.zonaabsensi.ui.theme.SuccessGreen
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
    val totalHadir = rekap.sumOf { it.hadir }
    val totalIzin = rekap.sumOf { it.izin }
    val totalSakit = rekap.sumOf { it.sakit }
    val totalSesi = totalHadir + totalIzin + totalSakit
    // Design tokens via Color.kt + Theme colorScheme
    val hadirColor = SuccessGreen
    val izinColor = MaterialTheme.colorScheme.secondary
    val sakitColor = MaterialTheme.colorScheme.error
    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val surface = MaterialTheme.colorScheme.surface
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val outline = MaterialTheme.colorScheme.outline

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(primaryContainer)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BarChart,
                            contentDescription = null,
                            tint = primary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.rekap_kehadiran),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = stringResource(R.string.rekap_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = onSurfaceVariant
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RekapSummaryStat(
                        label = stringResource(R.string.rekap_stat_hadir),
                        value = totalHadir,
                        color = hadirColor,
                        containerColor = hadirColor.copy(alpha = 0.12f),
                        icon = Icons.Filled.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                    RekapSummaryStat(
                        label = stringResource(R.string.rekap_stat_izin),
                        value = totalIzin,
                        color = izinColor,
                        containerColor = izinColor.copy(alpha = 0.12f),
                        icon = Icons.Filled.EventBusy,
                        modifier = Modifier.weight(1f)
                    )
                    RekapSummaryStat(
                        label = stringResource(R.string.rekap_stat_sakit),
                        value = totalSakit,
                        color = sakitColor,
                        containerColor = sakitColor.copy(alpha = 0.12f),
                        icon = Icons.Filled.LocalHospital,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = stringResource(R.string.rekap_total_label) + ": $totalSesi",
                    style = MaterialTheme.typography.labelMedium,
                    color = onSurfaceVariant
                )

                rekap.forEachIndexed { index, row ->
                    if (index > 0) {
                        HorizontalDivider(color = outline.copy(alpha = 0.4f))
                    }
                    RekapMkRow(
                        row = row,
                        hadirColor = hadirColor,
                        izinColor = izinColor,
                        sakitColor = sakitColor,
                        trackColor = surfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun RekapSummaryStat(
    label: String,
    value: Int,
    color: Color,
    containerColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RekapMkRow(
    row: RekapMk,
    hadirColor: Color,
    izinColor: Color,
    sakitColor: Color,
    trackColor: Color
) {
    val total = row.hadir + row.izin + row.sakit
    val hadirRatio = if (total > 0) row.hadir.toFloat() / total else 0f
    val izinRatio = if (total > 0) row.izin.toFloat() / total else 0f
    val sakitRatio = if (total > 0) row.sakit.toFloat() / total else 0f

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = row.mataKuliah,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (total == 0) {
            Text(
                text = stringResource(R.string.rekap_kosong_mk),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(trackColor)
            ) {
                if (hadirRatio > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(hadirRatio)
                            .fillMaxHeight()
                            .background(hadirColor)
                    )
                }
                if (izinRatio > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(izinRatio)
                            .fillMaxHeight()
                            .background(izinColor)
                    )
                }
                if (sakitRatio > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(sakitRatio)
                            .fillMaxHeight()
                            .background(sakitColor)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RekapMiniChip(
                label = stringResource(R.string.rekap_stat_hadir),
                value = row.hadir,
                color = hadirColor,
                modifier = Modifier.weight(1f)
            )
            RekapMiniChip(
                label = stringResource(R.string.rekap_stat_izin),
                value = row.izin,
                color = izinColor,
                modifier = Modifier.weight(1f)
            )
            RekapMiniChip(
                label = stringResource(R.string.rekap_stat_sakit),
                value = row.sakit,
                color = sakitColor,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun RekapMiniChip(
    label: String,
    value: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = "$label $value",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
