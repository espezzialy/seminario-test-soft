package com.example.testdoubles

import com.example.testdoubles.data.Analytics
import com.example.testdoubles.data.UserRepository
import com.example.testdoubles.domain.User
import com.example.testdoubles.presentation.UserViewModel
import org.junit.Test
import org.mockito.kotlin.*
import kotlin.test.assertEquals

/**
 * Exemplos de PROBLEMAS com Test Doubles (Test Smells).
 *
 * Demonstra os problemas identificados no estudo ICSE 2022:
 * 1. Unnecessary Stubs - Encontrados em TODOS os 10 apps
 * 2. Mismatched Stubs - Presente em múltiplos apps
 * 3. Over-Verification - Anti-pattern comum
 *
 * ⚠️ ATENÇÃO: Estes são ANTI-PATTERNS! Não seguir em código real.
 */
class ProblemsExampleTest {

    // ========================================
    // PROBLEMA 1: UNNECESSARY STUBS
    // ========================================

    /**
     * ❌ ANTI-PATTERN: Unnecessary Stubs
     *
     * Problema: Stubs configurados mas nunca utilizados.
     *
     * Descoberta do estudo:
     * - Encontrado em TODOS os 10 apps analisados
     * - Reduz legibilidade
     * - Aumenta complexidade
     * - Confunde desenvolvedores sobre intenção do teste
     */
    @Test
    fun `demonstrates unnecessary stubs - ANTI-PATTERN`() {
        val mockRepository: UserRepository = mock()
        val mockAnalytics: Analytics = mock()

        // ❌ PROBLEMA: Múltiplos stubs configurados
        whenever(mockRepository.getUser(1)).thenReturn(
            User(1, "User1", "u1@example.com")
        )
        whenever(mockRepository.getUser(2)).thenReturn(
            User(2, "User2", "u2@example.com")
        )
        whenever(mockRepository.getUser(3)).thenReturn(
            User(3, "User3", "u3@example.com")
        )
        whenever(mockRepository.getAllUsers()).thenReturn(emptyList())

        val viewModel = UserViewModel(mockRepository, mockAnalytics)

        // Teste APENAS usa getUser(1)
        val result = viewModel.getUserDetails(1)

        assertEquals("User1 (u1@example.com)", result)

        // ❌ Stubs para getUser(2), getUser(3) e getAllUsers()
        // foram configurados mas NUNCA foram usados!
        //
        // Isso é "código morto" nos testes - deve ser removido.
    }

    /**
     * ✅ CORREÇÃO: Configurar apenas o necessário
     */
    @Test
    fun `correct version without unnecessary stubs`() {
        val mockRepository: UserRepository = mock()
        val mockAnalytics: Analytics = mock()

        // ✅ Apenas o stub necessário
        whenever(mockRepository.getUser(1)).thenReturn(
            User(1, "User1", "u1@example.com")
        )

        val viewModel = UserViewModel(mockRepository, mockAnalytics)
        val result = viewModel.getUserDetails(1)

        assertEquals("User1 (u1@example.com)", result)
    }

    // ========================================
    // PROBLEMA 2: MISMATCHED STUBS
    // ========================================

    /**
     * ❌ ANTI-PATTERN: Mismatched Stubs
     *
     * Problema: Stub configurado com argumentos diferentes dos usados.
     *
     * Descoberta do estudo:
     * - Presente em múltiplos apps
     * - Causa falsos positivos (teste passa mas não valida corretamente)
     * - Comportamento inesperado
     */
    @Test
    fun `demonstrates mismatched stubs - ANTI-PATTERN`() {
        val mockRepository: UserRepository = mock()
        val mockAnalytics: Analytics = mock()

        // ❌ PROBLEMA: Stub configurado para userId = 1
        whenever(mockRepository.getUser(1)).thenReturn(
            User(1, "User1", "u1@example.com")
        )

        val viewModel = UserViewModel(mockRepository, mockAnalytics)

        // ❌ Mas chamado com userId = 2!
        val result = viewModel.getUserDetails(2)

        // Teste passa mas retorna valor inesperado
        // (Mockito retorna null por padrão quando argumentos não correspondem)
        assertEquals("User not found", result)

        // ❌ Problema: Teste não está realmente testando o comportamento correto!
    }

    /**
     * ✅ CORREÇÃO: Argumentos correspondentes
     */
    @Test
    fun `correct version with matched stub arguments`() {
        val mockRepository: UserRepository = mock()
        val mockAnalytics: Analytics = mock()

        // ✅ Stub para userId = 2
        whenever(mockRepository.getUser(2)).thenReturn(
            User(2, "User2", "u2@example.com")
        )

        val viewModel = UserViewModel(mockRepository, mockAnalytics)

        // ✅ Chamado com userId = 2 - corresponde!
        val result = viewModel.getUserDetails(2)

        assertEquals("User2 (u2@example.com)", result)
    }

    /**
     * ❌ ANTI-PATTERN: Mismatched Stub Sutil
     *
     * Usar any() quando deveria usar valor específico.
     */
    @Test
    fun `mismatched stub with any - SUBTLE PROBLEM`() {
        val mockRepository: UserRepository = mock()

        // ❌ Stub com any()
        whenever(mockRepository.getUser(any())).thenReturn(
            User(1, "Default", "default@example.com")
        )

        // Funciona, mas pode mascarar bugs
        val user = mockRepository.getUser(999) // ID incorreto mas teste passa

        assertEquals("Default", user?.name)

        // ❌ Problema: Não testa que ID correto foi passado
        // ✅ Solução: Verificar argumento específico quando relevante
        verify(mockRepository).getUser(999) // Ao menos verifica que 999 foi usado
    }

    // ========================================
    // PROBLEMA 3: OVER-VERIFICATION
    // ========================================

