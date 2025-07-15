package com.example.sdrimsac_app.ui.maintenance.sellers


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.sdrimsac_app.models.Sellers


@Composable
fun SellerScreen(navController: NavHostController) {

    // Datos de ejemplo
    val sellers = listOf(
        Sellers(1, "Juan Pérez", "Tienda Central", "12345678", 5.0, "juan_perez", "2023-05-15"),
        Sellers(2, "María Rodríguez", "Sucursal Norte", "87654321", 4.5, "maria_rod", "2023-06-20"),
        Sellers(3, "Carlos Gómez", "Tienda Online", "11223344", 6.0, "carlos_g", "2023-07-01"),
        Sellers(4, "Ana Martínez", "Sucursal Sur", "55667788", 5.5, "ana_mtz", "2023-04-12"),
        Sellers(5, "Luis Torres", "Mayorista", "99887766", 7.0, "luis_t", "2023-03-30")
    )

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
            // Contenedor para título e icono juntos
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Vendedor",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp)) // Espacio reducido entre texto e icono
                Icon(
                    imageVector = Icons.Default.AssignmentInd,
                    contentDescription = "Vendedor",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Contenido principal
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(sellers) { seller ->
                    SellerItem(seller = seller)
                }
            }
        }
    }
}

@Composable
fun SellerItem(seller: Sellers) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* Acción al hacer clic */ },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar/Iniciales
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF003366)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = seller.name.take(1),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Información principal
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = seller.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF003366)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = seller.establishment_description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF666666),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Comisión
                Badge(
                    containerColor = Color(0xFFFFEB3B),
                    contentColor = Color.Black
                ) {
                    Text(
                        text = "${seller.commission_percentage}%",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Información secundaria
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                InfoRow(
                    icon = Icons.Default.Badge,
                    text = "DNI: ${seller.document}"
                )

                InfoRow(
                    icon = Icons.Default.Person,
                    text = seller.user_name
                )

                InfoRow(
                    icon = Icons.Default.DateRange,
                    text = seller.created_at
                )
            }
        }
    }
}

@Composable
fun InfoRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF666666),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF666666)
        )
    }
}