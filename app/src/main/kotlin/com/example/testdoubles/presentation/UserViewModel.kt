package com.example.testdoubles.presentation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.testdoubles.data.Analytics
import com.example.testdoubles.data.UserRepository
import com.example.testdoubles.domain.LoadUserUseCase
import com.example.testdoubles.domain.User

/**
 * ViewModel para gerenciar estado da UI relacionado a usuários.
 *
 * Demonstra arquitetura MVVM típica de apps Android.
 * Nos testes, Repository e Analytics são substituídos por Test Doubles.
 *
 * Observação do estudo ICSE 2022:
 * - 10.7% das classes substituídas por TDs são GUI Components
 * - Esta é uma categoria nova, não presente em Java tradicional
 */
class UserViewModel(
    private val repository: UserRepository,
    private val analytics: Analytics
) : ViewModel() {

    // LiveData para o usuário carregado
    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    // LiveData para estado de loading
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // LiveData para erros
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    /**
     * Carrega detalhes de um usuário.
     *
     * @param userId ID do usuário
     */
    fun loadUser(userId: Int) {
        _isLoading.value = true
        _error.value = null

        try {
            val loadedUser = repository.getUser(userId)
            _user.value = loadedUser

            if (loadedUser != null) {
                analytics.trackEvent("user_details_viewed", mapOf(
                    "userId" to userId
                ))
            } else {
                _error.value = "User not found"
                analytics.trackEvent("user_not_found_error")
            }
        } catch (e: Exception) {
            _error.value = "Error loading user: ${e.message}"
            analytics.trackEvent("user_load_error", mapOf(
                "error" to e.message.orEmpty()
            ))
        } finally {
            _isLoading.value = false
        }
    }

    /**
     * Carrega lista de todos os usuários.
     */
    fun loadAllUsers() {
        _isLoading.value = true
        _error.value = null

        try {
            val users = repository.getAllUsers()
            analytics.trackEvent("users_list_viewed", mapOf(
                "count" to users.size
            ))
        } catch (e: Exception) {
            _error.value = "Error loading users: ${e.message}"
            analytics.trackEvent("users_load_error")
        } finally {
            _isLoading.value = false
        }
    }

    /**
     * Formata detalhes do usuário para exibição.
     *
     * @param userId ID do usuário
     * @return String formatada com nome e email, ou mensagem de erro
     */
    fun getUserDetails(userId: Int): String {
        return try {
            val user = repository.getUser(userId)
            user?.let { "${it.name} (${it.email})" } ?: "User not found"
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }

    /**
     * Salva um usuário.
     *
     * @param user Usuário a ser salvo
     * @return true se salvou com sucesso
     */
    fun saveUser(user: User): Boolean {
        return try {
            val saved = repository.saveUser(user)
            if (saved) {
                analytics.trackEvent("user_saved", mapOf(
                    "userId" to user.id
                ))
            } else {
                analytics.trackEvent("user_save_failed")
            }
            saved
        } catch (e: Exception) {
            analytics.trackEvent("user_save_error", mapOf(
                "error" to e.message.orEmpty()
            ))
            false
        }
    }
}
