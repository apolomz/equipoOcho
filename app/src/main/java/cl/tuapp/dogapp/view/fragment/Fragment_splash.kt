package cl.tuapp.dogapp.view.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import cl.tuapp.dogapp.R
import cl.tuapp.dogapp.databinding.FragmentSplashBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class Fragment_splash : Fragment(){
    private lateinit var binding: FragmentSplashBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSplashBinding.inflate(inflater)
        binding.lifecycleOwner = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ocultarBarrasDelSistema()
        esperarEIrAlLogin()
    }
    // Criterio 1: sin barras arriba ni abajo mientras se ve el splash
    private fun ocultarBarrasDelSistema(){
        val window = requireActivity().window
        WindowCompat.getInsetsController(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
    // Criterio 4: 5 segundos y luego al login.
    // Criterio 5: la acción tiene popUpTo inclusive, así que "atrás" en el login sale de la app.
    private fun esperarEIrAlLogin(){
        viewLifecycleOwner.lifecycleScope.launch {
            delay(DURACION_SPLASH_MS)
            findNavController().navigate(R.id.action_fragment_splash_to_fragment_login)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        val window= requireActivity().window
        WindowCompat.getInsetsController(window, window.decorView).show(WindowInsetsCompat.Type.systemBars())
    }
    companion object{
        private const val DURACION_SPLASH_MS = 5000L
    }
}