package br.com.pranchalivre.app.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.pranchalivre.app.ui.BigButton
import br.com.pranchalivre.app.ui.SectionCard

@Composable
internal fun ContentStep(
    selectedSeed: Boolean,
    selectedRoutine: Boolean,
    onSeed: (Boolean) -> Unit,
    onRoutine: (Boolean) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    Text(
        text = "O que começar",
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "Você pode editar tudo depois no modo cuidador.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(20.dp))

    ChoiceCard(
        selected = selectedSeed,
        title = "Vocabulário do dia a dia",
        subtitle = "29 cartões prontos: xixi, água, comer, folha, YouTube, casa…",
        onClick = { onSeed(true) }
    )
    Spacer(Modifier.height(10.dp))
    ChoiceCard(
        selected = !selectedSeed,
        title = "Começar vazio",
        subtitle = "Eu mesmo monto os cartões no modo cuidador",
        onClick = { onSeed(false) }
    )
    Spacer(Modifier.height(16.dp))
    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Incluir rotina de exemplo",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "6 passos editáveis: Chegar, Comer, Folhas, Banho, McDonald's, Voltar para casa.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.size(12.dp))
            Switch(checked = selectedRoutine, onCheckedChange = onRoutine)
        }
    }

    Spacer(Modifier.height(24.dp))
    BigButton("Continuar", onClick = onContinue, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(4.dp))
    TextButton(onClick = onBack) {
        Text("Voltar", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ChoiceCard(selected: Boolean, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = if (selected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Spacer(Modifier.size(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
