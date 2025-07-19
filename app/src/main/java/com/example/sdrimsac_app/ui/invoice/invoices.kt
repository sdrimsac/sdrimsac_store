package com.example.sdrimsac_app.ui.invoice

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesomeMotion
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.material3.Card
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.sdrimsac_app.viewModel.DocumentViewModel
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.draw.scale
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import com.example.sdrimsac_app.ui.components.AppHeader
import com.example.sdrimsac_app.viewModel.DispatchesViewModel
import com.example.sdrimsac_app.viewModel.QotationsViewModel
import com.example.sdrimsac_app.viewModel.SaleNoteViewModel
import com.example.sdrimsac_app.ui.dispatches.DispatchesCardScreen
import com.example.sdrimsac_app.ui.invoice.receipts_invoices.InvoicesReceiptsScreen
import com.example.sdrimsac_app.ui.invoice.sales_note.SalesNoteCardScreen
import com.example.sdrimsac_app.ui.qotations.QotationsCardScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun InvoiceScreen(
    navController: NavHostController,
    documentViewModel: DocumentViewModel,
    qotationsViewModel: QotationsViewModel,
    dispatchesViewModel: DispatchesViewModel,
    saleNoteViewModel: SaleNoteViewModel
) {
    val tabList = listOf("CP", "NV", "COT", "GR", "GT")
    val pagerState = rememberPagerState(initialPage = 0) { tabList.size }
    val coroutineScope = rememberCoroutineScope()

    // Estado para sincronizar la pestaña seleccionada
    var selectedTab by remember { mutableStateOf(tabList[0]) }

    // Sincronización entre pager y tabs
    LaunchedEffect(pagerState.currentPage) {
        selectedTab = tabList[pagerState.currentPage]
    }

    LaunchedEffect(selectedTab) {
        val index = tabList.indexOf(selectedTab)
        if (index != -1 && index != pagerState.currentPage) {
            pagerState.animateScrollToPage(index)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {
        AppHeader(
            title = "Listado de CPE",
            icon = Icons.Default.AutoAwesomeMotion,
            navController = navController
        )

        // Header con tabs
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 0.dp, vertical = 0.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF003366)),
            shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
        ) {
            TabsRow(
                tabList = tabList,
                selectedTab = selectedTab,
                onTabSelected = { tab -> selectedTab = tab },
                pagerState = pagerState,
                coroutineScope = coroutineScope
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Contenido con gestos horizontales
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) { pageIndex ->
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                when (tabList[pageIndex]) {
                    "CP" -> InvoicesReceiptsScreen(documentViewModel, navController)
                    "NV" -> SalesNoteCardScreen(saleNoteViewModel, navController)
                    "COT" -> QotationsCardScreen(qotationsViewModel, navController)
                    "GR" -> DispatchesCardScreen(dispatchesViewModel, navController)
                    "GT" -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Guías de Traslado",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFF003366)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TabsRow(
    tabList: List<String>,
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    pagerState: PagerState,
    coroutineScope: CoroutineScope
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        items(tabList) { tab ->
            val index = tabList.indexOf(tab)
            ModernTabButton(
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

@Composable
fun ModernTabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedElevation by animateDpAsState(
        targetValue = if (isSelected) 8.dp else 4.dp,
        animationSpec = tween(300),
        label = "elevation"
    )

    val animatedScale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    Card(
        modifier = modifier
            .scale(animatedScale)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = animatedElevation),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFF4A90E2) else Color.White
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .defaultMinSize(minWidth = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (isSelected) Color.White else Color(0xFF003366),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}