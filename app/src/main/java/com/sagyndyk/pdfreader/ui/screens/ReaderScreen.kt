package com.sagyndyk.pdfreader.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sagyndyk.pdfreader.model.OpenedPdf
import com.sagyndyk.pdfreader.ui.pdf.PdfDocumentLoadState
import com.sagyndyk.pdfreader.ui.pdf.PdfDocumentRenderer
import com.sagyndyk.pdfreader.ui.pdf.rememberPdfDocumentLoadState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ReaderScreen(
    openedPdf: OpenedPdf?,
    onOpenNewPdf: () -> Unit,
) {
    val context = LocalContext.current
    val documentState by rememberPdfDocumentLoadState(
        context = context,
        uriString = openedPdf?.uri,
    )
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
                    subtitle = "Нажмите кнопку ниже и выберите PDF-файл.",
                    footer = "",
                )
            }

            PdfDocumentLoadState.Loading -> {
                ReaderPlaceholder(
                    title = "Загружаем PDF",
                    subtitle = "Подготавливаем страницы...",
                    footer = "",
                    loading = true,
                )
            }

            is PdfDocumentLoadState.Error -> {
                ReaderPlaceholder(
                    title = "Ошибка открытия",
                    subtitle = state.message,
                    footer = "Попробуйте другой файл.",
                )
            }

            is PdfDocumentLoadState.Ready -> {
                val pageCount = state.renderer.pageCount
                val listState = rememberLazyListState()

                // Derive current page from scroll position — no unnecessary recompositions
                val currentPage by remember {
                    derivedStateOf { listState.firstVisibleItemIndex }
                }

                // ── Scrollable list of PDF pages ──────────────────────────────
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    contentPadding = PaddingValues(
                        top = 80.dp,   // space for top bar
                        bottom = 72.dp // space for page indicator
                    ),
                ) {
                    items(
                        count = pageCount,
                        key = { pageIndex -> pageIndex },
                    ) { pageIndex ->
                        PdfPageItem(
                            renderer = state.renderer,
                            pageIndex = pageIndex,
                            onTap = { chromeVisible = !chromeVisible },
                        )
                    }
                }

                // ── Top bar ───────────────────────────────────────────────────
                AnimatedVisibility(
                    visible = chromeVisible,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    ReaderTopBar(
                        title = openedPdf?.title ?: "PDF",
                        currentPage = currentPage + 1,
                        pageCount = pageCount,
                        onOpenNewPdf = onOpenNewPdf,
                    )
                }

                // ── Page indicator (always visible at bottom) ─────────────────
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 18.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xCC101420),
                    ) {
                        Text(
                            text = "${currentPage + 1}  /  $pageCount",
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFD8D4FF),
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

// ── Single PDF page with pinch-to-zoom ───────────────────────────────────────

@Composable
private fun PdfPageItem(
    renderer: PdfDocumentRenderer,
    pageIndex: Int,
    onTap: () -> Unit,
) {
    var scale by remember { mutableFloatStateOf(1f) }
    val animatedScale by animateFloatAsState(targetValue = scale, label = "pageScale")
    var offsetX by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTap),
    ) {
        val density = LocalDensity.current
        val targetWidthPx = with(density) { maxWidth.roundToPx() }
        val viewportWidthPx = with(density) { maxWidth.toPx() }

        val imageBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(
            initialValue = null,
            key1 = renderer,
            key2 = pageIndex,
            key3 = targetWidthPx,
        ) {
            value = withContext(Dispatchers.IO) {
                renderer.renderPageAsync(pageIndex, targetWidthPx)
            }
        }

        val bitmap = imageBitmap
        if (bitmap == null) {
            // Placeholder keeps A4 aspect ratio while page renders
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f / 1.414f)
                    .background(Color(0xFF12151F)),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    color = Color(0xFFC8BEFF),
                    modifier = Modifier.size(28.dp),
                    strokeWidth = 2.dp,
                )
            }
        } else {
            val maxOffsetX = ((bitmap.width.toFloat() * animatedScale - viewportWidthPx) / 2f)
                .coerceAtLeast(0f)

            val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
                val nextScale = (scale * zoomChange).coerceIn(1f, 5f)
                scale = nextScale

                // Only allow horizontal pan when zoomed in (vertical = LazyColumn scroll)
                offsetX = if (nextScale > 1.02f) {
                    (offsetX + panChange.x).coerceIn(-maxOffsetX, maxOffsetX)
                } else {
                    0f
                }
            }

            Image(
                bitmap = bitmap,
                contentDescription = "Страница ${pageIndex + 1}",
                contentScale = ContentScale.FitWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = animatedScale
                        scaleY = animatedScale
                        translationX = if (animatedScale <= 1.02f) 0f else offsetX
                    }
                    .transformable(transformableState),
            )
        }
    }
}

// ── Top bar ───────────────────────────────────────────────────────────────────

@Composable
private fun ReaderTopBar(
    title: String,
    currentPage: Int,
    pageCount: Int,
    onOpenNewPdf: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = Color(0xCC131826),
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Open new PDF button
            Surface(
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                color = Color(0xFF242B3F),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(onClick = onOpenNewPdf),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "☰",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                }
            }

            // File name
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
                    color = Color(0xFFB5BDD8),
                )
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF242B3F),
            ) {
                Text(
                    text = "PDF",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFD5CFFF),
                )
            }
        }
    }
}

// ── Placeholder states ────────────────────────────────────────────────────────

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
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFB7C0D9),
                    )
                }
                if (footer.isNotBlank()) {
                    Text(
                        text = footer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFD8D0FF),
                    )
                }
            }
        }
    }
}
