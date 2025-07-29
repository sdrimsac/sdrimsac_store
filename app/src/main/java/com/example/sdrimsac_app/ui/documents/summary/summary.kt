package com.example.sdrimsac_app.ui.documents.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.sdrimsac_app.ui.components.AppHeader
import com.example.sdrimsac_app.ui.components.UnderConstructionScreen

@Composable
fun SummaryScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {
        AppHeader(
            title = "Resumen Sunat",
            icon = Icons.Default.Assignment,
            navController = navController
        )
        UnderConstructionScreen(
            navController = navController,
            description = "Este módulo permitirá visualizar el resumen de documentos enviados a SUNAT y su estado de procesamiento. Esta funcionalidad estará disponible próximamente."
        )
    }
}