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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.sdrimsac_app.ui.components.AppHeader
import com.example.sdrimsac_app.ui.components.EmptyListMessage
import com.example.sdrimsac_app.ui.components.ErrorViewSin
import com.example.sdrimsac_app.ui.components.LoadingDataCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BanksScreen(navController: NavController, banksViewModel: BanksViewModel = viewModel()) {

    var showEditModal by remember { mutableStateOf(false) }
    var selectedBanksId by remember { mutableStateOf("") }
    val banksEditViewModel = viewModel<BanksFormEditViewModel>()

    val context = LocalContext.current
    val searchText by remember { mutableStateOf("")}
    var openForm by remember { mutableStateOf(false) }
    var formKey by remember { mutableIntStateOf(0) }
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)

    fun recargarBanks() {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            banksViewModel.RecordBanks(token, fqdn)
        }
    }

    val banks by banksViewModel.banks.observeAsState(emptyList())
    val isLoadings by banksViewModel.isLoading.observeAsState(false)
    val error by banksViewModel.error.observeAsState()

    val filteredBanks = banks.filter {
        it.description.contains(searchText, ignoreCase = true) == true
    }

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        Log.d("Banks", "Token obtenido en LaunchedEffect: $token")
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            banksViewModel.RecordBanks(token, fqdn)
        } else {
            Log.e("BanksScreen", "Token o fqdn no encontrado o vacío en LaunchedEffect")
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {
        AppHeader(
            title = "Bancos",
            icon = Icons.Default.AccountBalance,
            navController = navController
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 0.dp)
                .padding(horizontal = 16.dp)
        ) {
            when {
                isLoadings -> {
                    LoadingDataCard()
                }
                error != null -> {
                    ErrorViewSin(
                        errorMessage = error,
                    )
                }
                filteredBanks.isEmpty() -> {
                    EmptyListMessage(itemName = "Bancos")
                }
                else -> {
                    LazyColumn {
                        items(filteredBanks) { bank ->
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