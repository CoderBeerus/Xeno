package com.zeni.app.di

import com.zeni.app.data.source.GogoSource
import com.zeni.app.data.source.MockSource
import com.zeni.app.domain.source.AnimeSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SourceModule {

    @Provides
    @Singleton
    fun provideSources(
        gogoSource: GogoSource,
        mockSource: MockSource
    ): Set<@JvmSuppressWildcards AnimeSource> {
        return setOf(gogoSource, mockSource)
    }
}
