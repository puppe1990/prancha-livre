# Prancha Livre — regras para agentes

App Android nativo (Kotlin + Jetpack Compose, minSdk 26) de CAA offline: prancha que fala + rotina visual. Sem conta, sem anúncio, sem coleta, sem `INTERNET`; só `RECORD_AUDIO` (pedida ao gravar voz).

## Comandos

- Gate completo: `./gradlew ktlintCheck lintDebug testDebugUnitTest assembleDebug assembleDebugAndroidTest`
- Formatar Kotlin: `./gradlew ktlintFormat`
- Testes JVM: `./gradlew testDebugUnitTest`
- Instrumentados: `./gradlew connectedDebugAndroidTest` (precisa de aparelho/emulador)
- Local: `JAVA_HOME=/opt/homebrew/opt/openjdk@17`; SDK em `local.properties` (`sdk.dir=/opt/homebrew/share/android-commandlinetools`) ou `ANDROID_HOME`; `adb install -r app/build/outputs/apk/debug/app-debug.apk`
- Pre-commit: `.githooks/pre-commit` (`git config core.hooksPath .githooks`); CI em `.github/workflows/ci.yml`

## Mapa

- `domain/` — modelos, `RoutineProgress`, `PinLock`, `SpeechTarget`, `SeedContent`; puro e testado em JVM
- `data/db` — Room; `data/settings` — DataStore; `data/assets` — imagens/áudios privados; `data/backup` — `.prancha.zip`, PDF, `PranchaBackupService`; `data/PranchaRepository`
- `speech/` — `Speaker` (TTS/clipes); `platform/` — `ChildMode`, `MediaVolumeProbe`, `TtsSettings`
- `ui/kid` — Falar + `DexKidLayout`/`RoutineSidePanel` (tela cheia DeX); `ui/routine` — rotina; `ui/caregiver` — modo cuidador; `ui/onboarding` — passos em arquivos separados; `ui/theme`
- `ui/*.kt` — componentes compartilhados: `Pictograms`, `SoundVisuals`, `Buttons`, `ScreenChrome`, `ViewModelFactory`
- Spec: `docs/superpowers/specs/2026-12-31-prancha-livre-design.md`; plano: `docs/superpowers/plans/2026-12-31-prancha-livre-v1.md`

## Regras

- Arquivos < 500 linhas (alvo 200–300); uma responsabilidade por arquivo; funções curtas, early return, no máximo 2 níveis de aninhamento.
- Nomes específicos e greppáveis; evitar genéricos (`data`, `handler`, `Manager`, `Service`, `util`, `helper`) como nome principal.
- Tipos explícitos em APIs públicas; erros incluem o valor recebido e o formato esperado.
- Comentários só de WHY/proveniência. Não remover comentários de intenção ao refatorar.
- Strings de UI em pt-BR; código/identificadores em inglês. Sem exclamação em texto de interface.
- Produto: nada de paywall em figura existente, offline é a regra, zero SDK de anúncio/rastreio/conta.
- Testes: comportamento novo → teste; lógica pura e backup → JVM; UI crítica → Compose instrumentado. Um comando documentado no README.
- Preview de tela: `@Preview(name, group = "readme")` em `ui/preview/PreviewScreens.kt` (ou no arquivo do passo de onboarding); renderize com `android preview render`.
- Não versionar `local.properties`, `build/`, `.gradle/`, APK/keystore, nem segredos. Pictogramas OpenMoji (CC BY-SA 4.0) e fontes OFL estão em `licenses/`.
- Não inventar retry, circuit breaker, rate limit ou fallback sem regra explícita.
