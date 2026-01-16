package com.zeni.app.di

import com.zeni.app.data.repository.MetadataRepositoryImpl
import com.zeni.app.data.repository.SourceRepositoryImpl
import com.zeni.app.domain.repository.MetadataRepository
import com.zeni.app.domain.repository.SourceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMetadataRepository(
        metadataRepositoryImpl: MetadataRepositoryImpl
    ): MetadataRepository

    @Binds
    @Singleton
    abstract fun bindSourceRepository(
        sourceRepositoryImpl: SourceRepositoryImpl
    ): SourceRepository
}
