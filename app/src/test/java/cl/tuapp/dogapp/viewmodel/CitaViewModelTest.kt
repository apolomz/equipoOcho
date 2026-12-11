package cl.tuapp.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import cl.tuapp.dogapp.model.Cita
import cl.tuapp.dogapp.repository.CitaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class CitaViewModelTest {

    // Regla obligatoria para que LiveData se ejecute sincrónicamente en tests
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var repository: CitaRepository

    @Mock
    private lateinit var observerLista: Observer<List<Cita>>

    @Mock
    private lateinit var observerEstado: Observer<CitaViewModel.EstadoBorrado>

    private lateinit var viewModel: CitaViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)

        // Comportamiento inicial por defecto del repositorio para evitar NullPointer
        val liveDataVacio = MutableLiveData<List<Cita>>()
        `when`(repository.obtenerCitas()).thenReturn(liveDataVacio)

        viewModel = CitaViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `listaCitas retorna los datos del repositorio correctamente`() {
        // Arrange
        val lista = listOf(
            Cita(idDocumento = "1", nombreMascota = "Fido"),
            Cita(idDocumento = "2", nombreMascota = "Rex")
        )
        val liveData = MutableLiveData<List<Cita>>()
        liveData.value = lista
        `when`(repository.obtenerCitas()).thenReturn(liveData)

        // Act - instanciamos de nuevo para que capture el LiveData configurado
        viewModel = CitaViewModel(repository)
        viewModel.listaCitas.observeForever(observerLista)

        // Assert
        verify(observerLista).onChanged(lista)
        assertEquals(lista, viewModel.listaCitas.value)
    }

    @Test
    fun `obtenerCita invoca el repositorio y retorna cita especifica`() {
        // Arrange
        val cita = Cita(idDocumento = "1", nombreMascota = "Fido")
        val liveData = MutableLiveData<Cita?>()
        liveData.value = cita
        `when`(repository.obtenerCita("1")).thenReturn(liveData)
        
        val observerCita = org.mockito.Mockito.mock(Observer::class.java) as Observer<Cita?>

        // Act
        val resultadoLiveData = viewModel.obtenerCita("1")
        resultadoLiveData.observeForever(observerCita)

        // Assert
        verify(repository).obtenerCita("1")
        verify(observerCita).onChanged(cita)
        assertEquals(cita, resultadoLiveData.value)
    }

    @Test
    fun `insertarCita invoca la insercion del repositorio`() = runTest {
        // Arrange
        val cita = Cita(nombreMascota = "Fido")

        // Act
        viewModel.insertarCita(cita)
        advanceUntilIdle() // Esperar a que la corrutina termine

        // Assert
        verify(repository, times(1)).insertar(cita)
    }

    @Test
    fun `actualizarCita invoca la actualizacion del repositorio`() = runTest {
        // Arrange
        val cita = Cita(idDocumento = "1", nombreMascota = "Fido Modificado")

        // Act
        viewModel.actualizarCita(cita)
        advanceUntilIdle()

        // Assert
        verify(repository, times(1)).actualizar(cita)
    }

    @Test
    fun `eliminarCita actualiza el estado a ELIMINADA si es exitoso`() = runTest {
        // Arrange
        val cita = Cita(idDocumento = "1", nombreMascota = "Fido")
        viewModel.estadoBorrado.observeForever(observerEstado)

        // Act
        viewModel.eliminarCita(cita)
        advanceUntilIdle()

        // Assert
        verify(repository).eliminar(cita)
        verify(observerEstado).onChanged(CitaViewModel.EstadoBorrado.ELIMINANDO)
        verify(observerEstado).onChanged(CitaViewModel.EstadoBorrado.ELIMINADA)
        assertEquals(CitaViewModel.EstadoBorrado.ELIMINADA, viewModel.estadoBorrado.value)
    }

    @Test
    fun `eliminarCita actualiza el estado a ERROR ante una falla`() = runTest {
        // Arrange
        val cita = Cita(idDocumento = "1", nombreMascota = "Fido")
        `when`(repository.eliminar(cita)).thenThrow(RuntimeException("Error en Firebase simulado"))
        
        viewModel.estadoBorrado.observeForever(observerEstado)

        // Act
        viewModel.eliminarCita(cita)
        advanceUntilIdle()

        // Assert
        verify(repository).eliminar(cita)
        verify(observerEstado).onChanged(CitaViewModel.EstadoBorrado.ELIMINANDO)
        verify(observerEstado).onChanged(CitaViewModel.EstadoBorrado.ERROR)
        assertEquals(CitaViewModel.EstadoBorrado.ERROR, viewModel.estadoBorrado.value)
    }
    @Test
    fun `reconocerErrorBorrado reinicia el estado a LISTO cuando estaba en ERROR`() = runTest {
        // Arrange
        val cita = Cita(idDocumento = "1", nombreMascota = "Fido")
        `when`(repository.eliminar(cita)).thenThrow(RuntimeException("Error en Firebase simulado"))

        viewModel.eliminarCita(cita)
        advanceUntilIdle()
        assertEquals(CitaViewModel.EstadoBorrado.ERROR, viewModel.estadoBorrado.value)

        // Act
        viewModel.reconocerErrorBorrado()

        // Assert
        assertEquals(CitaViewModel.EstadoBorrado.LISTO, viewModel.estadoBorrado.value)
    }

    @Test
    fun `eliminarCita no ejecuta borrado si el idDocumento esta vacio`() = runTest {
        // Arrange
        val citaSinId = Cita(idDocumento = "", nombreMascota = "Fido")

        // Act
        viewModel.eliminarCita(citaSinId)
        advanceUntilIdle()

        // Assert
        verify(repository, times(0)).eliminar(citaSinId)
        assertEquals(CitaViewModel.EstadoBorrado.LISTO, viewModel.estadoBorrado.value)
    }
}
