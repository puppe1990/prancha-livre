# Prancha Livre — Design do v1

**Data:** 2026-12-31
**Status:** design aprovado em conversa; aguardando revisão do spec
**Projeto:** `produtos/prancha-livre` (app Android nativo, offline-first, product-ready)

## Contexto

Apps de comunicação alternativa (CAA) para crianças autistas e não verbais ainda dependem de assinatura cara, internet, anúncios e interfaces poluídas. Um app de CAA precisa funcionar como instrumento: som confiável, offline, toque simples e previsibilidade de rotina. O Prancha Livre nasce como o oposto das feridas conhecidas do setor: paywall retroativo, anúncio em app infantil, dependência de internet, falhas de áudio recorrentes, login obrigatório, recuperação de senha frágil, dados pessoais mal declarados e excesso de botões.

## Objetivo

Dar à criança um app Android nativo, offline, de **prancha que fala + rotina visual**, confiável para uso diário em casa, e já estruturado para depois virar produto para outras famílias — sem conta, sem nuvem, sem anúncio e sem coleta no v1.

### Metas

- Funcionar 100% offline, em modo avião, sem permissão de INTERNET.
- Toque → fala em menos de ~500 ms com TTS já inicializado; som nunca depende de rede.
- Modo criança sem saída acidental (tela cheia, sem menu/CTA, PIN).
- Voz TTS local + gravação de voz própria por cartão (pai/mãe).
- Rotina visual diária com "Agora", avanço e reset automático por dia.
- Exportar/importar `.prancha.zip` versionado e imprimir PDF.
- Base de código e formato de dados prontos para produto (Play, LGPD, evolução sem refatoração).

### Fora do escopo do v1

- Treino PECS em 6 fases ou qualquer gamificação.
- Conta, sincronização, QR de compartilhamento e backend (formato de export já nasce pronto).
- Timer visual por passo (v1.1).
- Relatórios de uso, múltiplos perfis/rotinas, idiomas além de pt-BR, iOS.
- Publicação na Play Store (entra depois de 2–4 semanas de uso real em casa).
- Interpretação clínica: o app **não substitui terapia** e não emite laudo.

## Princípios de produto (invioláveis)

1. **Nada some:** cartão, foto, voz e rotina são do usuário; upgrade ou versão nova nunca bloqueia o que já existe.
2. **Offline é a regra:** o app não declara `INTERNET`; dados e assets vivem no aparelho.
3. **Sem anúncio, sem rastreio, sem conta:** zero SDK de anúncio, rastreio ou conta; zero tela de marketing dentro do app.
4. **Modo criança de verdade:** sem menus, sem CTA, sem botão de sair visível; saída só por gesto escondido + PIN.
5. **Palavra curta por padrão:** toque fala só o cartão; sem prefixo automático ("eu quero").
6. **Voz é o produto:** teste de voz obrigatório, teste de todas as figuras, aviso de volume zero.

## Experiência e telas

### Onboarding (cuidador, primeiro uso)

1. Boas-vindas curta explicando offline/sem anúncio/sem coleta.
2. **Teste de voz:** botão toca uma frase curta em pt-BR. Se o motor/língua faltar, explica e abre as configurações de TTS do Android; não avança sem conseguir falar.
3. Escolha de conteúdo inicial: **"Vocabulário do dia a dia"** com os 29 cartões (seed) ou **"Começar vazio"**.
4. Rotina exemplo opcional: "Rotina do dia" (6 passos).
5. Criar **PIN de 4 dígitos** (digitar duas vezes). Aviso: PIN esquecido só recupera limpando os dados do app.
6. Abre direto na tela **Falar**.

### 1. Falar (tela inicial da criança)

- Grade de cartões grandes: imagem + palavra. Toque fala o cartão e o destaca por ~600 ms.
- Toque novo interrompe a fala anterior e fala o novo.
- Layout responsivo: colunas automáticas por largura (3 no celular em pé, 4–6 em paisagem/tablet; modo cuidador pode fixar 3/4/5/6). Rola verticalmente quando não couber. Funciona em tela dividida com o YouTube (multi-window) e em alturas compactas.
- Barra superior mínima (48 dp): alternador **Falar | Rotina**, texto discreto da última palavra falada e alvo de 32 dp do cadeado. Cadeado só responde a **pressionar 1,5 s** → pede PIN → com PIN correto, sai do modo criança (incluindo `stopLockTask`) → abre o modo cuidador.
- Sem menu, sem botão voltar, sem bottom nav.

