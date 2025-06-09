package com.example.sdrimsac_app.ui.home

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.sdrimsac_app.ui.items.CustomHeader
import com.example.sdrimsac_app.ui.items.DrawerMenu
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.DrawerValue


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    DrawerMenu(
        drawerState = drawerState,
        onItemSelected = { destination ->
            when (destination) {
                "home" -> navController.navigate("home")
                "profile" -> navController.navigate("profile")
                "history" -> navController.navigate("history")
                "settings" -> navController.navigate("settings")
                "logout" -> navController.navigate("loginScreen")
            }
        }
    ) {
        Scaffold(
            topBar = {
                CustomHeader(
                    title = "Inicio",
                    onMenuClick = {
                        scope.launch {
                            if (drawerState.isClosed) drawerState.open() else drawerState.close()
                        }
                    }
                )
            }
        ) { innerPadding ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Bienvenido a la aplicación de SDRIMSAC",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Contenido principal de la pantalla de inicio...",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    // Aquí iría el resto del contenido de tu pantalla de inicio
                }
            }
        }
    }
}