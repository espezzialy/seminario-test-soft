package com.example.testdoubles

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.example.testdoubles.data.Analytics
import com.example.testdoubles.data.UserRepository
import com.example.testdoubles.domain.User
import com.example.testdoubles.presentation.UserViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.*
import kotlin.test.assertEquals

/**
 * Testes completos do UserViewModel.
 *
 * Demonstra boas práticas de testing com Test Doubles em componentes reais.
 * Este é um exemplo prático de como testar um ViewModel Android usando
 * Stubs e Mocks conforme identificado no estudo ICSE 2022.
 */
class UserViewModelTest {

    // InstantTaskExecutorRule garante que LiveData execute sincronamente nos testes
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    // Dependências mockadas
    private lateinit var mockRepository: UserRepository
    private lateinit var mockAnalytics: Analytics

    // System Under Test
    private lateinit var viewModel: UserViewModel

    // Observers para LiveData
    private lateinit var userObserver: Observer<User?>
    private lateinit var loadingObserver: Observer<Boolean>
    private lateinit var errorObserver: Observer<String?>

    @Before
    fun setup() {
        // Inicializar mocks
        mockRepository = mock()
        mockAnalytics = mock()

        // Criar ViewModel com mocks
        viewModel = UserViewModel(mockRepository, mockAnalytics)

        // Criar observers
        userObserver = mock()
        loadingObserver = mock()
        errorObserver = mock()

        // Observar LiveData
        viewModel.user.observeForever(userObserver)
        viewModel.isLoading.observeForever(loadingObserver)
        viewModel.error.observeForever(errorObserver)
    }

    // ========================================
    // TESTES DE loadUser()
    // ========================================

    @Test
    fun `loadUser should emit loading states correctly`() {
        // STUB - Repository retorna usuário
        val user = User(1, "Test User", "test@example.com")
        whenever(mockRepository.getUser(1)).thenReturn(user)

        // Executar
        viewModel.loadUser(1)

        // Verificar sequência de loading
        val inOrder = inOrder(loadingObserver)
        inOrder.verify(loadingObserver).onChanged(true) // Começou loading
        inOrder.verify(loadingObserver).onChanged(false) // Terminou loading
    }

    @Test
    fun `loadUser should emit user when found`() {
        // STUB
        val expectedUser = User(1, "Maria", "maria@example.com")
        whenever(mockRepository.getUser(1)).thenReturn(expectedUser)

        // Executar
        viewModel.loadUser(1)

        // Verificar
        verify(userObserver).onChanged(expectedUser)
        verify(errorObserver).onChanged(null) // Sem erro
    }

    @Test
    fun `loadUser should track analytics on success`() {
        // STUB
        val user = User(1, "User", "user@example.com")
        whenever(mockRepository.getUser(1)).thenReturn(user)

        // Executar
        viewModel.loadUser(1)

        // MOCK - Verificar analytics
        verify(mockAnalytics).trackEvent(
            eq("user_details_viewed"),
            argThat { this["userId"] == 1 }
        )
    }

    @Test
    fun `loadUser should emit error when user not found`() {
        // STUB - Usuário não existe
        whenever(mockRepository.getUser(1)).thenReturn(null)

        // Executar
        viewModel.loadUser(1)

        // Verificar
        verify(userObserver).onChanged(null)
        verify(errorObserver).onChanged("User not found")
        verify(mockAnalytics).trackEvent("user_not_found_error")
    }

    @Test
    fun `loadUser should handle repository exception`() {
        // STUB - Lança exceção
        whenever(mockRepository.getUser(any()))
            .thenThrow(RuntimeException("Database error"))

        // Executar
        viewModel.loadUser(1)

        // Verificar
        verify(errorObserver).onChanged(argThat { this?.contains("Database error") == true })
        verify(mockAnalytics).trackEvent(
            eq("user_load_error"),
            argThat { this["error"].toString().contains("Database error") }
        )
    }

    // ========================================
    // TESTES DE getUserDetails()
    // ========================================

    @Test
    fun `getUserDetails should format user correctly`() {
        // STUB
        val user = User(1, "João Silva", "joao@example.com")
        whenever(mockRepository.getUser(1)).thenReturn(user)

        // Executar
        val result = viewModel.getUserDetails(1)

        // Verificar
        assertEquals("João Silva (joao@example.com)", result)
    }

    @Test
    fun `getUserDetails should return error message when not found`() {
        // STUB
        whenever(mockRepository.getUser(1)).thenReturn(null)

        // Executar
        val result = viewModel.getUserDetails(1)

        // Verificar
        assertEquals("User not found", result)
    }

