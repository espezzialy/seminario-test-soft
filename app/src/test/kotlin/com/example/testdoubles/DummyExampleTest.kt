package com.example.testdoubles

import com.example.testdoubles.data.Analytics
import com.example.testdoubles.data.UserRepository
import com.example.testdoubles.domain.User
import org.junit.Test
import org.mockito.kotlin.*
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Exemplos de DUMMY Test Doubles.
 *
 * DUMMY = Objeto usado apenas para preencher parâmetros,
 * mas que nunca é efetivamente acessado pelo teste ou código sob teste.
 *
 * Estatística do estudo ICSE 2022:
 * - 39.9% dos Test Doubles são Dummies
 * - Tipo mais prevalente
 */
class DummyExampleTest {

    /**
     * Exemplo 1: Analytics como Dummy
     *
     * Analytics é necessário como dependência mas não é usado
     * neste teste específico que foca apenas no retorno do método.
     */
    @Test
    fun `getUserDetails should format correctly - analytics is dummy`() {
        // STUB - Repository retorna dados
        val stubRepository: UserRepository = mock()
        whenever(stubRepository.getUser(1)).thenReturn(
            User(1, "Maria Silva", "maria@example.com")
        )

        // DUMMY - Analytics necessário mas não usado neste teste
        val dummyAnalytics: Analytics = mock()

        // System Under Test
        val viewModel = com.example.testdoubles.presentation.UserViewModel(
            stubRepository,
            dummyAnalytics
        )

        // Executar
        val result = viewModel.getUserDetails(1)

        // Verificar apenas o resultado
        assertEquals("Maria Silva (maria@example.com)", result)

        // Confirmar que Analytics é realmente um DUMMY (nunca foi acessado)
        verifyNoInteractions(dummyAnalytics)
    }

    /**
     * Exemplo 2: Repository como Dummy
     *
     * Quando testamos apenas comportamento que não acessa o repository.
     */
    @Test
    fun `validate user ID - repository and analytics are dummies`() {
        // DUMMIES - Necessários mas não usados
        val dummyRepository: UserRepository = mock()
        val dummyAnalytics: Analytics = mock()

        val useCase = com.example.testdoubles.domain.LoadUserUseCase(
            dummyRepository,
            dummyAnalytics
        )

        // Testar validação de ID inválido
        // Nota: Neste exemplo simples, o use case ainda usa analytics
        // mas poderíamos ter métodos de validação que não usam dependências
        val result = useCase.execute(-1)

        assertTrue(result.isFailure)

        // Repository nunca foi acessado - é um DUMMY
        verifyNoInteractions(dummyRepository)
    }

    /**
     * Exemplo 3: Múltiplos Dummies
     *
     * Cenário onde várias dependências são necessárias mas não todas
     * são usadas em um teste específico.
     */
    @Test
    fun `test specific behavior - some dependencies are dummies`() {
        val stubRepository: UserRepository = mock()
        val dummyAnalytics: Analytics = mock() // DUMMY

        // Configurar apenas o necessário
        val user = User(1, "João", "joao@example.com")
        whenever(stubRepository.getUser(1)).thenReturn(user)

        val viewModel = com.example.testdoubles.presentation.UserViewModel(
            stubRepository,
            dummyAnalytics
        )

        // Método que não trackeia analytics
        val result = viewModel.getUserDetails(1)

        assertEquals("João (joao@example.com)", result)

        // Analytics é dummy neste teste
        verifyNoInteractions(dummyAnalytics)
    }

    /**
     * Exemplo 4: Demonstrando diferença entre Dummy e Stub
     */
    @Test
    fun `difference between dummy and stub`() {
        // STUB - Configurado para retornar valor específico
        val stubRepository: UserRepository = mock()
        whenever(stubRepository.getUser(1)).thenReturn(
            User(1, "User", "user@example.com")
        )

        // DUMMY - Criado mas nunca configurado nem usado
        val dummyAnalytics: Analytics = mock()
        // Observe: Nenhum whenever() para analytics!

        val viewModel = com.example.testdoubles.presentation.UserViewModel(
            stubRepository,
            dummyAnalytics
        )

        val result = viewModel.getUserDetails(1)

        // Stub foi usado (retornou valor configurado)
        assertEquals("User (user@example.com)", result)

        // Dummy não foi usado
        verifyNoInteractions(dummyAnalytics)
    }
}
