package com.example.sdrimsac_app.ui.documents.credit_debit_note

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
fun CreditDebitNoteScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {
        AppHeader(
            title = "Nota de Credito/Debito",
            icon = ImageVector.vectorResource(id = R.drawable.credits),
            navController = navController
        )

        UnderConstructionScreen(
            navController = navController,
            description = "Este módulo permitirá generar y gestionar notas de crédito y débito para modificar comprobantes de pago ya emitidos. Esta funcionalidad estará disponible próximamente."
        )
    }
}