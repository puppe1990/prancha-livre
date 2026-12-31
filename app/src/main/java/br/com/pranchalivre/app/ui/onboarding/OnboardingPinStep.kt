package br.com.pranchalivre.app.ui.onboarding

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import br.com.pranchalivre.app.ui.BigButton

@Composable
internal fun PinStep(
    finishing: Boolean,
    onBack: () -> Unit,
    onFinish: (pin: String, onError: (String) -> Unit) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Text(
        text = "PIN do cuidador",
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "Para sair do modo criança e mexer nos cartões, o adulto digita este PIN de 4 dígitos. " +
            "Guarde bem: se esquecer, só recupera limpando os dados do app.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(20.dp))
    OutlinedTextField(
        value = pin,
        onValueChange = { value ->
            pin = value.filter(Char::isDigit).take(4)
            error = null
        },
        label = { Text("PIN de 4 dígitos") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = confirm,
        onValueChange = { value ->
            confirm = value.filter(Char::isDigit).take(4)
            error = null
        },
        label = { Text("Repita o PIN") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    )
    error?.let { message ->
        Spacer(Modifier.height(8.dp))
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium
        )
    }
    Spacer(Modifier.height(24.dp))
    BigButton(
        text = if (finishing) "Preparando…" else "Pronto, abrir o app",
        onClick = {
            error = when {
                pin.length != 4 -> "O PIN precisa ter exatamente 4 dígitos."
                pin != confirm -> "Os dois PINs não são iguais."
                else -> null
            }
            if (error == null) {
                onFinish(pin, { message -> error = message })
            }
        },
        modifier = Modifier.fillMaxWidth(),
        enabled = !finishing
    )
    Spacer(Modifier.height(4.dp))
    TextButton(onClick = onBack, enabled = !finishing) {
        Text("Voltar", style = MaterialTheme.typography.bodyMedium)
    }
}
