package com.example.testdoubles.domain

import com.example.testdoubles.data.Analytics
import com.example.testdoubles.data.UserRepository

/**
 * Use Case para carregar dados de um usuário.
 *
 * Segue princípios de Clean Architecture, isolando lógica de negócio.
 * Coordena Repository e Analytics, tornando-se um bom candidato para
 * testes com múltiplos Test Doubles.
 */
class LoadUserUseCase(
    private val repository: UserRepository,
    private val analytics: Analytics
) {
    /**
     * Executa o caso de uso de carregar usuário.
     *
     * @param userId ID do usuário a ser carregado
     * @return Result com User em caso de sucesso, ou Exception em caso de erro
     */
    fun execute(userId: Int): Result<User> {
        // Validação
        if (userId <= 0) {
            analytics.trackEvent("load_user_invalid_id", mapOf("userId" to userId))
            return Result.failure(IllegalArgumentException("Invalid user ID"))
        }

        return try {
            // Buscar usuário
            val user = repository.getUser(userId)

            if (user != null) {
                // Sucesso
                analytics.trackEvent("user_loaded", mapOf(
                    "userId" to userId,
                    "userName" to user.name
                ))
                Result.success(user)
            } else {
                // Usuário não encontrado
                analytics.trackEvent("user_not_found", mapOf("userId" to userId))
                Result.failure(NoSuchElementException("User not found"))
            }
        } catch (e: Exception) {
            // Erro ao buscar
            analytics.trackEvent("load_user_error", mapOf(
                "userId" to userId,
                "error" to e.message.orEmpty()
            ))
            Result.failure(e)
        }
    }
}
