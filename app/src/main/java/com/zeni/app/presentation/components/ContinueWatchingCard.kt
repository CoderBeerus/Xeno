package com.zeni.app.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.zeni.app.data.local.entity.WatchHistoryEntity
import com.zeni.app.domain.model.Anime

@Composable
fun ContinueWatchingCard(
    history: WatchHistoryEntity,
    anime: Anime?,
    onClick: (Int) -> Unit
) {
    if (anime == null) return

    Column(
        modifier = Modifier
            .width(160.dp)
            .clickable { onClick(anime.id) }
            .padding(4.dp)
    ) {
        Card(
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.6f) // Landscape-ish for episode look
        ) {
            AsyncImage(
                model = anime.bannerImage ?: anime.coverImage,
                contentDescription = anime.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (history.duration > 0) {
            LinearProgressIndicator(
                progress = history.position.toFloat() / history.duration.toFloat(),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            )
        }

        Text(
            text = anime.title,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp)
        )
        Text(
            text = "Ep ${history.lastEpisodeNumber}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}
