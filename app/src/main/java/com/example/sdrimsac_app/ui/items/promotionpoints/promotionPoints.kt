package com.example.sdrimsac_app.ui.items.promotionpoints

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.sdrimsac_app.ui.components.AppHeader

@Composable
fun PromotionPointsScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {
        AppHeader(
            title = "Puntos de Promoción",
            navController = navController,
            icon = Icons.Default.BrightnessAuto,
        )
    }
}