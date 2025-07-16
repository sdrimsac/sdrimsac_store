package com.example.sdrimsac_app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerModal(
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState()
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .width(380.dp)
                .wrapContentHeight(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 16.dp),  // Reducir padding vertical
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header con menos espacio vertical
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),  // Reducir espacio vertical
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Seleccionar fecha",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF003366)
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = Color(0xFF003366)
                        )
                    }
                }

                // Date Picker con más espacio
                Box(
                    modifier = Modifier
                        .height(420.dp)  // Aumentar altura a 420dp
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)  // Mover padding aquí
                ) {
                    DatePicker(
                        state = datePickerState,
                        title = null,
                        headline = null,
                        showModeToggle = false,
                        colors = DatePickerDefaults.colors(
                            containerColor = Color.White,
                            titleContentColor = Color(0xFF003366),
                            headlineContentColor = Color(0xFF003366),
                            weekdayContentColor = Color(0xFF666666),
                            subheadContentColor = Color(0xFF666666),
                            yearContentColor = Color(0xFF003366),
                            selectedYearContentColor = Color.White,
                            disabledYearContentColor = Color(0xFFCCCCCC),
                            selectedYearContainerColor = Color(0xFF003366),
                            dayContentColor = Color(0xFF003366),
                            selectedDayContentColor = Color.White,
                            disabledDayContentColor = Color(0xFFCCCCCC),
                            todayContentColor = Color(0xFF00A859),
                            selectedDayContainerColor = Color(0xFF003366),
                            todayDateBorderColor = Color(0xFF00A859),
                        ),
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Botones con menos espacio superior
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),  // Reducir espacio vertical
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.textButtonColors(
                            containerColor = Color(0xFFF5F5F5)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Cancelar",
                            color = Color(0xFF666666),
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Button(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val date = Date(millis)
                                val formattedDate = dateFormatter.format(date)
                                onDateSelected(formattedDate)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF003366)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Confirmar",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}