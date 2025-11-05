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
 * Exemplos de STUB Test Doubles.
 *
 * STUB = Objeto que retorna valores pré-definidos (hard-coded)
 * quando seus métodos são invocados.
 *
 * Estatística do estudo ICSE 2022:
 * - 32.9% dos Test Doubles são Stubs
 * - Segundo tipo mais comum
 * - Relação com categorias: Configuration classes tendem a ser Stubs (38%)
 */
class StubExampleTest {

    /**
     * Exemplo 1: Stub Básico - Repository Retornando Usuário
     */
    @Test
    fun `repository stub returns predefined user`() {
        // STUB - Repository configurado para retornar usuário específico
        val stubRepository: UserRepository = mock()
        val expectedUser = User(1, "Maria Silva", "maria@example.com")
        whenever(stubRepository.getUser(1)).thenReturn(expectedUser)

        val dummyAnalytics: Analytics = mock()

        val viewModel = UserViewModel(stubRepository, dummyAnalytics)
        val result = viewModel.getUserDetails(1)

        // Verifica que stub retornou valor configurado
        assertEquals("Maria Silva (maria@example.com)", result)
    }

    /**
     * Exemplo 2: Stub para Múltiplos Cenários
     */
    @Test
    fun `stub configured for multiple scenarios`() {
        // STUB - Configurado para diferentes IDs
        val stubRepository: UserRepository = mock()
        whenever(stubRepository.getUser(1)).thenReturn(
            User(1, "User 1", "user1@example.com")
        )
        whenever(stubRepository.getUser(2)).thenReturn(
            User(2, "User 2", "user2@example.com")
        )
        whenever(stubRepository.getUser(3)).thenReturn(null) // Usuário não existe

        val dummyAnalytics: Analytics = mock()
        val viewModel = UserViewModel(stubRepository, dummyAnalytics)

        // Testar diferentes cenários
        assertEquals("User 1 (user1@example.com)", viewModel.getUserDetails(1))
        assertEquals("User 2 (user2@example.com)", viewModel.getUserDetails(2))
        assertEquals("User not found", viewModel.getUserDetails(3))
    }

    /**
     * Exemplo 3: Stub Retornando Lista
     */
    @Test
    fun `stub returns list of users`() {
        // STUB - getAllUsers retorna lista pré-definida
        val stubRepository: UserRepository = mock()
        val users = listOf(
            User(1, "João", "joao@example.com"),
            User(2, "Maria", "maria@example.com"),
            User(3, "Pedro", "pedro@example.com")
        )
        whenever(stubRepository.getAllUsers()).thenReturn(users)

        // Usar stub
        val result = stubRepository.getAllUsers()

        assertEquals(3, result.size)
        assertEquals("João", result[0].name)
        assertEquals("Maria", result[1].name)
    }

    /**
     * Exemplo 4: Stub Retornando Exceção
     *
     * Útil para testar comportamento em cenários de erro.
     */
    @Test
    fun `stub throws exception to simulate error`() {
        // STUB - Configurado para lançar exceção
        val stubRepository: UserRepository = mock()
        whenever(stubRepository.getUser(any()))
            .thenThrow(RuntimeException("Database connection failed"))

        val dummyAnalytics: Analytics = mock()
        val viewModel = UserViewModel(stubRepository, dummyAnalytics)

        // Código deve tratar exceção gracefully
        val result = viewModel.getUserDetails(1)

        assertTrue(result.contains("Error"))
        assertTrue(result.contains("Database connection failed"))
    }

    /**
     * Exemplo 5: Stub com any() Matcher
     *
     * Quando não importa o argumento específico.
     */
    @Test
    fun `stub with any matcher for flexible stubbing`() {
        // STUB - Responde a qualquer argumento
        val stubRepository: UserRepository = mock()
        whenever(stubRepository.getUser(any())).thenReturn(
            User(99, "Default User", "default@example.com")
        )

        val result1 = stubRepository.getUser(1)
        val result2 = stubRepository.getUser(999)

        // Ambos retornam mesmo usuário
        assertEquals("Default User", result1?.name)
        assertEquals("Default User", result2?.name)
    }

    /**
     * Exemplo 6: Stub com doReturn (sintaxe alternativa)
     *
     * Útil quando whenever() causa problemas com tipos.
     */
    @Test
    fun `stub using doReturn syntax`() {
        val stubRepository: UserRepository = mock()
        
        // Sintaxe alternativa com doReturn
        doReturn(User(1, "User", "user@example.com"))
            .whenever(stubRepository).getUser(1)

        val user = stubRepository.getUser(1)

        assertEquals("User", user?.name)
    }

    /**
     * Exemplo 7: Stub Condicional com thenAnswer
     *
     * Para lógica mais complexa de stubbing.
     */
    @Test
    fun `stub with conditional logic using answer`() {
        val stubRepository: UserRepository = mock()

        // STUB com lógica personalizada
        whenever(stubRepository.getUser(any())).thenAnswer { invocation ->
            val userId = invocation.getArgument<Int>(0)
            when {
                userId < 0 -> null // ID inválido
                userId == 0 -> throw IllegalArgumentException("Invalid ID")
                userId > 1000 -> null // ID muito alto
                else -> User(userId, "User$userId", "user$userId@example.com")
            }
        }

        // Testar diferentes cenários
        assertEquals(null, stubRepository.getUser(-1))
        assertEquals("User5", stubRepository.getUser(5)?.name)
        assertEquals(null, stubRepository.getUser(2000))
    }

    /**
     * Exemplo 8: Stub em Use Case Complexo
     */
    @Test
    fun `use case with stubbed dependencies`() {
        // STUB - Repository
        val stubRepository: UserRepository = mock()
        whenever(stubRepository.getUser(1)).thenReturn(
            User(1, "Active User", "active@example.com", isActive = true)
        )

        // STUB - Analytics (não retorna nada, mas poderia)
        val stubAnalytics: Analytics = mock()

        val useCase = LoadUserUseCase(stubRepository, stubAnalytics)
        val result = useCase.execute(1)

        assertTrue(result.isSuccess)
        assertEquals("Active User", result.getOrNull()?.name)
    }

    /**
     * Exemplo 9: Stub Retornando Valores Booleanos
     */
    @Test
    fun `stub returns boolean for save operation`() {
        val stubRepository: UserRepository = mock()
        val dummyAnalytics: Analytics = mock()

        // STUB - saveUser sempre retorna sucesso
        whenever(stubRepository.saveUser(any())).thenReturn(true)

        val viewModel = UserViewModel(stubRepository, dummyAnalytics)
        val user = User(1, "New User", "new@example.com")
        val saved = viewModel.saveUser(user)

        assertTrue(saved)
    }

    /**
     * Exemplo 10: Stub com Chamadas Sequenciais
     *
     * Retorna valores diferentes em chamadas sucessivas.
     */
    @Test
    fun `stub returns different values on successive calls`() {
        val stubRepository: UserRepository = mock()

        // Primeira chamada retorna user1, segunda retorna user2
        whenever(stubRepository.getUser(1))
            .thenReturn(User(1, "First Call", "first@example.com"))
            .thenReturn(User(1, "Second Call", "second@example.com"))

        val firstCall = stubRepository.getUser(1)
        val secondCall = stubRepository.getUser(1)

        assertEquals("First Call", firstCall?.name)
        assertEquals("Second Call", secondCall?.name)
    }
}
