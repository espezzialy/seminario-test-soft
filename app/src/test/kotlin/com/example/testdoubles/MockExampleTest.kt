package com.example.testdoubles

import com.example.testdoubles.data.Analytics
import com.example.testdoubles.data.UserRepository
import com.example.testdoubles.domain.LoadUserUseCase
import com.example.testdoubles.domain.User
import com.example.testdoubles.presentation.UserViewModel
import org.junit.Test
import org.mockito.kotlin.*
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Exemplos de MOCK Test Doubles.
 *
 * MOCK = Objeto que oferece substituição e VERIFICA interações
 * durante execução do teste.
 *
 * Estatística do estudo ICSE 2022:
 * - 26.0% dos Test Doubles são Mocks
 * - Relação com categorias: GUI Components tendem a ser Mocks (40%)
 * - Usados para verificar que comportamentos específicos aconteceram
 */
class MockExampleTest {

    /**
     * Exemplo 1: Mock Básico - Verificar Chamada
     */
    @Test
    fun `mock verifies analytics was called`() {
        val stubRepository: UserRepository = mock()
        whenever(stubRepository.getUser(1)).thenReturn(
            User(1, "User", "user@example.com")
        )

        // MOCK - Analytics será verificado
        val mockAnalytics: Analytics = mock()

        val useCase = LoadUserUseCase(stubRepository, mockAnalytics)
        val result = useCase.execute(1)

        assertTrue(result.isSuccess)

        // VERIFICAÇÃO - Mock confirma que método foi chamado
        verify(mockAnalytics).trackEvent(eq("user_loaded"), any())
    }

    /**
     * Exemplo 2: Verificar Argumentos Específicos
     */
    @Test
    fun `mock verifies specific arguments`() {
        val stubRepository: UserRepository = mock()
        whenever(stubRepository.getUser(1)).thenReturn(
            User(1, "João Silva", "joao@example.com")
        )

        val mockAnalytics: Analytics = mock()

        val useCase = LoadUserUseCase(stubRepository, mockAnalytics)
        useCase.execute(1)

        // Verificar argumentos exatos
        verify(mockAnalytics).trackEvent(
            eq("user_loaded"),
            argThat { props ->
                props["userId"] == 1 && props["userName"] == "João Silva"
            }
        )
    }

    /**
     * Exemplo 3: Verificar Número de Chamadas
     */
    @Test
    fun `mock verifies number of invocations`() {
        val stubRepository: UserRepository = mock()
        whenever(stubRepository.getUser(any())).thenReturn(
            User(1, "User", "user@example.com")
        )

        val mockAnalytics: Analytics = mock()
        val useCase = LoadUserUseCase(stubRepository, mockAnalytics)

        // Executar múltiplas vezes
        useCase.execute(1)
        useCase.execute(2)
        useCase.execute(3)

        // Verificar que foi chamado exatamente 3 vezes
        verify(mockAnalytics, times(3)).trackEvent(eq("user_loaded"), any())
    }

    /**
     * Exemplo 4: Verificar que Método NÃO Foi Chamado
     */
    @Test
    fun `mock verifies method was never called`() {
        val stubRepository: UserRepository = mock()
        whenever(stubRepository.getUser(1)).thenReturn(null) // Usuário não existe

        val mockAnalytics: Analytics = mock()
        val useCase = LoadUserUseCase(stubRepository, mockAnalytics)

        useCase.execute(1)

        // Verificar que "user_loaded" NÃO foi trackado (pois user é null)
        verify(mockAnalytics, never()).trackEvent(eq("user_loaded"), any())
        
        // Mas "user_not_found" foi trackado
        verify(mockAnalytics).trackEvent(eq("user_not_found"), any())
    }

    /**
     * Exemplo 5: Verificar Ordem de Chamadas
     */
    @Test
    fun `mock verifies order of method calls`() {
        val stubRepository: UserRepository = mock()
        whenever(stubRepository.getUser(1)).thenReturn(
            User(1, "User", "user@example.com")
        )

        val mockAnalytics: Analytics = mock()
        val useCase = LoadUserUseCase(stubRepository, mockAnalytics)

        // Cenário onde ID inválido é chamado antes de válido
        useCase.execute(-1) // ID inválido
        useCase.execute(1)  // ID válido

        // Verificar ordem
        val inOrder = inOrder(mockAnalytics)
        inOrder.verify(mockAnalytics).trackEvent(eq("load_user_invalid_id"), any())
        inOrder.verify(mockAnalytics).trackEvent(eq("user_loaded"), any())
    }

    /**
     * Exemplo 6: Verificar Interações com Repository
     */
    @Test
    fun `mock verifies repository interactions`() {
        // MOCK - Repository também pode ser mock
        val mockRepository: UserRepository = mock()
        whenever(mockRepository.saveUser(any())).thenReturn(true)

        val mockAnalytics: Analytics = mock()
        val viewModel = UserViewModel(mockRepository, mockAnalytics)

        val user = User(1, "New User", "new@example.com")
        viewModel.saveUser(user)

        // Verificar que saveUser foi chamado com usuário correto
        verify(mockRepository).saveUser(argThat { this.name == "New User" })
        
        // Verificar analytics também
        verify(mockAnalytics).trackEvent(eq("user_saved"), any())
    }

