package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.ActividadRepository
import com.example.domain.Actividad
import com.example.domain.ErroresFormulario
import com.example.domain.FechaUtils
import com.example.domain.Prioridad
import com.example.domain.ReglasActividades
import com.example.notifications.ProgramadorRecordatorios
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Pestañas disponibles en la pantalla principal. */
enum class PestanaActividades {
    PENDIENTES,
    ENTREGADAS,
}

/** Pantallas de la aplicación (navegación simple de dos vistas con BackHandler). */
sealed interface PantallaPlazo {
    data object Principal : PantallaPlazo
    data object FormularioNueva : PantallaPlazo
}

/** Estado del formulario para registrar una nueva actividad escolar. */
data class FormularioActividadState(
    val titulo: String = "",
    val materia: String = "",
    val fechaEntregaEpochDay: Long? = null,
    val prioridad: Prioridad = Prioridad.MEDIA,
    val errores: ErroresFormulario = ErroresFormulario(),
    val intentoEnvio: Boolean = false,
    val guardando: Boolean = false,
)

/** Estado inmutable expuesto por [ActividadesViewModel] hacia la interfaz Compose. */
data class PlazoUiState(
    val cargando: Boolean = true,
    val pantallaActual: PantallaPlazo = PantallaPlazo.Principal,
    val pestanaSeleccionada: PestanaActividades = PestanaActividades.PENDIENTES,
    val pendientes: List<Actividad> = emptyList(),
    val entregadas: List<Actividad> = emptyList(),
    val totalActividades: Int = 0,
    val totalEntregadas: Int = 0,
    val porcentajeAvance: Int = 0,
    val hoyEpochDay: Long = FechaUtils.hoyEpochDay(),
    val formulario: FormularioActividadState = FormularioActividadState(),
    val actividadPorBorrar: Actividad? = null,
    val mostrarBannerPermiso: Boolean = false,
)

/** Eventos puntuales (Snackbar, solicitud de permiso) consumidos por la UI. */
sealed interface EventoUiPlazo {
    data class MostrarMensaje(val textoResId: Int) : EventoUiPlazo
    data object SolicitarPermisoNotificaciones : EventoUiPlazo
}

/**
 * ViewModel principal que coordina las actividades (Room), el cálculo de avance/orden,
 * el formulario con validación y los recordatorios locales.
 */
