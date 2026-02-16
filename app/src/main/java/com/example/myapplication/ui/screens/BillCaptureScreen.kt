package com.example.myapplication.ui.screens

import android.Manifest
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.ui.theme.MyApplicationTheme
import java.io.File

@Composable
fun BillCaptureRoute(
    onBack: () -> Unit,
    onNavigateToReview: (Long) -> Unit,
    onManualEntry: (Long) -> Unit,
    viewModel: BillCaptureViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val cameraImageUri = remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        if (success) {
            cameraImageUri.value?.let { uri ->
                val bitmap = loadBitmapFromUri(context, uri)
                if (bitmap != null) {
                    viewModel.processImage(bitmap, uri.toString())
                }
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            val uri = createTempImageUri(context)
            cameraImageUri.value = uri
            cameraLauncher.launch(uri)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            val bitmap = loadBitmapFromUri(context, uri)
            if (bitmap != null) {
                viewModel.processImage(bitmap, uri.toString())
            }
        }
    }

    LaunchedEffect(uiState.navigateToReview) {
        if (uiState.navigateToReview) {
            viewModel.onNavigated()
            onNavigateToReview(viewModel.groupId)
        }
    }

    BillCaptureScreen(
        isLoading = uiState.isLoading,
        onCapture = {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        },
        onPickFromGallery = {
            galleryLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
        },
        onManualEntry = { onManualEntry(viewModel.groupId) },
    )
}

private fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source).copy(Bitmap.Config.ARGB_8888, true)
        } else {
            @Suppress("DEPRECATION")
            android.provider.MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    } catch (_: Exception) {
        null
    }
}

private fun createTempImageUri(context: Context): Uri {
    val file = File.createTempFile("bill_capture_", ".jpg", context.cacheDir)
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file,
    )
}

@Composable
fun BillCaptureScreen(
    isLoading: Boolean = false,
    onCapture: () -> Unit = {},
    onPickFromGallery: () -> Unit = {},
    onManualEntry: () -> Unit = {},
    cameraPreview: @Composable (Modifier) -> Unit = { modifier ->
        // Default placeholder when no real camera preview is provided
        CameraPreviewPlaceholder(modifier)
    },
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Camera preview area fills the screen
        cameraPreview(Modifier.fillMaxSize())

        // Loading overlay
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(48.dp),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Processing receipt...",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }

        // Bottom capture bar
        BottomCaptureBar(
            onCapture = onCapture,
            onGallery = onPickFromGallery,
            onManual = onManualEntry,
            isLoading = isLoading,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun CameraPreviewPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(Color.DarkGray),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Filled.CameraAlt,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.size(64.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Camera Preview",
                color = Color.White.copy(alpha = 0.5f),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun BottomCaptureBar(
    onCapture: () -> Unit,
    onGallery: () -> Unit,
    onManual: () -> Unit,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(vertical = 16.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Manual entry button
        TextButton(
            onClick = onManual,
            enabled = !isLoading,
        ) {
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Enter manually",
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Capture controls row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Gallery button
            IconButton(
                onClick = onGallery,
                enabled = !isLoading,
            ) {
                Icon(
                    imageVector = Icons.Filled.PhotoLibrary,
                    contentDescription = "Pick from gallery",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp),
                )
            }

            // Capture button (large circle)
            FilledIconButton(
                onClick = onCapture,
                enabled = !isLoading,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = Color.White,
                    contentColor = Color.DarkGray,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.CameraAlt,
                    contentDescription = "Capture bill photo",
                    modifier = Modifier.size(36.dp),
                )
            }

            // Spacer to balance the row (same width as gallery button)
            Spacer(modifier = Modifier.size(32.dp))
        }
    }
}

// ===== PREVIEWS =====

@Preview(
    name = "Light",
    showBackground = true,
    showSystemUi = true,
)
@Composable
private fun BillCaptureScreenPreviewLight() {
    MyApplicationTheme(darkTheme = false) {
        BillCaptureScreen()
    }
}

@Preview(
    name = "Dark",
    showBackground = true,
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun BillCaptureScreenPreviewDark() {
    MyApplicationTheme(darkTheme = true) {
        BillCaptureScreen()
    }
}

@Preview(
    name = "FontScale 1.5",
    showBackground = true,
    showSystemUi = true,
    fontScale = 1.5f,
)
@Composable
private fun BillCaptureScreenPreviewLargeFont() {
    MyApplicationTheme {
        BillCaptureScreen()
    }
}

@Preview(
    name = "Loading State",
    showBackground = true,
    showSystemUi = true,
)
@Composable
private fun BillCaptureScreenPreviewLoading() {
    MyApplicationTheme {
        BillCaptureScreen(isLoading = true)
    }
}
