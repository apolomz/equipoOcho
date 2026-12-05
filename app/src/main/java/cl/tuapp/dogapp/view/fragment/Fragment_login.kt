package cl.tuapp.dogapp.view.fragment

import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import cl.tuapp.dogapp.R
import cl.tuapp.dogapp.databinding.FragmentLoginBinding
import cl.tuapp.dogapp.viewmodel.EstadoAuth
import cl.tuapp.dogapp.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint

/** HU 1.0 - Ventana Login y Registro (Firebase Authentication) */
@AndroidEntryPoint
class Fragment_login : Fragment() {
    private lateinit var binding: FragmentLoginBinding
    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLoginBinding.inflate(inflater)
        binding.lifecycleOwner = this
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        controladores()
        observadores()
    }
    private fun email() = binding.etEmail.text?.toString().orEmpty()
    private fun password() = binding.etPassword.text?.toString().orEmpty()

    private fun controladores() {
        // Cada cambio en los campos revisa si se habilitan los botones
        binding.etEmail.doAfterTextChanged { loginViewModel.validarCampos(email(), password()) }
        binding.etPassword.doAfterTextChanged { loginViewModel.validarCampos(email(), password()) }

        binding.btnLogin.setOnClickListener { loginViewModel.login(email(), password()) }
        binding.tvRegistrate.setOnClickListener { loginViewModel.registrar(email(), password()) }
    }

    private fun observadores() {
        // Criterios 8, 9, 12 y 13
        loginViewModel.camposCompletos.observe(viewLifecycleOwner) { completos ->
            habilitarBotones(completos)
        }

        // Criterios 10, 11, 14 y 15
        loginViewModel.estado.observe(viewLifecycleOwner) { estado ->
            mostrarCargando(estado == EstadoAuth.Cargando)
            when (estado) {
                EstadoAuth.Exito -> {
                    loginViewModel.estadoAtendido()
                    findNavController().navigate(R.id.action_fragment_login_to_fragment_home)
                }
                EstadoAuth.ErrorLogin -> {
                    Toast.makeText(requireContext(), R.string.login_incorrecto, Toast.LENGTH_SHORT).show()
                    loginViewModel.estadoAtendido()
                }
                EstadoAuth.ErrorRegistro -> {
                    Toast.makeText(requireContext(), R.string.error_registro, Toast.LENGTH_SHORT).show()
                    loginViewModel.estadoAtendido()
                }
                else -> Unit
            }
        }
    }
    private fun habilitarBotones(habilitar: Boolean) {
        binding.btnLogin.isEnabled = habilitar
        // Criterio 9: con el botón habilitado, "Login" va en blanco bold
        binding.btnLogin.setTypeface(null, if (habilitar) Typeface.BOLD else Typeface.NORMAL)
        binding.tvRegistrate.isEnabled = habilitar
    }

    private fun mostrarCargando(cargando: Boolean) {
        binding.progressLogin.visibility = if (cargando) View.VISIBLE else View.GONE
        if (cargando) {
            binding.btnLogin.isEnabled = false
            binding.tvRegistrate.isEnabled = false
        } else {
            habilitarBotones(loginViewModel.camposCompletos.value == true)
        }
    }

}


