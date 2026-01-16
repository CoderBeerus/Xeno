package com.zeni.app.data.repository

import com.zeni.app.domain.repository.SourceRepository
import com.zeni.app.domain.source.AnimeSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SourceRepositoryImpl @Inject constructor(
    private val sources: Set<@JvmSuppressWildcards AnimeSource>
) : SourceRepository {

    private var activeSource: AnimeSource = sources.firstOrNull { it.name == "Mock Source" }
        ?: sources.first()

    override fun getAvailableSources(): List<AnimeSource> {
        return sources.toList()
    }

    override fun getActiveSource(): AnimeSource {
        return activeSource
    }

    override fun setActiveSource(name: String) {
        val newSource = sources.find { it.name == name }
        if (newSource != null) {
            activeSource = newSource
        }
    }
}
