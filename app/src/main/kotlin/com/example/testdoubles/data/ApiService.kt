package com.example.testdoubles.data

import com.example.testdoubles.domain.User

/**
 * Interface que representa um serviço de API REST.
 *
 * Em um app real, seria implementada usando Retrofit, OkHttp, etc.
 * Nos testes, será substituída por Test Doubles (Stubs) para evitar
 * chamadas de rede reais.
 *
 * Este é um exemplo comum mencionado no estudo ICSE 2022:
 * - 8.7% das classes substituídas por TDs são de Networking
 * - Frameworks especializados como OkHttp/Retrofit facilitam mocking
 */
interface ApiService {
    /**
     * Busca um usuário da API remota.
     *
     * @param id ID do usuário
     * @return Usuário ou null se não encontrado
     * @throws Exception em caso de erro de rede
     */
    fun fetchUser(id: Int): User?

    /**
     * Busca todos os usuários da API.
     *
     * @return Lista de usuários
     * @throws Exception em caso de erro de rede
     */
    fun fetchAllUsers(): List<User>

    /**
     * Salva um usuário na API.
     *
     * @param user Usuário a ser salvo
     * @return true se salvou com sucesso
     * @throws Exception em caso de erro
     */
    fun saveUser(user: User): Boolean

    /**
     * Deleta um usuário na API.
     *
     * @param id ID do usuário
     * @return true se deletou com sucesso
     * @throws Exception em caso de erro
     */
    fun deleteUser(id: Int): Boolean
}
