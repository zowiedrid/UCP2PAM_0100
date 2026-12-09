package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.UnauthorizedException
import com.example.ternakku.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.launch

sealed interface StatusUiDetail {
    data object Loading : StatusUiDetail
    data class Success(val hewan: DataHewan) : StatusUiDetail
    data class Error(val message: String) : StatusUiDetail
    data object Unauthorized : StatusUiDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUiDetail: StatusUiDetail by mutableStateOf(StatusUiDetail.Loading)
        private set

    var isDeleting by mutableStateOf(false)
        private set

    var deleteError by mutableStateOf<String?>(null)
        private set

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            statusUiDetail = StatusUiDetail.Loading
            repositoryHewan.getHewanById(hewanId).fold(
                onSuccess = {
                    statusUiDetail = StatusUiDetail.Success(it)
                },
                onFailure = { err ->
                    statusUiDetail = if (err is UnauthorizedException) {
                        StatusUiDetail.Unauthorized
                    } else {
                        StatusUiDetail.Error(err.message ?: "Gagal memuat detail hewan")
                    }
                }
            )
        }
    }

    fun deleteHewan(
        onSuccess: () -> Unit,
        onUnauthorized: () -> Unit
    ) {
        viewModelScope.launch {
            isDeleting = true
            deleteError = null
            repositoryHewan.deleteHewan(hewanId).fold(
                onSuccess = {
                    isDeleting = false
                    onSuccess()
                },
                onFailure = { err ->
                    isDeleting = false
                    if (err is UnauthorizedException) {
                        onUnauthorized()
                    } else {
                        deleteError = err.message ?: "Gagal menghapus data hewan"
                    }
                }
            )
        }
    }
}
