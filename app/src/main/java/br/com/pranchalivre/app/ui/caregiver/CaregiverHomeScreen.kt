package br.com.pranchalivre.app.ui.caregiver

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import br.com.pranchalivre.app.ui.BigButton
import br.com.pranchalivre.app.ui.ScreenHeader
import br.com.pranchalivre.app.ui.theme.PranchaColors

@Composable
fun CaregiverHomeScreen(
    onCards: () -> Unit,
    onRoutine: () -> Unit,
    onVoice: () -> Unit,
    onSettings: () -> Unit,
    onBackToKid: () -> Unit,
    handleBack: Boolean = true
) {
    if (handleBack) {
        BackHandler(onBack = onBackToKid)
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader(title = "Modo cuidador", onBack = onBackToKid)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Tudo fica neste aparelho. Sem conta, sem anúncio, sem internet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ToolTile(
                    number = "01",
                    title = "Cartões",
                    subtitle = "Adicionar, editar, foto e voz gravada",
                    accent = PranchaColors.Ink,
                    modifier = Modifier.weight(1f),
                    onClick = onCards
                )
                ToolTile(
                    number = "02",
                    title = "Rotina",
                    subtitle = "Passos do dia e ordem",
                    accent = PranchaColors.MarigoldDeep,
                    modifier = Modifier.weight(1f),
                    onClick = onRoutine
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ToolTile(
                    number = "03",
                    title = "Voz e som",
                    subtitle = "Testar voz e falar todas as figuras",
                    accent = PranchaColors.Clay,
                    modifier = Modifier.weight(1f),
                    onClick = onVoice
                )
                ToolTile(
                    number = "04",
                    title = "Backup",
                    subtitle = "Tela, PIN, .prancha.zip e PDF",
                    accent = PranchaColors.Sage,
                    modifier = Modifier.weight(1f),
                    onClick = onSettings
                )
            }
        }
        BigButton(
            text = "Voltar ao modo criança",
            onClick = onBackToKid,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ToolTile(
    number: String,
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(164.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .height(4.dp)
                    .background(color = accent, shape = RoundedCornerShape(2.dp))
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = number,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
