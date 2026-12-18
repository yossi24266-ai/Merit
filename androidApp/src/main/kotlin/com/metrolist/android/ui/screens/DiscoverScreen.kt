@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.db.entities.toSongItem
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.back
import com.metrolist.shared.generated.resources.discover_empty
import com.metrolist.shared.generated.resources.discover_hint
import com.metrolist.shared.generated.resources.discover_play_full
import com.metrolist.shared.generated.resources.discover_title
import com.metrolist.shared.generated.resources.action_like
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.playback.HookFinder
import com.metrolist.shared.repository.LyricsRepository
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.state.SongLikeState
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.meritAurora
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

private const val HOOK_LOOKUP_TIMEOUT_MS = 2_500L
private const val SONG_CHANGE_TIMEOUT_MS = 10_000L

/**
 * Discover: a swipeable feed of songs like the one playing, each starting at its best part. Swipe up for
 * the next song, double-tap to like, or play the whole song from the start.
 */
@Composable
fun DiscoverScreen(
    onBack: () -> Unit,
    onOpenPlayer: () -> Unit,
) {
    val playerConnection = LocalPlayerConnection.current ?: return
    val database: MusicDatabase = koinInject()
    val lyricsRepository: LyricsRepository = koinInject()
    val scope = rememberCoroutineScope()
    val songs = remember { mutableStateListOf<SongItem>() }
    var loading by remember { mutableStateOf(true) }
    var feedOffset by remember { mutableStateOf(0) }

    suspend fun radioFor(seed: SongItem): List<SongItem> =
        try {
            GlobalYouTubeRepository.instance.startRadio(seed.id).filter { !it.isUnavailable }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            emptyList()
        }

    LaunchedEffect(Unit) {
        val seed =
            playerConnection.currentSong.value
                ?: database
                    .dao()
                    .recentEvents(limit = 5)
                    .firstNotNullOfOrNull { it.songs.firstOrNull() }
                    ?.toSongItem()
        if (seed != null) songs += radioFor(seed).filter { it.id != seed.id }.distinctBy { it.id }
        loading = false
        if (songs.isNotEmpty()) playerConnection.playQueue(songs.toList(), startIndex = 0, finite = true)
    }

    val pagerState = rememberPagerState { songs.size }

    // Each page plays its song from the hook; when the feed runs out, a fresh radio from the last song continues it.
    LaunchedEffect(pagerState, songs.size) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { page ->
                val song = songs.getOrNull(page) ?: return@collect
                if (page >= songs.size - 2) {
                    scope.launch {
                        val more = radioFor(songs.last()).filter { candidate -> songs.none { it.id == candidate.id } }
                        if (more.isNotEmpty()) songs += more
                    }
                }
                val queueIndex = page - feedOffset
                if (queueIndex in 0 until songs.size - feedOffset && playerConnection.currentSong.value?.id != song.id) {
                    if (playerConnection.queueSnapshot.value.displayedItems.any { it.id == song.id }) {
                        playerConnection.skipToQueueItem(queueIndex)
                    } else {
                        feedOffset = page
                        playerConnection.playQueue(songs.drop(page), startIndex = 0, finite = true)
                    }
                }
                val hook =
                    withTimeoutOrNull(HOOK_LOOKUP_TIMEOUT_MS) {
                        val lyrics =
                            try {
                                lyricsRepository
                                    .getLyrics(
                                        videoId = song.id,
                                        title = song.title,
                                        artist = song.artists.joinToString { it.name },
                                        duration = song.duration?.times(1000),
                                    )?.lyrics
                            } catch (error: CancellationException) {
                                throw error
                            } catch (_: Exception) {
                                null
                            }
                        HookFinder.hookStartMs(lyrics, song.duration?.times(1000))
                    } ?: HookFinder.hookStartMs(null, song.duration?.times(1000))
                withTimeoutOrNull(SONG_CHANGE_TIMEOUT_MS) { playerConnection.currentSong.first { it?.id == song.id } }
                if (hook != null && playerConnection.currentSong.value?.id == song.id) playerConnection.seekTo(hook)
            }
    }

    Box(Modifier.fillMaxSize().meritAurora(MaterialTheme.colorScheme)) {
        when {
            loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            songs.isEmpty() ->
                Text(
                    stringResource(Res.string.discover_empty),
                    modifier = Modifier.align(Alignment.Center).padding(32.dp),
                    textAlign = TextAlign.Center,
                )
            else ->
                VerticalPager(state = pagerState, modifier = Modifier.fillMaxSize(), key = { songs[it].id }) { page ->
                    DiscoverPage(
                        song = songs[page],
                        onPlayFull = {
                            playerConnection.seekTo(0)
                            onOpenPlayer()
                        },
                    )
                }
        }
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(MetrolistIcons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.back))
            }
            Text(stringResource(Res.string.discover_title), style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun DiscoverPage(
    song: SongItem,
    onPlayFull: () -> Unit,
) {
    val liked = SongLikeState.isLiked(song.id)
    var burst by remember { mutableStateOf(false) }
    val heartScale by animateFloatAsState(if (burst) 1f else 0f, label = "discoverHeart")
    LaunchedEffect(burst) {
        if (burst) {
            delay(650)
            burst = false
        }
    }
    Box(Modifier.fillMaxSize()) {
        AsyncImage(
            model = song.thumbnail,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().scale(1.4f),
            alpha = 0.35f,
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)))),
        )
        Column(
            Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 96.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(contentAlignment = Alignment.Center) {
                AsyncImage(
                    model = song.thumbnail,
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(28.dp))
                            .pointerInput(song.id) {
                                detectTapGestures(onDoubleTap = {
                                    if (!SongLikeState.isLiked(song.id)) SongLikeState.toggleLike(song)
                                    burst = true
                                })
                            },
                )
                Icon(
                    MetrolistIcons.Filled.Favorite,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(120.dp).scale(heartScale),
                )
            }
            Spacer(Modifier.height(28.dp))
            Text(
                song.title,
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Text(
                song.artists.joinToString { it.name },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilledTonalIconButton(onClick = { SongLikeState.toggleLike(song) }) {
                    Icon(
                        if (liked) MetrolistIcons.Filled.Favorite else MetrolistIcons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(Res.string.action_like),
                    )
                }
                Spacer(Modifier.width(16.dp))
                Button(onClick = onPlayFull, shapes = ButtonDefaults.shapes()) { Text(stringResource(Res.string.discover_play_full)) }
            }
            Spacer(Modifier.height(32.dp))
            Text(
                stringResource(Res.string.discover_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
