package com.example.sdrimsac_app.ui.accounting

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import com.example.sdrimsac_app.ui.components.UnderConstructionScreen
import com.example.sdrimsac_app.ui.components.AppHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcountingScreen(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {

        AppHeader(
            title = "Contabilidad",
            icon = Icons.Default.Calculate,
            navController = navController
        )

        UnderConstructionScreen(
            navController = navController,
            description = "El módulo de contabilidad permitirá generar reportes financieros y exportar datos contables. Esta funcionalidad estará disponible próximamente."
        )
    }
}

