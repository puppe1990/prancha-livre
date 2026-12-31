package br.com.pranchalivre.app.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.pranchalivre.app.ui.BigButton
import br.com.pranchalivre.app.ui.Pictogram
import br.com.pranchalivre.app.ui.theme.PranchaColors

@Composable
internal fun WelcomeStep(onNext: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        WelcomeMotifTile("💧")
        WelcomeMotifTile("📄")
        WelcomeMotifTile("🏠")
    }
    Spacer(Modifier.height(24.dp))
    Text(
        text = "Prancha Livre",
        style = MaterialTheme.typography.displayLarge,
        color = MaterialTheme.colorScheme.onBackground
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "Prancha que fala e rotina visual para o dia a dia.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(28.dp))
    FeatureRow("Funciona sem internet", "Modo avião, consultório, carro.")
    FeatureRow("Sem anúncios, sem conta", "Nada de login, coleta ou propaganda.")
    FeatureRow("Seus cartões, fotos, voz e rotina", "Ficam neste aparelho; exporte quando quiser.")
    FeatureRow("Modo criança com PIN", "A saída fica trancada atrás de um PIN de 4 dígitos.")
    Spacer(Modifier.height(28.dp))
    BigButton("Começar", onClick = onNext, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(16.dp))
}

@Composable
internal fun WelcomeMotifTile(emoji: String) {
    Surface(
        modifier = Modifier.size(68.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Pictogram(emoji = emoji, modifier = Modifier.size(44.dp))
        }
    }
}

@Composable
internal fun FeatureRow(title: String, detail: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .size(8.dp)
                .background(color = PranchaColors.Marigold, shape = RoundedCornerShape(50))
        )
        Spacer(Modifier.size(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
