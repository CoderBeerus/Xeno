package com.zeni.app.domain.repository

import com.zeni.app.domain.source.AnimeSource

interface SourceRepository {
    fun getAvailableSources(): List<AnimeSource>
    fun getActiveSource(): AnimeSource
    fun setActiveSource(name: String)
}
