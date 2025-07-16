package com.example.sdrimsac_app.ui.maintenance.banks

import android.content.Context
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.sdrimsac_app.R
import com.example.sdrimsac_app.ViewModel.BanksFormEditViewModel
import com.example.sdrimsac_app.ViewModel.BanksViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.Banks
import com.example.sdrimsac_app.ui.components.EmptyListMessage
import com.example.sdrimsac_app.ui.components.LoadingDataCard
import com.example.sdrimsac_app.ui.components.LoadingTimeoutCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BanksScreen(navController: NavController, BanksViewModel: BanksViewModel = viewModel()) {

    var showEditModal by remember { mutableStateOf(false) }
    var selectedBanksId by remember { mutableStateOf("") }
    val banksEditViewModel = viewModel<BanksFormEditViewModel>()

    val context = LocalContext.current
    val searchText by remember { mutableStateOf("")}
    var openForm by remember { mutableStateOf(false) }
    var formKey by remember { mutableStateOf(0) }
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)

    fun recargarBanks() {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            BanksViewModel.RecordBanks(token, fqdn)
        }
    }

    val banks by BanksViewModel.banks.observeAsState(emptyList())

    val filteredBanks = banks.filter {
        it.description.contains(searchText, ignoreCase = true) == true
    }

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        Log.d("Banks", "Token obtenido en LaunchedEffect: $token")
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            BanksViewModel.RecordBanks(token, fqdn)
        } else {
            Log.e("BanksScreen", "Token o fqdn no encontrado o vacío en LaunchedEffect")
        }
    }

    val fqdn = getSavedFqdn(context) ?: ""

    // Nuevo estado para controlar el tiempo de carga
    var isLoading by remember { mutableStateOf(true) }
    var isDataLoaded by remember { mutableStateOf(false) }
    var retryTrigger by remember { mutableStateOf(0) }

    LaunchedEffect(retryTrigger) {
        isLoading = true
        isDataLoaded = false

        try {
            token?.let { t ->
                BanksViewModel.RecordBanks(t, fqdn)
            }

            // Esperar mientras la lista esté vacío (hasta 3 segundos)
            withTimeoutOrNull(3000) {
                while(banks.isEmpty()) {
                    delay(100)
                }
            }

            // Marcar como cargado INDEPENDIENTEMENTE de si hay datos o no
            isDataLoaded = true
        } catch (e: Exception) {
            Log.e("BanksScreen", "Error: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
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

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Bancos",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.CurrencyExchange,
                    contentDescription = "Bancos",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(Color.White)
                    .clickable { formKey++; openForm = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Nuevo Marca",
                    tint = Color(0xFF003366),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 0.dp)
                .padding(horizontal = 16.dp)
        ) {
            if (isLoading) {
                LoadingDataCard()
            } else {
                when {
                    filteredBanks.isNotEmpty() -> {
                        // Lista de bancos
                        LazyColumn {
                            items(banks) { bank ->
                                BankCard(
                                    bank = bank,
                                    onEditClick = { selectedBank ->
                                        selectedBanksId = bank.id.toString()
                                        showEditModal = true
                                    })
                                Spacer(modifier = Modifier.height(1.dp))
                            }
                        }
                    }
                    isDataLoaded && filteredBanks.isEmpty() -> {
                        EmptyListMessage(itemName = "Banco")
                    }
                    else -> {
                        LoadingTimeoutCard(onRetry = { retryTrigger++ })
                    }
                }
            }
        }
    }

    if (openForm) {
        BanksForm(
            token = token ?: "",
            saveBanks = { newBanks ->
                openForm = false
            },
            onCancelar = { openForm = false },
            formKey = formKey,
            onRecargar = { recargarBanks() }
        )
    }
    if (showEditModal) {
        FormBanksEdit(
            banksId = selectedBanksId,
            context = context,
            onRecargar = { recargarBanks() },
            banksEditViewModel = banksEditViewModel,
            onCancel = { showEditModal = false },
            onSave = { newBanks ->
                showEditModal = false
            }
        )
    }
}

@Composable
fun BankCard(bank: Banks, onEditClick: (Banks) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onEditClick(bank) },
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Contenedor de imagen con efecto moderno
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF0F4FF)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.yape),
                    contentDescription = "Logo ${bank.description}",
                    modifier = Modifier
                        .size(40.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Información del banco
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = bank.description,
                    color = Color(0xFF003366),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Haz clic para modificar",
                    color = Color(0xFF6A6A6A),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Botón de acción flotante
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF003366))
                    .clickable { /* Acción al hacer clic */ },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Modificar banco",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}