package com.example.snapboxmobileapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.snapboxmobileapp.data.local.AssetListItem
import com.example.snapboxmobileapp.data.local.AssetStatus
import com.example.snapboxmobileapp.ui.theme.SurfaceColor
import com.example.snapboxmobileapp.ui.theme.IconTile
import com.example.snapboxmobileapp.ui.theme.TextMuted
import com.example.snapboxmobileapp.ui.theme.TextPrimary

// Placeholder: swap for your Figma icons (camera, mic, projector...) later
private fun categoryIcon(category: String?): ImageVector = when (category) {
    else -> Icons.Default.Build
}

@Composable
fun AssetCard(item: AssetListItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceColor)
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(IconTile),
            contentAlignment = Alignment.Center
        ) {
            Icon(categoryIcon(item.categoryName), null, tint = Color.White, modifier = Modifier.size(24.dp))
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // Not titleMedium: that style is uppercase in your design, but card names are not
            Text(
                item.name,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusBadge(item.status)
                ConditionBadge(item.condition)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.labelCode ?: "No label", color = TextMuted, style = MaterialTheme.typography.bodyMedium)

                // Checked out -> show who has it; otherwise show where it is
                if (item.status == AssetStatus.CHECKED_OUT && item.holderName != null) {
                    InfoLine(Icons.Default.Person, item.holderName)
                } else if (item.location != null) {
                    InfoLine(Icons.Default.LocationOn, item.location)
                }
            }
        }

        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextPrimary)
    }
}

@Composable
private fun InfoLine(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        Icon(icon, null, tint = TextPrimary, modifier = Modifier.size(12.dp))
        Text(
            text,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}