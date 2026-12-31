package br.com.pranchalivre.app.ui.caregiver

import android.content.ContentResolver
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.pranchalivre.app.data.backup.PranchaArchive
import br.com.pranchalivre.app.data.backup.PranchaArchiveCodec
import br.com.pranchalivre.app.ui.BigButton
import br.com.pranchalivre.app.ui.ConfirmDialog
import br.com.pranchalivre.app.ui.ScreenHeader
import br.com.pranchalivre.app.ui.SectionCard
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class PendingImport(val bytes: ByteArray, val preview: PranchaArchive.ImportPreview)

@Composable
fun SettingsScreen(vm: CaregiverViewModel, resolver: ContentResolver, onBack: () -> Unit) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var pendingImport by remember { mutableStateOf<PendingImport?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) vm.exportTo(uri, resolver)
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val bytes = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                }.getOrNull()
            }
            if (bytes == null) {
                vm.notify("Não foi possível ler o arquivo.")
                return@launch
            }
            vm.previewImport(
                bytes = bytes,
                onResult = { preview -> pendingImport = PendingImport(bytes, preview) },
                onError = { vm.notify("Arquivo inválido: $it") }
            )
        }
    }
    val pdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) vm.savePdf(uri, resolver)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = "Tela, backup e mais", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Tela e trava",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Colunas dos cartões", style = MaterialTheme.typography.bodyLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            0 to "Auto",
                            3 to "3",
                            4 to "4",
                            5 to "5",
                            6 to "6"
                        ).forEach { (value, label) ->
                            if (settings.gridColumns == value) {
                                Button(onClick = { vm.setGridColumns(value) }) { Text(label) }
                            } else {
                                OutlinedButton(onClick = {
                                    vm.setGridColumns(value)
                                }) { Text(label) }
                            }
                        }
                    }
                    SwitchRow(
                        title = "Manter tela acesa",
                        subtitle = "No modo criança",
                        checked = settings.keepScreenOn,
                        onCheckedChange = vm::setKeepScreenOn
                    )
                    SwitchRow(
                        title = "Travar na tela (pinning)",
                        subtitle = "Pede PIN para sair; o Android pode confirmar uma vez",
                        checked = settings.lockTaskEnabled,
                        onCheckedChange = vm::setLockTaskEnabled
                    )
                }
            }

            SectionCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Trocar PIN",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = {
                            newPin = it.filter(Char::isDigit).take(4)
                            pinError = null
                        },
                        label = { Text("Novo PIN de 4 dígitos") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.NumberPassword
                        ),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = {
                            confirmPin = it.filter(Char::isDigit).take(4)
                            pinError = null
                        },
                        label = { Text("Repita o novo PIN") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.NumberPassword
                        ),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    pinError?.let { message ->
                        Text(
                            message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            pinError = when {
                                newPin.length != 4 -> "O PIN precisa ter exatamente 4 dígitos."
                                newPin != confirmPin -> "Os dois PINs não são iguais."
                                else -> null
                            }
                            if (pinError == null) {
                                vm.changePin(newPin)
                                newPin = ""
                                confirmPin = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Trocar PIN")
                    }
                }
            }

            SectionCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Backup",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Você escolhe onde salvar. Nada vai para a internet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { exportLauncher.launch("prancha-livre-${LocalDate.now()}.zip") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Exportar .prancha.zip")
                    }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("*/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Importar .prancha.zip")
                    }
                    Text(
                        text = "A importação substitui tudo depois de mostrar uma prévia " +
                            "e faz backup automático do estado atual.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = { pdfLauncher.launch("prancha-livre.pdf") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Salvar PDF da prancha")
                    }
                    Text(
                        text = "Folha A4 com até 12 cartões por página para imprimir.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            SectionCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Sobre",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Prancha Livre ${PranchaArchiveCodec.APP_VERSION}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Sem anúncios, sem coleta, sem internet. " +
                            "Seus dados ficam neste aparelho; exporte quando quiser.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Pictogramas OpenMoji (CC BY-SA 4.0) · Fontes " +
                            "Atkinson Hyperlegible e Fraunces (SIL OFL 1.1)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            BigButton(
                text = "Voltar",
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
        }
    }

    val importToConfirm = pendingImport
    if (importToConfirm != null) {
        val preview = importToConfirm.preview
        val summary = "${preview.boards} prancha(s), ${preview.cards} cartão(ões), " +
            "${preview.routines} rotina(s), ${preview.steps} passo(s), " +
            "${preview.photos} foto(s), ${preview.audios} áudio(s)."
        ConfirmDialog(
            title = "Substituir tudo?",
            text = "O backup tem $summary\n\nO estado atual será substituído (um backup automático é feito antes).",
            confirmLabel = "Substituir",
            onConfirm = {
                val bytes = importToConfirm.bytes
                pendingImport = null
                vm.importFrom(bytes) { }
            },
            onDismiss = { pendingImport = null }
        )
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
