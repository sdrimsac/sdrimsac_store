package com.example.sdrimsac_app.ui.items.product


import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavController
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.ItemTablesViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.ItemUnitTypes
import com.example.sdrimsac_app.models.ItemsForm
import com.example.sdrimsac_app.ui.items.product.tabs.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import com.example.sdrimsac_app.ViewModel.ItemsSaveViewModel
import com.example.sdrimsac_app.models.Configuration
import com.google.accompanist.pager.ExperimentalPagerApi
import kotlinx.coroutines.launch


// Estados para todas las pestañas
@OptIn(ExperimentalPagerApi::class)
@Composable
fun CreateProductScreen(navController: NavController, ItemTableViewModel: ItemTablesViewModel = viewModel(), token: String) {

    val formState = remember { mutableStateOf(ItemsForm(
        description = "",
        internal_id = "",
        sale_unit_price = "",
        categoria_madera = listOf(),
        //item_warehouses = listOf(),
        item_unit_types = listOf(),
        item_price_ranges = listOf(),
        item_codes = listOf(),
        item_type_id = "",
        item_code = "",
        area_id = 0,
    )) }

    val context = LocalContext.current


    var selectedTab by remember { mutableStateOf("General") }

    // Determina las pestañas a mostrar dinámicamente
    /*val tabs = remember(formState.value) {
        val baseTabs = listOf(
            "General",
            "Almacenes",
            "Rangos",
            "Políticas de Precios",
            "Compras"
        )

        if (formState.value.item_unit_types.isNotEmpty() == true) {
            baseTabs + "Precios por Política"
        } else {
            baseTabs
        }
    }*/

    val tabs = remember(formState.value.item_unit_types) {
        val baseTabs = mutableListOf(
            "General",
            "Almacenes",
            "Lista de Precios",
            "Rangos",
            "Políticas de Precios",
            "Compras"
        )

        if (formState.value.item_unit_types.isNotEmpty()) {
            baseTabs.add("Políticas de Precios")
        }

        baseTabs
    }


    val ItemTablesViewModel = viewModel<ItemTablesViewModel>()

    val itemsSaveViewModel: ItemsSaveViewModel = viewModel()
    val tables by ItemTablesViewModel.itemTables.observeAsState()
    //var token by remember { mutableStateOf<String>(null) }
    //val token by remember { mutableStateOf("") }
    //val token = prefs.getString("token", null)

    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        Log.d("category", "Token obtenido en LaunchedEffect: $token")
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            ItemTablesViewModel.RecordsItemsTables(token, fqdn)
        } else {
            Log.e("itemtables", "Token o FQDN no encontrado o vacío en LaunchedEffect")
        }
    }

    LaunchedEffect(Unit) {
        val fqdn = getSavedFqdn(context)
        if (!fqdn.isNullOrEmpty()) {
            itemsSaveViewModel.initializeApiService(fqdn)
        }
    }

    val affectation_igv_types = tables?.affectation_igv_types ?: emptyList()
    val all_commercial_treatments = tables?.all_commercial_treatments ?: emptyList()
    val attribute_types = tables?.attribute_types ?: emptyList()
    val brands = tables?.brands ?: emptyList()
    val categoria_madera = tables?.categoria_madera ?: emptyList()
    val categories = tables?.categories ?: emptyList()
    //val configuration = tables?.configuration ?: JsonObject()
    val currency_types = tables?.currency_types ?: emptyList()
    val unit_types = tables?.unit_types ?: emptyList()
    val warehouses = tables?.warehouses ?: emptyList()
    val areas = tables?.areas ?: emptyList()
    val configuration = tables?.configuration as? Configuration

    // CORRECCIÓN: rememberPagerState sin parámetros
    val pagerState = rememberPagerState(pageCount = { tabs.size })

    // Sincronización optimizada
    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage < tabs.size) {
            selectedTab = tabs[pagerState.currentPage]
        }
    }

    LaunchedEffect(selectedTab) {
        val targetPage = tabs.indexOf(selectedTab)
        if (targetPage != -1 && targetPage != pagerState.currentPage) {
            pagerState.animateScrollToPage(targetPage)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        CreateProductHeader(navController)
        ProductCreationTabs(
            tabs = tabs,
            selectedTab = selectedTab,
            onTabSelected = { tab -> selectedTab = tab },
            pagerState = pagerState
        )

        // CORRECCIÓN: Uso correcto de HorizontalPager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { pageIndex ->
            // Envolver cada pestaña en un Box que ocupe todo el espacio
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                when (tabs[pageIndex]) {
                    "General" -> GeneralTab(
                        state = formState.value,
                        onStateChange = { newState: ItemsForm -> formState.value = newState },
                        affectation_igv_types = affectation_igv_types,
                        all_commercial_treatments = all_commercial_treatments,
                        attribute_types = attribute_types,
                        brands = brands,
                        categories = categories,
                        currency_types = currency_types,
                        unit_types = unit_types,
                        warehouses = warehouses,
                        areas = areas,
                        //configuration = configuration
                        configuration = configuration ?: Configuration()
                    )

                    "Almacenes" -> WarehouseTab(state = formState.value,
                        onStateChange = { newState: ItemsForm -> formState.value = newState },
                        warehouses = warehouses,
                    )

                    "Lista de Precios" -> PriceListTab(state = formState.value,
                        onStateChange = { newState: ItemsForm -> formState.value = newState },
                        warehouses = warehouses,
                        unit_types = unit_types
                    )
                    "Compras" -> PurchasesTab(state = formState.value,
                        onStateChange = { newState: ItemsForm -> formState.value = newState },
                        affectation_igv_types = affectation_igv_types,

                        )
                    "Rangos" -> PriceQuantityRangeTab(
                        state = formState.value,
                        onStateChange = { newState: ItemsForm -> formState.value = newState }
                    )
                    "Precios por Política" -> PricesRangePricePolicyTab(
                        state = formState.value.item_unit_types.firstOrNull(),
                        onStateChange = { newUnitType: ItemUnitTypes ->
                            formState.value = formState.value.copy(item_unit_types = listOf(newUnitType))
                        }
                    )
                }
            }
        }

        // Botón de Guardar fuera de las pestañas (fijo en la parte inferior)
        Button(
            onClick = {
                val datos = formState.value
                itemsSaveViewModel.saveItems(
                    description = datos.description,
                    account_id =  datos.account_id,
                    all_establishment = datos.all_establishment,
                    area_id = datos.area_id,
                    attributes = datos.attributes,
                brand_id = datos.brand_id,
                barcode = datos.barcode,
                calculate_quantity = datos.calculate_quantity,
                category_id = datos.category_id,
                color_sizes = datos.color_sizes,
                commercial_treatments = datos.commercial_treatments,
                commission = datos.commission,
                currency_type_id = datos.currency_type_id,
                date_of_due = datos.date_of_due,
                has_igv = datos.has_igv,
                has_isc = datos.has_isc,
                has_perception = datos.has_perception,
                image = datos.image,
                image_url = datos.image_url,
                init_report = datos.init_report,
                    internal_id = datos.internal_id,
                is_manufactured = datos.is_manufactured,
                is_set = datos.is_set,
                item_code = datos.item_code,
                item_code_gs1 = datos.item_code_gs1,
                item_codes = datos.item_codes,
                item_price_ranges = datos.item_price_ranges,
                item_type_id = datos.item_type_id,
                    item_unit_types = datos.item_unit_types,
                //item_warehouses = datos.item_warehouses,
                //warehouse_prices = datos.warehouse_prices,

                location = datos.location,
                    lot_code = datos.lot_code,
                lots = datos.lots,
                lots_enabled = datos.lots_enabled,
                model = datos.model,
                    month_day = datos.month_day,
                name = datos.name,
                origin = datos.origin,
                percentage_isc = datos.percentage_isc,
                percentage_of_profit = datos.percentage_of_profit,
                    percentage_perception = datos.percentage_perception,
                purchase_affectation_igv_type_id = datos.purchase_affectation_igv_type_id,
                    purchase_unit_price =  datos.purchase_unit_price,
                quality = datos.quality,
                sale_affectation_igv_type_id = datos.sale_affectation_igv_type_id,
                sale_unit_price = datos.sale_unit_price,
                second_name = datos.second_name,
                series_enabled = datos.series_enabled,
                stock = datos.stock,
                stock_min = datos.stock_min,
                subject_to_detraction = datos.subject_to_detraction,
                suggested_price = datos.suggested_price,
                system_isc_type_id = datos.system_isc_type_id,
                temp_path = datos.temp_path,
                unit_type_id = datos.unit_type_id,
                warehouse_id = datos.warehouse_id,
                delivery_cost = datos.delivery_cost,
                categoria_madera = datos.categoria_madera,
                    token = token ?: "",
                ) { success ->
                    if (success == true) {
                        Log.d("CreateProductScreen", "Producto guardado exitosamente")
                        // Aquí puedes navegar a otra pantalla o mostrar un mensaje de éxito
                        navController.popBackStack()
                    } else {
                        Log.e("CreateProductScreen", "Error al guardar el Producto")
                        // Aquí puedes mostrar un mensaje de error
                    }
                }

            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF003366)
            )
        ) {
            Text("Guardar Producto", color = Color.White)
        }
    }
}

