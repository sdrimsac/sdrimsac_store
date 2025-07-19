package com.example.sdrimsac_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun AppHeader(
    title: String,
    icon: ImageVector,
    navController: NavController,
    iconTint: Color = Color.White,
    backgroundColor: Color = Color(0xFF003366),
    onBack: () -> Unit = { navController.popBackStack() }
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(vertical = 16.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Regresar",
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        }
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                color = iconTint,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
fun AppHeaderWithAction(
    title: String,
    titleIcon: ImageVector,
    actionIcon: ImageVector,
    navController: NavController,
    onActionClick: () -> Unit = { navController.navigate("createPurchases") },
    backgroundColor: Color = Color(0xFF003366),
    titleColor: Color = Color.White,
    actionIconTint: Color = Color(0xFF003366),
    actionBackground: Color = Color.White,
    showBackButton: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(vertical = 16.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Botón de retroceso (opcional)
        if (showBackButton) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Regresar",
                    tint = titleColor,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Contenedor para título e icono
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                color = titleColor,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = titleIcon,
                contentDescription = title,
                tint = titleColor,
                modifier = Modifier.size(32.dp)
            )
        }

        // Botón de acción a la derecha
        Spacer(modifier = Modifier.width(4.dp))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(actionBackground)
                .padding(2.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onActionClick,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = actionIcon,
                    contentDescription = "Acción",
                    tint = actionIconTint,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}