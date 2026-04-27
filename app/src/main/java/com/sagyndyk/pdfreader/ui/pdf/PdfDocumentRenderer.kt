package com.sagyndyk.pdfreader.ui.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import com.sagyndyk.pdfreader.logging.AppLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed interface PdfDocumentLoadState {
    data object Empty : PdfDocumentLoadState
    data object Loading : PdfDocumentLoadState
    data class Ready(val renderer: PdfDocumentRenderer) : PdfDocumentLoadState
    data class Error(val message: String) : PdfDocumentLoadState
}

class PdfDocumentRenderer(
    private val fileDescriptor: ParcelFileDescriptor,
    private val pdfRenderer: PdfRenderer,
) {
    private val renderMutex = Mutex()

    val pageCount: Int
        get() = pdfRenderer.pageCount

    fun renderPage(pageIndex: Int, targetWidthPx: Int): ImageBitmap {
        pdfRenderer.openPage(pageIndex).use { page ->
            val safeWidth = targetWidthPx.coerceAtLeast(1)
            val safeHeight = ((safeWidth.toFloat() / page.width) * page.height)
                .toInt()
                .coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(safeWidth, safeHeight, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            return bitmap.asImageBitmap()
        }
    }

    suspend fun renderPageAsync(pageIndex: Int, targetWidthPx: Int): ImageBitmap =
        renderMutex.withLock { renderPage(pageIndex, targetWidthPx) }

    fun close() {
        pdfRenderer.close()
        fileDescriptor.close()
    }
}

@Composable
fun rememberPdfDocumentLoadState(
    context: Context,
    uriString: String?,
): State<PdfDocumentLoadState> {
    val state = produceState<PdfDocumentLoadState>(
        initialValue = if (uriString == null) PdfDocumentLoadState.Empty else PdfDocumentLoadState.Loading,
        key1 = context,
        key2 = uriString,
    ) {
        if (uriString == null) {
            value = PdfDocumentLoadState.Empty
            return@produceState
        }

        val uri = Uri.parse(uriString)
        AppLogger.log("PdfRenderer", "Opening document uri=$uri")
        val openedRenderer = runCatching {
            withContext(Dispatchers.IO) {
                val descriptor = context.contentResolver.openFileDescriptor(uri, "r")
                    ?: error("Не удалось открыть PDF-файл")
                val renderer = PdfRenderer(descriptor)
                PdfDocumentRenderer(
                    fileDescriptor = descriptor,
                    pdfRenderer = renderer,
                )
            }
        }

        val renderer = openedRenderer.getOrNull()
        if (renderer != null) {
            AppLogger.log("PdfRenderer", "Document opened uri=$uri pages=${renderer.pageCount}")
            value = PdfDocumentLoadState.Ready(renderer)
        } else {
            val throwable = openedRenderer.exceptionOrNull()
            AppLogger.logError("PdfRenderer", "Failed to open document uri=$uri", throwable)
            value = PdfDocumentLoadState.Error(
                throwable?.message ?: "Не удалось загрузить PDF-документ",
            )
        }
    }

    val activeRenderer = (state.value as? PdfDocumentLoadState.Ready)?.renderer
    DisposableEffect(activeRenderer) {
        onDispose { activeRenderer?.close() }
    }
    return state
}
