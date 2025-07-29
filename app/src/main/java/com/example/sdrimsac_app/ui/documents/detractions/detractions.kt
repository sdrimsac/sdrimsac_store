package com.example.sdrimsac_app.ui.documents.detractions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.navigation.NavController
import com.example.sdrimsac_app.R
import com.example.sdrimsac_app.ui.components.AppHeader
import com.example.sdrimsac_app.ui.components.UnderConstructionScreen

@Composable
fun DetractionsScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {
        AppHeader(
            title = "Detracciones",
            icon = ImageVector.vectorResource(id = R.drawable.detractions),
            navController = navController
        )
        UnderConstructionScreen(
            navController = navController,
            description = "El módulo de detracciones permitirá gestionar y calcular las detracciones tributarias según las normas de SUNAT. Esta funcionalidad estará disponible próximamente."
        )
    }
}