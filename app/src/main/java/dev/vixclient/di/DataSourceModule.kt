package dev.vixclient.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.vixclient.data.remote.VixCloudDataSource
import dev.vixclient.domain.MediaSource
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataSourceModule {

    @Binds
    @Singleton
    abstract fun bindMediaSource(impl: VixCloudDataSource): MediaSource
}
