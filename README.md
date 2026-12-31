# Prancha Livre

<img src="docs/screenshots/icon.png" width="112" alt="Ícone do Prancha Livre: cartão marigold com barras de som sobre cartões creme">

App Android nativo de **comunicação alternativa (CAA) offline** para crianças autistas e não verbais: **prancha que fala + rotina visual**.

- **Offline de verdade:** o app não declara a permissão `INTERNET`.
- **Sem conta, sem anúncio, sem coleta** e sem SDK de rastreio.
- **Modo criança:** tela cheia, sem menus, saída só com PIN (e screen pinning opcional).
- **Voz:** TTS local em pt-BR e gravação da própria voz por cartão.
- **Nada some:** cartões, fotos, voz e rotina são do usuário; exportar/importar em `.prancha.zip` e imprimir em PDF.
- **Nativo:** Kotlin + Jetpack Compose, Room, DataStore; minSdk 26 (Android 8).

## O que tem no v1

- **Falar:** grade responsiva de cartões com pictograma (OpenMoji nos 29 cartões seed) ou foto própria; toque fala o cartão e interrompe o anterior; funciona em tela dividida.
- **Rotina:** passos do dia com "Agora" em destaque, botão "Feito ✓", tela "Fim" e reset automático em dia novo.
- **Tela cheia / DeX:** em telas largas (DeX, tablet deitado ou monitor), vira duas colunas — grade **Falar** à esquerda e painel **Rotina** sempre visível à direita; em janela estreita volta às abas do celular.
- **Modo cuidador (PIN):** CRUD de cartões (foto da câmera/galeria, pictograma ou emoji, voz gravada até 5 s), edição da rotina (inclusive "puxar cartão"), teste de voz, "falar todas as figuras", volume, colunas, trava de tela, troca de PIN.
- **Backup:** exportar/importar `.prancha.zip` (manifest versionado + imagens + áudios; import com prévia e backup automático do estado atual) e salvar PDF da prancha em A4.
- **Privacidade:** dados e arquivos ficam em armazenamento privado do app; sem backup automático na nuvem; a única permissão é `RECORD_AUDIO`, pedida só ao gravar voz.

Fora do v1: treino PECS gamificado, conta/sync/QR, timer visual por passo, relatórios, múltiplos perfis, iOS e publicação na Play Store.

## Prints

| Falar | Rotina | Modo cuidador | Onboarding |
| --- | --- | --- | --- |
| <img src="docs/screenshots/falar.png" width="230" alt="Tela Falar: grade de cartões com destaque em água"> | <img src="docs/screenshots/rotina.png" width="230" alt="Tela Rotina: Chegar e Comer feitos, Folhas em destaque"> | <img src="docs/screenshots/modo-cuidador.png" width="230" alt="Modo cuidador"> | <img src="docs/screenshots/onboarding-voz.png" width="230" alt="Onboarding: teste de voz"> |

Prints gerados dos próprios componentes Compose com `android preview render` (sem mockup). Direção visual: papel quente, tinta profunda e um cartão marigold que "fala" — pictogramas OpenMoji, Atkinson Hyperlegible na interface e Fraunces nos títulos.

### Modo DeX / tela cheia

<img src="docs/screenshots/dex.png" width="860" alt="Modo DeX em tela cheia: grade Falar à esquerda e painel Rotina à direita">

Com `largura ≥ 720 dp` em paisagem, o app troca as abas por duas colunas: a grade **Falar** (5 a 7 colunas, cartões maiores) fica à esquerda e a **Rotina** inteira fica sempre visível à direita, com passo atual, próximos e `Feito ✓`. No DeX em janela estreita, vale o layout de celular. O modo cuidador (760 dp) e o onboarding (560 dp) ficam em coluna centralizada.

## Como usar

1. Instale o APK no aparelho Android 8+.
2. No primeiro uso, faça o **teste de voz**, escolha começar com o vocabulário de 29 cartões (ou vazio), rotina de exemplo e crie um **PIN de 4 dígitos**.
3. No modo criança, toque nos cartões para falar e use **Falar | Rotina** no topo.
4. Para sair do modo criança, **segure o cadeado por 1,5 s** e digite o PIN.
5. No modo cuidador, edite cartões/rotina, grave vozes, teste todas as figuras e exporte seu backup.

## Como compilar

Requisitos: JDK 17, Android SDK com `platforms;android-36` e `build-tools;36.0.0`.

