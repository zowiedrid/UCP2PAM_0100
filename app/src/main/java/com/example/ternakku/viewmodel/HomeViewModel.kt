package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.UnauthorizedException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed interface StatusUiHewan {
    data object Loading : StatusUiHewan
    data class Success(val listHewan: List<DataHewan>) : StatusUiHewan
    data class Error(val message: String) : StatusUiHewan
    data object Unauthorized : StatusUiHewan
}

class HomeViewModel(
    private val repositoryHewan: RepositoryHewan,
    private val repositoryAuth: RepositoryAuth,
) : ViewModel() {

    var statusUiHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var selectedStatus by mutableStateOf<String?>(null)
        private set

    val username: String
        get() = repositoryAuth.getUsername()

    private var searchJob: Job? = null

    init {
        loadHewan()
    }

    fun loadHewan() {
        viewModelScope.launch {
            statusUiHewan = StatusUiHewan.Loading
            repositoryHewan.getAllHewan(
                search = searchQuery.ifBlank { null },
                status = selectedStatus,
            ).fold(
                onSuccess = { list ->
                    statusUiHewan = StatusUiHewan.Success(list)
                },
            ) { error ->
                statusUiHewan = if (error is UnauthorizedException) {
                    StatusUiHewan.Unauthorized
                } else {
                    StatusUiHewan.Error(error.message ?: "Gagal memuat data hewan")
                }
            }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        searchQuery = newQuery
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            loadHewan()
        }
    }

    fun onStatusFilterChange(status: String?) {
        selectedStatus = status
        loadHewan()
    }

    fun logout(onLoggedOut: () -> Unit) {
        repositoryAuth.logout()
        onLoggedOut()
    }
}
