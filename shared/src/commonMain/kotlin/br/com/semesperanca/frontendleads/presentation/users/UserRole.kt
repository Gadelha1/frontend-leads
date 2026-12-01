package br.com.semesperanca.frontendleads.presentation.users

enum class UserRole(val value: String, val label: String) {
    REAL_ESTATE_AGENT("REAL_ESTATE_AGENT", "Corretor"),
    MANAGER("MANAGER", "Gerente"),
    BRANCH_OWNER("ADMIN", "Responsável"),
}

fun UserRole.toUserType(): UserType =
    when (this) {
        REAL_ESTATE_AGENT -> UserType.AGENT
        MANAGER -> UserType.MANAGER
        BRANCH_OWNER -> UserType.BRANCH_OWNER
    }