class ActividadesViewModel(
    private val repository: ActividadRepository,
    private val recordatorios: ProgramadorRecordatorios,
    private val proveedorHoy: () -> Long = { FechaUtils.hoyEpochDay() },
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlazoUiState(hoyEpochDay = proveedorHoy()))
    val uiState: StateFlow<PlazoUiState> = _uiState.asStateFlow()

    private val _eventos = MutableSharedFlow<EventoUiPlazo>(extraBufferCapacity = 4)
    val eventos: SharedFlow<EventoUiPlazo> = _eventos.asSharedFlow()

    private var yaSePidioPermisoEnSesion: Boolean = false

    init {
        observarActividades()
    }

    private fun observarActividades() {
        viewModelScope.launch {
            repository.todasLasActividades
                .catch {
                    _uiState.update { it.copy(cargando = false) }
                    _eventos.tryEmit(EventoUiPlazo.MostrarMensaje(R.string.msg_error_base_datos))
                }
                .collect { todas ->
                    val hoy = proveedorHoy()
                    val pendientesOrdenadas = ReglasActividades.ordenarActividades(
                        todas.filter { !it.entregada }
                    )
                    val entregadasOrdenadas = ReglasActividades.ordenarActividades(
                        todas.filter { it.entregada }
                    )
                    val porcentaje = ReglasActividades.calcularPorcentajeAvance(todas)

                    _uiState.update { actual ->
                        actual.copy(
                            cargando = false,
                            hoyEpochDay = hoy,
                            pendientes = pendientesOrdenadas,
                            entregadas = entregadasOrdenadas,
                            totalActividades = todas.size,
                            totalEntregadas = entregadasOrdenadas.size,
                            porcentajeAvance = porcentaje,
                        )
                    }
                }
        }
    }

    /** Actualiza la visibilidad del aviso de permiso de notificaciones. */
    fun actualizarEstadoPermisoNotificaciones(concedido: Boolean) {
        _uiState.update { it.copy(mostrarBannerPermiso = !concedido) }
    }

    /** Cambia entre la pestaña de "Pendientes" y "Entregadas". */
    fun seleccionarPestana(pestana: PestanaActividades) {
        _uiState.update { it.copy(pestanaSeleccionada = pestana, hoyEpochDay = proveedorHoy()) }
    }

    /** Abre el formulario de nueva actividad reiniciando los campos (prioridad Media por defecto). */
    fun abrirFormularioNuevaActividad() {
        _uiState.update {
            it.copy(
                pantallaActual = PantallaPlazo.FormularioNueva,
                formulario = FormularioActividadState(prioridad = Prioridad.MEDIA),
            )
        }
    }

    /** Cierra el formulario y regresa a la pantalla principal. */
    fun cerrarFormulario() {
        _uiState.update {
            it.copy(
                pantallaActual = PantallaPlazo.Principal,
                formulario = FormularioActividadState(),
            )
        }
    }

    fun actualizarTitulo(valor: String) {
        _uiState.update { estado ->
            val nuevoForm = estado.formulario.copy(titulo = valor)
            val errores = if (nuevoForm.intentoEnvio) {
                ReglasActividades.validarFormulario(
                    titulo = nuevoForm.titulo,
                    materia = nuevoForm.materia,
                    fechaEntregaEpochDay = nuevoForm.fechaEntregaEpochDay,
                )
            } else {
                nuevoForm.errores.copy(titulo = null)
            }
            estado.copy(formulario = nuevoForm.copy(errores = errores))
        }
    }

    fun actualizarMateria(valor: String) {
        _uiState.update { estado ->
            val nuevoForm = estado.formulario.copy(materia = valor)
            val errores = if (nuevoForm.intentoEnvio) {
                ReglasActividades.validarFormulario(
                    titulo = nuevoForm.titulo,
                    materia = nuevoForm.materia,
                    fechaEntregaEpochDay = nuevoForm.fechaEntregaEpochDay,
                )
            } else {
                nuevoForm.errores.copy(materia = null)
            }
            estado.copy(formulario = nuevoForm.copy(errores = errores))
        }
    }

    fun actualizarFechaEntrega(epochDay: Long) {
        _uiState.update { estado ->
            val nuevoForm = estado.formulario.copy(fechaEntregaEpochDay = epochDay)
            val errores = if (nuevoForm.intentoEnvio) {
                ReglasActividades.validarFormulario(
                    titulo = nuevoForm.titulo,
                    materia = nuevoForm.materia,
                    fechaEntregaEpochDay = nuevoForm.fechaEntregaEpochDay,
                )
            } else {
                nuevoForm.errores.copy(fecha = null)
            }
            estado.copy(formulario = nuevoForm.copy(errores = errores))
        }
    }

    fun actualizarPrioridad(prioridad: Prioridad) {
        _uiState.update { estado ->
            estado.copy(formulario = estado.formulario.copy(prioridad = prioridad))
        }
    }

    /**
     * Valida y guarda una nueva actividad en Room. Programa el recordatorio local
     * un día antes a las 9:00 y solicita el permiso de notificaciones si aún no se ha pedido.
     */
    fun guardarActividad() {
        val form = _uiState.value.formulario
        if (form.guardando) return

        val errores = ReglasActividades.validarFormulario(
            titulo = form.titulo,
            materia = form.materia,
            fechaEntregaEpochDay = form.fechaEntregaEpochDay,
        )

        if (errores.hayErrores) {
            _uiState.update {
                it.copy(
                    formulario = it.formulario.copy(
                        errores = errores,
                        intentoEnvio = true,
                    )
                )
            }
            return
        }

        val fechaSeleccionada = form.fechaEntregaEpochDay ?: return

        _uiState.update { it.copy(formulario = it.formulario.copy(guardando = true)) }

        viewModelScope.launch {
            runCatching {
                val nuevaActividad = Actividad(
                    titulo = form.titulo.trim(),
                    materia = form.materia.trim(),
                    fechaEntregaEpochDay = fechaSeleccionada,
                    prioridad = form.prioridad,
                    entregada = false,
                )
                val idGenerado = repository.guardar(nuevaActividad)
                val actividadGuardada = nuevaActividad.copy(id = idGenerado)
                recordatorios.programar(actividadGuardada)
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        pantallaActual = PantallaPlazo.Principal,
                        pestanaSeleccionada = PestanaActividades.PENDIENTES,
                        formulario = FormularioActividadState(),
                    )
                }
                _eventos.tryEmit(EventoUiPlazo.MostrarMensaje(R.string.msg_actividad_guardada))

                // Solicitar permiso de notificaciones al guardar si aún falta concederlo
                if (_uiState.value.mostrarBannerPermiso && !yaSePidioPermisoEnSesion) {
                    yaSePidioPermisoEnSesion = true
                    _eventos.tryEmit(EventoUiPlazo.SolicitarPermisoNotificaciones)
                }
            }.onFailure {
                _uiState.update { it.copy(formulario = it.formulario.copy(guardando = false)) }
                _eventos.tryEmit(EventoUiPlazo.MostrarMensaje(R.string.msg_error_base_datos))
            }
        }
    }

    /** Marca la actividad como entregada y cancela su recordatorio local. */
    fun marcarComoEntregada(actividad: Actividad) {
        viewModelScope.launch {
            runCatching {
                repository.cambiarEstadoEntrega(actividad.id, entregada = true)
                recordatorios.cancelar(actividad.id)
            }.onSuccess {
                _eventos.tryEmit(EventoUiPlazo.MostrarMensaje(R.string.msg_actividad_entregada))
            }.onFailure {
                _eventos.tryEmit(EventoUiPlazo.MostrarMensaje(R.string.msg_error_base_datos))
            }
        }
    }

    /** Reabre una actividad entregada y vuelve a programar su recordatorio local. */
    fun reabrirActividad(actividad: Actividad) {
        viewModelScope.launch {
            runCatching {
                repository.cambiarEstadoEntrega(actividad.id, entregada = false)
                recordatorios.programar(actividad.copy(entregada = false))
            }.onSuccess {
                _eventos.tryEmit(EventoUiPlazo.MostrarMensaje(R.string.msg_actividad_reabierta))
            }.onFailure {
                _eventos.tryEmit(EventoUiPlazo.MostrarMensaje(R.string.msg_error_base_datos))
            }
        }
    }

    /** Abre el diálogo de confirmación para borrar una actividad. */
    fun solicitarConfirmacionBorrado(actividad: Actividad) {
        _uiState.update { it.copy(actividadPorBorrar = actividad) }
    }

    /** Cancela la eliminación y cierra el diálogo de confirmación. */
    fun cancelarBorrado() {
        _uiState.update { it.copy(actividadPorBorrar = null) }
    }

    /** Elimina definitivamente la actividad confirmada y cancela su recordatorio. */
    fun confirmarBorrado() {
        val actividad = _uiState.value.actividadPorBorrar ?: return
        _uiState.update { it.copy(actividadPorBorrar = null) }

        viewModelScope.launch {
            runCatching {
                recordatorios.cancelar(actividad.id)
                repository.eliminar(actividad.id)
            }.onSuccess {
                _eventos.tryEmit(EventoUiPlazo.MostrarMensaje(R.string.msg_actividad_borrada))
            }.onFailure {
                _eventos.tryEmit(EventoUiPlazo.MostrarMensaje(R.string.msg_error_base_datos))
            }
        }
    }

    /** Fábrica manual para crear [ActividadesViewModel] sin frameworks de DI adicionales. */
    class Factory(
        private val repository: ActividadRepository,
        private val recordatorios: ProgramadorRecordatorios,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ActividadesViewModel::class.java)) {
                "Clase ViewModel desconocida: ${modelClass.name}"
            }
            return ActividadesViewModel(repository, recordatorios) as T
        }
    }
}