    /**
     * Exemplo 7: Verificar que Apenas Métodos Esperados Foram Chamados
     */
    @Test
    fun `mock verifies only expected methods were called`() {
        val stubRepository: UserRepository = mock()
        whenever(stubRepository.getUser(1)).thenReturn(
            User(1, "User", "user@example.com")
        )

        val mockAnalytics: Analytics = mock()
        val viewModel = UserViewModel(stubRepository, mockAnalytics)

        viewModel.getUserDetails(1)

        // Verificar interações esperadas
        verify(stubRepository).getUser(1)
        verifyNoMoreInteractions(stubRepository)
        
        // Analytics não deve ser chamado por getUserDetails
        verifyNoInteractions(mockAnalytics)
    }

    /**
     * Exemplo 8: Mock com atLeast/atMost
     */
    @Test
    fun `mock verifies at least or at most calls`() {
        val stubRepository: UserRepository = mock()
        whenever(stubRepository.getUser(any())).thenReturn(
            User(1, "User", "user@example.com")
        )

        val mockAnalytics: Analytics = mock()
        val useCase = LoadUserUseCase(stubRepository, mockAnalytics)

        // Executar 5 vezes
        repeat(5) { useCase.execute(it + 1) }

        // Verificar pelo menos 3, no máximo 10
        verify(mockAnalytics, atLeast(3)).trackEvent(eq("user_loaded"), any())
        verify(mockAnalytics, atMost(10)).trackEvent(eq("user_loaded"), any())
    }

    /**
     * Exemplo 9: Mock com timeout
     *
     * Útil para operações assíncronas.
     */
    @Test
    fun `mock verifies call within timeout`() {
        val stubRepository: UserRepository = mock()
        whenever(stubRepository.getUser(1)).thenReturn(
            User(1, "User", "user@example.com")
        )

        val mockAnalytics: Analytics = mock()
        val useCase = LoadUserUseCase(stubRepository, mockAnalytics)

        useCase.execute(1)

        // Verificar que foi chamado dentro de 100ms
        verify(mockAnalytics, timeout(100)).trackEvent(eq("user_loaded"), any())
    }

    /**
     * Exemplo 10: Mock Verificando Captura de Argumentos
     */
    @Test
    fun `mock captures and verifies arguments`() {
        val stubRepository: UserRepository = mock()
        whenever(stubRepository.getUser(1)).thenReturn(
            User(1, "Maria", "maria@example.com")
        )

        val mockAnalytics: Analytics = mock()
        val useCase = LoadUserUseCase(stubRepository, mockAnalytics)

        useCase.execute(1)

        // Capturar argumentos
        val eventCaptor = argumentCaptor<String>()
        val propsCaptor = argumentCaptor<Map<String, Any>>()

        verify(mockAnalytics).trackEvent(eventCaptor.capture(), propsCaptor.capture())

        // Verificar valores capturados
        assertEquals("user_loaded", eventCaptor.firstValue)
        assertTrue(propsCaptor.firstValue.containsKey("userId"))
        assertEquals(1, propsCaptor.firstValue["userId"])
    }

    /**
     * Exemplo 11: Mock com Stub (comportamento híbrido)
     *
     * Mock pode TAMBÉM retornar valores (não apenas verificar).
     */
    @Test
    fun `mock can also stub return values`() {
        val mockRepository: UserRepository = mock()

        // STUB: configurar retorno
        whenever(mockRepository.getUser(1)).thenReturn(
            User(1, "User", "user@example.com")
        )

        val user = mockRepository.getUser(1)
        assertEquals("User", user?.name)

        // MOCK: verificar chamada
        verify(mockRepository).getUser(1)
    }

    /**
     * Exemplo 12: Verificação Complexa em Múltiplos Mocks
     */
    @Test
    fun `complex verification across multiple mocks`() {
        val mockRepository: UserRepository = mock()
        val mockAnalytics: Analytics = mock()

        whenever(mockRepository.getUser(1)).thenReturn(
            User(1, "User", "user@example.com")
        )
        whenever(mockRepository.saveUser(any())).thenReturn(true)

        val viewModel = UserViewModel(mockRepository, mockAnalytics)

        // Executar operações
        viewModel.loadUser(1)
        val user = User(2, "New", "new@example.com")
        viewModel.saveUser(user)

        // Verificar Repository
        verify(mockRepository).getUser(1)
        verify(mockRepository).saveUser(user)

        // Verificar Analytics
        verify(mockAnalytics).trackEvent(eq("user_details_viewed"), any())
        verify(mockAnalytics).trackEvent(eq("user_saved"), any())

        // Verificar ordem entre os dois mocks
        val inOrder = inOrder(mockRepository, mockAnalytics)
        inOrder.verify(mockRepository).getUser(1)
        inOrder.verify(mockAnalytics).trackEvent(eq("user_details_viewed"), any())
        inOrder.verify(mockRepository).saveUser(user)
        inOrder.verify(mockAnalytics).trackEvent(eq("user_saved"), any())
    }
}
