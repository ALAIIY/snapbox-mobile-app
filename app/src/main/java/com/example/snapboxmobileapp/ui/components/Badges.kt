package com.example.snapboxmobileapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.snapboxmobileapp.data.local.AssetCondition
import com.example.snapboxmobileapp.data.local.AssetStatus
import com.example.snapboxmobileapp.ui.theme.PassColor
import com.example.snapboxmobileapp.ui.theme.ErrorColor
import com.example.snapboxmobileapp.ui.theme.WarnColor
import com.example.snapboxmobileapp.ui.theme.Accent
import com.example.snapboxmobileapp.ui.theme.TextPrimary

@Composable
private fun Badge(
    text: String,
    icon: ImageVector,
    container: Color,
    content: Color,
    outlined: Boolean = false
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(container)
            .then(if (outlined) Modifier.border(1.dp, TextPrimary, shape) else Modifier)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(10.dp))
        Text(
            text,
            color = content,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        )
    }
}

@Composable
fun StatusBadge(status: AssetStatus) {
    when (status) {
        AssetStatus.AVAILABLE -> Badge("Available", Icons.Default.Check, PassColor, Color.White)
        AssetStatus.CHECKED_OUT -> Badge("Checked Out", Icons.Default.Refresh, Accent, Color.White)
        AssetStatus.STORED -> Badge("Stored", Icons.Default.Home, Color.Transparent, TextPrimary, outlined = true)
        AssetStatus.UNUSABLE -> Badge("Unusable", Icons.Default.Close, ErrorColor, Color.White)
    }
}

@Composable
fun ConditionBadge(condition: AssetCondition) {
    when (condition) {
        AssetCondition.GOOD -> Badge("Good", Icons.Default.Check, Color.Transparent, TextPrimary, outlined = true)
        AssetCondition.FAIR -> Badge("Fair", Icons.Default.Info, Color.Transparent, TextPrimary, outlined = true)
        AssetCondition.NEEDS_REPAIR -> Badge("Needs repair", Icons.Default.Build, WarnColor, TextPrimary)
        AssetCondition.DAMAGED -> Badge("Damaged", Icons.Default.Warning, ErrorColor, Color.White)
    }
}