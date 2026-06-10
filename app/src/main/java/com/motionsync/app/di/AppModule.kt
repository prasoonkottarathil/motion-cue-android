package com.motionsync.app.di

import com.motionsync.app.domain.sensors.AndroidSensorRepository
import com.motionsync.app.domain.sensors.SensorRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {
    @Binds
    @Singleton
    abstract fun bindSensorRepository(repository: AndroidSensorRepository): SensorRepository
}
