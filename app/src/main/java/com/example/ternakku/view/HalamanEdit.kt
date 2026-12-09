package com.example.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.ui.theme.TernakKuTheme
import com.example.ternakku.uicontroller.route.DestinasiEdit
import com.example.ternakku.viewmodel.EditViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel

@Composable
fun HalamanEdit(
    navigateBack: () -> Unit,
    onUnauthorized: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadInitialData(onUnauthorized = onUnauthorized)
    }

    EditContent(
        uiStateHewan = viewModel.uiStateHewan,
        isInitialLoading = viewModel.isInitialLoading,
        initialErrorMessage = viewModel.initialErrorMessage,
        isSubmitting = viewModel.isLoading,
        errorMessage = errorMessage,
        onRetry = { viewModel.loadInitialData(onUnauthorized = onUnauthorized) },
        onValueChange = {
            errorMessage = null
            viewModel.updateUiState(it)
        },
        onSubmitClick = {
            errorMessage = null
            viewModel.updateHewan(
                onSuccess = navigateBack,
                onError = { errorMessage = it },
                onUnauthorized = onUnauthorized
            )
        },
        navigateBack = navigateBack,
        modifier = modifier
    )
}

@Composable
fun EditContent(
    uiStateHewan: UIStateHewan,
    isInitialLoading: Boolean,
    initialErrorMessage: String?,
    isSubmitting: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit,
    onValueChange: (DetailHewan) -> Unit,
    onSubmitClick: () -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEdit.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                isInitialLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                !initialErrorMessage.isNullOrBlank() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = initialErrorMessage,
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = onRetry) {
                            Text(stringResource(R.string.btn_coba_lagi))
                        }
                    }
                }

                else -> {
                    FormHewan(
                        uiStateHewan = uiStateHewan,
                        onValueChange = onValueChange,
                        onSubmitClick = onSubmitClick,
                        submitLabel = stringResource(R.string.btn_update),
                        isSubmitting = isSubmitting,
                        errorMessage = errorMessage,
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HalamanEditPreview() {
    TernakKuTheme {
        EditContent(
            uiStateHewan = UIStateHewan(
                detailHewan = DetailHewan(
                    id = 1,
                    nama = "Sapi Limosin",
                    jenis = "Sapi",
                    harga = "25000000",
                    tanggalLahir = "2024-05-10",
                    status = "tersedia"
                ),
                isEntryValid = true
            ),
            isInitialLoading = false,
            initialErrorMessage = null,
            isSubmitting = false,
            errorMessage = null,
            onRetry = {},
            onValueChange = {},
            onSubmitClick = {},
            navigateBack = {}
        )
    }
}
