package com.example.sdrimsac_app.ui.credits

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.sdrimsac_app.ui.components.AppHeader
import com.example.sdrimsac_app.ui.components.UnderConstructionScreen

@Composable
fun CreditsScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {
        AppHeader(
            title = "Credito",
            icon = Icons.Default.CreditCard,
            navController = navController
        )
        UnderConstructionScreen(
            navController = navController,
            description = "El módulo de créditos permitirá gestionar solicitudes de préstamos, evaluación crediticia y seguimiento de pagos. Esta funcionalidad estará disponible próximamente."
        )
    }
}