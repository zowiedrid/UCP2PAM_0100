package com.example.ternakku.view

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.ui.theme.TernakKuTheme
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.viewmodel.EntryViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel

@Composable
fun HalamanEntry(
    navigateBack: () -> Unit,
    onUnauthorized: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }

    EntryContent(
        uiStateHewan = viewModel.uiStateHewan,
        isSubmitting = viewModel.isLoading,
        errorMessage = errorMessage,
        onValueChange = {
            errorMessage = null
            viewModel.updateUiState(it)
        },
        onSubmitClick = {
            errorMessage = null
            viewModel.insertHewan(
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
fun EntryContent(
    uiStateHewan: UIStateHewan,
    isSubmitting: Boolean,
    errorMessage: String?,
    onValueChange: (DetailHewan) -> Unit,
    onSubmitClick: () -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEntry.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        FormHewan(
            uiStateHewan = uiStateHewan,
            onValueChange = onValueChange,
            onSubmitClick = onSubmitClick,
            submitLabel = stringResource(R.string.btn_simpan),
            isSubmitting = isSubmitting,
            errorMessage = errorMessage,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HalamanEntryPreview() {
    TernakKuTheme {
        EntryContent(
            uiStateHewan = UIStateHewan(
                detailHewan = DetailHewan(nama = "Kambing Etawa", jenis = "Kambing", harga = "4500000"),
                isEntryValid = true
            ),
            isSubmitting = false,
            errorMessage = null,
            onValueChange = {},
            onSubmitClick = {},
            navigateBack = {}
        )
    }
}
