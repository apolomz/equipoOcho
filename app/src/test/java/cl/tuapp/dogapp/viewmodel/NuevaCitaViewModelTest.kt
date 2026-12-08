package cl.tuapp.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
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
 * Pruebas unitarias de NuevaCitaViewModel
 */
class NuevaCitaViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: CitaRepository
    private lateinit var viewModel: NuevaCitaViewModel

    @Before
    fun setUp() {
        repository = mock()
        // Stub por defecto porque init {} invoca cargarRazas() al instanciar el ViewModel
        runBlocking {
            whenever(repository.obtenerRazas()).thenReturn(listOf("beagle", "labrador", "pug"))
        }
        viewModel = NuevaCitaViewModel(repository)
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

    // ---------- guardarNuevaCita ----------

    @Test
    fun `guardarNuevaCita obtiene imagen limpia campos e inserta cita en Firestore`() = runTest {
        val urlEsperada = "https://images.dog.ceo/breeds/labrador/foto.jpg"
        whenever(repository.obtenerImagenPorRaza("labrador")).thenReturn(urlEsperada)

        viewModel.guardarNuevaCita(
            nombreMascota = "  Max  ",
            raza = "  labrador  ",
            nombrePropietario = "  Carlos Perez  ",
            telefono = "  3001234567  ",
            sintoma = "Vacunación"
        )

        val citaEsperada = Cita(
            nombreMascota = "Max",
            raza = "labrador",
            nombrePropietario = "Carlos Perez",
            telefono = "3001234567",
            sintoma = "Vacunación",
            urlImagen = urlEsperada
        )

        verify(repository).obtenerImagenPorRaza("labrador")
        verify(repository).insertar(citaEsperada)
        assertEquals(true, viewModel.citaGuardada.value)
        assertEquals(false, viewModel.cargando.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun `guardarNuevaCita captura excepcion de Firestore y detiene estado de carga`() = runTest {
        whenever(repository.obtenerImagenPorRaza("pug")).thenReturn("")
        doThrow(RuntimeException("Error de red en Firestore"))
            .whenever(repository).insertar(any())

        viewModel.guardarNuevaCita(
            nombreMascota = "Toby",
            raza = "pug",
            nombrePropietario = "Laura Gomez",
            telefono = "3119876543",
            sintoma = "Fiebre"
        )

        assertEquals("Error de red en Firestore", viewModel.error.value)
        assertEquals(false, viewModel.cargando.value)
        assertTrue(viewModel.citaGuardada.value != true)
    }

    @Test
    fun `guardarNuevaCita no inserta en Firestore si falla obtenerImagenPorRaza con excepcion`() = runTest {
        doThrow(RuntimeException("Fallo inesperado en Retrofit"))
            .whenever(repository).obtenerImagenPorRaza("beagle")

        viewModel.guardarNuevaCita(
            nombreMascota = "Rocky",
            raza = "beagle",
            nombrePropietario = "Andres Silva",
            telefono = "3205551234",
            sintoma = "Chequeo general"
        )

        verify(repository, never()).insertar(any())
        assertEquals("Fallo inesperado en Retrofit", viewModel.error.value)
        assertEquals(false, viewModel.cargando.value)
    }
}