### 2. Rotina

- Uma rotina ativa ("Rotina do dia", editável). Passos com imagem + rótulo, em lista vertical ou horizontal conforme largura.
- O passo atual aparece como **"Agora"** em destaque; anteriores ficam riscados; próximos visíveis.
- Tocar num passo fala o nome. Botão grande **"Feito ✓"** avança. No último passo, tela calma de **"Fim"**.
- Estado persistido: índice atual + `epochDay`. Em dia novo (ou se o índice for inválido), volta ao passo 0. Botão "Resetar rotina" no modo cuidador.

### 3. Modo cuidador (PIN)

Seções:

- **Cartões:** lista, adicionar, editar, remover, reordenar. Campos: imagem (tirar foto, escolher da galeria ou escolher emoji), palavra (rótulo curto), texto falado opcional (padrão = rótulo), áudio gravado opcional (até 5 s; gravar, ouvir, apagar), testar fala. Se houver áudio gravado, ele tem prioridade sobre o TTS.
- **Rotina:** editar passos, adicionar passo com imagem própria ou "puxar cartão" (copia rótulo+imagem, sem vínculo), reordenar, resetar.
- **Voz e som:** volume de mídia atual, "Testar voz", **"Falar todas as figuras"** (toca em sequência, marca OK/falhou), atalho para configurações de TTS.
- **Tela e trava:** colunas (auto/3/4/5/6), manter tela acesa, travar na tela (screen pinning), trocar PIN.
- **Exportar / Importar / Imprimir:** exportar `.prancha.zip`; importar com prévia e confirmação; imprimir prancha em PDF.
- **Sobre:** versão, "sem anúncios, sem coleta, sem internet", licenças.

### 4. Conteúdo seed

**29 cartões** (emoji + rótulo; `spokenText` = rótulo):
xixi 🚽, água 💧, comer 🍽️, ajuda 🆘, banho 🛁, dormir 😴, youtube ▶️, folha 📄, cachorro 🐶, brincar 🧩, pintar 🎨, parar ⏹️, mcdonalds 🍟, frango 🍗, suco 🧃, banana 🍌, pão 🍞, ovo 🥚, bolacha 🍪, papai 👨, mamãe 👩, sim 👍, não 👎, vestir roupa 👕, fralda 🧷, sapato 👟, escovar o dente 🪥, abraço 🤗, casa 🏠.

**Rotina exemplo:** Chegar → Comer → Folhas → Banho → McDonald's → Voltar para casa.

## Modelo de dados

### Room (schema v1)

- `boards`: `id TEXT PK`, `name TEXT`, `position INT`.
- `cards`: `id TEXT PK`, `boardId TEXT FK`, `label TEXT`, `spokenText TEXT?`, `imageKind TEXT` (`EMOJI|PHOTO`), `emoji TEXT?`, `photoFile TEXT?`, `audioFile TEXT?`, `position INT`.
- `routines`: `id TEXT PK`, `name TEXT`.
- `routineSteps`: `id TEXT PK`, `routineId TEXT FK`, `label TEXT`, `imageKind TEXT`, `emoji TEXT?`, `photoFile TEXT?`, `position INT`.

### DataStore (ajustes)

`onboarded`, `pinHash`, `pinSalt`, `activeBoardId`, `activeRoutineId`, `routineStepIndex`, `routineDate` (`epochDay`), `gridColumns` (0 = auto), `keepScreenOn`, `lockTaskEnabled`.

### Arquivos privados

- Imagens: `filesDir/images/<uuid>.webp` (lado maior ≤ 768 px, qualidade 80).
- Áudios: `filesDir/audio/<uuid>.m4a` (AAC, mono, 44,1 kHz, ~96 kbps, máx. 5 s).
- Backups pré-importação: `filesDir/backups/pre-import-<epoch>.zip` (guarda os 3 últimos).

### PIN

- 4 dígitos; armazenado como `PBKDF2WithHmacSHA256`, salt aleatório de 16 bytes, 120.000 iterações, comparação em tempo constante (`MessageDigest.isEqual`). Nunca em texto puro; nunca exportado.

### Exportar / importar (`.prancha.zip`)

