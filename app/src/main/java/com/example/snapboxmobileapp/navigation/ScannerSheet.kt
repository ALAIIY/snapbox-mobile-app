package com.example.snapboxmobileapp.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.snapboxmobileapp.ui.theme.Accent
import com.example.snapboxmobileapp.ui.theme.Bg
import com.example.snapboxmobileapp.ui.theme.SurfaceColor
import com.example.snapboxmobileapp.ui.theme.TextPrimary
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.core.content.ContextCompat
import com.example.snapboxmobileapp.ui.theme.CapsText
import com.example.snapboxmobileapp.ui.theme.TextMuted

private enum class ScannerStep { Scan, CheckOut }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerSheet(onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var step by remember { mutableStateOf(ScannerStep.Scan) }
    var mode by remember { mutableStateOf(ScannerMode.View) }
    var assetCode by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TextPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = SurfaceColor) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Title row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CapsText(
                    text = if (step == ScannerStep.Scan) "Scan an asset label" else "Check out",
                    style = MaterialTheme.typography.titleMedium,
                    color = Bg,
                )
            }

            when (step) {
                ScannerStep.Scan -> ScanStep(
                    mode = mode,
                    onModeChange = { mode = it },
                    code = assetCode,
                    onCodeChange = { assetCode = it },
                    onLookUp = { scanned ->
                        if (mode == ScannerMode.CheckOut) step = ScannerStep.CheckOut
                        // View / Encode / Check in / Verify: handle with `scanned` here
                    }
                )

                ScannerStep.CheckOut -> CheckOutStep(
                    onCancel = { step = ScannerStep.Scan },
                    onConfirm = onDismiss
                )
            }

        }
    }
}

@Composable
private fun ScanStep(
    mode: ScannerMode,
    onModeChange: (ScannerMode) -> Unit,
    code: String,
    onCodeChange: (String) -> Unit,
    onLookUp: (String) -> Unit
) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasPermission = it
    }
    LaunchedEffect(Unit) {
        if (!hasPermission) launcher.launch(Manifest.permission.CAMERA)
    }

    var torchOn by remember { mutableStateOf(false) }
    var lastScanned by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(TextPrimary)
    ) {
        if (hasPermission) {
            CameraPreview(
                torchOn = torchOn,
                onCodeScanned = { value ->
                    if (value != lastScanned) {   // the analyzer fires many times per second
                        lastScanned = value
                        onCodeChange(value)
                        onLookUp(value)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Camera access is needed to scan labels.",
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = { launcher.launch(Manifest.permission.CAMERA) },
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White)
                ) { Text("Allow camera") }
            }
        }

        TorchButton(
            on = torchOn,
            onClick = { torchOn = !torchOn },
            modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
        )
        ModeSelector(
            selected = mode,
            onSelect = onModeChange,
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 12.dp)
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = SurfaceColor.copy(alpha = 0.4f))
        Text("or type the ID", style = MaterialTheme.typography.bodyMedium, color = SurfaceColor)
        HorizontalDivider(modifier = Modifier.weight(1f), color = SurfaceColor.copy(alpha = 0.4f))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = code,
            onValueChange = onCodeChange,
            placeholder = { Text("SAM-00123 or 00123") },
            singleLine = true,
            shape = RoundedCornerShape(30.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceColor,
                unfocusedContainerColor = SurfaceColor,
                focusedBorderColor = Accent,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                unfocusedPlaceholderColor = TextMuted,
                focusedPlaceholderColor = TextMuted
            ),
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = { onLookUp(code) },
            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White)
        ) { Text("Look up") }
    }
}

@Composable
private fun CheckOutStep(onCancel: () -> Unit, onConfirm: () -> Unit) {
    // Fields from Scanner4: asset card, "Check out to" dropdown, return date, note
    Text("Asset: Projector (SAM-00123)", style = MaterialTheme.typography.bodyMedium)
    // TODO: dropdown, date picker, note field

    Button(
        onClick = onConfirm,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White)
    ) { Text("Confirm check out") }

    Button(
        onClick = onCancel,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = SurfaceColor, contentColor = TextPrimary)
    ) { Text("Cancel") }
}