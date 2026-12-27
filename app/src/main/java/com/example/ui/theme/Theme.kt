package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Colores semánticos adicionales propios de Plazo (encabezado guinda, barra azul,
 * botones secundarios grises y franjas de estado de las tarjetas).
 */
@Immutable
data class PlazoStatusColors(
    val vencidaBorde: Color,
    val proximaBorde: Color,
    val aTiempoBorde: Color,
    val entregadaBorde: Color,
    val encabezadoFondo: Color,
    val sobreEncabezado: Color,
    val barraProgresoRelleno: Color,
    val barraProgresoPista: Color,
    val botonSecundarioFondo: Color,
    val botonSecundarioTexto: Color,
    val bordeCard: Color,
)

private val ClaroStatusColors = PlazoStatusColors(
    vencidaBorde = BordeVencidaClaro,
    proximaBorde = BordeProximaClaro,
    aTiempoBorde = BordeATiempoClaro,
    entregadaBorde = BordeEntregadaClaro,
    encabezadoFondo = Guinda,
    sobreEncabezado = Color.White,
    barraProgresoRelleno = BarraProgresoRelleno,
    barraProgresoPista = BarraProgresoPista,
    botonSecundarioFondo = BotonSecundarioClaro,
    botonSecundarioTexto = TintaPrincipal,
    bordeCard = BordeCardClaro,
)

private val OscuroStatusColors = PlazoStatusColors(
    vencidaBorde = BordeVencidaOscuro,
    proximaBorde = BordeProximaOscuro,
    aTiempoBorde = BordeATiempoOscuro,
    entregadaBorde = BordeEntregadaOscuro,
    encabezadoFondo = Guinda,
    sobreEncabezado = Color.White,
    barraProgresoRelleno = BarraProgresoRelleno,
    barraProgresoPista = BarraProgresoPista,
    botonSecundarioFondo = BotonSecundarioOscuro,
    botonSecundarioTexto = TintaClara,
    bordeCard = BordeOscuro,
)

val LocalPlazoStatusColors = staticCompositionLocalOf { ClaroStatusColors }

private val PlazoLightColorScheme = lightColorScheme(
    primary = Guinda,
    onPrimary = Color.White,
    primaryContainer = GuindaContenedorClaro,
    onPrimaryContainer = OnGuindaContenedorClaro,
    secondary = BotonSecundarioClaro,
    onSecondary = TintaPrincipal,
    secondaryContainer = BotonSecundarioClaro,
    onSecondaryContainer = TintaPrincipal,
    background = FondoGrisClaro,
    onBackground = TintaPrincipal,
    surface = SuperficieBlanca,
    onSurface = TintaPrincipal,
    surfaceVariant = BotonSecundarioClaro,
    onSurfaceVariant = TintaSecundaria,
    outline = BordeCampoClaro,
    error = BordeVencidaClaro,
    onError = Color.White,
)

private val PlazoDarkColorScheme = darkColorScheme(
    primary = GuindaSuaveOscuro,
    onPrimary = OnGuindaSuaveOscuro,
    primaryContainer = GuindaContenedorOscuro,
    onPrimaryContainer = OnGuindaContenedorOscuro,
    secondary = BotonSecundarioOscuro,
    onSecondary = TintaClara,
    secondaryContainer = BotonSecundarioOscuro,
    onSecondaryContainer = TintaClara,
    background = FondoCarbon,
    onBackground = TintaClara,
    surface = SuperficieCarbon,
    onSurface = TintaClara,
    surfaceVariant = BotonSecundarioOscuro,
    onSurfaceVariant = TintaSecundariaClara,
    outline = BordeOscuro,
    error = BordeVencidaOscuro,
    onError = Color.Black,
)

val PlazoShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(16.dp),
)

/**
 * Tema principal de Plazo con identidad guinda (#8A2036) y fondo gris claro permanente
 * para mantener exactamente el diseño visual solicitado independientemente del modo del sistema.
 */
@Composable
fun PlazoTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = PlazoLightColorScheme
    val statusColors = ClaroStatusColors

    CompositionLocalProvider(LocalPlazoStatusColors provides statusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PlazoTypography,
            shapes = PlazoShapes,
            content = content,
        )
    }
}

object PlazoThemeTokens {
    val statusColors: PlazoStatusColors
        @Composable get() = LocalPlazoStatusColors.current
}
