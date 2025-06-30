package com.karanchuk.auratesttask.di

import android.content.Context
import android.net.ConnectivityManager
import com.google.gson.Gson
import com.karanchuk.auratesttask.common.NetworkConnectivityObserver
import com.karanchuk.auratesttask.common.NetworkConnectivityObserverImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CommonModule {

    @Singleton
    @Provides
    fun provideGson(): Gson {
        return Gson()
    }

    @Provides
    fun provideNetworkConnectivityObserver(
        @ApplicationContext context: Context,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
        connectivityManager: ConnectivityManager
    ): NetworkConnectivityObserver {
        return NetworkConnectivityObserverImpl(
            ioDispatcher = ioDispatcher,
            cm = connectivityManager,
        )
    }

    @Provides
    @Singleton
    fun provideConnectivityManager(
        @ApplicationContext context: Context
    ): ConnectivityManager {
        return context.getSystemService(ConnectivityManager::class.java)
    }
}