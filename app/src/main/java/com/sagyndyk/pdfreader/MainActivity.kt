package com.sagyndyk.pdfreader

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.sagyndyk.pdfreader.logging.AppLogger
import com.sagyndyk.pdfreader.model.OpenedPdf
import com.sagyndyk.pdfreader.navigation.PdfReaderApp
import com.sagyndyk.pdfreader.ui.theme.PdfReaderTheme

class MainActivity : ComponentActivity() {
    private var externalOpenedPdf by mutableStateOf<OpenedPdf?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        externalOpenedPdf = intent.toOpenedPdf()
        AppLogger.log("MainActivity", "onCreate action=${intent.action} data=${intent.data}")
        enableEdgeToEdge()
        setContent {
            PdfReaderTheme {
                PdfReaderApp(
                    initialOpenedPdf = externalOpenedPdf,
                    resolveDisplayName = ::resolveDisplayName,
                    onPdfPicked = ::persistReadPermission,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        externalOpenedPdf = intent.toOpenedPdf()
        AppLogger.log("MainActivity", "onNewIntent action=${intent.action} data=${intent.data}")
    }

    private fun resolveDisplayName(uri: Uri): String {
        AppLogger.log("MainActivity", "Resolving display name for uri=$uri")
        contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0 && cursor.moveToFirst()) {
                    return cursor.getString(nameIndex)
                }
            }

        return uri.lastPathSegment?.substringAfterLast('/') ?: "PDF document"
    }

    private fun persistReadPermission(uri: Uri) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        runCatching {
            contentResolver.takePersistableUriPermission(uri, flags)
            AppLogger.log("MainActivity", "Persisted uri permission for uri=$uri")
        }.onFailure {
            AppLogger.logError("MainActivity", "Failed to persist uri permission for uri=$uri", it)
        }
    }
}

private fun Intent?.toOpenedPdf(): OpenedPdf? {
    if (this?.action != Intent.ACTION_VIEW) {
        return null
    }

    val data = data ?: return null
    val isPdfMimeType = type == "application/pdf"
    val isPdfByExtension = data.toString().substringAfterLast('.', "").equals("pdf", ignoreCase = true)
    if (!isPdfMimeType && !isPdfByExtension) {
        AppLogger.log("MainActivity", "Ignored non-pdf intent type=$type data=$data")
        return null
    }

    AppLogger.log("MainActivity", "Accepted external pdf uri=$data")
    return OpenedPdf(
        uri = data.toString(),
        title = data.lastPathSegment?.substringAfterLast('/') ?: "Opened PDF",
    )
}
