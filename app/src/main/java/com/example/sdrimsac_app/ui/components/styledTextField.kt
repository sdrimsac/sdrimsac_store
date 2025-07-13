package com.example.sdrimsac_app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay

@Composable
fun ElegantCheckbox(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primaryColor: Color = Color(0xFF003366),
    secondaryColor: Color = primaryColor.copy(alpha = 0.6f),
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    paddingValues: PaddingValues = PaddingValues(16.dp),
    startIcon: ImageVector? = null,
    endIcon: ImageVector? = null
) {
    val borderColor = if (checked) primaryColor else secondaryColor

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled) { onCheckedChange(!checked) },
        color = Color.White, // Fondo siempre blanco
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxWidth()
        ) {
            // Icono inicial opcional
            if (startIcon != null) {
                Icon(
                    imageVector = startIcon,
                    contentDescription = text,
                    tint = borderColor,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            // Checkbox con diseño personalizado
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .border(
                        width = 2.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .background(
                        color = if (checked) primaryColor else Color.Transparent,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .padding(3.dp)
            ) {
                if (checked) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Seleccionado",
                        tint = Color.White,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Texto
            Text(
                text = text,
                style = textStyle.copy(color = if (enabled) Color.Black else Color.Gray),
                modifier = Modifier.weight(1f)
            )

            // Icono final opcional
            if (endIcon != null) {
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                    imageVector = endIcon,
                    contentDescription = null,
                    tint = borderColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun StyledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    enabled: Boolean = true // Agregar este parámetro
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF073f68).copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp)
            )
        },
        enabled = enabled, // Usar el parámetro enabled
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = keyboardOptions,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF073f68),
            focusedLabelColor = Color(0xFF073f68),
            cursorColor = Color(0xFF073f68),
            unfocusedBorderColor = Color(0xFF073f68),
            unfocusedLabelColor = Color(0xFF073f68)
        )
    )
}

@Composable
fun StyledTextFieldWithCounter(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    enabled: Boolean = true,
    maxLength: Int = 20 // Valor por defecto
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            leadingIcon = {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFF073f68).copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                Text(
                    text = "${value.length}/$maxLength",
                    color = if (value.length == maxLength) Color.Red
                    else Color(0xFF073f68).copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelSmall
                )
            },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF073f68),
                focusedLabelColor = Color(0xFF073f68),
                cursorColor = Color(0xFF073f68),
                unfocusedBorderColor = Color(0xFF073f68),
                unfocusedLabelColor = Color(0xFF073f68)
            ),
            singleLine = true
        )

        // Muestra mensaje cuando se alcanza el límite
        if (value.length == maxLength) {
            Text(
                text = "Máximo de caracteres alcanzado",
                color = Color.Red,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SimpleDropdown(
    items: List<T>,
    selectedId: String,
    label: String,
    getItemLabel: (T) -> String,
    getItemId: (T) -> String,
    onItemSelected: (String) -> Unit,
    icon: ImageVector,
    enabled: Boolean = true // Agregar este parámetro
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = items.find { getItemId(it) == selectedId }

    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            readOnly = true,
            value = selected?.let(getItemLabel) ?: "",
            onValueChange = {},
            label = { Text(label) },
            leadingIcon = {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFF073f68).copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                if (enabled) {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                }
            },
            enabled = enabled, // Usar el parámetro enabled
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF073f68),
                focusedLabelColor = Color(0xFF073f68),
                unfocusedBorderColor = Color(0xFF073f68),
                unfocusedLabelColor = Color(0xFF073f68),
                disabledBorderColor = Color(0xFF073f68),
                disabledLabelColor = Color(0xFF073f68)

            )
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White)
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = getItemLabel(item),
                            color = Color(0xFF2C3E50)
                        )
                    },
                    onClick = {
                        onItemSelected(getItemId(item))
                        expanded = false
                    },
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextFieldTarjeta(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    trailingIcon: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    readOnly: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            , // sombra sutil
        shape = RoundedCornerShape(12.dp),
        label = {
            Text(
                text = label,
                color = Color(0xFF003366)
            )
        },
        placeholder = {
            if (placeholder.isNotEmpty()) {
                Text(
                    text = placeholder,
                    color = Color.Gray.copy(alpha = 0.6f)
                )
            }
        },
        singleLine = singleLine,
        maxLines = maxLines,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        trailingIcon = trailingIcon,
        leadingIcon = leadingIcon,
        readOnly = readOnly,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            disabledContainerColor = Color.White,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            disabledTextColor = Color.Gray,
            focusedIndicatorColor = Color(0xFF003366),
            unfocusedIndicatorColor = Color(0xFF003366).copy(alpha = 0.4f),
            disabledIndicatorColor = Color.Gray.copy(alpha = 0.3f),
            cursorColor = Color(0xFF003366),
            focusedLabelColor = Color(0xFF003366),
            unfocusedLabelColor = Color(0xFF003366).copy(alpha = 0.7f)
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextFieldConBotonAccion(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    trailingIcon: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    readOnly: Boolean = false,
    actionIcon: @Composable (() -> Unit)? = null  // Nuevo parámetro para el icono de acción
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        label = {
            Text(
                text = label,
                color = Color(0xFF003366)
            )
        },
        placeholder = {
            if (placeholder.isNotEmpty()) {
                Text(
                    text = placeholder,
                    color = Color.Gray.copy(alpha = 0.6f)
                )
            }
        },
        singleLine = singleLine,
        maxLines = maxLines,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        trailingIcon = {
            Row {
                // Icono de acción personalizado
                actionIcon?.invoke()

                // Espacio entre iconos si hay ambos
                if (actionIcon != null && trailingIcon != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                }

                // Icono trailing estándar
                trailingIcon?.invoke()
            }
        },
        leadingIcon = leadingIcon,
        readOnly = readOnly,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            disabledContainerColor = Color.White,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            disabledTextColor = Color.Gray,
            focusedIndicatorColor = Color(0xFF003366),
            unfocusedIndicatorColor = Color(0xFF003366).copy(alpha = 0.4f),
            disabledIndicatorColor = Color.Gray.copy(alpha = 0.3f),
            cursorColor = Color(0xFF003366),
            focusedLabelColor = Color(0xFF003366),
            unfocusedLabelColor = Color(0xFF003366).copy(alpha = 0.7f)
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorTarjeta(
    label: String,
    valorSeleccionado: String,
    opciones: List<String>,
    icono: ImageVector? = null,
    onValorSeleccionado: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = valorSeleccionado,
            onValueChange = {}, // No editable manualmente
            readOnly = true,
            label = {
                Text(text = label, color = Color(0xFF003366))
            },
            leadingIcon = icono?.let {
                {
                    Icon(
                        imageVector = it,
                        contentDescription = label,
                        tint = Color(0xFF003366)
                    )
                }
            },
            trailingIcon = {
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Expandir",
                    tint = Color(0xFF003366).copy(alpha = 0.6f)
                )
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White,
                focusedIndicatorColor = Color(0xFF003366),
                unfocusedIndicatorColor = Color(0xFF003366).copy(alpha = 0.4f),
                cursorColor = Color(0xFF003366),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedLabelColor = Color(0xFF003366),
                unfocusedLabelColor = Color(0xFF003366).copy(alpha = 0.7f)
            )
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .exposedDropdownSize()
                .background(Color.White, shape = RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
        ) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        onValorSeleccionado(opcion)
                        expanded = false
                    }
                )
            }
        }
    }
}


