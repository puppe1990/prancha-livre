package br.com.pranchalivre.app.ui.caregiver

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.domain.Card
import br.com.pranchalivre.app.domain.ImageKind
import br.com.pranchalivre.app.speech.ClipRecorder
import br.com.pranchalivre.app.ui.AssetImage
import br.com.pranchalivre.app.ui.BigButton
import br.com.pranchalivre.app.ui.ScreenHeader
import br.com.pranchalivre.app.ui.SectionCard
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
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(title = "Editar cartão", onBack = onBack)
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("Cartão não encontrado.")
            }
        }
        return
    }
    key(cardId ?: "new") {
        CardEditForm(vm = vm, assets = assets, existing = existing, onBack = onBack)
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
    var captureFile by remember { mutableStateOf<java.io.File?>(null) }

    fun stopRecording(save: Boolean) {
        val active = recorder ?: return
        recorder = null
        recording = false
        if (save) {
            val file = active.stop()
            if (file !=
                null
            ) {
                audioFile = file.name
            } else {
                error = "Gravação muito curta. Tente de novo."
            }
        } else {
            active.cancel()
        }
    }

    fun startRecording() {
        val file = assets.newAudioFile()
        val active = ClipRecorder(context)
        if (active.start(file)) {
            recorder = active
            recording = true
            error = null
        } else {
            file.delete()
            error = "Não foi possível gravar o áudio."
        }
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
            if (success && file != null && file.exists()) {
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
            } else {
                file?.delete()
            }
        }

    fun launchCamera() {
        runCatching {
            val file = assets.newPhotoCaptureFile()
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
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
            title = if (existing ==
                null
            ) {
                "Novo cartão"
            } else {
                "Editar cartão"
            },
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AssetImage(
                        imageKind = imageKind,
                        emoji = emoji.ifBlank { null },
                        photoFile = photoFile,
                        assets = assets,
                        modifier = Modifier.size(76.dp),
                        emojiSize = 48
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Prévia", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = label.ifBlank { "Palavra do cartão" },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (audioFile !=
                                null
                            ) {
                                "Com voz gravada"
                            } else {
                                "Voz do aparelho (TTS)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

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

            SectionCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Imagem",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { galleryPicker() },
                            modifier = Modifier.weight(1f),
                            enabled = !recording
                        ) {
                            Text("Escolher foto")
                        }
                        OutlinedButton(
                            onClick = { launchCamera() },
                            modifier = Modifier.weight(1f),
                            enabled = !recording
                        ) {
                            Text("Tirar foto")
                        }
                    }
                    OutlinedTextField(
                        value = emoji,
                        onValueChange = { value ->
                            emoji = value.take(8)
                            imageKind = ImageKind.EMOJI
                            error = null
                        },
                        label = { Text("Ou use um emoji (ex.: 💧)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = if (imageKind == ImageKind.PHOTO &&
                            photoFile != null
                        ) {
                            "Usando foto."
                        } else {
                            "Usando emoji."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            SectionCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Voz",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (audioFile ==
                            null
                        ) {
                            "Usando a voz do aparelho (TTS)."
                        } else {
                            "Voz gravada neste cartão (até ${MAX_RECORD_SECONDS}s)."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (recording) {
                        Button(
                            onClick = { stopRecording(save = true) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Parar gravação")
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                if (ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) ==
                                    PackageManager.PERMISSION_GRANTED
                                ) {
                                    startRecording()
                                } else {
                                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Gravar voz")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { audioFile?.let(vm::previewAudio) },
                            enabled = audioFile != null && !recording,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Ouvir voz")
                        }
                        OutlinedButton(
                            onClick = { clearAudio() },
                            enabled = audioFile != null && !recording,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Apagar voz")
                        }
                    }
                }
            }

            error?.let { message ->
                Text(
                    message,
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
            Spacer(Modifier.padding(bottom = 8.dp))
        }
    }
}
