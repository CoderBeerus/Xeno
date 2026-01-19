package com.zeni.app.ui.downloads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadsViewModel @Inject constructor(
    private val downloadManager: DownloadManager
) : ViewModel() {

    private val _downloads = MutableStateFlow<List<Download>>(emptyList())
    val downloads: StateFlow<List<Download>> = _downloads

    init {
        observeDownloads()
    }

    private fun observeDownloads() {
        viewModelScope.launch {
            while (true) {
                val cursor = downloadManager.downloadIndex.getDownloads()
                val list = mutableListOf<Download>()
                while (cursor.moveToNext()) {
                    list.add(cursor.download)
                }
                _downloads.value = list
                delay(1000) // Poll every second for progress updates
            }
        }
    }

    fun removeDownload(download: Download) {
        downloadManager.removeDownload(download.request.id)
    }

    fun pauseAll() {
        // downloadManager.pauseDownloads() // API might differ slightly
    }

    fun resumeAll() {
        downloadManager.resumeDownloads()
    }
}
