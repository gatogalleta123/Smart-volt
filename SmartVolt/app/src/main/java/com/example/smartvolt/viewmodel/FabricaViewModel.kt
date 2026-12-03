package com.example.smartvolt.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/** Crea una Factory a partir de un lambda: `viewModel(factory = fabricaViewModel { MiVm() })`. */
inline fun <reified VM : ViewModel> fabricaViewModel(
    crossinline crear: () -> VM
): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = crear() as T
}