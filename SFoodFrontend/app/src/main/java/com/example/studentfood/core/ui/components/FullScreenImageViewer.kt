package com.example.studentfood.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.studentfood.R

/**
 * Màn hình xem ảnh toàn màn hình bằng Jetpack Compose (thay thế `ImageFullFragment` XML):
 * hỗ trợ phóng to/thu nhỏ 2 ngón, chạm đúp phóng to, và vuốt xuống để đóng khi đang ở tỉ lệ 1x.
 */
@Composable
fun FullScreenImageViewer(
    imageUrl: String?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var isLoading by remember { mutableStateOf(true) }

    val model: Any? = remember(imageUrl, context) {
        val raw = imageUrl?.trim().orEmpty()
        when {
            raw.isEmpty() -> null
            raw.startsWith("http://") ||
                raw.startsWith("https://") ||
                raw.startsWith("content://") ||
                raw.startsWith("file://") ||
                raw.startsWith("android.resource://") -> raw
            raw.toIntOrNull() != null -> raw.toInt()
            else -> {
                val resId = context.resources.getIdentifier(raw, "drawable", context.packageName)
                if (resId != 0) resId else raw
            }
        }
    }

    val backdropAlpha = (1f - (dragOffsetY / 700f)).coerceIn(0.2f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = backdropAlpha))
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        if (scale > 1.05f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2.5f
                        }
                    }
                )
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val nextScale = (scale * zoom).coerceIn(1f, 4f)
                    scale = nextScale
                    offset = if (nextScale > 1f) {
                        offset + pan
                    } else {
                        Offset.Zero
                    }
                }
            }
            .pointerInput(scale) {
                if (scale <= 1.01f) {
                    detectVerticalDragGestures(
                        onVerticalDrag = { _, dragAmount ->
                            val next = (dragOffsetY + dragAmount).coerceAtLeast(0f)
                            dragOffsetY = next
                        },
                        onDragEnd = {
                            if (dragOffsetY > 220f) {
                                onClose()
                            } else {
                                dragOffsetY = 0f
                            }
                        },
                        onDragCancel = { dragOffsetY = 0f }
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = model ?: R.drawable.ic_placeholder,
            contentDescription = "Xem ảnh toàn màn hình",
            placeholder = painterResource(R.drawable.ic_placeholder),
            error = painterResource(R.drawable.ic_placeholder),
            contentScale = ContentScale.Fit,
            onLoading = { isLoading = true },
            onSuccess = { isLoading = false },
            onError = { isLoading = false },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y + dragOffsetY
                }
        )

        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.size(36.dp)
            )
        }

        Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.55f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(16.dp)
                .size(42.dp)
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Đóng",
                    tint = Color.White
                )
            }
        }
    }
}
