package br.com.pranchalivre.app.ui.kid

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.pranchalivre.app.AppContainer
import br.com.pranchalivre.app.data.settings.AppSettings
import br.com.pranchalivre.app.platform.ChildMode
import br.com.pranchalivre.app.speech.VoiceState
import br.com.pranchalivre.app.ui.pranchaViewModel
import br.com.pranchalivre.app.ui.routine.RoutineScreen
import br.com.pranchalivre.app.ui.theme.PranchaColors
import kotlinx.coroutines.withTimeoutOrNull

private const val HOLD_TO_UNLOCK_MS = 1_500L

internal enum class KidTab { FALAR, ROTINA }

@Composable
fun KidShell(container: AppContainer, activity: ComponentActivity, settings: AppSettings, onUnlocked: () -> Unit) {
    val vm: KidViewModel = pranchaViewModel(key = "kid-shell") {
        KidViewModel(
            repository = container.repository,
            speaker = container.speaker,
            assets = container.assets,
            settings = container.settings
        )
    }
    val cards by vm.cards.collectAsStateWithLifecycle()
    val steps by vm.steps.collectAsStateWithLifecycle()
    val routineState by vm.routineState.collectAsStateWithLifecycle()
    val voiceState by vm.voiceState.collectAsStateWithLifecycle()
    val speakingCardId by vm.speakingCardId.collectAsStateWithLifecycle()
    val lastSpoken by vm.lastSpoken.collectAsStateWithLifecycle()

    var tab by rememberSaveable { mutableStateOf(KidTab.FALAR) }
    var showPin by remember { mutableStateOf(false) }
    var volumeMuted by remember { mutableStateOf(container.volumeProbe.isMuted()) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        vm.refreshToday()
        volumeMuted = container.volumeProbe.isMuted()
    }

    DisposableEffect(Unit) {
        ChildMode.applyImmersive(activity)
        ChildMode.setKeepScreenOn(activity.window, settings.keepScreenOn)
        if (settings.lockTaskEnabled) ChildMode.startPinned(activity)
        onDispose {
            ChildMode.setKeepScreenOn(activity.window, false)
            ChildMode.clearImmersive(activity)
        }
    }

    val voiceBroken = voiceState == VoiceState.LANGUAGE_MISSING ||
        voiceState == VoiceState.ENGINE_MISSING ||
        voiceState == VoiceState.ERROR
    val showSoundWarning = volumeMuted || voiceBroken

    Surface(modifier = Modifier.fillMaxSize(), color = PranchaColors.Ink) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            val expanded = maxWidth >= 720.dp && maxWidth > maxHeight
            if (expanded) {
                DexKidLayout(
                    cards = cards,
                    speakingCardId = speakingCardId,
                    columnsOverride = settings.gridColumns,
                    assets = container.assets,
                    lastSpoken = lastSpoken,
                    showSoundWarning = showSoundWarning,
                    steps = steps,
                    routineState = routineState,
                    onCardTap = vm::speak,
                    onStepTap = vm::speakStep,
                    onAdvance = vm::advanceRoutine,
                    onReset = vm::resetRoutine,
                    onHoldLock = { showPin = true }
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp)
                ) {
                    KidTopBar(
                        tab = tab,
                        onSelect = { tab = it },
                        onHoldLock = { showPin = true }
                    )

                    if (showSoundWarning) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = PranchaColors.InkRaised
                        ) {
                            Text(
                                text = "Peça ajuda a um adulto: som desligado",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = PranchaColors.Marigold
                            )
                        }
                    }

                    if (lastSpoken.isNotBlank()) {
                        Text(
                            text = lastSpoken,
                            modifier = Modifier.fillMaxWidth().padding(
                                horizontal = 4.dp,
                                vertical = 2.dp
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = PranchaColors.Cream.copy(alpha = 0.55f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (tab) {
                            KidTab.FALAR -> KidBoard(
                                cards = cards,
                                speakingCardId = speakingCardId,
                                columnsOverride = settings.gridColumns,
                                assets = container.assets,
                                onTap = vm::speak
                            )
                            KidTab.ROTINA -> RoutineScreen(
                                steps = steps,
                                state = routineState,
                                assets = container.assets,
                                onStepTap = vm::speakStep,
                                onAdvance = vm::advanceRoutine,
                                onReset = vm::resetRoutine
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPin) {
        PinGateDialog(
            settings = settings,
            onCancel = { showPin = false },
            onUnlocked = {
                showPin = false
                ChildMode.stopPinned(activity)
                onUnlocked()
            }
        )
    }
}

@Composable
internal fun KidTopBar(tab: KidTab, onSelect: (KidTab) -> Unit, onHoldLock: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        KidTabItem(
            title = "Falar",
            selected = tab == KidTab.FALAR,
            modifier = Modifier.weight(1f),
            onClick = { onSelect(KidTab.FALAR) }
        )
        KidTabItem(
            title = "Rotina",
            selected = tab == KidTab.ROTINA,
            modifier = Modifier.weight(1f),
            onClick = { onSelect(KidTab.ROTINA) }
        )
        HoldLockTarget(onHoldLock = onHoldLock)
    }
}

@Composable
internal fun HoldLockTarget(onHoldLock: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(48.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var liftedEarly = false
                    val finished = withTimeoutOrNull(HOLD_TO_UNLOCK_MS) {
                        liftedEarly = waitForUpOrCancellation() != null
                    }
                    if (finished == null && !liftedEarly) onHoldLock()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "Abrir modo cuidador",
            tint = PranchaColors.Cream.copy(alpha = 0.34f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun KidTabItem(title: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier.fillMaxHeight().clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                color = if (selected) {
                    PranchaColors.Cream
                } else {
                    PranchaColors.Cream.copy(
                        alpha = 0.52f
                    )
                },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .height(3.dp)
                    .background(
                        color = if (selected) PranchaColors.Marigold else Color.Transparent,
                        shape = RoundedCornerShape(2.dp)
                    )
            )
        }
    }
}
