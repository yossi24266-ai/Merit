@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.db.entities.toSongItem
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.discover_card_subtitle
import com.metrolist.shared.generated.resources.discover_title
import com.metrolist.shared.generated.resources.time_capsule_subtitle
import com.metrolist.shared.generated.resources.time_capsule_title
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.asVividTone
import com.metrolist.shared.ui.theme.meritGlowShadow
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import kotlin.time.Clock

/** Home tile that opens the Discover feed. */
@Composable
fun MeritDiscoverCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    val start = colors.tertiary.asVividTone()
    val end = colors.primary.asVividTone()
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(96.dp).meritGlowShadow(shape, start, 14.dp),
        shape = shape,
        color = Color.Transparent,
        contentColor = Color.White,
    ) {
        Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(start, end)))) {
            Icon(
                MetrolistIcons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.2f),
                modifier = Modifier.align(Alignment.CenterEnd).offset(x = 16.dp).size(110.dp),
            )
            Column(Modifier.align(Alignment.CenterStart).padding(start = 20.dp, end = 90.dp)) {
                Text(stringResource(Res.string.discover_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    stringResource(Res.string.discover_card_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** "One year ago this week": songs from the user's history a year back, shown only when there are some. */
@Composable
fun TimeCapsuleCard(modifier: Modifier = Modifier) {
    val database: MusicDatabase = koinInject()
    val playerConnection = LocalPlayerConnection.current
    var songs by remember { mutableStateOf<List<SongItem>>(emptyList()) }
    LaunchedEffect(Unit) {
        // Event times are stored as local wall-clock time encoded in UTC, so the range is built the same way.
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val center = today.minus(DatePeriod(years = 1))
        val since = center.minus(DatePeriod(days = 3)).atTime(LocalTime(0, 0)).toInstant(TimeZone.UTC).toEpochMilliseconds()
        val until = center.plus(DatePeriod(days = 4)).atTime(LocalTime(0, 0)).toInstant(TimeZone.UTC).toEpochMilliseconds()
        val played =
            runCatching { database.dao().eventsBetween(since, until) }
                .getOrDefault(emptyList())
                .mapNotNull { it.songs.firstOrNull() }
        val counts = played.groupingBy { it.id }.eachCount()
        songs =
            played
                .distinctBy { it.id }
                .sortedByDescending { counts[it.id] ?: 0 }
                .take(30)
                .map { it.toSongItem() }
    }
    if (songs.size < 3) return
    val shape = RoundedCornerShape(24.dp)
    Surface(
        onClick = { playerConnection?.playQueue(songs, startIndex = 0, finite = true) },
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(72.dp)) {
                songs.take(3).reversed().forEachIndexed { index, song ->
                    AsyncImage(
                        model = song.thumbnail,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier =
                            Modifier
                                .offset(x = (8 * (2 - index)).dp, y = (8 * (2 - index)).dp)
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp)),
                    )
                }
            }
            Column(Modifier.padding(start = 14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(Res.string.time_capsule_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    stringResource(Res.string.time_capsule_subtitle, songs.first().title),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
