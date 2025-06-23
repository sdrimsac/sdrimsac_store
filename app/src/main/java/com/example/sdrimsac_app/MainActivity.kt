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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.sdrimsac_app.ui.theme.Sdrimsac_appTheme
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.sdrimsac_app.interfaces.RetrofitInstance
import com.example.sdrimsac_app.ui.home.HomeScreen
import com.example.sdrimsac_app.ui.login.LoginScreen
import kotlinx.coroutines.launch
import androidx.core.content.edit
import com.example.sdrimsac_app.ui.cash.CajaScreen
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.Error
import com.example.sdrimsac_app.ui.accounting.AcountingScreen
import com.example.sdrimsac_app.ui.cash.box.BoxesScreen
import com.example.sdrimsac_app.ui.configurations.ConfigurationScreen
import com.example.sdrimsac_app.ui.credits.CreditsScreen
import com.example.sdrimsac_app.ui.dispatches.DispatchesScreen
import com.example.sdrimsac_app.ui.documents.DocumentsScreen
import com.example.sdrimsac_app.ui.invoice.InvoiceScreen
import com.example.sdrimsac_app.ui.items.ItemsScreen
import com.example.sdrimsac_app.ui.items.product.CreateProductScreen
import com.example.sdrimsac_app.ui.items.product.ListProductScreen
import com.example.sdrimsac_app.ui.maintenance.MaintencesScreen
import com.example.sdrimsac_app.ui.maintenance.persons.PersonsScreen
import com.example.sdrimsac_app.ui.maintenance.sellers.SellerScreen
import com.example.sdrimsac_app.ui.purchases.PurchasesScreen
import com.example.sdrimsac_app.ui.qotations.QotationsScreen
import com.example.sdrimsac_app.ui.reports.ReportsScreen
import androidx.compose.runtime.LaunchedEffect
import com.example.sdrimsac_app.ui.maintenance.brands.brandsScreen
import com.example.sdrimsac_app.ui.maintenance.categories.CategoryScreen
import com.example.sdrimsac_app.ui.maintenance.unit_types.unitsScreen
import com.example.sdrimsac_app.ui.maintenance.supliers.SuplierScreen
import kotlinx.coroutines.delay


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Sdrimsac_appTheme {

                MaterialTheme(
                    colorScheme = MaterialTheme.colorScheme.copy(
                        primary = Color(0xFF073f68),
                        secondary = Color(0xFF4CAF50),
                        background = Color(0xFFe5edf5),
                        surface = Color(0xFFFFFFFF),
                        onPrimary = Color.White,
                        onSecondary = Color.White,
                        onBackground = Color(0xFF333333),
                        onSurface = Color(0xFF073f68)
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
                            composable( "persons") {
                                PersonsScreen(navController = navController)
                            }
                            composable("boxes") {
                                BoxesScreen(navController = navController)
                            }
                            composable("listProduct") {
                                ListProductScreen(navController = navController)
                            }
                            composable("createProduct") {
                                CreateProductScreen(navController = navController, token = String())
                            }
                            //composable("sellers"){
                            //    SellerScreen(navController = navController)
                            //}
                            composable("supliers"){
                                SellerScreen (navController = navController)
                            }
                            composable("brands"){
                                brandsScreen(navController = navController)
                            }
                            composable("categories"){
                                CategoryScreen(navController = navController)
                            }
                            composable("units"){
                                unitsScreen(navController = navController)
                            }
                            composable("supliers") {
                                SuplierScreen(navController = navController)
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
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    val resultado = remember { mutableStateOf<String?>(null) }

    val showSuccessDialog = remember { mutableStateOf(false) }
    val showErrorDialog = remember { mutableStateOf(false) }
    val errorMessage = remember { mutableStateOf("") }

    // Estado para controlar la carga
    val isLoading = remember { mutableStateOf(false) }

    LaunchedEffect(showSuccessDialog.value) {
        if (showSuccessDialog.value) {
            delay(2000)
            showSuccessDialog.value = false
            navController.navigate("loginScreen")
        }
    }

    LaunchedEffect(showErrorDialog.value) {
        if (showErrorDialog.value) {
            delay(2000)
            showErrorDialog.value = false
        }
    }

    // Diálogo de éxito
    if (showSuccessDialog.value) {
        AlertDialog(
            containerColor = MaterialTheme.colorScheme.background,
            onDismissRequest = { /* No permitir cierre manual */ },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Éxito", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            },
            text = {
                Column {
                    Text("Subdominio verificado correctamente.", fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Redirigiendo...", fontSize = 14.sp, color = Color.Gray)
                }
            },
            confirmButton = { }, // Sin botón de confirmación
            dismissButton = { }, // Sin botón de cancelar
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Diálogo de error
    if (showErrorDialog.value) {
        AlertDialog(
            onDismissRequest = { /* No permitir cierre manual */ },
            containerColor = MaterialTheme.colorScheme.background, // Cambia el fondo del contenedor
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = null,
                        tint = Color(0xFFF44336),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Error", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            },
            text = {
                Text(errorMessage.value, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
            },
            confirmButton = { }, // Sin botón de confirmación
            dismissButton = { }, // Sin botón de cancelar
            shape = RoundedCornerShape(16.dp)
        )
    }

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

        // Campo personalizado con sufijo visible
        Surface(
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
                width = 1.dp,
                color = if (textState.value.isEmpty())
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                else
                    MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .padding(horizontal = 16.dp)
            ) {
                BasicTextField(
                    value = textState.value,
                    onValueChange = { textState.value = it },
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 16.sp
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    decorationBox = { innerTextField ->
                        if (textState.value.isEmpty()) {
                            Text(
                                "Ingrese su dominio",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                fontSize = 16.sp
                            )
                        }
                        innerTextField()
                    }
                )
                Text(
                    text = ".sdrclientes.site",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {

                if (textState.value.isEmpty()) {
                    errorMessage.value = "Por favor ingrese un dominio"
                    showErrorDialog.value = true
                    return@Button
                }

                Log.d("BOTON", "Botón presionado")
                isLoading.value = true

                scope.launch {
                    val fqdn = textState.value + ".sdrclientes.site"
                    Log.d("API", "Lanzando request con fqdn: $fqdn")

                    try {
                        val response = RetrofitInstance.api.verificarSubdominio(fqdn)

                        Log.d("API", "Response: ${response.code()}")


                        if (response.isSuccessful && response.body() != null) {
                            val hostname = response.body()!!.fqdn
                            Log.d("API", "Subdominio encontrado: $hostname")
                            resultado.value = "¡Subdominio existe!"
                            saveDomain(contexto, hostname)
                            showSuccessDialog.value = true
                        } else {
                            // Manejo específico de códigos de error
                            errorMessage.value = when (response.code()) {
                                404 -> "Subdominio no encontrado"
                                400 -> "Solicitud incorrecta"
                                500 -> "Error en el servidor"
                                else -> "Error desconocido (${response.code()})"
                            }
                            showErrorDialog.value = true
                            resultado.value = "Subdominio no encontrado"
                            Log.d("API", "Respuesta no exitosa: ${response.errorBody()?.string()}")
                        }
                    } catch (e: Exception) {
                        errorMessage.value = "Error de conexión. Intente nuevamente"
                        showErrorDialog.value = true
                        resultado.value = "Error de conexión: ${e.message}"
                        Log.e("API", "Excepción lanzada", e)
                    } finally {
                        isLoading.value = false
                    }
                }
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
            ),
            enabled = !isLoading.value
        ) {
            if (isLoading.value) {
                // Indicador de carga
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(24.dp)
                )
            } else {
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


fun getRetrofitInstance(context: Context): Retrofit {
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val fqdn = prefs.getString("fqdn", null)
    val baseUrl = if (fqdn != null) "https://$fqdn/api/" else "https://sdrclientes.site/api/"
    return Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}

fun saveDomain(context: Context, fqdn: String) {
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    prefs.edit { putString("fqdn", fqdn) }
}

fun getSavedFqdn(context: Context): String? {
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    return prefs.getString("fqdn", null)
}