package br.com.pranchalivre.app.ui.caregiver

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.domain.Card
import br.com.pranchalivre.app.domain.ImageKind
import br.com.pranchalivre.app.speech.ClipRecorder
import br.com.pranchalivre.app.ui.BigButton
import br.com.pranchalivre.app.ui.ScreenHeader
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_RECORD_SECONDS = 5

@Composable
fun CardEditScreen(vm: CaregiverViewModel, assets: AssetFiles, cardId: String?, onBack: () -> Unit) {
    val cards by vm.cards.collectAsStateWithLifecycle()
    val existing = remember(cardId, cards) { cards.firstOrNull { it.id == cardId } }
    if (cardId != null && existing == null) {
        MissingCardMessage(onBack = onBack)
        return
    }
    key(cardId ?: "new") {
        CardEditForm(vm = vm, assets = assets, existing = existing, onBack = onBack)
    }
}

@Composable
private fun MissingCardMessage(onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = "Editar cartão", onBack = onBack)
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text("Cartão não encontrado.")
        }
    }
}

@Composable
private fun CardEditForm(vm: CaregiverViewModel, assets: AssetFiles, existing: Card?, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var label by remember { mutableStateOf(existing?.label ?: "") }
    var spokenText by remember { mutableStateOf(existing?.spokenText ?: "") }
    var imageKind by remember { mutableStateOf(existing?.imageKind ?: ImageKind.EMOJI) }
    var emoji by remember { mutableStateOf(existing?.emoji ?: "") }
    var photoFile by remember { mutableStateOf(existing?.photoFile) }
    var audioFile by remember { mutableStateOf(existing?.audioFile) }
    var error by remember { mutableStateOf<String?>(null) }
    var recording by remember { mutableStateOf(false) }
    var recorder by remember { mutableStateOf<ClipRecorder?>(null) }
    var captureFile by remember { mutableStateOf<File?>(null) }

    fun stopRecording(save: Boolean) {
        val active = recorder ?: return
        recorder = null
        recording = false
        if (!save) {
            active.cancel()
            return
        }
        val file = active.stop()
        if (file != null) {
            audioFile = file.name
        } else {
            error = "Gravação muito curta. Tente de novo."
        }
    }

    fun startRecording() {
        val file = assets.newAudioFile()
        val active = ClipRecorder(context)
        if (active.start(file)) {
            recorder = active
            recording = true
            error = null
            return
        }
        file.delete()
        error = "Não foi possível gravar o áudio."
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                startRecording()
            } else {
                error = "Sem permissão de microfone. O cartão continua usando a voz do aparelho."
            }
        }

    LaunchedEffect(recording) {
        if (recording) {
            delay(MAX_RECORD_SECONDS * 1_000L)
            if (recording) stopRecording(save = true)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            recorder?.cancel()
            captureFile?.takeIf { it.exists() }?.delete()
        }
    }

    val galleryPicker = rememberGalleryPhotoPicker(
        assets = assets,
        onPicked = { name ->
            photoFile = name
            imageKind = ImageKind.PHOTO
            error = null
        },
        onError = { error = it }
    )

    val takePicture =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            val file = captureFile
            captureFile = null
            if (!success || file == null || !file.exists()) {
                file?.delete()
                return@rememberLauncherForActivityResult
            }
            scope.launch {
                val name = withContext(Dispatchers.IO) {
                    runCatching { assets.savePhotoBytes(file.readBytes()) }.getOrNull()
                }
                file.delete()
                if (name != null) {
                    photoFile = name
                    imageKind = ImageKind.PHOTO
                    error = null
                } else {
                    error = "Não foi possível usar a foto."
                }
            }
        }

    fun launchCamera() {
        runCatching {
            val file = assets.newPhotoCaptureFile()
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            captureFile = file
            takePicture.launch(uri)
        }.onFailure {
            error = "Não foi possível abrir a câmera: ${it.message}"
        }
    }

    fun clearAudio() {
        val current = audioFile
        if (current != null && current != existing?.audioFile) assets.deleteAudio(current)
        audioFile = null
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = if (existing == null) "Novo cartão" else "Editar cartão",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CardEditPreview(
                imageKind = imageKind,
                emoji = emoji.ifBlank { null },
                photoFile = photoFile,
                label = label,
                hasAudio = audioFile != null,
                assets = assets
            )
            OutlinedTextField(
                value = label,
                onValueChange = { value ->
                    label = value.take(40)
                    error = null
                },
                label = { Text("Palavra do cartão") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = spokenText,
                onValueChange = { value -> spokenText = value.take(80) },
                label = { Text("Falar diferente? (opcional)") },
                supportingText = { Text("Deixe vazio para falar a mesma palavra") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            CardEditImageSection(
                emoji = emoji,
                imageKind = imageKind,
                photoFile = photoFile,
                enabled = !recording,
                onPickPhoto = { galleryPicker() },
                onTakePhoto = { launchCamera() },
                onEmojiChange = { value ->
                    emoji = value.take(8)
                    imageKind = ImageKind.EMOJI
                    error = null
                }
            )
            CardEditVoiceSection(
                audioFile = audioFile,
                recording = recording,
                maxSeconds = MAX_RECORD_SECONDS,
                onRecord = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        startRecording()
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                onStop = { stopRecording(save = true) },
                onPreview = { audioFile?.let(vm::previewAudio) },
                onClear = { clearAudio() }
            )
            error?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            BigButton(
                text = if (existing == null) "Adicionar cartão" else "Salvar cartão",
                onClick = {
                    vm.saveCard(
                        existing = existing,
                        label = label,
                        spokenText = spokenText,
                        imageKind = imageKind,
                        emoji = emoji,
                        photoFile = photoFile,
                        audioFile = audioFile
                    ) { onBack() }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !recording
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}
