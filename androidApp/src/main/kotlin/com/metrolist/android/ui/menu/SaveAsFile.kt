package com.metrolist.android.ui.menu

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.metrolist.android.playback.AudioExportFormat
import com.metrolist.android.playback.AudioFileExporter
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.merit_format_m4a
import com.metrolist.shared.generated.resources.merit_format_m4a_desc
import com.metrolist.shared.generated.resources.merit_format_mp4
import com.metrolist.shared.generated.resources.merit_format_mp4_desc
import com.metrolist.shared.generated.resources.merit_format_original
import com.metrolist.shared.generated.resources.merit_format_original_desc
import com.metrolist.shared.generated.resources.merit_format_wav
import com.metrolist.shared.generated.resources.merit_format_wav_desc
import com.metrolist.shared.generated.resources.merit_save_as_title
import com.metrolist.shared.generated.resources.merit_save_done
import com.metrolist.shared.generated.resources.merit_save_downloading
import com.metrolist.shared.generated.resources.merit_save_failed
import com.metrolist.shared.generated.resources.merit_save_preparing
import com.metrolist.shared.generated.resources.save
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.ui.components.AlertDialog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import timber.log.Timber

/**
 * "Save as file": asks for a format, lets the user pick where to save, then exports the song in the
 * background. The returned lambda opens the format picker, or is null when [song] can't be saved
 * (no song, or a local file). [onFinished] runs once the file picker closes.
 */
@Composable
internal fun rememberSaveAsFile(
    song: SongItem?,
    onFinished: () -> Unit,
): (() -> Unit)? {
    val context = LocalContext.current
    val exporter: AudioFileExporter = koinInject()
    val applicationScope: CoroutineScope = koinInject()
    val scope = rememberCoroutineScope()
    var showPicker by remember(song?.id) { mutableStateOf(false) }
    // Saveable so the choice survives the activity being recreated while the file picker is open.
    var pendingFormat by rememberSaveable(song?.id) { mutableStateOf<AudioExportFormat?>(null) }

    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
            val format = pendingFormat
            pendingFormat = null
            if (song != null && uri != null && format != null) {
                applicationScope.launch { runExport(context.applicationContext, exporter, song, format, uri) }
            }
            onFinished()
        }

    if (song == null || song.isLocal || song.id.startsWith("local_")) return null
    if (showPicker) {
        SaveAsFormatDialog(
            onDismiss = { showPicker = false },
            onConfirm = { format ->
                showPicker = false
                pendingFormat = format
                scope.launch {
                    val extension = format.extension ?: exporter.originalExtension(song)
                    launcher.launch(exportFileName(song, extension))
                }
            },
        )
    }
    return { showPicker = true }
}

private suspend fun runExport(
    context: Context,
    exporter: AudioFileExporter,
    song: SongItem,
    format: AudioExportFormat,
    uri: Uri,
) {
    val title = song.title
    val startMessage = if (exporter.needsDownload(song)) Res.string.merit_save_downloading else Res.string.merit_save_preparing
    toast(context, getString(startMessage, title))
    try {
        exporter.export(song, format, uri)
        toast(context, getString(Res.string.merit_save_done, title))
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Timber.w(error, "Save as file failed for ${song.id}")
        // Remove the empty file the picker created so a failed save leaves nothing behind.
        runCatching { DocumentsContract.deleteDocument(context.contentResolver, uri) }
        toast(context, getString(Res.string.merit_save_failed, title))
    }
}

private suspend fun toast(
    context: Context,
    message: String,
) = withContext(Dispatchers.Main) { Toast.makeText(context, message, Toast.LENGTH_SHORT).show() }

private fun exportFileName(
    song: SongItem,
    extension: String,
): String {
    val artist = song.artists.joinToString(", ") { it.name }
    val base = if (artist.isBlank()) song.title else "$artist - ${song.title}"
    val safe = base.replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), "_").trim().take(120).ifBlank { song.id }
    return "$safe.$extension"
}

private data class FormatOption(
    val format: AudioExportFormat,
    val title: StringResource,
    val description: StringResource,
)

private val formatOptions =
    listOf(
        FormatOption(AudioExportFormat.M4A, Res.string.merit_format_m4a, Res.string.merit_format_m4a_desc),
        FormatOption(AudioExportFormat.MP4, Res.string.merit_format_mp4, Res.string.merit_format_mp4_desc),
        FormatOption(AudioExportFormat.WAV, Res.string.merit_format_wav, Res.string.merit_format_wav_desc),
        FormatOption(AudioExportFormat.ORIGINAL, Res.string.merit_format_original, Res.string.merit_format_original_desc),
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SaveAsFormatDialog(
    onDismiss: () -> Unit,
    onConfirm: (AudioExportFormat) -> Unit,
) {
    var selected by remember { mutableStateOf(AudioExportFormat.M4A) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.merit_save_as_title)) },
        text = {
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                formatOptions.forEach { option ->
                    val isSelected = selected == option.format
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .selectable(selected = isSelected, role = Role.RadioButton) { selected = option.format }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = isSelected, onClick = null)
                        Column(Modifier.padding(start = 12.dp)) {
                            Text(stringResource(option.title), style = MaterialTheme.typography.titleSmall)
                            Text(
                                stringResource(option.description),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selected) }, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(Res.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(Res.string.cancel))
            }
        },
    )
}