```json
{
  "schemaVersion": 1,
  "appVersion": "0.1.0",
  "exportedAt": "2026-12-31T12:00:00-03:00",
  "boards": [{ "id": "...", "name": "Falar", "position": 0 }],
  "cards": [{
    "id": "...", "boardId": "...", "label": "água", "spokenText": null,
    "imageKind": "EMOJI", "emoji": "💧", "photoFile": null,
    "audioFile": null, "position": 1
  }],
  "routines": [{ "id": "...", "name": "Rotina do dia" }],
  "routineSteps": [{
    "id": "...", "routineId": "...", "label": "Comer", "imageKind": "EMOJI",
    "emoji": "🍽️", "photoFile": null, "position": 0
  }]
}
```

- Zip contém `manifest.json`, `images/`, `audio/`. `photoFile`/`audioFile` são caminhos relativos.
- **Validação:** `schemaVersion == 1`; campos obrigatórios; integridade referencial; nomes de arquivo em lista branca (`images/<uuid>.(webp|png|jpg)`, `audio/<uuid>.m4a`); rejeita zip-slip (`..`, caminho absoluto), symlink; limites: ≤ 500 entradas, ≤ 150 MB descomprimido, ≤ 10 MB por arquivo; imagens validadas por dimensões (`BitmapFactory` bounds) e áudios por extensão/tamanho.
- **Importação (substituir, sem merge):** extrai para temporário → valida tudo → cria backup automático do estado atual → copia assets com nomes novos (sem sobrescrever) e reescreve as referências do manifest para esses nomes → limpa e insere no Room numa única transação → remove arquivos órfãos. Falha em qualquer etapa = dados atuais intactos e motivo exibido.
- **Exportação:** via SAF (`CreateDocument`), sem permissão de armazenamento. Importação via `OpenDocument`. PDF gerado com `PdfDocument` (A4, até 12 cartões por página, imagem + rótulo) e compartilhado via `FileProvider`.
- PIN, progresso da rotina e ajustes de tela não entram no export.

## Voz

- Interface fina `Speaker` com implementação `AndroidSpeaker` (TextToSpeech local). Estados: `Carregando | Pronto | IdiomaAusente | MotorIndisponivel | Erro`.
- Inicialização: `TextToSpeech` + `setLanguage(pt-BR)` + `setSpeechRate(0.88f)`; `AudioAttributes` com `USAGE_ASSISTANCE_ACCESSIBILITY` e `CONTENT_TYPE_SPEECH`; `UtteranceProgressListener` para fim/erro e destaque do cartão.
- `speak(card)`: se `audioFile` existe e abre, para o TTS e toca o clipe (MediaPlayer, mesmas `AudioAttributes`); senão fala `spokenText ?: label`. Antes de tocar, pede foco de áudio `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`; abandona ao terminar/parar. `QUEUE_FLUSH` para toque novo; debounce de 400 ms no toque.
- **"Falar todas as figuras":** percorre os cartões em ordem, aguarda o fim de cada fala/clipe, pausa de 300 ms, registra OK/falhou; para no primeiro erro de TTS e mostra o motivo.
- **Checagem de volume:** lê `AudioManager.getStreamVolume(STREAM_MUSIC)`; se 0, mostra aviso no onboarding, no modo cuidador e faixa calma no modo criança ("peça ajuda a um adulto: som desligado"). O app não altera o volume sozinho.
- **Gravação:** `MediaRecorder` (MPEG_4/AAC), permissão `RECORD_AUDIO` pedida só ao tocar em gravar no modo cuidador; corte automático em 5 s; se negada, explica e mantém TTS.
- **Sem som silencioso:** se o TTS falhar no meio do uso, o cartão não trava; o estado de voz fica visível no modo cuidador e na faixa de aviso.

## Modo criança e plataforma

- Imersivo sticky (`WindowInsetsControllerCompat`, `BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE`).
- `FLAG_KEEP_SCREEN_ON` quando "manter tela acesa" está ligado.
- Screen pinning opcional: `Activity.startLockTask()` ao entrar no modo criança; `stopLockTask()` após o PIN correto. Se não suportado/lançar exceção, segue com imersivo + trava interna.
- `BackHandler` desligado no modo criança. Sem deep links, sem notificações, sem widgets no v1.
- **Gate do cuidador:** alvo de 32 dp no canto da barra; pressionar 1,5 s → PIN (4 dígitos). 3 erros seguidos → espera de 5 s. PIN correto → modo cuidador; ao voltar, re-pina se configurado.
- Multi-window: `resizeableActivity=true` (padrão); layout recalcula colunas por largura; cartões com altura mínima de 96 dp e rótulo em até 2 linhas.
- Início: se `onboarded`, abre direto em **Falar**; se não há board/rotina, mostra estado calmo com convite ao modo cuidador.