```bash
export JAVA_HOME=/caminho/para/jdk17
export ANDROID_HOME=/caminho/para/android-sdk
# ou crie local.properties com: sdk.dir=/caminho/para/android-sdk

./gradlew testDebugUnitTest assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

APK de debug: `app/build/outputs/apk/debug/app-debug.apk`.

## Testes, CI e pre-commit

```bash
./gradlew ktlintCheck lintDebug testDebugUnitTest assembleDebug   # gate completo
./gradlew ktlintFormat                                           # formata Kotlin
./gradlew connectedDebugAndroidTest                              # instrumentados (aparelho/emulador)
```

- **JVM (35 testes):** rotina (avanço, fim, reset por dia, índice inválido), PIN (PBKDF2, salt, formato), fala (clipe > texto > rótulo), seed (29 cartões, 6 passos), manifest do backup (round-trip, versão, referências, assets) e segurança do zip (zip-slip, lista branca, limites).
- **Instrumentados:** grade Falar (toque chama o cartão), rotina até "Fim" e reset, PIN correto/errado.
- **Formatação:** ktlint 1.8 via `org.jlleitschuh.gradle.ktlint`, estilo `android_studio` no `.editorconfig`, `max_line_length = 120`.
- **Pre-commit:** `.githooks/pre-commit` roda `ktlintCheck`, `lintDebug` e `testDebugUnitTest`. Ative no clone com `git config core.hooksPath .githooks`.
- **CI:** `.github/workflows/ci.yml` (push/PR em `main`): Java 17, Android SDK 36, `ktlintCheck`, `lintDebug`, `testDebugUnitTest`, `assembleDebug` e `assembleDebugAndroidTest`; sobe o APK de debug como artefato.

## Arquitetura

```
app/src/main/java/br/com/pranchalivre/app/
  data/db/          Room: boards, cards, routines, routine_steps + DAOs
  data/settings/    DataStore: PIN, board/rotina ativa, progresso, ajustes
  data/assets/      Imagens (WebP ≤ 768 px) e áudios (AAC ≤ 5 s) privados
  data/backup/      Codec do manifest, zip seguro, PDF (BoardPdfWriter)
  data/PranchaRepository.kt
  domain/           Modelos, RoutineProgress, PinLock, SpeechTarget, SeedContent
  speech/           Speaker, AndroidSpeaker (TTS + clipe), ClipRecorder
  platform/         ChildMode (imersivo, keep screen on, screen pinning), volume
  ui/               Onboarding, Falar, Rotina, Modo cuidador, tema
```

- DI manual via `AppContainer`; ViewModels expõem `StateFlow`.
- O app **não pede `INTERNET`**. O manifesto pede apenas `RECORD_AUDIO` (além da permissão interna do AndroidX para receivers não exportados).
- `AndroidSpeaker` inicializa `TextToSpeech` em pt-BR, usa `AudioAttributes` de acessibilidade, foco com ducking (`AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`), debounce de 400 ms e fallback para TTS se o clipe falhar.
- Backup `.prancha.zip`: `manifest.json` com `schemaVersion: 1` + `images/` + `audio/`; importação valida tudo em diretório temporário, faz backup do estado atual (guarda os 3 últimos), copia assets com nomes novos e substitui o banco em transação.

## Limitações conhecidas do v1

- Uma prancha e uma rotina por aparelho; compartilhamento por QR/sync fica para depois (o export já está pronto).
- Timer visual por passo e relatórios ficam para o v1.1.
- Só pt-BR; sem iOS.
- Screen pinning depende do fabricante; se falhar, o app segue em tela cheia com a trava interna por PIN.
- PIN esquecido só recupera limpando os dados do app (o export é o backup).

## Documentos

- Spec: [`docs/superpowers/specs/2026-12-31-prancha-livre-design.md`](docs/superpowers/specs/2026-12-31-prancha-livre-design.md)
- Plano: [`docs/superpowers/plans/2026-12-31-prancha-livre-v1.md`](docs/superpowers/plans/2026-12-31-prancha-livre-v1.md)

## Créditos e licenças

- **Pictogramas dos cartões seed:** [OpenMoji](https://openmoji.org/) — CC BY-SA 4.0 (`hfg-gmuend/openmoji`), em `app/src/main/res/drawable-nodpi/om_*.png`; licença em [`licenses/OpenMoji-CC-BY-SA-4.0.txt`](licenses/OpenMoji-CC-BY-SA-4.0.txt). O código do app não é derivado dos pictogramas.
- **Fontes:** [Atkinson Hyperlegible](https://fonts.google.com/specimen/Atkinson+Hyperlegible) (Braille Institute of America) e [Fraunces](https://fonts.google.com/specimen/Fraunces) (The Fraunces Project Authors) — SIL Open Font License 1.1 ([`licenses/OFL-AtkinsonHyperlegible.txt`](licenses/OFL-AtkinsonHyperlegible.txt), [`licenses/OFL-Fraunces.txt`](licenses/OFL-Fraunces.txt)). A Fraunces foi instanciada estática (opsz 72, wght 600) a partir da variável do Google Fonts.
- **Direção visual:** método [unslop](https://x.com/heydamir) de Damir Sokolovsky (CC BY 4.0).
