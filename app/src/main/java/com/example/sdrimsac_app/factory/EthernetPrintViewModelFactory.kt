package com.example.sdrimsac_app.factory

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.sdrimsac_app.viewModel.EthernetPrintViewModel

class EthernetPrintViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EthernetPrintViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EthernetPrintViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}