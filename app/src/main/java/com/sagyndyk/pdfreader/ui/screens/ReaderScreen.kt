package com.sagyndyk.pdfreader.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sagyndyk.pdfreader.model.OpenedPdf
import com.sagyndyk.pdfreader.ui.pdf.PdfDocumentLoadState
import com.sagyndyk.pdfreader.ui.pdf.rememberPdfDocumentLoadState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ReaderScreen(
    openedPdf: OpenedPdf?,
    onNavigateBack: () -> Unit,
) {
    val context = LocalContext.current
    val documentState by rememberPdfDocumentLoadState(
        context = context,
        uriString = openedPdf?.uri,
    )
    var currentPage by remember(openedPdf?.uri) { mutableIntStateOf(0) }
    var chromeVisible by remember(openedPdf?.uri) { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090B11)),
    ) {
        when (val state = documentState) {
            PdfDocumentLoadState.Empty -> {
                ReaderPlaceholder(
                    title = "Откройте документ",
                    subtitle = "Выберите PDF на главном экране, и он откроется почти на весь экран.",
                    footer = "Используйте кнопки + и − для масштабирования.",
                )
            }

            PdfDocumentLoadState.Loading -> {
                ReaderPlaceholder(
                    title = "Загружаем PDF",
                    subtitle = "Подготавливаем документ и первую страницу для комфортного чтения.",
                    footer = "Это обычно занимает всего пару секунд.",
                    loading = true,
                )
            }

            is PdfDocumentLoadState.Error -> {
                ReaderPlaceholder(
                    title = "Не удалось открыть PDF",
                    subtitle = state.message,
                    footer = "Вернитесь назад и попробуйте другой документ.",
                )
            }

            is PdfDocumentLoadState.Ready -> {
                val pageCount = state.renderer.pageCount
                if (currentPage > pageCount - 1) {
                    currentPage = (pageCount - 1).coerceAtLeast(0)
                }

                // zoom state lives here so bottom bar can modify it
                var scale by remember(currentPage) { mutableFloatStateOf(1f) }
                var offset by remember(currentPage) { mutableStateOf(Offset.Zero) }

                PdfPageViewer(
                    renderer = state.renderer,
                    pageIndex = currentPage,
                    scale = scale,
                    offset = offset,
                    onOffsetChange = { offset = it },
                    onToggleChrome = { chromeVisible = !chromeVisible },
                )

                AnimatedVisibility(
                    visible = chromeVisible,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    ReaderTopBar(
                        title = openedPdf?.title ?: "Reader",
                        currentPage = currentPage + 1,
                        pageCount = pageCount,
                        onNavigateBack = onNavigateBack,
                    )
                }

                AnimatedVisibility(
                    visible = chromeVisible,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                ) {
                    ReaderBottomBar(
                        currentPage = currentPage,
                        pageCount = pageCount,
                        scale = scale,
                        onPrevious = { currentPage -= 1 },
                        onNext = { currentPage += 1 },
                        onZoomIn = {
                            scale = (scale + 0.5f).coerceAtMost(5f)
                        },
                        onZoomOut = {
                            scale = (scale - 0.5f).coerceAtLeast(1f)
                            if (scale <= 1f) offset = Offset.Zero
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ReaderTopBar(
    title: String,
    currentPage: Int,
    pageCount: Int,
    onNavigateBack: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = Color(0xCC141826),
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                color = Color(0xFF262C3F),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(onClick = onNavigateBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "←",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Страница $currentPage из $pageCount",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB9C2E1),
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF262C3F),
            ) {
                Text(
                    text = "PDF",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFD9D3FF),
                )
            }
        }
    }
}

@Composable
private fun ReaderBottomBar(
    currentPage: Int,
    pageCount: Int,
    scale: Float,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xD9151926),
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Previous page
            Button(
                onClick = onPrevious,
                enabled = currentPage > 0,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF262C3F),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF1C2130),
                    disabledContentColor = Color(0xFF6D7488),
                ),
            ) {
                Text(text = "←")
            }

            // Page counter
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF10131C),
            ) {
                Text(
                    text = "${currentPage + 1} / $pageCount",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFD7DDF2),
                )
            }

            // Next page
            Button(
                onClick = onNext,
                enabled = currentPage < pageCount - 1,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6C5CFF),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF353950),
                    disabledContentColor = Color(0xFF858CA1),
                ),
            ) {
                Text(text = "→")
            }

            // Zoom out
            Button(
                onClick = onZoomOut,
                enabled = scale > 1f,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF262C3F),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF1C2130),
                    disabledContentColor = Color(0xFF6D7488),
                ),
            ) {
                Text(text = "−")
            }

            // Zoom in
            Button(
                onClick = onZoomIn,
                enabled = scale < 5f,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF262C3F),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF1C2130),
                    disabledContentColor = Color(0xFF6D7488),
                ),
            ) {
                Text(text = "+")
            }
        }
    }
}

