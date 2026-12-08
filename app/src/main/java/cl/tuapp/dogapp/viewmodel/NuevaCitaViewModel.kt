package cl.tuapp.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.tuapp.dogapp.model.Cita
import cl.tuapp.dogapp.repository.CitaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NuevaCitaViewModel @Inject constructor(
    private val repository: CitaRepository
) : ViewModel() {

    private val _razas = MutableLiveData<List<String>>()
    val razas: LiveData<List<String>> = _razas

    private val _citaGuardada = MutableLiveData<Boolean>()
    val citaGuardada: LiveData<Boolean> = _citaGuardada

    private val _cargando = MutableLiveData<Boolean>()
    val cargando: LiveData<Boolean> = _cargando

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        cargarRazas()
    }

    fun cargarRazas() {
        viewModelScope.launch {
            _razas.value = repository.obtenerRazas()
        }
    }

    fun guardarNuevaCita(
        nombreMascota: String,
        raza: String,
        nombrePropietario: String,
        telefono: String,
        sintoma: String
    ) {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                val razaLimpia = raza.trim()
                val imagenUrl = repository.obtenerImagenPorRaza(razaLimpia)
                val nuevaCita = Cita(
                    nombreMascota = nombreMascota.trim(),
                    raza = razaLimpia,
                    nombrePropietario = nombrePropietario.trim(),
                    telefono = telefono.trim(),
                    sintoma = sintoma,
                    urlImagen = imagenUrl
                )
                repository.insertar(nuevaCita)
                _citaGuardada.value = true
            } catch (e: Exception) {
                _error.value = e.message ?: "Error al guardar la cita en Firestore"
            } finally {
                _cargando.value = false
            }
        }
    }
}