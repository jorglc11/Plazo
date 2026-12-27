package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notifications.RecordatorioScheduler
import com.example.ui.ActividadesViewModel
import com.example.ui.EventoUiPlazo
import com.example.ui.screens.PantallaPrincipal
import com.example.ui.theme.PlazoTheme
import kotlinx.coroutines.launch

/**
 * Actividad principal de Plazo.
 * Configura visualización edge-to-edge con barra de estado clara sobre el encabezado guinda,
 * gestiona el permiso de notificaciones en Android 13+ y renderiza la pantalla principal
 * junto con el modal de nueva actividad.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: ActividadesViewModel by viewModels {
        val app = application as PlazoApplication
        ActividadesViewModel.Factory(
            repository = app.repository,
            recordatorios = app.recordatorios,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
        )

        setContent {
            PlazoTheme {
                val context = LocalContext.current
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()

                val permisoNotificacionesLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission(),
                ) { concedido ->
                    viewModel.actualizarEstadoPermisoNotificaciones(concedido)
                    if (!concedido) {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = context.getString(R.string.permiso_denegado_snackbar),
                                duration = SnackbarDuration.Short,
                            )
                        }
                    }
                }

                LaunchedEffect(Unit) {
                    val concedido = RecordatorioScheduler.tienePermisoNotificaciones(context)
                    viewModel.actualizarEstadoPermisoNotificaciones(concedido)
                }

                val solicitarPermiso: () -> Unit = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permisoNotificacionesLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.actualizarEstadoPermisoNotificaciones(true)
                    }
                }

                LaunchedEffect(viewModel) {
                    viewModel.eventos.collect { evento ->
                        when (evento) {
                            is EventoUiPlazo.MostrarMensaje -> {
                                snackbarHostState.showSnackbar(
                                    message = context.getString(evento.textoResId),
                                    duration = SnackbarDuration.Short,
                                )
                            }
                            EventoUiPlazo.SolicitarPermisoNotificaciones -> {
                                solicitarPermiso()
                            }
                        }
                    }
                }

                PantallaPrincipal(
                    uiState = uiState,
                    snackbarHostState = snackbarHostState,
                    onSeleccionarPestana = viewModel::seleccionarPestana,
                    onNuevaActividad = viewModel::abrirFormularioNuevaActividad,
                    onTituloChange = viewModel::actualizarTitulo,
                    onMateriaChange = viewModel::actualizarMateria,
                    onFechaSeleccionada = viewModel::actualizarFechaEntrega,
                    onPrioridadChange = viewModel::actualizarPrioridad,
                    onGuardarActividad = viewModel::guardarActividad,
                    onCerrarFormulario = viewModel::cerrarFormulario,
                    onMarcarEntregada = viewModel::marcarComoEntregada,
                    onReabrir = viewModel::reabrirActividad,
                    onSolicitarBorrado = viewModel::solicitarConfirmacionBorrado,
                    onConfirmarBorrado = viewModel::confirmarBorrado,
                    onCancelarBorrado = viewModel::cancelarBorrado,
                    onSolicitarPermisoNotificaciones = solicitarPermiso,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val concedido = RecordatorioScheduler.tienePermisoNotificaciones(this)
        viewModel.actualizarEstadoPermisoNotificaciones(concedido)
    }
}
