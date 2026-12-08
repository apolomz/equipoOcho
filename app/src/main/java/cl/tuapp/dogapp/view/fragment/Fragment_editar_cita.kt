package cl.tuapp.dogapp.view.fragment

import android.content.res.ColorStateList
import android.os.Bundle
import android.text.method.DigitsKeyListener
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import cl.tuapp.dogapp.R
import cl.tuapp.dogapp.databinding.FragmentEditarCitaBinding
import cl.tuapp.dogapp.model.Cita
import cl.tuapp.dogapp.viewmodel.EditarCitaViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class Fragment_editar_cita : Fragment() {

    private var _binding: FragmentEditarCitaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EditarCitaViewModel by viewModels()

    private var citaActual: Cita? = null
    private var datosCargados = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditarCitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val idCita = arguments?.getString("idCita").orEmpty()
        if (idCita.isBlank()) {
            Toast.makeText(requireContext(), "No se recibió la cita", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
            return
        }

        // Criterio 5: Solo permitir dígitos en teléfono
        binding.etTelefono.keyListener = DigitsKeyListener.getInstance("0123456789")

        configurarValidacionCampos()
        configurarObservadores(idCita)
        configurarEventos()
    }

    private fun configurarValidacionCampos() {
        binding.actvRaza.threshold = 2

        binding.etNombreMascota.addTextChangedListener { validarFormulario() }
        binding.actvRaza.addTextChangedListener { validarFormulario() }
        binding.etNombrePropietario.addTextChangedListener { validarFormulario() }
        binding.etTelefono.addTextChangedListener { validarFormulario() }
    }

    private fun validarFormulario() {
        val mascotaOk = !binding.etNombreMascota.text.isNullOrBlank()
        val razaOk = !binding.actvRaza.text.isNullOrBlank()
        val propietarioOk = !binding.etNombrePropietario.text.isNullOrBlank()
        val telefonoOk = !binding.etTelefono.text.isNullOrBlank()

        val habilitar = mascotaOk && razaOk && propietarioOk && telefonoOk &&
                (viewModel.cargando.value != true)
        binding.btnEditarCita.isEnabled = habilitar

        // Criterio 7: Texto e ícono blancos cuando los 4 campos están llenos
        val colorContenido = ContextCompat.getColor(
            requireContext(),
            if (habilitar) R.color.white else R.color.black
        )
        binding.btnEditarCita.setTextColor(colorContenido)
        binding.btnEditarCita.iconTint = ColorStateList.valueOf(colorContenido)
    }

    private fun configurarObservadores(idCita: String) {
        // Criterio 3: Lista de razas para autocompletar desde 2 letras
        viewModel.razas.observe(viewLifecycleOwner) { listaRazas ->
            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                listaRazas
            )
            binding.actvRaza.setAdapter(adapter)
        }

        // Precargar datos actuales de la cita
        viewModel.obtenerCita(idCita).observe(viewLifecycleOwner) { cita ->
            if (cita != null && !datosCargados) {
                citaActual = cita
                binding.etNombreMascota.setText(cita.nombreMascota)
                binding.actvRaza.setText(cita.raza, false)
                binding.etNombrePropietario.setText(cita.nombrePropietario)
                binding.etTelefono.setText(cita.telefono)
                datosCargados = true
                validarFormulario()
            }
        }

        // Bloquear botón mientras actualiza en Firestore / consulta imagen
        viewModel.cargando.observe(viewLifecycleOwner) { estaCargando ->
            if (estaCargando) {
                binding.btnEditarCita.isEnabled = false
            } else {
                validarFormulario()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { mensajeError ->
            if (!mensajeError.isNullOrBlank()) {
                Toast.makeText(requireContext(), mensajeError, Toast.LENGTH_SHORT).show()
            }
        }

        // Criterio 8: Reaccionar cuando el ViewModel confirma la actualización
        viewModel.citaActualizada.observe(viewLifecycleOwner) { actualizada ->
            if (actualizada) {
                Toast.makeText(requireContext(), "Cita actualizada", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack(R.id.fragment_home, false)
            }
        }
    }

    private fun configurarEventos() {
        // Criterio 1: Flecha atrás vuelve a Detalle de Cita
        binding.btnBackEditar.setOnClickListener {
            findNavController().popBackStack()
        }

        // Criterio 6: Delegar la edición al ViewModel
        binding.btnEditarCita.setOnClickListener {
            val cita = citaActual ?: return@setOnClickListener
            viewModel.editarCita(
                citaOriginal = cita,
                nombreMascota = binding.etNombreMascota.text.toString(),
                raza = binding.actvRaza.text.toString(),
                nombrePropietario = binding.etNombrePropietario.text.toString(),
                telefono = binding.etTelefono.text.toString()
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}