package br.com.pranchalivre.app.ui.caregiver

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.pranchalivre.app.ui.BigButton
import br.com.pranchalivre.app.ui.ScreenHeader

@Composable
fun CaregiverHomeScreen(
    onCards: () -> Unit,
    onRoutine: () -> Unit,
    onVoice: () -> Unit,
    onSettings: () -> Unit,
    onBackToKid: () -> Unit,
    handleBack: Boolean = true,
) {
    if (handleBack) {
        BackHandler(onBack = onBackToKid)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = "Modo cuidador", onBack = onBackToKid)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Tudo fica neste aparelho. Sem conta, sem anúncio, sem internet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            MenuItem(
                title = "Cartões",
                subtitle = "Adicionar, editar, foto, emoji e voz gravada",
                onClick = onCards,
            )
            MenuItem(
                title = "Rotina",
                subtitle = "Passos do dia, ordem e reset",
                onClick = onRoutine,
            )
            MenuItem(
                title = "Voz e som",
                subtitle = "Testar voz, falar todas as figuras, volume",
                onClick = onVoice,
            )
            MenuItem(
                title = "Tela, backup e mais",
                subtitle = "Colunas, PIN, exportar/importar .prancha.zip, PDF",
                onClick = onSettings,
            )
            Spacer(Modifier.height(16.dp))
            BigButton(
                text = "Voltar ao modo criança",
                onClick = onBackToKid,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MenuItem(title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text("›", fontSize = 28.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