    @Test
    fun `getUserDetails should handle exception gracefully`() {
        // STUB
        whenever(mockRepository.getUser(any()))
            .thenThrow(RuntimeException("Connection failed"))

        // Executar
        val result = viewModel.getUserDetails(1)

        // Verificar
        assertEquals("Error: Connection failed", result)
    }

    // ========================================
    // TESTES DE saveUser()
    // ========================================

    @Test
    fun `saveUser should return true on success`() {
        // STUB
        whenever(mockRepository.saveUser(any())).thenReturn(true)

        val user = User(1, "New User", "new@example.com")

        // Executar
        val result = viewModel.saveUser(user)

        // Verificar
        assertEquals(true, result)
        verify(mockRepository).saveUser(user)
        verify(mockAnalytics).trackEvent(
            eq("user_saved"),
            argThat { this["userId"] == 1 }
        )
    }

    @Test
    fun `saveUser should return false and track event on failure`() {
        // STUB
        whenever(mockRepository.saveUser(any())).thenReturn(false)

        val user = User(1, "User", "user@example.com")

        // Executar
        val result = viewModel.saveUser(user)

        // Verificar
        assertEquals(false, result)
        verify(mockAnalytics).trackEvent("user_save_failed")
    }

    @Test
    fun `saveUser should handle exception and track error`() {
        // STUB
        whenever(mockRepository.saveUser(any()))
            .thenThrow(RuntimeException("Save error"))

        val user = User(1, "User", "user@example.com")

        // Executar
        val result = viewModel.saveUser(user)

        // Verificar
        assertEquals(false, result)
        verify(mockAnalytics).trackEvent(
            eq("user_save_error"),
            argThat { this["error"].toString().contains("Save error") }
        )
    }

    // ========================================
    // TESTES DE loadAllUsers()
    // ========================================

    @Test
    fun `loadAllUsers should track analytics with count`() {
        // STUB
        val users = listOf(
            User(1, "User1", "u1@example.com"),
            User(2, "User2", "u2@example.com"),
            User(3, "User3", "u3@example.com")
        )
        whenever(mockRepository.getAllUsers()).thenReturn(users)

        // Executar
        viewModel.loadAllUsers()

        // Verificar
        verify(mockAnalytics).trackEvent(
            eq("users_list_viewed"),
            argThat { this["count"] == 3 }
        )
    }

    @Test
    fun `loadAllUsers should emit loading states`() {
        // STUB
        whenever(mockRepository.getAllUsers()).thenReturn(emptyList())

        // Executar
        viewModel.loadAllUsers()

        // Verificar sequência
        val inOrder = inOrder(loadingObserver)
        inOrder.verify(loadingObserver).onChanged(true)
        inOrder.verify(loadingObserver).onChanged(false)
    }

    @Test
    fun `loadAllUsers should handle error and emit error message`() {
        // STUB
        whenever(mockRepository.getAllUsers())
            .thenThrow(RuntimeException("Network error"))

        // Executar
        viewModel.loadAllUsers()

        // Verificar
        verify(errorObserver).onChanged(argThat { this?.contains("Network error") == true })
        verify(mockAnalytics).trackEvent("users_load_error")
    }

    // ========================================
    // TESTES DE INTEGRAÇÃO
    // ========================================

    @Test
    fun `complex scenario with multiple operations`() {
        // STUBS
        val user1 = User(1, "User1", "u1@example.com")
        val user2 = User(2, "User2", "u2@example.com")

        whenever(mockRepository.getUser(1)).thenReturn(user1)
        whenever(mockRepository.getUser(2)).thenReturn(user2)
        whenever(mockRepository.saveUser(any())).thenReturn(true)

        // Executar múltiplas operações
        viewModel.loadUser(1)
        viewModel.loadUser(2)
        val newUser = User(3, "New", "new@example.com")
        viewModel.saveUser(newUser)

        // Verificar sequência de operações
        val inOrderRepo = inOrder(mockRepository)
        inOrderRepo.verify(mockRepository).getUser(1)
        inOrderRepo.verify(mockRepository).getUser(2)
        inOrderRepo.verify(mockRepository).saveUser(newUser)

        // Verificar analytics
        verify(mockAnalytics, times(2)).trackEvent(eq("user_details_viewed"), any())
        verify(mockAnalytics).trackEvent(eq("user_saved"), any())
    }
}
