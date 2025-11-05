package com.example.testdoubles.domain

/**
 * Model de domínio representando um usuário.
 *
 * @property id Identificador único do usuário
 * @property name Nome completo do usuário
 * @property email Email do usuário
 * @property isActive Indica se o usuário está ativo no sistema
 */
data class User(
    val id: Int,
    val name: String,
    val email: String,
    val isActive: Boolean = true
)
