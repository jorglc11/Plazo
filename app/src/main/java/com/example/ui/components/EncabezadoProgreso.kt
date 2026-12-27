package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.PlazoThemeTokens

/**
 * Encabezado superior plano color guinda (#8A2036) fiel al diseño solicitado:
 * título "Plazo", texto de avance ("X % entregado"), barra de progreso azul sobre pista blanca
 * y leyenda de uso sin conexión.
 */
@Composable
fun EncabezadoProgreso(
    porcentajeAvance: Int,
    modifier: Modifier = Modifier,
) {
    val statusColors = PlazoThemeTokens.statusColors
    val progresoAnimado by animateFloatAsState(
        targetValue = (porcentajeAvance / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "progreso_entregas",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(statusColors.encabezadoFondo),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                ),
                color = statusColors.sobreEncabezado,
                modifier = Modifier.testTag("header_app_name"),
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.progreso_entregado, porcentajeAvance),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = statusColors.sobreEncabezado,
                modifier = Modifier.testTag("header_progress_percentage"),
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Barra de progreso blanca con relleno azul nítido
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(statusColors.barraProgresoPista)
                    .testTag("header_progress_bar"),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = progresoAnimado)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(statusColors.barraProgresoRelleno),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.progreso_offline_aviso),
                style = MaterialTheme.typography.bodySmall,
                color = statusColors.sobreEncabezado.copy(alpha = 0.92f),
            )
        }
    }
}
