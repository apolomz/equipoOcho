package cl.tuapp.dogapp.viewmodel

import android.provider.ContactsContract
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.tuapp.dogapp.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Estados posibles del login y el registro. */
sealed class EstadoAuth{
    object Inactivo : EstadoAuth()
    object Cargando : EstadoAuth()
    object Exito : EstadoAuth()
    object ErrorLogin : EstadoAuth()
    object  ErrorRegistro : EstadoAuth()
}
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel(){
    // Criterios 8, 9, 12 y 13: los botones solo se habilitan con ambos campos llenos
    private val _camposCompletos = MutableLiveData(false)
    val camposCompletos: LiveData<Boolean> = _camposCompletos

    private val _estado = MutableLiveData<EstadoAuth>(EstadoAuth.Inactivo)
    val estado : LiveData<EstadoAuth> = _estado

    fun validarCampos(email: String, password: String){
        _camposCompletos.value = email.isNotBlank() && password.isNotBlank()
    }

    // Criterios 10 y 11
    fun login(email: String,password: String){
        _estado.value = EstadoAuth.Cargando
        viewModelScope.launch {
            val exitoso = authRepository.login(email.trim(), password)
            _estado.value = if (exitoso) EstadoAuth.Exito else EstadoAuth.ErrorLogin
        }
    }
    // Criterios 14 y 15
    fun registrar(email: String,password: String){
        _estado.value = EstadoAuth.Cargando
        viewModelScope.launch {
            val exitoso = authRepository.registrar(email.trim(),password)
            _estado.value = if (exitoso) EstadoAuth.Exito else EstadoAuth.ErrorRegistro
        }
    }
    /** El fragmento lo llama después de mostrar el Toast o navegar, para que al rotar no se repita. */
    fun estadoAtendido(){
        _estado.value = EstadoAuth.Inactivo
    }
}