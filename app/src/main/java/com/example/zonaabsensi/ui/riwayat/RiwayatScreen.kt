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
import com.example.zonaabsensi.ui.util.Formatters

@Composable
fun RiwayatScreen(
    onOpenDetail: (Long) -> Unit,
    viewModel: RiwayatViewModel = viewModel()
) {
    val list by viewModel.absensiList.collectAsStateWithLifecycle()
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

        if (list.isEmpty()) {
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
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(list, key = { it.id }) { item ->
                    AbsensiListItem(
                        item = item,
                        isRetrying = state.isRetryingId == item.id,
                        onClick = { onOpenDetail(item.id) },
                        onRetry = { viewModel.kirimUlang(item.id) }
                    )
                    HorizontalDivider()
                }
            }
        }

        SnackbarHost(hostState = snackbarHostState)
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
        Text(text = item.mataKuliah, style = MaterialTheme.typography.titleMedium)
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
