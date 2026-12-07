package com.example.pawpal.di

import com.example.pawpal.domain.model.Pet

import com.example.pawpal.domain.repository.AuthRepository
import com.example.pawpal.data.repository.AuthRepositoryImpl
import com.example.pawpal.presentation.viewmodel.LoginViewModel
import com.example.pawpal.presentation.viewmodel.HomeViewModel
import com.example.pawpal.domain.repository.PetRepository
import com.example.pawpal.presentation.viewmodel.TipsViewModel
import com.example.pawpal.presentation.viewmodel.TasksViewModel
import com.example.pawpal.FcmRepository
import com.example.pawpal.data.repository.TipsRepositoryImpl
import com.example.pawpal.domain.repository.TipsRepository
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import com.example.pawpal.data.repository.PetRepositoryImpl
import com.example.pawpal.domain.usecase.AddPetUseCase
import com.example.pawpal.domain.usecase.UpdatePetUseCase
import org.koin.android.ext.koin.androidContext
import com.example.pawpal.domain.repository.SettingsRepository
import com.example.pawpal.data.repository.SettingsRepositoryImpl

val appModule = module {

    factory { AddPetUseCase(get()) }

    factory { UpdatePetUseCase(get()) }


    single<SettingsRepository> {
        SettingsRepositoryImpl(androidContext())
    }


    // FCM Repository
    single {
        FcmRepository(get(), get())
    }

    // Authentication Repository
    single<AuthRepository> {
        AuthRepositoryImpl(get())
    }

    // Tips Repository
    single<TipsRepository> {
        TipsRepositoryImpl(get(), get())
    }

    // Pet Repository
    factory<PetRepository> {
        PetRepositoryImpl(
            firestore = get(),
            auth = get(),
            petDao = get(),
            careTaskDao = get()
        )
    }

    // Login ViewModel
    viewModel {
        LoginViewModel(get(), get())
    }

    // Home ViewModel
    viewModel {
        HomeViewModel(get(), get(), get(), get())
    }

    // Tasks ViewModel
    viewModel {
        TasksViewModel(get())
    }

    // Tips ViewModel
    viewModel {
        TipsViewModel(get())
    }
}
