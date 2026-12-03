package com.example.snapboxmobileapp.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.snapboxmobileapp.data.local.AssetDao
import com.example.snapboxmobileapp.data.local.AssetListItem
import com.example.snapboxmobileapp.data.local.AssetStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class InventoryUiState(
    val items: List<AssetListItem> = emptyList(),
    val total: Int = 0,
    val filter: AssetStatus? = null      // null = All
) {
    val hasMore get() = items.size < total
}

class InventoryViewModel(dao: AssetDao) : ViewModel() {

    private val filter = MutableStateFlow<AssetStatus?>(null)
    private val limit = MutableStateFlow(PAGE_SIZE)

    val uiState: StateFlow<InventoryUiState> =
        combine(dao.observeListItems(), filter, limit) { all, f, n ->
            val filtered = if (f == null) all else all.filter { it.status == f }
            InventoryUiState(items = filtered.take(n), total = filtered.size, filter = f)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InventoryUiState())

    fun setFilter(status: AssetStatus?) {
        filter.value = status
        limit.value = PAGE_SIZE
    }

    fun loadMore() { limit.value += PAGE_SIZE }

    private companion object { const val PAGE_SIZE = 10 }
}