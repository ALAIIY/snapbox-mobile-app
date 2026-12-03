package com.example.snapboxmobileapp.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.snapboxmobileapp.data.local.AssetDao
import com.example.snapboxmobileapp.data.local.AssetEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ScannerViewModel(private val assetDao: AssetDao) : ViewModel() {

    private val _foundAsset = MutableStateFlow<AssetEntity?>(null)
    val foundAsset: StateFlow<AssetEntity?> = _foundAsset

    fun lookUp(code: String) {
        viewModelScope.launch {
            _foundAsset.value = assetDao.findByLabel(code)
        }
    }
}