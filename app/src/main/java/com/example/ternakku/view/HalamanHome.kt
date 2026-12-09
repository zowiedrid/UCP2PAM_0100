package com.example.ternakku.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.formatRupiah
import com.example.ternakku.ui.theme.TernakKuTheme
import com.example.ternakku.uicontroller.route.DestinasiHome
import com.example.ternakku.viewmodel.HomeViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusUiHewan

@Composable
fun HalamanHome(
    navigateToEntry: () -> Unit,
    navigateToDetail: (Int) -> Unit,
    onSessionExpiredOrLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusUi = viewModel.statusUiHewan

    LaunchedEffect(Unit) {
        viewModel.loadHewan()
    }

    LaunchedEffect(statusUi) {
        if (statusUi is StatusUiHewan.Unauthorized) {
            onSessionExpiredOrLogout()
        }
    }

    HomeContent(
        statusUi = statusUi,
        onRefresh = { viewModel.loadHewan() },
        onEntryClick = navigateToEntry,
        onDetailClick = navigateToDetail,
        modifier = modifier
    )
}

@Composable
fun HomeContent(
    statusUi: StatusUiHewan,
    onRefresh: () -> Unit,
    onEntryClick: () -> Unit,
    onDetailClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiHome.titleRes),
                canNavigateBack = false,
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onEntryClick) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.entry_title))
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            when (statusUi) {
                is StatusUiHewan.Loading, is StatusUiHewan.Unauthorized -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                is StatusUiHewan.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = statusUi.message,
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = onRefresh) {
                            Text(stringResource(R.string.btn_coba_lagi))
                        }
                    }
                }

                is StatusUiHewan.Success -> {
                    if (statusUi.listHewan.isEmpty()) {
                        Text(
                            text = "Belum ada data hewan",
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 0.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(statusUi.listHewan, key = { it.id }) { hewan ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onDetailClick(hewan.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = hewan.nama,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Jenis: ${hewan.jenis} • ${hewan.status}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = formatRupiah(hewan.harga),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HalamanHomePreview() {
    TernakKuTheme {
        HomeContent(
            statusUi = StatusUiHewan.Success(
                listOf(
                    DataHewan(id = 1, nama = "Sapi Limosin", jenis = "Sapi", harga = 25000000, status = "tersedia"),
                    DataHewan(id = 2, nama = "Kambing Etawa", jenis = "Kambing", harga = 4500000, status = "terjual")
                )
            ),
            onRefresh = {},
            onEntryClick = {},
            onDetailClick = {}
        )
    }
}
