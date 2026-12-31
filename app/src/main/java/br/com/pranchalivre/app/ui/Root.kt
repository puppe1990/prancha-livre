package br.com.pranchalivre.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.pranchalivre.app.AppContainer
import br.com.pranchalivre.app.ui.caregiver.CaregiverHost
import br.com.pranchalivre.app.ui.kid.KidShell
import br.com.pranchalivre.app.ui.onboarding.OnboardingScreen

@Composable
fun PranchaApp(container: AppContainer, activity: ComponentActivity) {
    val settings by container.settings.flow.collectAsStateWithLifecycle(initialValue = null)
    val current = settings ?: return
    var caregiverOpen by rememberSaveable { mutableStateOf(false) }

    when {
        !current.onboarded -> OnboardingScreen(container = container)
        caregiverOpen -> CaregiverHost(
            container = container,
            onBackToKid = { caregiverOpen = false },
        )
        else -> KidShell(
            container = container,
            activity = activity,
            settings = current,
            onUnlocked = { caregiverOpen = true },
        )
    }
}
