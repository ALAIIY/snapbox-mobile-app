package com.example.snapboxmobileapp.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.snapboxmobileapp.data.local.AssetStatus
import com.example.snapboxmobileapp.ui.components.AssetCard
import com.example.snapboxmobileapp.ui.components.FilterChips
import com.example.snapboxmobileapp.ui.components.SegmentedTabs
import com.example.snapboxmobileapp.ui.theme.Bg
import com.example.snapboxmobileapp.ui.theme.CapsText
import com.example.snapboxmobileapp.ui.theme.TextMuted
import com.example.snapboxmobileapp.ui.theme.TextPrimary
import androidx.compose.foundation.background

private fun AssetStatus.label() = when (this) {
    AssetStatus.AVAILABLE -> "Available"
    AssetStatus.CHECKED_OUT -> "Checked Out"
    AssetStatus.STORED -> "Stored"
    AssetStatus.UNUSABLE -> "Unusable"
}

@Composable
fun InventoryScreen(
    viewModel: InventoryViewModel,
    onOpenCustodians: () -> Unit,
    onAssetClick: (Long) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val state by viewModel.uiState.collectAsState()
    val filters: List<AssetStatus?> = listOf(null) + AssetStatus.entries
    val chipLabels = filters.map { it?.label() ?: "All" }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Bg),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CapsText("Inventory", MaterialTheme.typography.headlineLarge, color = TextPrimary)
        }
        item {
            SegmentedTabs(
                options = listOf("Inventory", "Custodian"),
                selectedIndex = 0,
                onSelect = { if (it == 1) onOpenCustodians() }
            )
        }
        item {
            FilterChips(
                options = chipLabels,
                selectedIndex = filters.indexOf(state.filter),
                onSelect = { viewModel.setFilter(filters[it]) }
            )
        }
        item {
            CapsText("Assets", MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
        }
        items(state.items, key = { it.id }) { asset ->
            AssetCard(asset, onClick = { onAssetClick(asset.id) })
        }
        item {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Showing ${state.items.size} of ${state.total}", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
                if (state.hasMore) {
                    Text(
                        "Load more",
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.clickable { viewModel.loadMore() }
                    )
                }
            }
        }
    }
}