    /**
     * ❌ ANTI-PATTERN: Over-Verification
     *
     * Problema: Verificações excessivas e redundantes.
     *
     * Consequências:
     * - Código de teste verboso
     * - Dificulta manutenção
     * - Testes frágeis (quebram com mudanças mínimas)
     */
    @Test
    fun `demonstrates over-verification - ANTI-PATTERN`() {
        val mockRepository: UserRepository = mock()
        val mockAnalytics: Analytics = mock()

        whenever(mockRepository.getUser(1)).thenReturn(
            User(1, "User", "user@example.com")
        )

        val viewModel = UserViewModel(mockRepository, mockAnalytics)
        viewModel.getUserDetails(1)

        // ❌ PROBLEMA: Verificações excessivas e desnecessárias
        verify(mockRepository).getUser(1)
        verify(mockRepository, times(1)).getUser(1)
        verify(mockRepository, atLeastOnce()).getUser(1)
        verify(mockRepository, atMost(1)).getUser(1)
        verify(mockRepository, never()).getUser(2)
        verify(mockRepository, never()).getUser(3)
        verify(mockRepository, never()).getAllUsers()
        verify(mockRepository, never()).saveUser(any())
        verify(mockRepository, never()).deleteUser(any())
        verifyNoMoreInteractions(mockRepository)

        // ❌ Tudo isso é redundante e desnecessário!
    }

    /**
     * ✅ CORREÇÃO: Verificar apenas comportamento crítico
     */
    @Test
    fun `correct version with appropriate verification`() {
        val mockRepository: UserRepository = mock()
        val mockAnalytics: Analytics = mock()

        whenever(mockRepository.getUser(1)).thenReturn(
            User(1, "User", "user@example.com")
        )

        val viewModel = UserViewModel(mockRepository, mockAnalytics)
        viewModel.getUserDetails(1)

        // ✅ Suficiente!
        verify(mockRepository).getUser(1)
    }

    // ========================================
    // PROBLEMA 4: TIGHT COUPLING
    // ========================================

    /**
     * ❌ ANTI-PATTERN: Acoplamento com Implementação
     *
     * Problema: Teste muito acoplado com detalhes internos.
     */
    @Test
    fun `demonstrates tight coupling - ANTI-PATTERN`() {
        val mockRepository: UserRepository = mock()
        val mockAnalytics: Analytics = mock()

        whenever(mockRepository.getUser(1)).thenReturn(
            User(1, "User", "user@example.com")
        )

        val viewModel = UserViewModel(mockRepository, mockAnalytics)
        viewModel.loadUser(1)

        // ❌ Muito acoplado com implementação interna
        verify(mockRepository).getUser(1)
        verify(mockAnalytics).trackEvent(eq("user_details_viewed"), any())

        // Se implementação mudar internamente (ex: mudar nome do evento),
        // teste quebra mesmo que comportamento observável não mude
    }

    // ========================================
    // PROBLEMA 5: STUBBING VOID METHODS
    // ========================================

    /**
     * ❌ ANTI-PATTERN: Tentativa de Stubar Métodos Void
     */
    @Test
    fun `demonstrates incorrect void stubbing - ANTI-PATTERN`() {
        val mockAnalytics: Analytics = mock()

        // ❌ ERRO: Tentando stubar método void
        // whenever(mockAnalytics.trackEvent(any(), any())).thenReturn(???)
        // Não faz sentido - método não retorna nada!

        // ✅ CORRETO: Verificar chamada, não stubar
        mockAnalytics.trackEvent("test_event")
        verify(mockAnalytics).trackEvent("test_event")
    }

    // ========================================
    // PROBLEMA 6: TESTING IMPLEMENTATION
    // ========================================

    /**
     * ❌ ANTI-PATTERN: Testar Implementação ao Invés de Comportamento
     */
    @Test
    fun `testing implementation not behavior - ANTI-PATTERN`() {
        val mockRepository: UserRepository = mock()
        val mockAnalytics: Analytics = mock()

        whenever(mockRepository.getUser(1)).thenReturn(
            User(1, "User", "user@example.com")
        )

        val viewModel = UserViewModel(mockRepository, mockAnalytics)
        viewModel.loadUser(1)

        // ❌ Verificando detalhes de implementação
        // (quantas vezes, ordem exata, etc.)
        val inOrder = inOrder(mockRepository, mockAnalytics)
        inOrder.verify(mockRepository).getUser(1)
        inOrder.verify(mockAnalytics).trackEvent(any(), any())

        // Se implementação mudar ordem, teste quebra
        // Melhor focar em comportamento observável pela UI
    }

    // ========================================
    // DETECÇÃO DE PROBLEMAS
    // ========================================

    /**
     * Como detectar esses problemas:
     *
     * 1. Unnecessary Stubs:
     *    - Usar @MockitoSettings(strictness = Strictness.STRICT_STUBS)
     *    - Habilitar stubbing hints
     *
     * 2. Mismatched Stubs:
     *    - Executar testes com stubbing hints
     *    - Próxima versão do Mockito notificará automaticamente
     *
     * 3. Over-Verification:
     *    - Code review
     *    - Questionar: "Esta verificação é realmente necessária?"
     *
     * 4. Tight Coupling:
     *    - Focar em testar comportamento observável
     *    - Evitar testar detalhes internos
     */

    /**
     * Nota do estudo ICSE 2022:
     *
     * "We identified unnecessary stubs and mismatched stubs in all
     * ten apps we analyzed. Although these issues might not lead to
     * test failures, they often indicate potential issues in the
     * underlying test code."
     *
     * - Unnecessary stubs podem indicar código morto
     * - Mismatched stubs podem causar falsos positivos
     * - Ambos reduzem qualidade e manutenibilidade dos testes
     */
}
