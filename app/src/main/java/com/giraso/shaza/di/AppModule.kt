package com.giraso.shaza.di

import androidx.room.Room
import com.giraso.shaza.data.local.db.ShazaDatabase
import com.giraso.shaza.data.remote.ShazaApiService
import com.giraso.shaza.data.remote.provideHttpClient
import com.giraso.shaza.data.repository.ClientRepositoryImpl
import com.giraso.shaza.data.repository.GarmentRepositoryImpl
import com.giraso.shaza.data.repository.RentalRepositoryImpl
import com.giraso.shaza.domain.repository.ClientRepository
import com.giraso.shaza.domain.repository.GarmentRepository
import com.giraso.shaza.domain.repository.RentalRepository
import com.giraso.shaza.ui.screens.SettingsViewModel
import com.giraso.shaza.ui.screens.clients.ClientAddViewModel
import com.giraso.shaza.ui.screens.clients.ClientEditViewModel
import com.giraso.shaza.ui.screens.clients.ClientsViewModel
import com.giraso.shaza.ui.screens.dashboard.DashboardViewModel
import com.giraso.shaza.ui.screens.garments.GarmentAddViewModel
import com.giraso.shaza.ui.screens.garments.GarmentEditViewModel
import com.giraso.shaza.ui.screens.garments.GarmentsViewModel
import com.giraso.shaza.ui.screens.rentals.RentalAddViewModel
import com.giraso.shaza.ui.screens.rentals.RentalEditViewModel
import com.giraso.shaza.ui.screens.rentals.RentalReturnViewModel
import com.giraso.shaza.ui.screens.rentals.RentalsViewModel
import com.giraso.shaza.utils.ToastViewModel
import androidx.work.WorkManager
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    // Database
    single { 
        Room.databaseBuilder(
            androidContext(), 
            ShazaDatabase::class.java, 
            ShazaDatabase.DATABASE_NAME
        ).build() 
    }
    
    // DAOs
    single { get<ShazaDatabase>().garmentDao() }
    single { get<ShazaDatabase>().clientDao() }
    single { get<ShazaDatabase>().rentalDao() }
    
    // Network
    single { provideHttpClient() }
    single { ShazaApiService(get(), "https://api.shaza.com") } // Placeholder URL
    single { com.giraso.shaza.utils.ImageCompressor() }
    single { WorkManager.getInstance(androidContext()) }
    
    // Repositories
    single<GarmentRepository> { GarmentRepositoryImpl(get(), get()) }
    single<ClientRepository> { ClientRepositoryImpl(get(), get()) }
    single<RentalRepository> { RentalRepositoryImpl(get(), get(), get(), get()) }
    
    // ViewModels
    viewModel { ToastViewModel() }
    viewModel { DashboardViewModel(get(), get(), get()) }
    viewModel { GarmentsViewModel(get()) }
    viewModel { GarmentAddViewModel(androidContext(), get(), get()) }
    viewModel { (uuid: String) -> GarmentEditViewModel(androidContext(), get(), get(), uuid) }
    viewModel { ClientsViewModel(get()) }
    viewModel { ClientAddViewModel(get()) }
    viewModel { (uuid: String) -> ClientEditViewModel(get(), uuid) }
    viewModel { RentalsViewModel(get()) }
    viewModel { RentalAddViewModel(get(), get(), get()) }
    viewModel { (uuid: String) -> RentalEditViewModel(get(), get(), uuid) }
    viewModel { (uuid: String) -> RentalReturnViewModel(get(), get(), uuid) }
    viewModel { SettingsViewModel(androidContext(), get()) }
}