## Arquitetura

App Android de um módulo (`app`), Kotlin + Compose, sem backend.

```
produtos/prancha-livre/
  app/src/main/java/br/com/pranchalivre/app/
    MainActivity.kt
    PranchaLivreApp.kt          # Application + AppContainer (DI manual)
    data/db/                    # Room: AppDatabase, entities, DAOs
    data/settings/              # SettingsStore (DataStore)
    data/assets/                # AssetFiles: cópia/resize de imagem, clipes
    data/backup/                # PranchaArchive, ArchiveCodec, BoardPdfWriter
    domain/                     # models, RoutineProgress, PinLock, SpeechTarget
    speech/                     # Speaker, AndroidSpeaker, ClipRecorder, ClipPlayer
    platform/                   # ChildMode, MediaVolumeProbe, TtsSettingsLauncher
    ui/onboarding/              # fluxo de primeiro uso
    ui/kid/                     # Falar + gate do cuidador
    ui/routine/                 # rotina + estado Fim
    ui/caregiver/               # cartões, rotina, voz, tela, backup, sobre
    ui/theme/                   # cores, tipografia, alto contraste
  app/src/test/                 # testes JVM
  app/src/androidTest/          # testes Compose instrumentados
  README.md                     # build, instalar, testar
```

- ViewModels expõem `StateFlow`; telas Compose coletam com `collectAsStateWithLifecycle`. Repositórios expõem `Flow` do Room/DataStore e métodos `suspend`.
- `AppContainer` cria database, stores, `Speaker`, `AssetFiles`, `PranchaArchive`; testes injetam fakes (`FakeSpeaker`, banco em memória).
- Sem Hilt, sem Koin, sem Retrofit, sem Firebase, sem analytics.

## Tratamento de erros

| Situação | Comportamento | Quem vê |
| --- | --- | --- |
| TTS indisponível ou sem pt-BR | Onboarding bloqueia com motivo + botão para configurações de TTS; no modo criança, faixa calma "peça ajuda a um adulto" | Cuidador / faixa |
| Volume de mídia = 0 | Aviso + "Testar som"; não muda o volume | Cuidador; faixa no modo criança |
| Foto ausente/corrompida | Fallback para emoji; se não houver, bloco com a primeira letra do rótulo | Criança sem perceber |
| Áudio gravado corrompido | Fallback para TTS do rótulo; aviso no modo cuidador | Cuidador |
| Prancha vazia / rotina sem passos | Estado calmo com orientação para abrir o modo cuidador | Criança/cuidador |
| Import inválido (versão, zip, asset) | Nada é alterado; mensagem com o motivo exato | Cuidador |
| Espaço cheio ao salvar foto/áudio/export | Operação abortada com mensagem; dados anteriores intactos | Cuidador |
| PIN errado 3× | Espera de 5 s antes de tentar de novo | Cuidador |

## Testes

- **JVM (`app/src/test`):**
  - `RoutineProgressTest` — avança, termina, reseta em dia novo, índice inválido.
  - `PinLockTest` — hash/verify certo, errado, salt diferente, formato inválido.
  - `PranchaArchiveCodecTest` — round-trip do manifest, versão desconhecida rejeitada, campos faltando, integridade referencial.
  - `PranchaArchiveSafetyTest` — zip-slip, entrada fora da lista branca, limites de tamanho.
  - `SpeechTargetTest` — clipe vence TTS; `spokenText` vence rótulo; fallback de rótulo.
- **Instrumentados (`app/src/androidTest`):**
  - Onboarding → cria board seed → tela Falar; toque em cartão chama `FakeSpeaker` com o texto certo e destaca o cartão.
  - Gate do cuidador: PIN errado não entra; PIN certo entra; botão voltar não sai do modo criança.
  - Rotina: "Feito ✓" avança e chega em "Fim"; reset manual volta ao passo 0.
  - Importação mostra prévia e substitui somente após confirmar.
- **Manual em aparelhos físicos (incluindo um Android antigo):** som após partida fria, depois de usar YouTube, em modo avião, com tela dividida; gravar/ouvir voz; screen pinning; exportar → limpar dados → importar; conferir que o APK não declara `INTERNET`.
- **Comandos:** `./gradlew test lint assembleDebug` (headless) e `./gradlew connectedDebugAndroidTest` com aparelho/emulador.

## Build e distribuição

