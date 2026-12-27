package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.Actividad
import com.example.domain.EstadoBorde
import com.example.domain.FechaUtils
import com.example.domain.Prioridad
import com.example.domain.ReglasActividades
import com.example.ui.theme.PlazoThemeTokens

/**
 * Tarjeta compacta fiel al diseño visual de Plazo:
 * - Borde lateral izquierdo grueso de color (rojo vencida, naranja 0–3 días, verde >3 días, gris entregada).
 * - Título en negrita.
 * - "Materia · prioridad <alta|media|baja>".
 * - "YYYY-MM-DD · <estado / días restantes>".
 * - Dos botones compactos a la izquierda: "Entregada" / "Reabrir" (guinda) y "Borrar" (gris).
 */
@Composable
fun TarjetaActividad(
    actividad: Actividad,
    hoyEpochDay: Long,
    onMarcarEntregada: () -> Unit,
    onReabrir: () -> Unit,
    onSolicitarBorrado: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val diasRestantes = FechaUtils.calcularDiasRestantes(actividad.fechaEntregaEpochDay, hoyEpochDay)
    val estadoBorde = ReglasActividades.determinarEstadoBorde(actividad.entregada, diasRestantes)
    val statusColors = PlazoThemeTokens.statusColors

    val colorBorde = when (estadoBorde) {
        EstadoBorde.VENCIDA -> statusColors.vencidaBorde
        EstadoBorde.PROXIMA -> statusColors.proximaBorde
        EstadoBorde.A_TIEMPO -> statusColors.aTiempoBorde
        EstadoBorde.ENTREGADA -> statusColors.entregadaBorde
    }

    val textoPrioridad = when (actividad.prioridad) {
        Prioridad.ALTA -> stringResource(R.string.prioridad_alta)
        Prioridad.MEDIA -> stringResource(R.string.prioridad_media)
        Prioridad.BAJA -> stringResource(R.string.prioridad_baja)
    }

    val textoEstado = when {
        actividad.entregada -> stringResource(R.string.estado_entregada)
        diasRestantes < 0 -> stringResource(R.string.dias_vencida)
        diasRestantes == 0 -> stringResource(R.string.dias_hoy)
        diasRestantes == 1 -> stringResource(R.string.dias_uno)
        else -> stringResource(R.string.dias_varios, diasRestantes)
    }

    val fechaIso = FechaUtils.formatearFechaIso(actividad.fechaEntregaEpochDay)
    val descEntregada = stringResource(R.string.cd_marcar_entregada, actividad.titulo)
    val descReabrir = stringResource(R.string.cd_reabrir, actividad.titulo)
    val descBorrar = stringResource(R.string.cd_borrar, actividad.titulo)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("actividad_card_${actividad.id}"),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, statusColors.bordeCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            // Borde izquierdo de color que indica el estado de la entrega
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(colorBorde),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 10.dp),
            ) {
                Text(
                    text = actividad.titulo,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = stringResource(
                        R.string.card_materia_prioridad,
                        actividad.materia,
                        textoPrioridad,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = stringResource(
                        R.string.card_fecha_estado,
                        fechaIso,
                        textoEstado,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Dos botones alineados a la izquierda respetando área táctil mínima de 48dp
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (actividad.entregada) {
                        Button(
                            onClick = onReabrir,
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = statusColors.encabezadoFondo,
                                contentColor = Color.White,
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .semantics { contentDescription = descReabrir }
                                .testTag("btn_reabrir_${actividad.id}"),
                        ) {
                            Text(
                                text = stringResource(R.string.accion_reabrir),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    } else {
                        Button(
                            onClick = onMarcarEntregada,
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = statusColors.encabezadoFondo,
                                contentColor = Color.White,
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .semantics { contentDescription = descEntregada }
                                .testTag("btn_entregar_${actividad.id}"),
                        ) {
                            Text(
                                text = stringResource(R.string.accion_entregada),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }

                    Button(
                        onClick = onSolicitarBorrado,
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = statusColors.botonSecundarioFondo,
                            contentColor = statusColors.botonSecundarioTexto,
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp,
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .semantics { contentDescription = descBorrar }
                            .testTag("btn_borrar_${actividad.id}"),
                    ) {
                        Text(
                            text = stringResource(R.string.accion_borrar),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}
