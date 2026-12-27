package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.domain.ClavesErrorFormulario
import com.example.domain.FechaUtils
import com.example.domain.Prioridad
import com.example.ui.FormularioActividadState
import com.example.ui.theme.PlazoThemeTokens

/**
 * Diálogo modal "Nueva actividad" que aparece centrado sobre la pantalla principal,
 * fiel al diseño solicitado: etiquetas arriba de cada campo, selector de fecha con
 * ícono de calendario, lista desplegable de prioridad (media por defecto), mensaje
 * de error en rojo y botones "Guardar" / "Cancelar" alineados a la izquierda.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoNuevaActividad(
    formulario: FormularioActividadState,
    hoyEpochDay: Long,
    onTituloChange: (String) -> Unit,
    onMateriaChange: (String) -> Unit,
    onFechaSeleccionada: (Long) -> Unit,
    onPrioridadChange: (Prioridad) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit,
) {
    val statusColors = PlazoThemeTokens.statusColors
    var mostrarSelectorFecha by remember { mutableStateOf(false) }
    var menuPrioridadAbierto by remember { mutableStateOf(false) }

    val primerErrorTexto = when {
        formulario.errores.titulo == ClavesErrorFormulario.TITULO_OBLIGATORIO ->
            stringResource(R.string.error_titulo_obligatorio)
        formulario.errores.materia == ClavesErrorFormulario.MATERIA_OBLIGATORIA ->
            stringResource(R.string.error_materia_obligatoria)
        formulario.errores.fecha == ClavesErrorFormulario.FECHA_OBLIGATORIA ->
            stringResource(R.string.error_fecha_obligatoria)
        else -> null
    }

    val prioridadTextoActual = when (formulario.prioridad) {
        Prioridad.ALTA -> stringResource(R.string.prioridad_alta)
        Prioridad.MEDIA -> stringResource(R.string.prioridad_media)
        Prioridad.BAJA -> stringResource(R.string.prioridad_baja)
    }

    val coloresCampo = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        disabledContainerColor = MaterialTheme.colorScheme.surface,
        focusedBorderColor = statusColors.encabezadoFondo,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        disabledBorderColor = MaterialTheme.colorScheme.outline,
        disabledTextColor = MaterialTheme.colorScheme.onSurface,
        disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
        disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Dialog(
        onDismissRequest = onCancelar,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .testTag("dialogo_nueva_actividad"),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            shadowElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 22.dp),
            ) {
                Text(
                    text = stringResource(R.string.form_titulo_pantalla),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Campo: Título
                Text(
                    text = stringResource(R.string.form_campo_titulo),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = formulario.titulo,
                    onValueChange = onTituloChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_titulo"),
                    singleLine = true,
                    isError = formulario.errores.titulo != null,
                    shape = RoundedCornerShape(6.dp),
                    colors = coloresCampo,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next,
                    ),
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Campo: Materia
                Text(
                    text = stringResource(R.string.form_campo_materia),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = formulario.materia,
                    onValueChange = onMateriaChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_materia"),
                    singleLine = true,
                    isError = formulario.errores.materia != null,
                    shape = RoundedCornerShape(6.dp),
                    colors = coloresCampo,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Campo: Fecha de entrega (abre DatePickerDialog al tocar)
                Text(
                    text = stringResource(R.string.form_campo_fecha),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = formulario.fechaEntregaEpochDay?.let {
                        FechaUtils.formatearFechaIso(it)
                    }.orEmpty(),
                    onValueChange = {},
                    readOnly = true,
                    enabled = true,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.form_placeholder_fecha),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    isError = formulario.errores.fecha != null,
                    trailingIcon = {
                        IconButton(
                            onClick = { mostrarSelectorFecha = true },
                            modifier = Modifier.testTag("btn_abrir_calendario"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = stringResource(R.string.cd_selector_fecha),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    colors = coloresCampo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { mostrarSelectorFecha = true }
                        .testTag("selector_fecha_entrega"),
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Campo: Prioridad (desplegable, media por defecto)
                Text(
                    text = stringResource(R.string.prioridad_etiqueta),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                ExposedDropdownMenuBox(
                    expanded = menuPrioridadAbierto,
                    onExpandedChange = { menuPrioridadAbierto = it },
                ) {
                    OutlinedTextField(
                        value = prioridadTextoActual,
                        onValueChange = {},
                        readOnly = true,
                        singleLine = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuPrioridadAbierto)
                        },
                        shape = RoundedCornerShape(6.dp),
                        colors = coloresCampo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .testTag("dropdown_prioridad"),
                    )

                    ExposedDropdownMenu(
                        expanded = menuPrioridadAbierto,
                        onDismissRequest = { menuPrioridadAbierto = false },
                    ) {
                        val opciones = listOf(
                            Prioridad.ALTA to R.string.prioridad_alta,
                            Prioridad.MEDIA to R.string.prioridad_media,
                            Prioridad.BAJA to R.string.prioridad_baja,
                        )
                        opciones.forEach { (prioridad, textoRes) ->
                            DropdownMenuItem(
                                text = { Text(text = stringResource(textoRes)) },
                                onClick = {
                                    onPrioridadChange(prioridad)
                                    menuPrioridadAbierto = false
                                },
                                modifier = Modifier.testTag("prioridad_${prioridad.name.lowercase()}"),
                            )
                        }
                    }
                }

                // Mensaje de validación en rojo si falta algún campo obligatorio
                if (primerErrorTexto != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = primerErrorTexto,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("error_validacion_formulario"),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Botones "Guardar" y "Cancelar" alineados a la izquierda
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = onGuardar,
                        enabled = !formulario.guardando,
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = statusColors.encabezadoFondo,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_guardar_actividad"),
                    ) {
                        Text(
                            text = stringResource(R.string.btn_guardar),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    Button(
                        onClick = onCancelar,
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = statusColors.botonSecundarioFondo,
                            contentColor = statusColors.botonSecundarioTexto,
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp,
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_cancelar_formulario"),
                    ) {
                        Text(
                            text = stringResource(R.string.btn_cancelar),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }

    if (mostrarSelectorFecha) {
        val fechaInicialMillis = FechaUtils.millisUtcDesdeEpochDay(
            formulario.fechaEntregaEpochDay ?: hoyEpochDay
        )
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = fechaInicialMillis,
        )

        DatePickerDialog(
            onDismissRequest = { mostrarSelectorFecha = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millisUtc ->
                            onFechaSeleccionada(FechaUtils.epochDayDesdeMillisUtc(millisUtc))
                        }
                        mostrarSelectorFecha = false
                    },
                    modifier = Modifier.testTag("btn_confirmar_fecha"),
                ) {
                    Text(stringResource(R.string.date_picker_confirmar))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { mostrarSelectorFecha = false },
                    modifier = Modifier.testTag("btn_cancelar_fecha"),
                ) {
                    Text(stringResource(R.string.btn_cancelar))
                }
            },
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        text = stringResource(R.string.date_picker_titulo),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp),
                    )
                },
            )
        }
    }
}
