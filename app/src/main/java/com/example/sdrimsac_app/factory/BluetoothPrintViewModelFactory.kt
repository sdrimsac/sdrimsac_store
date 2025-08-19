package com.example.sdrimsac_app.factory

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.sdrimsac_app.ViewModel.BluetoothPrintViewModel

class BluetoothPrintViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return BluetoothPrintViewModel(context) as T
    }
}