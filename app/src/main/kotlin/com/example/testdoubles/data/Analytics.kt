package com.example.testdoubles.data

/**
 * Interface para tracking de eventos de analytics.
 *
 * Representa serviços como Firebase Analytics, Google Analytics, etc.
 * Nos testes, será substituída por MOCKS para verificar que eventos
 * foram devidamente trackados.
 *
 * Este é um caso de uso típico para Mocks (não Stubs):
 * - Não precisamos do retorno (é void)
 * - Queremos VERIFICAR que o método foi chamado
 * - 26% dos Test Doubles no estudo são Mocks
 */
interface Analytics {
    /**
     * Trackeia um evento com nome e propriedades opcionais.
     *
     * @param eventName Nome do evento (ex: "user_login", "button_clicked")
     * @param properties Propriedades adicionais do evento
     */
    fun trackEvent(eventName: String, properties: Map<String, Any> = emptyMap())

    /**
     * Trackeia visualização de uma tela.
     *
     * @param screenName Nome da tela
     */
    fun trackScreenView(screenName: String)

    /**
     * Define o ID do usuário para tracking.
     *
     * @param userId ID do usuário
     */
    fun setUserId(userId: String)
}
