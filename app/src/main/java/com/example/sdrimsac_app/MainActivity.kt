package com.example.sdrimsac_app

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.sdrimsac_app.ui.theme.Sdrimsac_appTheme
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.sdrimsac_app.ui.accounting.AcountingScreen
import com.example.sdrimsac_app.ui.cash.CajaScreen
import com.example.sdrimsac_app.ui.configurations.ConfigurationScreen
import com.example.sdrimsac_app.ui.credits.CreditsScreen
import com.example.sdrimsac_app.ui.dispatches.DispatchesScreen
import com.example.sdrimsac_app.ui.documents.DocumentsScreen
import com.example.sdrimsac_app.ui.home.HomeScreen
import com.example.sdrimsac_app.ui.invoice.InvoiceScreen
import com.example.sdrimsac_app.ui.items.ItemsScreen
import com.example.sdrimsac_app.ui.login.LoginScreen
import com.example.sdrimsac_app.ui.maintenance.MaintencesScreen
import com.example.sdrimsac_app.ui.purchases.PurchasesScreen
import com.example.sdrimsac_app.ui.qotations.QotationsScreen
import com.example.sdrimsac_app.ui.reports.ReportsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Sdrimsac_appTheme {
                // Personalización del tema con nuestra paleta de colores
                MaterialTheme(
                    colorScheme = MaterialTheme.colorScheme.copy(
                        primary = Color(0xFF073f68),        // Color principal
                        secondary = Color(0xFF4CAF50),      // Color secundario (verde)
                        background = Color(0xFFe5edf5),     // Fondo claro azulado
                        surface = Color(0xFFFFFFFF),        // Superficies blancas
                        onPrimary = Color.White,            // Texto sobre color primario
                        onSecondary = Color.White,          // Texto sobre color secundario
                        onBackground = Color(0xFF333333),   // Texto principal
                        onSurface = Color(0xFF073f68)       // Texto en superficies
                    )
                ) {
                    val navController = rememberNavController()

                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = "mainScreen",
                            modifier = Modifier
                                .padding(innerPadding)
                                .background(MaterialTheme.colorScheme.background)
                        ) {
                            composable("mainScreen") {
                                MainScreen(navController = navController)
                            }
                            composable("loginScreen") {
                                LoginScreen(navController = navController)
                            }
                            composable("homeScreen") {
                                HomeScreen(navController = navController)
                            }
                            composable("cashes") {
                                CajaScreen(navController = navController)
                            }
                            composable("maintences") {
                                MaintencesScreen(navController = navController)
                            }
                            composable("acountings") {
                            AcountingScreen(navController = navController)
                            }
                            composable( "configurations") {
                                ConfigurationScreen(navController = navController)
                            }
                            composable("credits") {
                                CreditsScreen(navController = navController)
                            }
                            composable("dispatches"){
                                DispatchesScreen(navController = navController)
                            }
                            composable("documents") {
                                DocumentsScreen(navController = navController)
                            }
                            composable("invoices") {
                                InvoiceScreen(navController = navController)
                            }
                            composable("items") {
                                ItemsScreen(navController = navController)
                            }
                            composable("purchases"){
                                PurchasesScreen(navController = navController)
                            }
                            composable("qotations"){
                                QotationsScreen(navController = navController)
                            }
                            composable("reports"){
                                ReportsScreen(navController = navController)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(modifier: Modifier = Modifier, navController: NavController) {
    val textState = remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Título
        Text(
            text = "Verificador",
            style = TextStyle(
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Campo de texto
        OutlinedTextField(
            value = textState.value,
            onValueChange = { textState.value = it },
            label = {
                Text(
                    "Ingrese su dominio",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            },
            textStyle = TextStyle(
                color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedLabelColor = MaterialTheme.colorScheme.primary
            ),
            suffix = {
                Text(
                    text = ".sdrimsac.site",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    style = TextStyle(
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp
                    )
                )
            }
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Botón con diseño mejorado
        Button(
            onClick = {
                navController.navigate("loginScreen") // Navegar a la pantalla de verificación
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 8.dp,
                pressedElevation = 4.dp
            ),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                "VERIFICAR AHORA",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    Sdrimsac_appTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val navController = rememberNavController()
            MainScreen(navController = navController)
        }
    }
}