- `minSdk 26`, `targetSdk`/`compileSdk` no SDK estável mais recente disponível; Kotlin 2.x; Compose BOM; Room com KSP; Gradle wrapper + version catalog.
- Ambiente local: instalar Android SDK command-line tools + platform/build-tools + JDK 17/21 (via Android Studio ou Homebrew); `local.properties` com `sdk.dir` (fora do git).
- APK debug via `./gradlew assembleDebug` e instalação por `adb install -r`. `.gitignore` do projeto: `.gradle/`, `build/`, `local.properties`, `*.apk`, `*.aab`, keystores.
- Nome do app: **Prancha Livre**; `applicationId` provisório `br.com.pranchalivre.app`.
- Play Store (pós-validação em uso real): ficha com prints reais, Data Safety "nenhum dado coletado/compartilhado", política de privacidade própria, sem anúncios, teste fechado primeiro. O texto não promete tratamento nem substituição de terapia.

## Critérios de aceitação do v1

1. Em modo avião, o app abre, fala todos os cartões (TTS) e toca os clipes gravados.
2. Com o app recém-instalado, onboarding leva ao board seed e o toque em "xixi" fala "xixi" em < 1 s (após TTS pronto).
3. Criança não consegue sair do modo criança sem PIN (botão voltar, home/recents quando pinado, gestos de sistema).
4. Rotina avança com "Feito ✓", mostra "Fim" e reseta sozinha no dia seguinte.
5. Exportar `.prancha.zip`, limpar os dados do app, importar o zip → board, cartões, imagens, áudios e rotina restaurados.
6. Importar arquivo inválido não altera nenhum dado existente.
7. Manifesto final não declara `android.permission.INTERNET`; só `RECORD_AUDIO` é pedida, e apenas no modo cuidador ao gravar.
8. `./gradlew test lint assembleDebug` passa sem falhas.

## Fora de escopo / roadmap

- **v1.1:** timer visual por passo (folhas com limite), contagem regressiva com aviso calmo.
- **v1.2:** prancha via QR/arquivo para outro aparelho (mãe/escola/fono), ainda sem conta; PDF mais bonito.
- **v2:** múltiplos perfis/rotinas, relatórios para fono, export/import seletivo, textos em pt-BR revisados.
- **Produto:** Play Store, ficha e prints, política de privacidade, testes fechados; modelo de negócio só depois de validar em uso real (nunca bloquear o que já existe).

## Riscos e mitigações

- **TTS varia por aparelho/fabricante:** onboarding testa e mostra o caminho para instalar voz; teste manual em mais de um aparelho; gravação de voz como plano B afetivo.
- **Screen pinning não é uniforme:** fallback para imersivo + trava interna; testar em aparelho físico.
- **Volume esquecido no zero:** aviso em três lugares; botão de teste.
- **PIN esquecido:** aviso claro na criação de que só a limpeza de dados resolve; sem falso suporte.
- **Escopo crescer para "app completo":** timer, treino PECS, relatórios e sync ficam fora do v1 por decisão registrada.
- **Publicação na Play:** só depois de uso real; não prometer cura/tratamento; Data Safety coerente com "sem internet, sem coleta".

## Notas de implementação (v1 entregue)

- Room com `exportSchema = false` na versão 1 (schema único; a primeira migração entra junto com a v2).
- O PDF da prancha é salvo direto pelo seletor do Android (SAF, `CreateDocument("application/pdf")`), sem `FileProvider` de compartilhamento.
- Os testes instrumentados cobrem os componentes de UI (grade Falar, rotina até "Fim", gate do PIN) com estado/fakes leves; a validação de TTS, câmera, gravação e screen pinning é manual em aparelho físico.
- O botão "Feito ✓" serializa o avanço da rotina com `Mutex` lendo o estado atual do DataStore, para toque duplo rápido não pular passo.
- O cadeado do modo criança só dispara após **1,5 s** de toque contínuo (não é long-press padrão do Android).
- Layout expandido (DeX/tablet deitado/monitor): com largura ≥ 720 dp e `width > height`, a tela vira duas colunas — grade **Falar** à esquerda (cartões de 132 dp, 5–7 colunas conforme a largura) e painel **Rotina** fixo à direita (372 dp) com passo atual, próximos e "Feito ✓"; cabeçalho com "Prancha Livre", aviso de som, última palavra e cadeado. Abaixo desse limiar (inclusive janela estreita do DeX), mantém o layout de abas do celular. Modo cuidador e onboarding ficam em coluna centralizada (760 dp e 560 dp).
