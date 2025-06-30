package com.karanchuk.auratesttask.di

import android.content.Context
import androidx.room.Room
import com.karanchuk.auratesttask.BuildConfig
import com.karanchuk.auratesttask.data.AppDatabase
import com.karanchuk.auratesttask.repository.action.db.ActionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Singleton
    @Provides
    fun providesAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "AuraTestTask.db"
        ).apply {
            if (BuildConfig.DEBUG) {
                fallbackToDestructiveMigration()
                fallbackToDestructiveMigrationOnDowngrade()
            }
        }.build()
    }

    @Singleton
    @Provides
    fun providesActionDao(database: AppDatabase): ActionDao = database.actionDao()
}