@Composable
private fun ReaderPlaceholder(
    title: String,
    subtitle: String,
    footer: String,
    loading: Boolean = false,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090B11))
            .padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = Color(0xFF131722),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (loading) {
                    CircularProgressIndicator(color = Color(0xFFC8BEFF))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFB7C0D9),
                )
                Text(
                    text = footer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD8D0FF),
                )
            }
        }
    }
}

@Composable
private fun PdfPageViewer(
    renderer: com.sagyndyk.pdfreader.ui.pdf.PdfDocumentRenderer,
    pageIndex: Int,
    scale: Float,
    offset: Offset,
    onOffsetChange: (Offset) -> Unit,
    onToggleChrome: () -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
    ) {
        val density = LocalDensity.current
        val targetWidthPx = with(density) { (maxWidth - 20.dp).roundToPx() }
        val viewportWidthPx = with(density) { maxWidth.roundToPx().toFloat() }
        val viewportHeightPx = with(density) { maxHeight.roundToPx().toFloat() }

        val imageState by produceState<androidx.compose.ui.graphics.ImageBitmap?>(
            initialValue = null,
            key1 = renderer,
            key2 = pageIndex,
            key3 = targetWidthPx,
        ) {
            value = withContext(Dispatchers.Default) {
                renderer.renderPage(
                    pageIndex = pageIndex,
                    targetWidthPx = targetWidthPx,
                )
            }
        }

        val imageBitmap = imageState
        val baseImageWidthPx = imageBitmap?.width?.toFloat() ?: 0f
        val baseImageHeightPx = imageBitmap?.height?.toFloat() ?: 0f
        val fitScale = if (baseImageWidthPx == 0f || baseImageHeightPx == 0f) {
            1f
        } else {
            minOf(viewportWidthPx / baseImageWidthPx, viewportHeightPx / baseImageHeightPx)
        }
        val displayedWidth = baseImageWidthPx * fitScale * scale
        val displayedHeight = baseImageHeightPx * fitScale * scale
        val maxTranslationX = ((displayedWidth - viewportWidthPx) / 2f).coerceAtLeast(0f)
        val maxTranslationY = ((displayedHeight - viewportHeightPx) / 2f).coerceAtLeast(0f)

        Box(
            modifier = Modifier
                .fillMaxSize()
                // Single-finger drag to pan (only works when zoomed in)
                .pointerInput(scale, maxTranslationX, maxTranslationY) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        if (scale > 1.02f) {
                            val next = offset + dragAmount
                            onOffsetChange(
                                Offset(
                                    x = next.x.coerceIn(-maxTranslationX, maxTranslationX),
                                    y = next.y.coerceIn(-maxTranslationY, maxTranslationY),
                                )
                            )
                        }
                    }
                }
                .clickable(onClick = onToggleChrome),
            contentAlignment = Alignment.Center,
        ) {
            if (imageBitmap == null) {
                CircularProgressIndicator(color = Color(0xFFC8BEFF))
            } else {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 14.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = if (scale <= 1.02f) 0f else offset.x
                            translationY = if (scale <= 1.02f) 0f else offset.y
                        },
                )
            }
        }
    }
}