@Composable
fun CreateProductHeader(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFC4C3B9))
    ) {
        // Encabezado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF003366))
                .padding(vertical = 16.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Regresar",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Contenedor para título e icono juntos
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Crear",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp)) // Espacio reducido entre texto e icono
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Inventario",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalPagerApi::class)
@Composable
fun ProductCreationTabs(
    tabs: List<String>,
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    pagerState: PagerState
) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    // CORRECCIÓN: Usar Box para evitar problemas de layout
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF003366))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { index, tab ->
                TabButton(
                    text = tab,
                    isSelected = tab == selectedTab,
                    onClick = {
                        onTabSelected(tab)
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun TabButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val backgroundColor = if (isSelected) Color.White else Color.Transparent
    val textColor = if (isSelected) Color(0xFF003366) else Color.White

    // CORRECCIÓN: Añadir wrapContentHeight para evitar centrado vertical
    Box(
        modifier = Modifier
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .wrapContentHeight() // Evitar que se expanda verticalmente
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextFieldWithLabelNumber(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    errorMessage: String? = null,
    singleLine: Boolean = true,
    maxLines: Int = 1
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color(0xFF1a1a1a),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            isError = isError,
            singleLine = singleLine,
            maxLines = maxLines,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF003366),
                unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
                errorBorderColor = Color.Red,
                disabledBorderColor = Color.Gray.copy(alpha = 0.3f),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.Gray.copy(alpha = 0.1f)
            ),
            shape = RoundedCornerShape(8.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            )
        )
    }
}

// 4. COMPONENTE SELECT CON OBJETOS COMPLEJOS - Para cuando necesitas mostrar un texto pero guardar un ID
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SelectFieldWithLabelGeneric(
    value: T?,
    onValueChange: (T) -> Unit,
    label: String,
    placeholder: String,
    options: List<T>,
    displayText: (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color(0xFF1a1a1a),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { if (enabled) expanded = it },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = value?.let { displayText(it) } ?: "",
                onValueChange = {},
                readOnly = true,
                placeholder = {
                    Text(
                        text = placeholder,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                enabled = enabled,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF003366),
                    unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
                    disabledBorderColor = Color.Gray.copy(alpha = 0.3f),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.Gray.copy(alpha = 0.1f)
                ),
                shape = RoundedCornerShape(8.dp),
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                }
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = displayText(option),
                                fontSize = 14.sp
                            )
                        },
                        onClick = {
                            onValueChange(option)
                            expanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }
    }
}