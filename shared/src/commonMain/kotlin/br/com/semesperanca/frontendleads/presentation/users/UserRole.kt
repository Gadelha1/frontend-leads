package br.com.semesperanca.frontendleads.presentation.users

import br.com.semesperanca.frontendleads.domain.repository.UserType

enum class UserRole(val value: String, val label: String) {
    REAL_ESTATE_AGENT("REAL_ESTATE_AGENT", "Corretor"),
    MANAGER("MANAGER", "Gerente"),
    BRANCH_OWNER("ADMIN", "Responsável"),
}

fun UserRole.toUserType(): UserType =
    when (this) {
        UserRole.REAL_ESTATE_AGENT -> UserType.AGENT
        UserRole.MANAGER -> UserType.MANAGER
        UserRole.BRANCH_OWNER -> UserType.BRANCH_OWNER
    }
