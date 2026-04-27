package com.sagyndyk.pdfreader.navigation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import com.sagyndyk.pdfreader.logging.AppLogger
import com.sagyndyk.pdfreader.model.OpenedPdf
import com.sagyndyk.pdfreader.ui.screens.HomeScreen
import com.sagyndyk.pdfreader.ui.screens.ReaderScreen
import com.sagyndyk.pdfreader.ui.screens.SplashScreen

@Composable
fun PdfReaderApp(
    initialOpenedPdf: OpenedPdf?,
    resolveDisplayName: (Uri) -> String,
    onPdfPicked: (Uri) -> Unit,
) {
    var showSplash by remember { mutableStateOf(true) }
    var selectedPdf by remember { mutableStateOf(initialOpenedPdf) }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            AppLogger.log("Picker", "PDF selected uri=$uri")
            onPdfPicked(uri)
            selectedPdf = OpenedPdf(
                uri = uri.toString(),
                title = resolveDisplayName(uri),
            )
        } else {
            AppLogger.log("Picker", "PDF picker cancelled")
        }
    }

    // After splash ends — auto-open file picker if no PDF was passed externally
    LaunchedEffect(Unit) {
        delay(3000)
        showSplash = false
        if (initialOpenedPdf == null) {
            pickerLauncher.launch(arrayOf("application/pdf"))
        }
    }

    // Handle external PDF intents (e.g. opened from file manager)
    LaunchedEffect(initialOpenedPdf) {
        if (initialOpenedPdf != null) {
            selectedPdf = initialOpenedPdf
        }
    }

    when {
        showSplash -> SplashScreen()

        selectedPdf == null -> HomeScreen(
            onOpenPdfClick = { pickerLauncher.launch(arrayOf("application/pdf")) },
        )

        else -> ReaderScreen(
            openedPdf = selectedPdf,
            onOpenNewPdf = { pickerLauncher.launch(arrayOf("application/pdf")) },
        )
    }
}
