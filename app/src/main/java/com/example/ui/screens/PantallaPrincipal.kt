package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.Actividad
import com.example.domain.Prioridad
import com.example.ui.PantallaPlazo
import com.example.ui.PestanaActividades
import com.example.ui.PlazoUiState
import com.example.ui.components.EncabezadoProgreso
import com.example.ui.components.TarjetaActividad
import com.example.ui.theme.PlazoThemeTokens

/**
 * Pantalla principal de Plazo fiel al diseño visual solicitado:
 * encabezado guinda plano, dos botones-pestaña ("Pendientes" y "Entregadas"),
 * lista de tarjetas con borde izquierdo de color (o mensaje limpio si no hay datos),
 * botón inferior de ancho completo "+ Nueva actividad" y modal superpuesto al agregar.
 */
@Composable
fun PantallaPrincipal(
    uiState: PlazoUiState,
    snackbarHostState: SnackbarHostState,
    onSeleccionarPestana: (PestanaActividades) -> Unit,
    onNuevaActividad: () -> Unit,
    onTituloChange: (String) -> Unit,
    onMateriaChange: (String) -> Unit,
    onFechaSeleccionada: (Long) -> Unit,
    onPrioridadChange: (Prioridad) -> Unit,
    onGuardarActividad: () -> Unit,
    onCerrarFormulario: () -> Unit,
    onMarcarEntregada: (Actividad) -> Unit,
    onReabrir: (Actividad) -> Unit,
    onSolicitarBorrado: (Actividad) -> Unit,
    onConfirmarBorrado: () -> Unit,
    onCancelarBorrado: () -> Unit,
    onSolicitarPermisoNotificaciones: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusColors = PlazoThemeTokens.statusColors
    val listaVisible = when (uiState.pestanaSeleccionada) {
        PestanaActividades.PENDIENTES -> uiState.pendientes
        PestanaActividades.ENTREGADAS -> uiState.entregadas
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        bottomBar = {
            // Botón inferior de ancho completo "+ Nueva actividad"
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    HorizontalDivider(color = statusColors.bordeCard)
                    Button(
                        onClick = onNuevaActividad,
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = statusColors.encabezadoFondo,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .heightIn(min = 48.dp)
                            .testTag("btn_nueva_actividad"),
                    ) {
                        Text(
                            text = stringResource(R.string.btn_nueva_actividad),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            EncabezadoProgreso(porcentajeAvance = uiState.porcentajeAvance)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .weight(1f),
            ) {
                // Dos pestañas tipo botón lado a lado: Pendientes y Entregadas
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BotonPestana(
                        texto = stringResource(R.string.tab_pendientes),
                        seleccionada = uiState.pestanaSeleccionada == PestanaActividades.PENDIENTES,
                        onClick = { onSeleccionarPestana(PestanaActividades.PENDIENTES) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_pendientes"),
                    )
                    BotonPestana(
                        texto = stringResource(R.string.tab_entregadas),
                        seleccionada = uiState.pestanaSeleccionada == PestanaActividades.ENTREGADAS,
                        onClick = { onSeleccionarPestana(PestanaActividades.ENTREGADAS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_entregadas"),
                    )
                }

                // Aviso discreto para activar recordatorios si falta permiso en Android 13+
                if (uiState.mostrarBannerPermiso) {
                    BannerPermisoNotificaciones(
                        onActivar = onSolicitarPermisoNotificaciones,
                        modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                    )
                }

                when {
                    uiState.cargando -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    listaVisible.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 28.dp),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Text(
                                text = stringResource(R.string.vacio_lista),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("estado_vacio_lista"),
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .testTag("lista_actividades"),
                            contentPadding = PaddingValues(
                                start = 12.dp,
                                end = 12.dp,
                                top = 2.dp,
                                bottom = 16.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(
                                items = listaVisible,
                                key = { it.id },
                            ) { actividad ->
                                TarjetaActividad(
                                    actividad = actividad,
                                    hoyEpochDay = uiState.hoyEpochDay,
                                    onMarcarEntregada = { onMarcarEntregada(actividad) },
                                    onReabrir = { onReabrir(actividad) },
                                    onSolicitarBorrado = { onSolicitarBorrado(actividad) },
                                    modifier = Modifier.animateItem(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal flotante "Nueva actividad"
    if (uiState.pantallaActual is PantallaPlazo.FormularioNueva) {
        DialogoNuevaActividad(
            formulario = uiState.formulario,
            hoyEpochDay = uiState.hoyEpochDay,
            onTituloChange = onTituloChange,
            onMateriaChange = onMateriaChange,
            onFechaSeleccionada = onFechaSeleccionada,
            onPrioridadChange = onPrioridadChange,
            onGuardar = onGuardarActividad,
            onCancelar = onCerrarFormulario,
        )
    }

    // Diálogo de confirmación antes de borrar una actividad
    val actividadABorrar = uiState.actividadPorBorrar
    if (actividadABorrar != null) {
        AlertDialog(
            onDismissRequest = onCancelarBorrado,
            title = {
                Text(
                    text = stringResource(R.string.dialogo_borrar_titulo),
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.dialogo_borrar_mensaje,
                        actividadABorrar.titulo,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirmarBorrado,
                    modifier = Modifier.testTag("btn_confirmar_borrado"),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text(text = stringResource(R.string.dialogo_borrar_confirmar))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onCancelarBorrado,
                    modifier = Modifier.testTag("btn_cancelar_borrado"),
                ) {
                    Text(text = stringResource(R.string.btn_cancelar))
                }
            },
        )
    }
}

@Composable
private fun BotonPestana(
    texto: String,
    seleccionada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusColors = PlazoThemeTokens.statusColors
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (seleccionada) {
                statusColors.encabezadoFondo
            } else {
                statusColors.botonSecundarioFondo
            },
            contentColor = if (seleccionada) {
                Color.White
            } else {
                statusColors.botonSecundarioTexto
            },
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
    }
}

@Composable
private fun BannerPermisoNotificaciones(
    onActivar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("banner_permiso_notificaciones"),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.permiso_banner_titulo),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = stringResource(R.string.permiso_banner_mensaje),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                )
            }
            TextButton(
                onClick = onActivar,
                modifier = Modifier.testTag("btn_activar_notificaciones"),
            ) {
                Text(
                    text = stringResource(R.string.permiso_banner_boton),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
