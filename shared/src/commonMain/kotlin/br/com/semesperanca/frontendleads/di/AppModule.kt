package br.com.semesperanca.frontendleads.di

import br.com.semesperanca.frontendleads.data.remote.ActivityApi
import br.com.semesperanca.frontendleads.data.remote.ApiClient
import br.com.semesperanca.frontendleads.data.remote.AuthApi
import br.com.semesperanca.frontendleads.data.remote.BranchOfficeApi
import br.com.semesperanca.frontendleads.data.remote.LeadApi
import br.com.semesperanca.frontendleads.data.remote.ManagerApi
import br.com.semesperanca.frontendleads.data.remote.PropertyApi
import br.com.semesperanca.frontendleads.data.remote.RealEstateAgencyApi
import br.com.semesperanca.frontendleads.data.remote.SensorApi
import br.com.semesperanca.frontendleads.data.remote.TeamApi
import br.com.semesperanca.frontendleads.data.remote.UserApi
import br.com.semesperanca.frontendleads.data.repository.DefaultBranchOfficeRepository
import br.com.semesperanca.frontendleads.data.repository.DefaultAuthRepository
import br.com.semesperanca.frontendleads.data.repository.DefaultLeadRepository
import br.com.semesperanca.frontendleads.data.repository.DefaultPropertyRepository
import br.com.semesperanca.frontendleads.data.repository.DefaultSensorRepository
import br.com.semesperanca.frontendleads.data.repository.DefaultUserRepository
import br.com.semesperanca.frontendleads.data.repository.DefaultRealEstateAgencyRepository
import br.com.semesperanca.frontendleads.data.storage.KeyValueStore
import br.com.semesperanca.frontendleads.data.storage.SessionStorage
import br.com.semesperanca.frontendleads.data.storage.createKeyValueStore
import br.com.semesperanca.frontendleads.domain.repository.AuthRepository
import br.com.semesperanca.frontendleads.domain.repository.BranchOfficeRepository
import br.com.semesperanca.frontendleads.domain.repository.LeadRepository
import br.com.semesperanca.frontendleads.domain.repository.PropertyRepository
import br.com.semesperanca.frontendleads.domain.repository.SensorRepository
import br.com.semesperanca.frontendleads.domain.repository.RealEstateAgencyRepository
import br.com.semesperanca.frontendleads.domain.repository.UserRepository
import br.com.semesperanca.frontendleads.presentation.activities.ActivitiesViewModel
import br.com.semesperanca.frontendleads.presentation.agencies.RealEstateAgencyViewModel
import br.com.semesperanca.frontendleads.presentation.auth.LoginViewModel
import br.com.semesperanca.frontendleads.presentation.auth.RegisterViewModel
import br.com.semesperanca.frontendleads.presentation.branches.BranchOfficeViewModel
import br.com.semesperanca.frontendleads.presentation.leads.LeadDetailViewModel
import br.com.semesperanca.frontendleads.presentation.leads.LeadFormViewModel
import br.com.semesperanca.frontendleads.presentation.leads.LeadsViewModel
import br.com.semesperanca.frontendleads.presentation.properties.PropertiesViewModel
import br.com.semesperanca.frontendleads.presentation.properties.PropertyFormViewModel
import br.com.semesperanca.frontendleads.presentation.sensors.SensorDetailViewModel
import br.com.semesperanca.frontendleads.presentation.sensors.SensorRefreshNotifier
import br.com.semesperanca.frontendleads.presentation.sensors.SensorsViewModel
import br.com.semesperanca.frontendleads.presentation.teams.TeamsViewModel
import br.com.semesperanca.frontendleads.presentation.users.PasswordViewModel
import br.com.semesperanca.frontendleads.presentation.users.UserFormViewModel
import br.com.semesperanca.frontendleads.presentation.users.UsersViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

private val dataModule =
    module {
        single<KeyValueStore> { createKeyValueStore() }
        single { SessionStorage(get()) }
        single { ApiClient(session = get()) }
        single { AuthApi(get()) }
        single { LeadApi(get()) }
        single { TeamApi(get()) }
        single { ActivityApi(get()) }
        single { RealEstateAgencyApi(get()) }
        single { BranchOfficeApi(get()) }
        single { UserApi(get()) }
        single { PropertyApi(get()) }
        single { SensorApi(get()) }
        single { ManagerApi(get()) }
        single<AuthRepository> { DefaultAuthRepository(get(), get()) }
        single<UserRepository> { DefaultUserRepository(get()) }
        single<LeadRepository> { DefaultLeadRepository(get()) }
        single<PropertyRepository> { DefaultPropertyRepository(get()) }
        single<SensorRepository> { DefaultSensorRepository(get()) }
        single<RealEstateAgencyRepository> { DefaultRealEstateAgencyRepository(get()) }
        single<BranchOfficeRepository> { DefaultBranchOfficeRepository(get()) }
    }

private val presentationModule =
    module {
        single { SensorRefreshNotifier() }
        viewModelOf(::LeadsViewModel)
        viewModelOf(::LeadFormViewModel)
        viewModelOf(::LeadDetailViewModel)
        viewModelOf(::PropertiesViewModel)
        viewModelOf(::PropertyFormViewModel)
        viewModelOf(::SensorsViewModel)
        viewModelOf(::SensorDetailViewModel)
        viewModelOf(::LoginViewModel)
        viewModelOf(::RegisterViewModel)
        viewModelOf(::UsersViewModel)
        viewModelOf(::UserFormViewModel)
        viewModelOf(::PasswordViewModel)
        viewModelOf(::TeamsViewModel)
        viewModelOf(::ActivitiesViewModel)
        viewModelOf(::RealEstateAgencyViewModel)
        viewModelOf(::BranchOfficeViewModel)
    }

object AppModules {
    val all: List<Module> = listOf(dataModule, presentationModule)

    fun init() {
        startKoin { modules(all) }
    }
}
