package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.repositori.AplikasiTernakKU

fun CreationExtras.aplikasiTernakKU(): AplikasiTernakKU =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernakKU)

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(
                repositoryAuth = aplikasiTernakKU().container.repositoryAuth
            )
        }
        initializer {
            HomeViewModel(
                repositoryHewan = aplikasiTernakKU().container.repositoryHewan,
                repositoryAuth = aplikasiTernakKU().container.repositoryAuth
            )
        }
        initializer {
            EntryViewModel(
                repositoryHewan = aplikasiTernakKU().container.repositoryHewan
            )
        }
        initializer {
            DetailViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                repositoryHewan = aplikasiTernakKU().container.repositoryHewan
            )
        }
        initializer {
            EditViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                repositoryHewan = aplikasiTernakKU().container.repositoryHewan
            )
        }
    }
}
