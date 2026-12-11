package cl.tuapp.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.tuapp.dogapp.model.Cita
import cl.tuapp.dogapp.repository.CitaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CitaViewModel @Inject constructor(
    private val repository: CitaRepository
) : ViewModel() {

    // HU 2.0: el Home observa esta lista
    val listaCitas: LiveData<List<Cita>> = repository.obtenerCitas()

    fun obtenerCita(idDocumento: String): LiveData<Cita?> = repository.obtenerCita(idDocumento)

    fun insertarCita(cita: Cita) {
        viewModelScope.launch { repository.insertar(cita) }
    }

    fun actualizarCita(cita: Cita) {
        viewModelScope.launch { repository.actualizar(cita) }
    }

    enum class EstadoBorrado { LISTO, ELIMINANDO, ELIMINADA, ERROR }

    private val _estadoBorrado = MutableLiveData(EstadoBorrado.LISTO)
    val estadoBorrado: LiveData<EstadoBorrado> = _estadoBorrado

    fun eliminarCita(cita: Cita) {
        if (_estadoBorrado.value != EstadoBorrado.LISTO || cita.idDocumento.isBlank()) return
        _estadoBorrado.value = EstadoBorrado.ELIMINANDO
        viewModelScope.launch {
            try {
                repository.eliminar(cita)
                _estadoBorrado.value = EstadoBorrado.ELIMINADA
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _estadoBorrado.value = EstadoBorrado.ERROR
            }
        }
    }

    fun reconocerErrorBorrado() {
        if (_estadoBorrado.value == EstadoBorrado.ERROR) {
            _estadoBorrado.value = EstadoBorrado.LISTO
        }
    }
}
