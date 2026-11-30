package com.example.pawpal.di

import com.example.pawpal.AuthRepository
import com.example.pawpal.AuthRepositoryImpl
import com.example.pawpal.LoginViewModel
import com.example.pawpal.HomeViewModel
import com.example.pawpal.PetRepository
import com.example.pawpal.TipsViewModel
import com.example.pawpal.data.repository.TipsRepositoryImpl
import com.example.pawpal.domain.repository.TipsRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    // Authentication Repository
    single<AuthRepository> {
        AuthRepositoryImpl(get())
    }

    // Tips Repository
    single<TipsRepository> {
        TipsRepositoryImpl(get())
    }

    // Pet Repository
    factory {
        PetRepository(androidContext())
    }

    // Login ViewModel
    viewModel {
        LoginViewModel(get())
    }

    // Home ViewModel
    viewModel {
        HomeViewModel(get())
    }

    // Tips ViewModel
    viewModel {
        TipsViewModel(get())
    }
}