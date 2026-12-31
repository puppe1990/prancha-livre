package br.com.pranchalivre.app.ui.caregiver

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.com.pranchalivre.app.AppContainer
import br.com.pranchalivre.app.ui.pranchaViewModel
import kotlinx.coroutines.delay

private const val NEW_CARD = "new"
private const val CAREGIVER_MAX_WIDTH_DP = 760

@Composable
fun CaregiverHost(container: AppContainer, onBackToKid: () -> Unit) {
    val vm: CaregiverViewModel =
        pranchaViewModel(key = "caregiver") { CaregiverViewModel(container) }
    val navController = rememberNavController()
    val message by vm.message.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(message) {
        if (message != null) {
            delay(4500)
            vm.clearMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Box(
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(modifier = Modifier.widthIn(max = CAREGIVER_MAX_WIDTH_DP.dp).fillMaxSize()) {
                NavHost(navController = navController, startDestination = "home") {
                    composable("home") {
                        CaregiverHomeScreen(
                            onCards = { navController.navigate("cards") },
                            onRoutine = { navController.navigate("routine") },
                            onVoice = { navController.navigate("voice") },
                            onSettings = { navController.navigate("settings") },
                            onBackToKid = onBackToKid
                        )
                    }
                    composable("cards") {
                        CardsScreen(
                            vm = vm,
                            onBack = { navController.popBackStack() },
                            onEdit = { cardId ->
                                navController.navigate("card/${cardId ?: NEW_CARD}")
                            }
                        )
                    }
                    composable("card/{cardId}") { entry ->
                        val cardId = entry.arguments?.getString("cardId")?.takeIf { it != NEW_CARD }
                        CardEditScreen(
                            vm = vm,
                            assets = container.assets,
                            cardId = cardId,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("routine") {
                        RoutineEditScreen(
                            vm = vm,
                            assets = container.assets,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("voice") {
                        VoiceScreen(vm = vm, onBack = { navController.popBackStack() })
                    }
                    composable("settings") {
                        SettingsScreen(
                            vm = vm,
                            resolver = context.contentResolver,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                val currentMessage = message
                if (currentMessage != null) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                            .clickable { vm.clearMessage() },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.inverseSurface,
                        shadowElevation = 6.dp
                    ) {
                        Text(
                            text = currentMessage,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            color = MaterialTheme.colorScheme.inverseOnSurface,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}
