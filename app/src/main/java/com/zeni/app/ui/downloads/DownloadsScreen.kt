package com.zeni.app.ui.downloads

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.exoplayer.offline.Download
import java.text.DecimalFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadsScreen(
    onPlayClick: (String) -> Unit, // Pass URL (file path or original URL)
    viewModel: DownloadsViewModel = hiltViewModel()
) {
    val downloads by viewModel.downloads.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Downloads") })
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding).fillMaxSize()
        ) {
            items(downloads) { download ->
                DownloadItem(
                    download = download,
                    onDelete = { viewModel.removeDownload(download) },
                    onPlay = {
                         // Logic to play downloaded content
                         // Usually passing the original URL to ExoPlayer with CacheDataSource works
                         onPlayClick(download.request.uri.toString())
                    }
                )
            }
        }
    }
}

@Composable
fun DownloadItem(
    download: Download,
    onDelete: () -> Unit,
    onPlay: () -> Unit
) {
    val progress = download.percentDownloaded / 100f
    val stateString = when(download.state) {
        Download.STATE_COMPLETED -> "Completed"
        Download.STATE_DOWNLOADING -> "Downloading"
        Download.STATE_QUEUED -> "Queued"
        Download.STATE_FAILED -> "Failed"
        else -> "Stopped"
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        onClick = onPlay
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    // Title stored in request data?
                    // Previously in DetailViewModel we set data: .setData(episode.title?.toByteArray())
                    val title = download.request.data.toString(Charsets.UTF_8)
                    Text(text = if (title.isNotEmpty()) title else download.request.id, fontWeight = FontWeight.Bold)
                    Text(text = stateString)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                }
            }
            if (download.state == Download.STATE_DOWNLOADING) {
                LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            }
        }
    }
}
