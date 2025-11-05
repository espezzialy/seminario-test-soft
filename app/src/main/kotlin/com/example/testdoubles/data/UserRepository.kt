package com.example.testdoubles.data

import com.example.testdoubles.domain.User

/**
 * Interface do Repository para operações de usuário.
 *
 * Esta interface será substituída por Test Doubles (Stubs/Mocks) nos testes,
 * demonstrando como isolar a camada de dados durante testing.
 */
interface UserRepository {
    /**
     * Busca um usuário por ID.
     *
     * @param id ID do usuário
     * @return Usuário encontrado ou null se não existir
     */
    fun getUser(id: Int): User?

    /**
     * Busca todos os usuários ativos.
     *
     * @return Lista de usuários ativos
     */
    fun getAllUsers(): List<User>

    /**
     * Salva um usuário no sistema.
     *
     * @param user Usuário a ser salvo
     * @return true se salvou com sucesso, false caso contrário
     */
    fun saveUser(user: User): Boolean

    /**
     * Deleta um usuário por ID.
     *
     * @param id ID do usuário a ser deletado
     * @return true se deletou com sucesso, false caso contrário
     */
    fun deleteUser(id: Int): Boolean
}
