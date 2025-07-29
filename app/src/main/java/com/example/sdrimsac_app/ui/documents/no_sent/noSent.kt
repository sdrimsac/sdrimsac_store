package com.example.sdrimsac_app.ui.documents.no_sent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.sdrimsac_app.ui.components.AppHeader
import com.example.sdrimsac_app.ui.components.UnderConstructionScreen

@Composable
fun NoSentScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {
        AppHeader(
            title = "No Enviados",
            icon = Icons.Default.Email,
            navController = navController
        )
        UnderConstructionScreen(
            navController = navController,
            description = "Este módulo mostrará los documentos electrónicos que aún no han sido enviados a SUNAT y permitirá reenviarlos. Esta funcionalidad estará disponible próximamente."
        )
    }
}