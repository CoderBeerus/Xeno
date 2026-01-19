package com.zeni.app.ui.detail

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import com.zeni.app.data.local.dao.BookmarkDao
import com.zeni.app.domain.model.Anime
import com.zeni.app.domain.repository.MetadataRepository
import com.zeni.app.domain.repository.SourceRepository
import com.zeni.app.domain.source.AnimeSource
import com.zeni.app.domain.source.SourceEpisode
import androidx.media3.exoplayer.offline.DownloadManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Mock private lateinit var app: Application
    @Mock private lateinit var metadataRepository: MetadataRepository
    @Mock private lateinit var sourceRepository: SourceRepository
    @Mock private lateinit var bookmarkDao: BookmarkDao
    @Mock private lateinit var downloadManager: DownloadManager
    @Mock private lateinit var savedStateHandle: SavedStateHandle
    @Mock private lateinit var animeSource: AnimeSource

    private lateinit var viewModel: DetailViewModel

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)

        `when`(savedStateHandle.get<Int>("animeId")).thenReturn(1)
        `when`(bookmarkDao.isBookmarked(1)).thenReturn(flowOf(false))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadEpisodes should update episodes state`() = runTest {
        // Arrange
        val anime = Anime(1, "Test Anime", "url", "banner", "desc", 80, 24, "FINISHED", "TV", null, listOf("Action"))
        `when`(metadataRepository.getAnimeDetails(1)).thenReturn(anime)
        `when`(sourceRepository.getActiveSource()).thenReturn(animeSource)
        `when`(animeSource.search("Test Anime")).thenReturn(listOf(com.zeni.app.domain.source.SourceAnime("src1", "Test Anime", "", "")))
        `when`(animeSource.getEpisodes("src1")).thenReturn(listOf(
            SourceEpisode("ep1", 1f, "Ep 1", "url"),
            SourceEpisode("ep2", 2f, "Ep 2", "url")
        ))

        // Act
        viewModel = DetailViewModel(app, metadataRepository, sourceRepository, bookmarkDao, downloadManager, savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        assertEquals(2, viewModel.episodes.value.size)
        assertEquals("Ep 1", viewModel.episodes.value[0].title)
    }
}
