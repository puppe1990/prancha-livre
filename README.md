# Prancha Livre

App Android nativo de **comunicação alternativa (CAA) offline** para crianças autistas e não verbais: prancha que fala + rotina visual.

- **Offline de verdade:** o app não declara a permissão `INTERNET`.
- **Sem conta, sem anúncio, sem coleta** e sem SDK de rastreio.
- **Modo criança:** tela cheia, sem menus, saída só com PIN.
- **Voz:** TTS local em pt-BR e gravação da própria voz por cartão.
- **Nada some:** cartões, fotos, voz e rotina são do usuário; exportar/importar em `.prancha.zip` e imprimir em PDF.

## Status

Design aprovado em `docs/superpowers/specs/2026-12-31-prancha-livre-design.md`. Implementação em andamento.

## Requisitos para compilar

- JDK 17
- Android SDK com `platforms;android-36` e `build-tools;36.0.0`
- Android SDK em `ANDROID_HOME` ou `local.properties` (`sdk.dir=...`)

```bash
export JAVA_HOME=/caminho/para/jdk17
export ANDROID_HOME=/caminho/para/android-sdk
./gradlew test lint assembleDebug
```

APK de debug: `app/build/outputs/apk/debug/app-debug.apk`.

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Testes

```bash
./gradlew test                      # testes JVM
./gradlew connectedDebugAndroidTest # testes instrumentados (precisa de aparelho/emulador)
```

## Estrutura

- `app/` — aplicativo Android (Kotlin + Jetpack Compose)
- `docs/superpowers/specs/` — design do v1
- `docs/superpowers/plans/` — plano de implementação

## Escopo do v1

Prancha que fala + rotina visual, modo cuidador com PIN, voz TTS + gravada, exportar/importar `.prancha.zip` e PDF. Fora do v1: treino PECS gamificado, conta/sync/QR, timer por passo, relatórios, iOS e publicação na Play Store.
