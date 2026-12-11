package cl.tuapp.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import cl.tuapp.dogapp.R
import cl.tuapp.dogapp.databinding.FragmentDetalleCitaBinding
import cl.tuapp.dogapp.model.Cita
import cl.tuapp.dogapp.viewmodel.CitaViewModel
import cl.tuapp.dogapp.viewmodel.CitaViewModel.EstadoBorrado
import com.bumptech.glide.Glide
import dagger.hilt.android.AndroidEntryPoint

/**
 * HU 4.0 - Detalle de Cita (SCRUM-16)
 * Muestra el detalle de la cita y permite editarla o eliminarla.
 */
@AndroidEntryPoint
class Fragment_detalle_cita : Fragment() {

    private var _binding: FragmentDetalleCitaBinding? = null
    private val binding get() = _binding!!

    private val citaViewModel: CitaViewModel by viewModels()
    private var citaActual: Cita? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetalleCitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val idCita = arguments?.getString("idCita") ?: return
        val numeroTurno = arguments?.getInt("numeroTurno", 0) ?: 0

        citaViewModel.obtenerCita(idCita).observe(viewLifecycleOwner) { cita ->
            citaActual = cita
            cita?.let { mostrarDatos(it, numeroTurno) }
            actualizarBotones()
        }

        configurarBotones()
        actualizarBotones()
        citaViewModel.estadoBorrado.observe(viewLifecycleOwner) { estado ->
            actualizarBotones()
            when (estado) {
                EstadoBorrado.ELIMINADA -> findNavController().popBackStack(R.id.fragment_home, false)
                EstadoBorrado.ERROR -> {
                    Toast.makeText(requireContext(), R.string.error_eliminar_cita, Toast.LENGTH_SHORT).show()
                    citaViewModel.reconocerErrorBorrado()
                }
                else -> Unit
            }
        }
    }

    private fun mostrarDatos(cita: Cita, numeroTurno: Int) {
        binding.tvToolbarTitle.text = cita.nombreMascota
        binding.tvTurno.text = if (numeroTurno > 0) {
            "# $numeroTurno"
        } else {
            "# ${cita.idDocumento.takeLast(4).uppercase()}"
        }
        binding.tvRaza.text = cita.raza
        binding.tvSintoma.text = cita.sintoma
        binding.tvPropietario.text = "Propietario: ${cita.nombrePropietario}"
        binding.tvTelefono.text = "Teléfono: ${cita.telefono}"

        Glide.with(this)
            .load(cita.urlImagen.ifBlank { null })
            .placeholder(R.drawable.img_perro)
            .centerCrop()
            .into(binding.ivMascota)
    }

    private fun configurarBotones() {
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.fabEliminar.setOnClickListener {
            citaActual?.let(citaViewModel::eliminarCita)
        }

        binding.fabEditar.setOnClickListener {
            citaActual?.let { cita ->
                val argumentos = Bundle().apply {
                    putString("idCita", cita.idDocumento)
                }

                findNavController().navigate(
                    R.id.action_fragment_detalle_cita_to_fragment_editar_cita,
                    argumentos
                )
            }
        }
    }

    private fun actualizarBotones() {
        val puedeModificar =
            citaActual != null && citaViewModel.estadoBorrado.value == EstadoBorrado.LISTO
        binding.fabEliminar.isEnabled = puedeModificar
        binding.fabEditar.isEnabled = puedeModificar
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}