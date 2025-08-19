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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.Error
import com.example.sdrimsac_app.ui.accounting.AcountingScreen
import com.example.sdrimsac_app.ui.credits.CreditsScreen
import com.example.sdrimsac_app.ui.dispatches.DispatchesScreen
import com.example.sdrimsac_app.ui.documents.DocumentsScreen
import com.example.sdrimsac_app.ui.invoice.InvoiceScreen
import com.example.sdrimsac_app.ui.items.ItemsScreen
import com.example.sdrimsac_app.ui.items.product.CreateProductScreen
import com.example.sdrimsac_app.ui.items.product.ListProductScreen
import com.example.sdrimsac_app.ui.maintenance.MaintencesScreen
import com.example.sdrimsac_app.ui.maintenance.persons.PersonsScreen
import com.example.sdrimsac_app.ui.purchases.PurchasesScreen
import com.example.sdrimsac_app.ui.qotations.QotationsScreen
import com.example.sdrimsac_app.ui.reports.ReportsScreen
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.sdrimsac_app.Printer.PrinterManager
import com.example.sdrimsac_app.Printer.PusherManager
import com.example.sdrimsac_app.ViewModel.CashViewModel
import com.example.sdrimsac_app.ViewModel.DispatchesViewModel
import com.example.sdrimsac_app.ViewModel.DocumentViewModel
import com.example.sdrimsac_app.ViewModel.PurchaseViewModel
import com.example.sdrimsac_app.ViewModel.QotationsViewModel
import com.example.sdrimsac_app.ViewModel.SaleNoteViewModel
import com.example.sdrimsac_app.ui.cash.PaymentQotation.QuotationForm
import com.example.sdrimsac_app.ui.cash.payment.PaymentScreen
import com.example.sdrimsac_app.ui.components.extractBaseDomain
import com.example.sdrimsac_app.ui.print.PrintScreen
import com.example.sdrimsac_app.ui.dispatches.CreateDispatchesScreen
import com.example.sdrimsac_app.ui.documents.credit_debit_note.CreditDebitNoteScreen
import com.example.sdrimsac_app.ui.documents.detractions.DetractionsScreen
import com.example.sdrimsac_app.ui.documents.no_sent.NoSentScreen
import com.example.sdrimsac_app.ui.invoice.receipts_invoices.ReceiptsInvoicesScreen
import com.example.sdrimsac_app.ui.invoice.sales_note.SalesNoteScreen
import com.example.sdrimsac_app.ui.documents.summary.SummaryScreen
import com.example.sdrimsac_app.ui.documents.voided.VoidedScreen
import com.example.sdrimsac_app.ui.items.catalog.CatalogScreen
import com.example.sdrimsac_app.ui.items.color_size.ColorSizeScreen
import com.example.sdrimsac_app.ui.items.composite.CompositeScreen
import com.example.sdrimsac_app.ui.items.income_exit.ExitScreen
import com.example.sdrimsac_app.ui.items.income_exit.IncomeExitScreen
import com.example.sdrimsac_app.ui.items.income_exit.IncomeScreen
import com.example.sdrimsac_app.ui.items.lots.LotsScreen
import com.example.sdrimsac_app.ui.items.promotionpoints.PromotionPointsScreen
import com.example.sdrimsac_app.ui.items.series.SeriesScreen
import com.example.sdrimsac_app.ui.items.tag.TagScreen
import com.example.sdrimsac_app.ui.items.transfers.TransfersScreen
import com.example.sdrimsac_app.ui.items.transformation.TransformationScreen
import com.example.sdrimsac_app.ui.items.warranty.WarrantyScreen
import com.example.sdrimsac_app.ui.maintenance.attributes.AttributesScreen
import com.example.sdrimsac_app.ui.maintenance.bank_account.BankAccountScreen
import com.example.sdrimsac_app.ui.maintenance.banks.BanksScreen
import com.example.sdrimsac_app.ui.maintenance.brands.BrandsScreen
import com.example.sdrimsac_app.ui.maintenance.categories.CategoryScreen
import com.example.sdrimsac_app.ui.maintenance.drivers.DriversScreen
import com.example.sdrimsac_app.ui.maintenance.sellers.SellerScreen
import com.example.sdrimsac_app.ui.maintenance.unit_types.UnitsScreen
import com.example.sdrimsac_app.ui.maintenance.supliers.SuplierScreen
import com.example.sdrimsac_app.ui.maintenance.transport_vehicle.TransportVehicleScreen
import com.example.sdrimsac_app.ui.maintenance.type_transactions.TypeTransactionsScreen
import com.example.sdrimsac_app.ui.purchases.CreatePurchasesScreen
import com.example.sdrimsac_app.ui.reports.consolidated_credits.ConsolidatedCreditsScreen
import com.example.sdrimsac_app.ui.reports.credits_report.CreditsReportScreen
import com.example.sdrimsac_app.ui.reports.daily_credit.DailyCreditsScreen
import com.example.sdrimsac_app.ui.reports.earnings.EarningsScreen
import com.example.sdrimsac_app.ui.reports.earnings_home_cash.EarningsHomeCashScreen
import com.example.sdrimsac_app.ui.reports.exportable_profits.ExportableProfitsScreen
import com.example.sdrimsac_app.ui.reports.kardex.KardexScreen
import com.example.sdrimsac_app.ui.reports.method_report.MethodReportScreen
import com.example.sdrimsac_app.ui.reports.minimum_stock.MinimumStockScreen
import com.example.sdrimsac_app.ui.reports.products_customers.ProductsCustomersScreen
import com.example.sdrimsac_app.ui.reports.products_sold_receipt_invoice.ProductsSoldReceiptInvoiceScreen
import com.example.sdrimsac_app.ui.reports.products_sold_sales_note.ProductsSoldSalesNoteScreen
import com.example.sdrimsac_app.ui.reports.series_sale.SeriesSaleScreen
import com.example.sdrimsac_app.ui.reports.stock_products.StockProductsScreen
import com.example.sdrimsac_app.ui.reports.valued_stock_products.ValuedStockProductsScreen
import kotlinx.coroutines.delay
import com.example.sdrimsac_app.Printer.PrintQueueManager


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //setContentView(R.layout.activity_main)

        PrintQueueManager.initialize(this)
        (PrintQueueManager.getPrinterManager() as? PrinterManager)?.setActivity(this)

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
                    //val socketChannel = "7MUamQUlza"
                    //val appKey = "public-key-1234"
                    //connectToLaravelSocket(socketChannel, appKey)

                    val navController = rememberNavController()
                    val cashViewModel: CashViewModel = viewModel()

                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = "splashScreen",
                            modifier = Modifier
                                .padding(innerPadding)
                                .background(Color.White)
                        ) {
                            composable("splashScreen") {
                                SplashScreen(navController)
                            }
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
                                //CajaScreen(navController = navController, cashViewModel = cashViewModel)
                                CajaScreen(navController = navController)
                            }
                            composable("payment") {
                                //val cajaViewModel: CashViewModel = viewModel()
                                PaymentScreen(navController = navController, cashViewModel = cashViewModel)
                            }
                            composable("maintences") {
                                MaintencesScreen(navController = navController)
                            }
                            composable("acountings") {
                                AcountingScreen(navController = navController)
                            }
                            composable("credits") {
                                CreditsScreen(navController = navController)
                            }
                            composable("dispatches"){
                                val dispatchesViewModel: DispatchesViewModel = viewModel()
                                DispatchesScreen(navController = navController, dispatchesViewModel = dispatchesViewModel)
                            }
                            composable("documents") {
                                DocumentsScreen(navController = navController)
                            }
                            composable("invoices") {
                                val documentViewModel: DocumentViewModel = viewModel()
                                val qotationsViewModel: QotationsViewModel = viewModel()
                                val dispatchesViewModel: DispatchesViewModel = viewModel()
                                val saleNoteViewModel: SaleNoteViewModel = viewModel()
                                InvoiceScreen(navController = navController, documentViewModel = documentViewModel, qotationsViewModel = qotationsViewModel, dispatchesViewModel = dispatchesViewModel, saleNoteViewModel = saleNoteViewModel )
                            }
                            composable("items") {
                                ItemsScreen(navController = navController)
                            }
                            composable("purchases"){
                                val purchaseViewModel: PurchaseViewModel = viewModel()
                                PurchasesScreen(navController = navController, purcharseViewModel = purchaseViewModel)
                            }
                            composable("createPurchases") {
                                CreatePurchasesScreen(navController = navController)
                            }
                            composable("qotations"){
                                val qotationsViewModel: QotationsViewModel = viewModel()
                                QotationsScreen(navController = navController, qotationsViewModel = qotationsViewModel)
                            }
                            composable("reports"){
                                ReportsScreen(navController = navController)
                            }
                            composable( "persons") {
                                PersonsScreen(navController = navController)
                            }
                            composable("listProduct") {
                                ListProductScreen(navController = navController)
                            }
                            composable("createProduct") {
                                CreateProductScreen(navController = navController, token = String())
                            }
                            composable("sellers"){
                                SellerScreen(navController = navController)
                            }
                            composable("brands"){
                                BrandsScreen(navController = navController)
                            }
                            composable("categories"){
                                CategoryScreen(navController = navController)
                            }
                            composable("units"){
                                UnitsScreen(navController = navController)
                            }
                            composable("supliers") {
                                SuplierScreen(navController = navController)
                            }
                            composable("consolidateCredits") {
                                ConsolidatedCreditsScreen(navController = navController)
                            }
                            composable("creditsReport") {
                                CreditsReportScreen(navController = navController)
                            }
                            composable("dailyCredits") {
                                DailyCreditsScreen(navController = navController)
                            }
                            composable("earnings") {
                                EarningsScreen(navController = navController)
                            }
                            composable("earningsHomeCash") {
                                EarningsHomeCashScreen(navController = navController)
                            }
                            composable("exportableProfits") {
                                ExportableProfitsScreen(navController = navController)
                            }
                            composable("kardex") {
                                KardexScreen(navController = navController)
                            }
                            composable("methodReport") {
                                MethodReportScreen(navController = navController)
                            }
                            composable("minimumStock") {
                                MinimumStockScreen(navController = navController)
                            }
                            composable("productsCustomers") {
                                ProductsCustomersScreen(navController = navController)
                            }
                            composable("productsSoldReceiptInvoice") {
                                ProductsSoldReceiptInvoiceScreen(navController = navController)
                            }
                            composable("productsSoldSalesNote") {
                                ProductsSoldSalesNoteScreen(navController = navController)
                            }
                            composable("seriesSale") {
                                SeriesSaleScreen(navController = navController)
                            }
                            composable("stockProducts") {
                                StockProductsScreen(navController = navController)
                            }
                            composable("valuedStockProducts") {
                                ValuedStockProductsScreen(navController = navController)
                            }
                            composable("creditDebitNote") {
                                CreditDebitNoteScreen(navController = navController)
                            }
                            composable("detractions") {
                                DetractionsScreen(navController = navController)
                            }
                            composable("noSent") {
                                NoSentScreen(navController = navController)
                            }
                            composable("receiptsInvocies") {
                                val documentViewModel: DocumentViewModel = viewModel()
                                ReceiptsInvoicesScreen(navController = navController,
                                    documentViewModel = documentViewModel)
                            }
                            composable("salesNote") {
                                val saleNoteViewModel: SaleNoteViewModel = viewModel()
                                SalesNoteScreen(navController = navController, saleNoteViewModel = saleNoteViewModel)
                            }
                            composable("summary") {
                                SummaryScreen(navController = navController)
                            }
                            composable("voided") {
                                VoidedScreen(navController = navController)
                            }
                            composable("warranty") {
                                WarrantyScreen(navController = navController)
                            }
                            composable("transformation") {
                                TransformationScreen(navController = navController)
                            }
                            composable("transfers") {
                                TransfersScreen(navController = navController)
                            }
                            composable("tag") {
                                TagScreen(navController = navController)
                            }
                            composable("series"){
                                SeriesScreen(navController = navController)
                            }
                            composable("promotionpoints") {
                                PromotionPointsScreen(navController = navController)
                            }
                            composable("lots") {
                                LotsScreen(navController = navController)
                            }
                            composable("incomeExit") {
                                IncomeExitScreen(navController = navController)
                            }
                            composable("composite") {
                                CompositeScreen(navController = navController)
                            }
                            composable("colorSize") {
                                ColorSizeScreen(navController = navController)
                            }
                            composable("catalog") {
                                CatalogScreen(navController = navController)
                            }
                            composable("income") {
                                IncomeScreen(navController = navController)
                            }
                            composable("exit") {
                                ExitScreen(navController = navController)
                            }
                            composable("banks") {
                                BanksScreen(navController = navController)
                            }
                            composable("bankAccount") {
                                BankAccountScreen(navController = navController)
                            }
                            composable("attributes") {
                                AttributesScreen(navController = navController)
                            }
                            composable("drivers") {
                                DriversScreen(navController = navController)
                            }
                            composable("transportVehicle") {
                                TransportVehicleScreen(navController = navController)
                            }
                            composable("typeTransactions") {
                                TypeTransactionsScreen(navController = navController)
                            }
                            composable("print") {
                                PrintScreen(navController = navController)
                            }
                            composable("createDispatches") {
                                CreateDispatchesScreen(navController = navController)
                            }
                            composable("paymentQotation")
                            {
                                QuotationForm(navController = navController)
                            }
                        }
                    }
                }
            }
        }
    }
    override fun onDestroy() {
        super.onDestroy()
        PusherManager.disconnect()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(modifier: Modifier = Modifier, navController: NavController) {
    val dominio = ".sdrclientes.site" // Dominio por defecto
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
    val fullDomain = dominio // "demo.sdrclientes.site"
    val baseDomain = extractBaseDomain(fullDomain) // "sdrclientes.site"
    Column(
        modifier = modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = modifier
                .weight(1f)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        shape = CircleShape
                    )
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        shape = CircleShape
                    )
                    .padding(16.dp)
                    .padding(bottom = 14.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                AsyncImage(
                    model = "https://${baseDomain}/acorn/img/profile/favicon.png",
                    contentDescription = "Logo Sdrimsac",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(180.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            // Título
            Text(
                text = "Registro de Empresa",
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
                        val fqdn = textState.value + dominio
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
                        "CONFIRMAR",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .background(
                    color = Color(0xFF002F5D),
                    shape = RoundedCornerShape(
                        topStart = 230.dp,
                        topEnd = 210.dp,
                        bottomStart = 0.dp,
                        bottomEnd = 0.dp
                    )
                )
        ) {
            AsyncImage(
                model = "https://${baseDomain}/acorn/img/profile/store.png",
                contentDescription = "Logo Sdrimsac",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(140.dp)
                    .align(Alignment.BottomCenter)
                    .offset(y = (-20).dp)
            )
        }
    }
}

@Composable
fun SplashScreen(navController: NavController) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        // Verificar si ya existe un dominio guardado
        val savedDomain = getSavedFqdn(context)

        delay(1000) // Pequeño delay para mostrar el splash

        if (savedDomain != null) {
            navController.navigate("loginScreen") {
                popUpTo("splashScreen") { inclusive = true }
            }
        } else {
            navController.navigate("mainScreen") {
                popUpTo("splashScreen") { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Color.White)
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

fun saveDomain(context: Context, fqdn: String) {
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    prefs.edit { putString("fqdn", fqdn) }
}

fun getSavedFqdn(context: Context): String? {
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    return prefs.getString("fqdn", null)
}