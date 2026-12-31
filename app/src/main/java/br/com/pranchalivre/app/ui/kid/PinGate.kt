package br.com.pranchalivre.app.ui.kid

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import br.com.pranchalivre.app.data.settings.AppSettings
import br.com.pranchalivre.app.domain.PinLock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun PinGateDialog(settings: AppSettings, onCancel: () -> Unit, onUnlocked: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var attempts by remember { mutableIntStateOf(0) }
    var cooldownUntil by remember { mutableLongStateOf(0L) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(cooldownUntil) {
        while (System.currentTimeMillis() < cooldownUntil) {
            delay(200)
            now = System.currentTimeMillis()
        }
        now = System.currentTimeMillis()
    }
    val locked = now < cooldownUntil
    val remainingSeconds = ((cooldownUntil - now + 999) / 1000).coerceAtLeast(0)

    LaunchedEffect(pin) {
        if (pin.length != 4) return@LaunchedEffect
        val stored = settings.pin
        if (stored == null) {
            error = "PIN não configurado"
            pin = ""
            return@LaunchedEffect
        }
        if (locked) {
            pin = ""
            return@LaunchedEffect
        }
        val ok = withContext(Dispatchers.Default) { PinLock.verify(pin, stored) }
        pin = ""
        if (ok) {
            onUnlocked()
        } else {
            attempts += 1
            if (attempts >= MAX_ATTEMPTS) {
                attempts = 0
                cooldownUntil = System.currentTimeMillis() + COOLDOWN_MS
                now = System.currentTimeMillis()
                error = "Muitas tentativas. Espere 5 segundos."
            } else {
                error = "PIN incorreto. Tente de novo."
            }
        }
    }

    Dialog(onDismissRequest = onCancel) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Modo cuidador",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text("Digite o PIN de 4 dígitos", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(4) { index ->
                        Box(
                            modifier = Modifier.size(44.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (index < pin.length) "●" else "",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
                error?.let { message ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (locked) "$message (${remainingSeconds}s)" else message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(Modifier.height(12.dp))
                KeypadRow(listOf("1", "2", "3"), locked) { digit -> pin = (pin + digit).take(4) }
                KeypadRow(listOf("4", "5", "6"), locked) { digit -> pin = (pin + digit).take(4) }
                KeypadRow(listOf("7", "8", "9"), locked) { digit -> pin = (pin + digit).take(4) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { pin = pin.dropLast(1) },
                        enabled = pin.isNotEmpty(),
                        modifier = Modifier.weight(1f).height(60.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("⌫", fontSize = 22.sp)
                    }
                    OutlinedButton(
                        onClick = { if (!locked) pin = (pin + "0").take(4) },
                        enabled = !locked,
                        modifier = Modifier.weight(1f).height(60.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("0", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onCancel) {
                    Text("Cancelar")
                }
            }
        }
    }
}

@Composable
private fun KeypadRow(digits: List<String>, locked: Boolean, onDigit: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        digits.forEach { digit ->
            OutlinedButton(
                onClick = { onDigit(digit) },
                enabled = !locked,
                modifier = Modifier.weight(1f).height(60.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(digit, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private const val MAX_ATTEMPTS = 3
private const val COOLDOWN_MS = 5_000L
