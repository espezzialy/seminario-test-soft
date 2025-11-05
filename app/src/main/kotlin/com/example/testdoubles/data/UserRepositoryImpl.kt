package com.example.testdoubles.data

import com.example.testdoubles.domain.User

/**
 * Implementação real do UserRepository.
 *
 * Em um app real, esta classe faria chamadas a banco de dados (Room, SQLite)
 * ou APIs remotas. Para fins de demonstração, usa uma implementação em memória.
 *
 * Esta implementação NÃO é usada nos testes - usamos Test Doubles no lugar.
 */
class UserRepositoryImpl(
    private val apiService: ApiService
) : UserRepository {

    // Simulação de cache em memória
    private val cache = mutableMapOf<Int, User>()

    override fun getUser(id: Int): User? {
        // Tenta buscar do cache primeiro
        return cache[id] ?: run {
            // Se não estiver no cache, busca da API
            val user = apiService.fetchUser(id)
            user?.let { cache[id] = it }
            user
        }
    }

    override fun getAllUsers(): List<User> {
        // Em um app real, buscaria do banco de dados local ou API
        return apiService.fetchAllUsers()
    }

    override fun saveUser(user: User): Boolean {
        return try {
            val saved = apiService.saveUser(user)
            if (saved) {
                cache[user.id] = user
            }
            saved
        } catch (e: Exception) {
            false
        }
    }

    override fun deleteUser(id: Int): Boolean {
        return try {
            val deleted = apiService.deleteUser(id)
            if (deleted) {
                cache.remove(id)
            }
            deleted
        } catch (e: Exception) {
            false
        }
    }
}
