package com.example.snapboxmobileapp.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.snapboxmobileapp.data.local.HolderDao
import com.example.snapboxmobileapp.data.local.HolderListItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class CustodianFilter { ALL, HOLDING_ASSETS, NOT_HOLDING }

data class CustodianUiState(
    val items: List<HolderListItem> = emptyList(),
    val total: Int = 0,
    val filter: CustodianFilter = CustodianFilter.ALL
) {
    val hasMore get() = items.size < total
}

class CustodianViewModel(dao: HolderDao) : ViewModel() {

    private val filter = MutableStateFlow(CustodianFilter.ALL)
    private val limit = MutableStateFlow(PAGE_SIZE)

    val uiState: StateFlow<CustodianUiState> =
        combine(dao.observeHolders(), filter, limit) { all, f, n ->
            val filtered = when (f) {
                CustodianFilter.ALL -> all
                CustodianFilter.HOLDING_ASSETS -> all.filter { it.assetCount > 0 }
                CustodianFilter.NOT_HOLDING -> all.filter { it.assetCount == 0 }
            }
            CustodianUiState(items = filtered.take(n), total = filtered.size, filter = f)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CustodianUiState())

    fun setFilter(f: CustodianFilter) {
        filter.value = f
        limit.value = PAGE_SIZE
    }

    fun loadMore() {
        limit.value += PAGE_SIZE
    }

    private companion object { const val PAGE_SIZE = 10 }
}
