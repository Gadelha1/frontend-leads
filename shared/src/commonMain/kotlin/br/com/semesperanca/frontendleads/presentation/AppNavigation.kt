package br.com.semesperanca.frontendleads.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import br.com.semesperanca.frontendleads.data.dto.ActivityDto
import br.com.semesperanca.frontendleads.data.dto.BranchOfficeDto
import br.com.semesperanca.frontendleads.data.dto.PropertyDto
import br.com.semesperanca.frontendleads.data.dto.RealEstateAgencyDto
import br.com.semesperanca.frontendleads.data.dto.TeamDto
import br.com.semesperanca.frontendleads.data.storage.SessionStorage
import br.com.semesperanca.frontendleads.presentation.activities.ActivityFormScreen
import br.com.semesperanca.frontendleads.presentation.activities.ActivitiesScreen
import br.com.semesperanca.frontendleads.presentation.activities.ActivitiesViewModel
import br.com.semesperanca.frontendleads.presentation.activities.activityFormDefaults
import br.com.semesperanca.frontendleads.presentation.activities.toCreateActivityRequest
import br.com.semesperanca.frontendleads.presentation.activities.toUpdateActivityRequest
import br.com.semesperanca.frontendleads.presentation.agencies.AgenciesTabScreen
import br.com.semesperanca.frontendleads.presentation.agencies.RealEstateAgencyFormScreen
import br.com.semesperanca.frontendleads.presentation.agencies.RealEstateAgencyViewModel
import br.com.semesperanca.frontendleads.presentation.agencies.realEstateAgencyFormDefaults
import br.com.semesperanca.frontendleads.presentation.agencies.toCreateRealEstateAgencyRequest
import br.com.semesperanca.frontendleads.presentation.agencies.toUpdateRealEstateAgencyRequest
import br.com.semesperanca.frontendleads.presentation.auth.LoginViewModel
import br.com.semesperanca.frontendleads.presentation.branches.BranchOfficeFormScreen
import br.com.semesperanca.frontendleads.presentation.branches.BranchOfficeViewModel
import br.com.semesperanca.frontendleads.presentation.branches.branchOfficeFormDefaults
import br.com.semesperanca.frontendleads.presentation.branches.branchOfficeStatusOf
import br.com.semesperanca.frontendleads.presentation.branches.toCreateBranchOfficeRequest
import br.com.semesperanca.frontendleads.presentation.branches.toUpdateBranchOfficeRequest
import br.com.semesperanca.frontendleads.presentation.home.MainTabsScreen
import br.com.semesperanca.frontendleads.presentation.leads.LeadDetailScreen
import br.com.semesperanca.frontendleads.presentation.leads.LeadFormScreen
import br.com.semesperanca.frontendleads.presentation.leads.LeadFormViewModel
import br.com.semesperanca.frontendleads.presentation.leads.LeadsListScreen
import br.com.semesperanca.frontendleads.presentation.leads.LeadsViewModel
import br.com.semesperanca.frontendleads.presentation.leads.leadFormDefaults
import br.com.semesperanca.frontendleads.presentation.leads.leadFormSections
import br.com.semesperanca.frontendleads.presentation.leads.toCreateLeadRequest
import br.com.semesperanca.frontendleads.presentation.leads.toUpdateLeadRequest
import br.com.semesperanca.frontendleads.presentation.navigation.AppNavKey
import br.com.semesperanca.frontendleads.presentation.navigation.AuthNavigation
import br.com.semesperanca.frontendleads.presentation.navigation.Navigator
import br.com.semesperanca.frontendleads.presentation.navigation.rememberAppNavigationState
import br.com.semesperanca.frontendleads.presentation.properties.PropertiesScreen
import br.com.semesperanca.frontendleads.presentation.properties.PropertiesViewModel
import br.com.semesperanca.frontendleads.presentation.properties.PropertyFormScreen
import br.com.semesperanca.frontendleads.presentation.properties.PropertyFormViewModel
import br.com.semesperanca.frontendleads.presentation.properties.propertyFormDefaults
import br.com.semesperanca.frontendleads.presentation.properties.propertyFormSections
import br.com.semesperanca.frontendleads.presentation.properties.toCreatePropertyRequest
import br.com.semesperanca.frontendleads.presentation.properties.toUpdatePropertyRequest
import br.com.semesperanca.frontendleads.presentation.sensors.AssociateDeviceFormScreen
import br.com.semesperanca.frontendleads.presentation.teams.TeamFormScreen
import br.com.semesperanca.frontendleads.presentation.teams.TeamsScreen
import br.com.semesperanca.frontendleads.presentation.teams.TeamsViewModel
import br.com.semesperanca.frontendleads.presentation.teams.teamFormDefaults
import br.com.semesperanca.frontendleads.presentation.teams.toCreateTeamRequest
import br.com.semesperanca.frontendleads.presentation.teams.toUpdateTeamRequest
import br.com.semesperanca.frontendleads.presentation.users.PasswordScreen
import br.com.semesperanca.frontendleads.presentation.users.PasswordViewModel
import br.com.semesperanca.frontendleads.presentation.users.UserFormScreen
import br.com.semesperanca.frontendleads.presentation.users.UserFormViewModel
import br.com.semesperanca.frontendleads.presentation.users.UsersScreen
import br.com.semesperanca.frontendleads.presentation.users.UsersViewModel
import br.com.semesperanca.frontendleads.presentation.users.passwordFormSections
import br.com.semesperanca.frontendleads.presentation.users.toUserType
import br.com.semesperanca.frontendleads.presentation.users.userFormDefaults
import br.com.semesperanca.frontendleads.presentation.users.userFormRole
import br.com.semesperanca.frontendleads.presentation.users.userFormSections
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppNavigation() {
    val loginViewModel: LoginViewModel = koinViewModel()
    val authState by loginViewModel.uiState.collectAsState()
    val session: SessionStorage = koinInject()
    val currentUser = session.currentUser()
    val isAgent = currentUser?.role == "REAL_ESTATE_AGENT"
    val ownAgentId = currentUser?.id?.takeIf { isAgent }
    val canViewUsers = currentUser?.role in setOf("FULL_ADMIN", "ADMIN")

    if (!authState.isAuthenticated) {
        AuthNavigation(loginViewModel = loginViewModel)
        return
    }

    val navigationState = rememberAppNavigationState()
    val navigator = remember(navigationState) { Navigator(navigationState) }

    MainTabsScreen(
        currentTopLevel = navigationState.topLevelKey,
        onTabClick = { navigator.switchTopLevel(it) },
        onLogout = loginViewModel::logout,
        onChangePassword = { navigator.navigate(AppNavKey.ChangePassword()) },
        canViewUsers = canViewUsers,
    ) {
        NavDisplay(
            backStack = navigationState.visibleBackStack,
            onBack = { navigator.goBack() },
            entryProvider =
                entryProvider<AppNavKey> {
                    entry<AppNavKey.Leads> {
                        LeadsListScreen(
                            onLeadClick = { navigator.navigate(AppNavKey.LeadDetail(it)) },
                            onEdit = { lead ->
                                navigator.navigate(
                                    AppNavKey.LeadForm(id = lead.id, values = leadFormDefaults(lead)),
                                )
                            },
                            onCreate = {
                                navigator.navigate(
                                    AppNavKey.LeadForm(values = leadFormDefaults(currentAgentId = ownAgentId)),
                                )
                            },
                        )
                    }

                    entry<AppNavKey.LeadForm> { key ->
                        val viewModel: LeadFormViewModel = koinViewModel()
                        val listViewModel: LeadsViewModel = koinViewModel()
                        val state by viewModel.uiState.collectAsState()
                        val values =
                            remember(key) {
                                mutableStateMapOf<String, String>().apply { putAll(key.values) }
                            }
                        val id = key.id
                        val afterSave: () -> Unit = {
                            listViewModel.fetchLeadsAction()
                            navigator.goBack()
                        }
                        LeadFormScreen(
                            isEditing = id != null,
                            sections =
                                leadFormSections(
                                    state.agents,
                                    isEditing = id != null,
                                    hideAgentSelection = isAgent,
                                ),
                            values = values,
                            onValueChange = { k, v ->
                                values[k] = v
                                viewModel.clearError()
                            },
                            isLoading = state.isLoading,
                            error = state.error,
                            onSubmit = {
                                if (id != null) {
                                    viewModel.update(id, toUpdateLeadRequest(values), afterSave)
                                } else {
                                    viewModel.create(toCreateLeadRequest(values), afterSave)
                                }
                            },
                            onClear = {
                                values.clear()
                                values.putAll(key.values)
                            },
                            onBack = { navigator.goBack() },
                        )
                    }

                    entry<AppNavKey.LeadDetail> { key ->
                        val leadsViewModel: LeadsViewModel = koinViewModel()
                        LeadDetailScreen(
                            lead = key.lead,
                            onBack = { navigator.goBack() },
                            onArchive = leadsViewModel::archiveLead,
                            onUnarchive = leadsViewModel::unarchiveLead,
                        )
                    }

                    entry<AppNavKey.Teams> {
                        TeamsScreen(
                            onCreate = { navigator.navigate(AppNavKey.TeamForm()) },
                            onEdit = { team: TeamDto ->
                                navigator.navigate(
                                    AppNavKey.TeamForm(id = team.id, values = teamFormDefaults(team)),
                                )
                            },
                        )
                    }

                    entry<AppNavKey.TeamForm> { key ->
                        val viewModel: TeamsViewModel = koinViewModel()
                        val state by viewModel.uiState.collectAsState()
                        val values =
                            remember(key) {
                                mutableStateMapOf<String, String>().apply { putAll(key.values) }
                            }
                        TeamFormScreen(
                            isEditing = key.id != null,
                            values = values,
                            onValueChange = { k, v -> values[k] = v },
                            isLoading = state.isLoading,
                            error = state.error,
                            onSubmit = {
                                if (key.id != null) {
                                    viewModel.update(key.id, toUpdateTeamRequest(values))
                                } else {
                                    viewModel.create(toCreateTeamRequest(values))
                                }
                                navigator.goBack()
                            },
                            onDismiss = { navigator.goBack() },
                        )
                    }

                    entry<AppNavKey.Activities> {
                        ActivitiesScreen(
                            onCreate = { navigator.navigate(AppNavKey.ActivityForm()) },
                            onEdit = { activity: ActivityDto ->
                                navigator.navigate(
                                    AppNavKey.ActivityForm(id = activity.id, values = activityFormDefaults(activity)),
                                )
                            },
                        )
                    }

                    entry<AppNavKey.ActivityForm> { key ->
                        val viewModel: ActivitiesViewModel = koinViewModel()
                        val state by viewModel.uiState.collectAsState()
                        val values =
                            remember(key) {
                                mutableStateMapOf<String, String>().apply { putAll(key.values) }
                            }
                        ActivityFormScreen(
                            isEditing = key.id != null,
                            values = values,
                            onValueChange = { k, v -> values[k] = v },
                            isLoading = state.isLoading,
                            error = state.error,
                            onSubmit = {
                                if (key.id != null) {
                                    viewModel.update(key.id, toUpdateActivityRequest(values))
                                } else {
                                    viewModel.create(toCreateActivityRequest(values))
                                }
                                navigator.goBack()
                            },
                            onDismiss = { navigator.goBack() },
                        )
                    }

                    entry<AppNavKey.Properties> {
                        PropertiesScreen(
                            onCreateProperty = {
                                navigator.navigate(AppNavKey.PropertyForm(values = propertyFormDefaults()))
                            },
                            onEditProperty = { property: PropertyDto ->
                                navigator.navigate(
                                    AppNavKey.PropertyForm(
                                        id = property.id,
                                        values = propertyFormDefaults(property),
                                    ),
                                )
                            },
                            onAssociateDevice = { navigator.navigate(AppNavKey.AssociateDevice) },
                        )
                    }

                    entry<AppNavKey.PropertyForm> { key ->
                        val viewModel: PropertyFormViewModel = koinViewModel()
                        val listViewModel: PropertiesViewModel = koinViewModel()
                        val state by viewModel.uiState.collectAsState()
                        val values =
                            remember(key) {
                                mutableStateMapOf<String, String>().apply { putAll(key.values) }
                            }
                        val id = key.id
                        val onBack: () -> Unit = { navigator.goBack() }
                        val afterSave: () -> Unit = {
                            listViewModel.loadProperties()
                            navigator.goBack()
                        }
                        PropertyFormScreen(
                            isEditing = id != null,
                            sections = propertyFormSections(state.branchOffices),
                            values = values,
                            onValueChange = { k, v -> values[k] = v },
                            isLoading = state.isLoading,
                            error = state.error,
                            onSubmit = {
                                if (id != null) {
                                    viewModel.update(id, toUpdatePropertyRequest(values), afterSave)
                                } else {
                                    viewModel.create(toCreatePropertyRequest(values), afterSave)
                                }
                            },
                            onClear = {
                                values.clear()
                                values.putAll(key.values)
                            },
                            onBack = onBack,
                        )
                    }

                    entry<AppNavKey.AssociateDevice> {
                        AssociateDeviceFormScreen(onBack = { navigator.goBack() })
                    }

                    entry<AppNavKey.Agencies> {
                        AgenciesTabScreen(
                            onAgencyCreate = { navigator.navigate(AppNavKey.AgencyForm()) },
                            onAgencyEdit = { agency: RealEstateAgencyDto ->
                                navigator.navigate(
                                    AppNavKey.AgencyForm(id = agency.id, values = realEstateAgencyFormDefaults(agency)),
                                )
                            },
                            onBranchCreate = { navigator.navigate(AppNavKey.BranchOfficeForm()) },
                            onBranchEdit = { office: BranchOfficeDto ->
                                navigator.navigate(
                                    AppNavKey.BranchOfficeForm(
                                        id = office.id,
                                        values = branchOfficeFormDefaults(office),
                                        wasActive = office.active,
                                    ),
                                )
                            },
                        )
                    }

                    entry<AppNavKey.AgencyForm> { key ->
                        val viewModel: RealEstateAgencyViewModel = koinViewModel()
                        val state by viewModel.uiState.collectAsState()
                        val values =
                            remember(key) {
                                mutableStateMapOf<String, String>().apply { putAll(key.values) }
                            }
                        RealEstateAgencyFormScreen(
                            isEditing = key.id != null,
                            values = values,
                            onValueChange = { k, v -> values[k] = v },
                            isLoading = state.isLoading,
                            error = state.error,
                            onSubmit = {
                                if (key.id != null) {
                                    viewModel.update(key.id, toUpdateRealEstateAgencyRequest(values))
                                } else {
                                    viewModel.create(toCreateRealEstateAgencyRequest(values))
                                }
                                navigator.goBack()
                            },
                            onDismiss = { navigator.goBack() },
                        )
                    }

                    entry<AppNavKey.BranchOfficeForm> { key ->
                        val viewModel: BranchOfficeViewModel = koinViewModel()
                        val state by viewModel.uiState.collectAsState()
                        val values =
                            remember(key) {
                                mutableStateMapOf<String, String>().apply { putAll(key.values) }
                            }
                        BranchOfficeFormScreen(
                            isEditing = key.id != null,
                            values = values,
                            onValueChange = { k, v -> values[k] = v },
                            isLoading = state.isLoading,
                            error = state.error,
                            onSubmit = {
                                if (key.id != null) {
                                    viewModel.update(
                                        id = key.id,
                                        request = toUpdateBranchOfficeRequest(values),
                                        active = branchOfficeStatusOf(values),
                                        wasActive = key.wasActive,
                                    )
                                } else {
                                    viewModel.create(toCreateBranchOfficeRequest(values))
                                }
                                navigator.goBack()
                            },
                            onDismiss = { navigator.goBack() },
                        )
                    }

                    entry<AppNavKey.Users> {
                        val listViewModel: UsersViewModel = koinViewModel()
                        UsersScreen(
                            onCreate = {
                                navigator.navigate(AppNavKey.UserForm(values = userFormDefaults()))
                            },
                            onEdit = { user ->
                                navigator.navigate(
                                    AppNavKey.UserForm(id = user.id, values = userFormDefaults(user)),
                                )
                            },
                            onResetPassword = { user ->
                                navigator.navigate(
                                    AppNavKey.ChangePassword(
                                        targetUserId = user.id,
                                        targetType = user.role.toUserType().name,
                                    ),
                                )
                            },
                            viewModel = listViewModel,
                        )
                    }

                    entry<AppNavKey.UserForm> { key ->
                        val viewModel: UserFormViewModel = koinViewModel()
                        val listViewModel: UsersViewModel = koinViewModel()
                        val state by viewModel.uiState.collectAsState()
                        LaunchedEffect(key) { viewModel.initialize(key.values) }
                        val isEditing = key.id != null
                        val afterSave: () -> Unit = {
                            listViewModel.load(refresh = true)
                            navigator.goBack()
                        }
                        UserFormScreen(
                            isEditing = isEditing,
                            sections =
                                userFormSections(
                                    role = userFormRole(state.values),
                                    branchOffices = state.branchOffices,
                                    agencies = state.agencies,
                                    isEditing = isEditing,
                                ),
                            values = state.values,
                            onValueChange = viewModel::onFieldChange,
                            isLoading = state.isLoading,
                            error = state.error,
                            onSubmit = { viewModel.save(key.id, afterSave) },
                            onClear = viewModel::clearFields,
                            onBack = { navigator.goBack() },
                        )
                    }

                    entry<AppNavKey.ChangePassword> { key ->
                        val viewModel: PasswordViewModel = koinViewModel()
                        val state by viewModel.uiState.collectAsState()
                        val isReset = key.targetUserId != null
                        LaunchedEffect(key) {
                            viewModel.initialize(isReset, key.targetUserId, key.targetType)
                        }
                        PasswordScreen(
                            isReset = isReset,
                            sections = passwordFormSections(isReset),
                            values = state.values,
                            onValueChange = viewModel::onFieldChange,
                            isLoading = state.isLoading,
                            error = state.error,
                            onSubmit = { viewModel.save { navigator.goBack() } },
                            onClear = viewModel::clearFields,
                            onBack = { navigator.goBack() },
                        )
                    }
                },
        )
    }
}
