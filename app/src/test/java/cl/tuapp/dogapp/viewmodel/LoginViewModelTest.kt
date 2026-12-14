package cl.tuapp.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import cl.tuapp.dogapp.repository.AuthRepository
import cl.tuapp.dogapp.util.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/** Pruebas de los 4 métodos de LoginViewModel (100 % de sus métodos). */
class LoginViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        authRepository = mock()
        viewModel = LoginViewModel(authRepository)
    }
    // ---------- validarCampos ----------
    @Test
    fun `validarCampos con ambos campos vacios deja los botones inactivos`() {
        viewModel.validarCampos("", "")
        assertEquals(false, viewModel.camposCompletos.value)
    }

    @Test
    fun `validarCampos solo con email deja los botones inactivos`() {
        viewModel.validarCampos("ana@test.com", "")
        assertEquals(false, viewModel.camposCompletos.value)
    }

    @Test
    fun `validarCampos con email y password habilita los botones`() {
        viewModel.validarCampos("ana@test.com", "123456")
        assertEquals(true, viewModel.camposCompletos.value)
    }
    // ---------- login ----------
    @Test
    fun `login exitoso cambia el estado a Exito`() = runTest {
        whenever(authRepository.login("ana@test.com", "123456")).thenReturn(true)

        viewModel.login("ana@test.com", "123456")

        assertEquals(EstadoAuth.Exito, viewModel.estado.value)
        verify(authRepository).login("ana@test.com", "123456")
    }
    @Test
    fun `login fallido cambia el estado a ErrorLogin`() = runTest {
        whenever(authRepository.login("ana@test.com", "000000")).thenReturn(false)

        viewModel.login("ana@test.com", "000000")

        assertEquals(EstadoAuth.ErrorLogin, viewModel.estado.value)
    }

    @Test
    fun `login quita los espacios del email antes de enviarlo`() = runTest {
        whenever(authRepository.login("ana@test.com", "123456")).thenReturn(true)

        viewModel.login("  ana@test.com  ", "123456")

        verify(authRepository).login("ana@test.com", "123456")
    }
    // ---------- registrar ----------
    @Test
    fun `registro exitoso cambia el estado a Exito`() = runTest {
        whenever(authRepository.registrar("nuevo@test.com", "123456")).thenReturn(true)

        viewModel.registrar("nuevo@test.com", "123456")

        assertEquals(EstadoAuth.Exito, viewModel.estado.value)
    }

    @Test
    fun `registro con email existente cambia el estado a ErrorRegistro`() = runTest {
        whenever(authRepository.registrar("ana@test.com", "123456")).thenReturn(false)

        viewModel.registrar("ana@test.com", "123456")

        assertEquals(EstadoAuth.ErrorRegistro, viewModel.estado.value)
    }
    // ---------- estadoAtendido ----------
    @Test
    fun `estadoAtendido vuelve el estado a Inactivo`() = runTest {
        whenever(authRepository.login("ana@test.com", "000000")).thenReturn(false)
        viewModel.login("ana@test.com", "000000")

        viewModel.estadoAtendido()

        assertEquals(EstadoAuth.Inactivo, viewModel.estado.value)
    }

}