package cl.tuapp.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import cl.tuapp.dogapp.model.Cita
import cl.tuapp.dogapp.repository.CitaRepository
import cl.tuapp.dogapp.util.MainDispatcherRule
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * Pruebas unitarias de EditarCitaViewModel (cargarRazas, obtenerCita y editarCita).
 */
class EditarCitaViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: CitaRepository
    private lateinit var viewModel: EditarCitaViewModel

    @Before
    fun setUp() {
        repository = mock()
        runBlocking {
            whenever(repository.obtenerRazas()).thenReturn(listOf("beagle", "labrador", "pug"))
        }
        viewModel = EditarCitaViewModel(repository)
    }

    // ---------- cargarRazas ----------

    @Test
    fun `al inicializar carga la lista de razas desde el repositorio`() {
        assertEquals(listOf("beagle", "labrador", "pug"), viewModel.razas.value)
    }

    @Test
    fun `cargarRazas actualiza LiveData con lista vacia cuando falla la API`() = runTest {
        whenever(repository.obtenerRazas()).thenReturn(emptyList())

        viewModel.cargarRazas()

        assertEquals(emptyList<String>(), viewModel.razas.value)
    }

    // ---------- obtenerCita ----------

    @Test
    fun `obtenerCita retorna el LiveData de la cita desde el repositorio`() {
        val citaSimulada = Cita(
            idDocumento = "doc-123",
            userId = "user-abc",
            nombreMascota = "Max",
            raza = "labrador",
            nombrePropietario = "Carlos Perez",
            telefono = "3001234567",
            sintoma = "Vacunación",
            urlImagen = "https://images.dog.ceo/breeds/labrador/foto.jpg"
        )
        val liveDataSimulado = MutableLiveData<Cita?>(citaSimulada)
        whenever(repository.obtenerCita("doc-123")).thenReturn(liveDataSimulado)

        val resultado = viewModel.obtenerCita("doc-123")

        assertEquals(citaSimulada, resultado.value)
        verify(repository).obtenerCita("doc-123")
    }

    // ---------- editarCita ----------

    @Test
    fun `editarCita sin cambiar raza conserva urlImagen y no consulta Retrofit`() = runTest {
        val urlOriginal = "https://images.dog.ceo/breeds/labrador/original.jpg"
        val citaOriginal = Cita(
            idDocumento = "doc-123",
            userId = "user-abc",
            nombreMascota = "Max",
            raza = "labrador",
            nombrePropietario = "Carlos Perez",
            telefono = "3001234567",
            sintoma = "Vacunación",
            urlImagen = urlOriginal
        )

        viewModel.editarCita(
            citaOriginal = citaOriginal,
            nombreMascota = "  Max Jr  ",
            raza = "  LABRADOR  ",
            nombrePropietario = "  Carlos Gomez  ",
            telefono = "  3109876543  "
        )

        val citaEsperada = citaOriginal.copy(
            nombreMascota = "Max Jr",
            raza = "LABRADOR",
            nombrePropietario = "Carlos Gomez",
            telefono = "3109876543",
            urlImagen = urlOriginal
        )

        verify(repository, never()).obtenerImagenPorRaza(any())
        verify(repository).actualizar(citaEsperada)
        assertEquals(true, viewModel.citaActualizada.value)
        assertEquals(false, viewModel.cargando.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun `editarCita cambiando raza consulta nueva imagen en Retrofit y actualiza en Firestore`() = runTest {
        val urlNueva = "https://images.dog.ceo/breeds/pug/nueva.jpg"
        val citaOriginal = Cita(
            idDocumento = "doc-123",
            userId = "user-abc",
            nombreMascota = "Max",
            raza = "labrador",
            nombrePropietario = "Carlos Perez",
            telefono = "3001234567",
            sintoma = "Vacunación",
            urlImagen = "https://images.dog.ceo/breeds/labrador/original.jpg"
        )
        whenever(repository.obtenerImagenPorRaza("pug")).thenReturn(urlNueva)

        viewModel.editarCita(
            citaOriginal = citaOriginal,
            nombreMascota = "Max",
            raza = "  pug  ",
            nombrePropietario = "Carlos Perez",
            telefono = "3001234567"
        )

        val citaEsperada = citaOriginal.copy(
            raza = "pug",
            urlImagen = urlNueva
        )

        verify(repository).obtenerImagenPorRaza("pug")
        verify(repository).actualizar(citaEsperada)
        assertEquals(true, viewModel.citaActualizada.value)
        assertEquals(false, viewModel.cargando.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun `editarCita captura excepcion de Firestore y detiene estado de carga`() = runTest {
        val citaOriginal = Cita(
            idDocumento = "doc-123",
            userId = "user-abc",
            nombreMascota = "Max",
            raza = "labrador",
            nombrePropietario = "Carlos Perez",
            telefono = "3001234567",
            sintoma = "Vacunación",
            urlImagen = "https://images.dog.ceo/breeds/labrador/original.jpg"
        )
        doThrow(RuntimeException("Error al actualizar en Firestore"))
            .whenever(repository).actualizar(any())

        viewModel.editarCita(
            citaOriginal = citaOriginal,
            nombreMascota = "Max Editado",
            raza = "labrador",
            nombrePropietario = "Carlos Perez",
            telefono = "3001234567"
        )

        assertEquals("Error al actualizar en Firestore", viewModel.error.value)
        assertEquals(false, viewModel.cargando.value)
        assertTrue(viewModel.citaActualizada.value != true)
    }
}