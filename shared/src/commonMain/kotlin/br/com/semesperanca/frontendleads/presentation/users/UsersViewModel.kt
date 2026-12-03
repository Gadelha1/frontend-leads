package br.com.semesperanca.frontendleads.presentation.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.semesperanca.frontendleads.data.dto.BranchOfficeDto
import br.com.semesperanca.frontendleads.data.dto.RealEstateAgencyDto
import br.com.semesperanca.frontendleads.data.remote.ApiResult
import br.com.semesperanca.frontendleads.data.remote.BranchOfficeApi
import br.com.semesperanca.frontendleads.data.remote.RealEstateAgencyApi
import br.com.semesperanca.frontendleads.data.storage.SessionStorage
import br.com.semesperanca.frontendleads.domain.repository.UserRepository
import br.com.semesperanca.frontendleads.domain.repository.UserType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UsersUiState(
    val users: List<UserUi> = emptyList(),
    val branchOffices: List<BranchOfficeDto> = emptyList(),
    val agencies: List<RealEstateAgencyDto> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val actionSheetUserId: String? = null,
    val canEdit: Boolean = false,
    val canToggle: Boolean = false,
    val canDelete: Boolean = false,
    val canResetPassword: Boolean = false,
    val canViewUsers: Boolean = false,
) {
    val displayUsers: List<UserUi>
        get() {
            val q = searchQuery.trim().lowercase()
            return users.filter { u ->
                q.isEmpty() || u.name.lowercase().contains(q) || u.email.lowercase().contains(q)
            }
        }

    val actionSheetUser: UserUi?
        get() = users.firstOrNull { it.id == actionSheetUserId }
}

class UsersViewModel(
    private val repository: UserRepository,
    private val branchOfficeApi: BranchOfficeApi,
    private val agencyApi: RealEstateAgencyApi,
    private val session: SessionStorage,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UsersUiState())
    val uiState: StateFlow<UsersUiState> = _uiState.asStateFlow()

    init {
        val role = session.currentUser()?.role
        val isFullAdmin = role == "FULL_ADMIN"
        val isAdmin = role == "ADMIN"
        _uiState.update {
            it.copy(
                canEdit = isFullAdmin || isAdmin,
                canToggle = isFullAdmin || isAdmin,
                canDelete = isFullAdmin,
                canResetPassword = isFullAdmin || isAdmin,
                canViewUsers = isFullAdmin || isAdmin,
            )
        }
        load(refresh = false)
    }

    fun load(refresh: Boolean = true) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isRefreshing = refresh, error = null) }
            when (val result = repository.listUsers()) {
                is ApiResult.Success -> {
                    val officeResult = branchOfficeApi.findAll()
                    val agencyResult = agencyApi.findAll()
                    val lookupError =
                        (officeResult as? ApiResult.Error)?.message
                            ?: (agencyResult as? ApiResult.Error)?.message

                    _uiState.update {
                        it.copy(
                            users =
                                result.data.map { summary ->
                                    UserUi(
                                        id = summary.id,
                                        name = summary.name,
                                        email = summary.email,
                                        role =
                                            when (summary.type) {
                                                UserType.AGENT -> UserRole.REAL_ESTATE_AGENT
                                                UserType.MANAGER -> UserRole.MANAGER
                                                UserType.BRANCH_OWNER -> UserRole.BRANCH_OWNER
                                            },
                                        active = summary.active,
                                        creci = summary.creci,
                                        phone = summary.phone,
                                        branchOfficeId = summary.branchOfficeId,
                                        realEstateAgencyId = summary.realEstateAgencyId,
                                    )
                                },
                            branchOffices = (officeResult as? ApiResult.Success)?.data ?: emptyList(),
                            agencies = (agencyResult as? ApiResult.Success)?.data ?: emptyList(),
                            isLoading = false,
                            isRefreshing = false,
                            error = lookupError,
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        error = result.message,
                        isLoading = false,
                        isRefreshing = false,
                    )
                }
            }
        }
    }

    fun onSearchChange(value: String) {
        _uiState.update { it.copy(searchQuery = value) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun openActionSheet(id: String) {
        _uiState.update { it.copy(actionSheetUserId = id) }
    }

    fun closeActionSheet() {
        _uiState.update { it.copy(actionSheetUserId = null) }
    }

    fun deleteUser(id: String, type: UserType) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null, actionSheetUserId = null)
            }
            when (val result = repository.deleteUser(id, type)) {
                is ApiResult.Success -> load(refresh = true)
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }

    fun toggleActiveUser(id: String, type: UserType) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null, actionSheetUserId = null)
            }
            when (val result = repository.toggleActiveUser(id, type)) {
                is ApiResult.Success -> load(refresh = true)
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }

}
