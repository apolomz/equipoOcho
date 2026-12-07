package cl.tuapp.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.tuapp.dogapp.model.Cita
import cl.tuapp.dogapp.repository.CitaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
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

    fun eliminarCita(cita: Cita) {
        viewModelScope.launch { repository.eliminar(cita) }
    }
}