@Composable
fun AutoScrollingTextSimple(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF003366),
    fontWeight: FontWeight? = FontWeight.Medium,
    fontSize: TextUnit = 11.sp  // Parámetro para tamaño personalizado
) {
    val scrollState = rememberScrollState()

    LaunchedEffect(text) {
        while (true) {
            scrollState.animateScrollTo(
                scrollState.maxValue,
                animationSpec = tween(durationMillis = 4000, easing = LinearEasing)
            )
            delay(500)
            scrollState.animateScrollTo(
                0,
                animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
            )
            delay(500)
        }
    }

    Box(modifier = modifier.clipToBounds()) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = fontWeight,
            color = color,
            fontSize = fontSize,  // Usamos el tamaño personalizado
            maxLines = 1,
            overflow = TextOverflow.Visible,
            modifier = Modifier.horizontalScroll(scrollState, enabled = false)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwitchTarjeta(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    // Colores consistentes con el tema
    val primaryColor = Color(0xFF003366)
    val borderColor = primaryColor.copy(alpha = 0.4f)
    val textColor = Color(0xFF003366)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(width = 1.dp, color = borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = textColor,
                modifier = Modifier.weight(1f)
            )

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = primaryColor,
                    checkedTrackColor = primaryColor.copy(alpha = 0.5f),
                    uncheckedThumbColor = Color(0xFF999999),
                    uncheckedTrackColor = Color(0xFFE0E0E0)
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextFieldTarjetam(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "", // Nuevo parámetro para el placeholder
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    trailingIcon: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    readOnly: Boolean = false // Nuevo parámetro para campos de solo lectura
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Label siempre visible en la parte superior
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFF003366),
            modifier = Modifier.padding(bottom = 2.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(
                width = 1.dp,
                color = Color(0xFF003366).copy(alpha = 0.4f)
            )
        ) {
            TextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    cursorColor = Color(0xFF003366),
                ),
                singleLine = singleLine,
                maxLines = maxLines,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                trailingIcon = trailingIcon,
                leadingIcon = leadingIcon,
                placeholder = {
                    if (placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            color = Color.Gray.copy(alpha = 0.7f)
                        )
                    }
                },
                readOnly = readOnly // Usar el nuevo parámetro
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorTarjetasNuevos(
    label: String,
    valorSeleccionado: String,
    opciones: List<String>,
    icono: ImageVector? = null,
    onValorSeleccionado: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Label siempre visible en la parte superior
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFF003366),
            modifier = Modifier.padding(bottom = 4.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(
                width = 1.dp,
                color = if (expanded) Color(0xFF003366) else Color(0xFF003366).copy(alpha = 0.4f)
            )
        ) {
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Icono opcional
                        icono?.let {
                            Icon(
                                imageVector = it,
                                contentDescription = label,
                                tint = Color(0xFF003366),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Text(
                            text = valorSeleccionado,
                            color = Color(0xFF003366),
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expandir",
                        tint = Color(0xFF003366).copy(alpha = 0.6f),
                        modifier = Modifier.size(24.dp)
                    )
                }

                // ExposedDropdownMenu con fondo blanco y redondeo
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier
                        .exposedDropdownSize()
                        .background(
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    opciones.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion) },
                            onClick = {
                                onValorSeleccionado(opcion)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}