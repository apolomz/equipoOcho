package cl.tuapp.dogapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import cl.tuapp.dogapp.model.Cita
import cl.tuapp.dogapp.repository.CitaRepository
import kotlinx.coroutines.launch

class EditarCitaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CitaRepository(application)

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

    fun obtenerCita(idCita: Int): LiveData<Cita> {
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