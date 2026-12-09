package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.toHewanRequest
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.UnauthorizedException
import kotlinx.coroutines.launch

class EntryViewModel(
    private val repositoryHewan: RepositoryHewan,
) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = validateUiState(detailHewan),
        )
    }

    fun validateUiState(detailHewan: DetailHewan = uiStateHewan.detailHewan): Boolean {
        val namaValid = detailHewan.nama.isNotBlank()
        val jenisValid = detailHewan.jenis.isNotBlank()
        val hargaInt = detailHewan.harga.trim().toIntOrNull()
        val hargaValid = hargaInt != null && hargaInt > 0

        val tgl = detailHewan.tanggalLahir.trim()
        val datePattern = Regex("""^\d{4}-\d{2}-\d{2}$""")
        val tanggalLahirValid = tgl.isEmpty() || datePattern.matches(tgl)

        return namaValid && jenisValid && hargaValid && tanggalLahirValid
    }

    fun insertHewan(
        onSuccess: () -> Unit,
        onError: (String) -> Unit = {},
        onUnauthorized: () -> Unit = {},
    ) {
        if (!validateUiState()) return

        viewModelScope.launch {
            isLoading = true
            repositoryHewan.createHewan(uiStateHewan.detailHewan.toHewanRequest()).fold(
                onSuccess = {
                    isLoading = false
                    onSuccess()
                },
            ) { error ->
                isLoading = false
                if (error is UnauthorizedException) {
                    onUnauthorized()
                } else {
                    onError(error.message ?: "Gagal menambah data hewan")
                }
            }
        }
    }
}
