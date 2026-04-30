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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sagyndyk.pdfreader.model.OpenedPdf
import com.sagyndyk.pdfreader.ui.screens.HomeScreen
import com.sagyndyk.pdfreader.ui.screens.ReaderScreen
import com.sagyndyk.pdfreader.ui.screens.SplashScreen

private const val HOME_ROUTE = "home"
private const val READER_ROUTE = "reader"

@Composable
fun PdfReaderApp(
    initialOpenedPdf: OpenedPdf?,
    resolveDisplayName: (Uri) -> String,
    onPdfPicked: (Uri) -> Unit,
) {
    val navController = rememberNavController()
    var showSplash by remember { mutableStateOf(true) }
    var selectedPdf by remember { mutableStateOf(initialOpenedPdf) }

    LaunchedEffect(Unit) {
        delay(3000)
        showSplash = false
    }

    if (showSplash) {
        SplashScreen()
        return
    }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            onPdfPicked(uri)
            selectedPdf = OpenedPdf(
                uri = uri.toString(),
                title = resolveDisplayName(uri),
            )
            navController.navigate(READER_ROUTE)
        }
    }

    LaunchedEffect(initialOpenedPdf) {
        if (initialOpenedPdf != null) {
            selectedPdf = initialOpenedPdf
            navController.navigate(READER_ROUTE)
        }
    }

    NavHost(
        navController = navController,
        startDestination = HOME_ROUTE,
    ) {
        composable(HOME_ROUTE) {
            HomeScreen(
                onOpenPdfClick = { pickerLauncher.launch(arrayOf("application/pdf")) },
            )
        }

        composable(READER_ROUTE) {
            ReaderScreen(
                openedPdf = selectedPdf,
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}
