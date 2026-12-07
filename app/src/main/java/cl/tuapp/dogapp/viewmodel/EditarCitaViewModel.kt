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
class EditarCitaViewModel @Inject constructor(
    private val repository: CitaRepository
) : ViewModel() {

    private val _razas = MutableLiveData<List<String>>()
    val razas: LiveData<List<String>> = _razas

    private val _citaActualizada = MutableLiveData<Boolean>()
    val citaActualizada: LiveData<Boolean> = _citaActualizada

    private val _cargando = MutableLiveData<Boolean>()
    val cargando: LiveData<Boolean> = _cargando

    init {
        cargarRazas()
    }

    private fun cargarRazas() {
        viewModelScope.launch {
            _razas.value = repository.obtenerRazas()
        }
    }

    fun obtenerCita(idCita: String): LiveData<Cita?> {
        return repository.obtenerCita(idCita)
    }

    fun editarCita(
        citaOriginal: Cita,
        nombreMascota: String,
        raza: String,
        nombrePropietario: String,
        telefono: String
    ) {
        viewModelScope.launch {
            _cargando.value = true

            val razaLimpia = raza.trim()
            // Si el usuario cambió la raza, buscamos una imagen nueva; si no, conservamos la actual
            val nuevaUrlImagen = if (!razaLimpia.equals(citaOriginal.raza, ignoreCase = true)) {
                repository.obtenerImagenPorRaza(razaLimpia)
            } else {
                citaOriginal.urlImagen
            }

            val citaEditada = citaOriginal.copy(
                nombreMascota = nombreMascota.trim(),
                raza = razaLimpia,
                nombrePropietario = nombrePropietario.trim(),
                telefono = telefono.trim(),
                urlImagen = nuevaUrlImagen
            )

            repository.actualizar(citaEditada)
            _cargando.value = false
            _citaActualizada.value = true
        }
    }
}