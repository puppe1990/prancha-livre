# Prancha Livre v1 — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Entregar o v1 do Prancha Livre: app Android nativo, offline, de prancha que fala + rotina visual, com modo criança por PIN, voz TTS + gravada, exportar/importar `.prancha.zip` e PDF.

**Architecture:** App Android de um módulo (`app`), Kotlin + Jetpack Compose, Room + DataStore, DI manual via `AppContainer`, voz por `Speaker` (TextToSpeech/MediaPlayer) atrás de interface fina, backup em zip com `manifest.json` versionado. Sem backend, sem conta, sem anúncio, sem permissão de INTERNET.

**Tech Stack:** Kotlin 2.2.21, AGP 8.10.1, Gradle 8.11.1, Compose BOM 2025.12.01, Material 3, Navigation Compose 2.9.6, Room 2.8.3 (KSP 2.2.21-2.0.5), DataStore 1.1.7, kotlinx.serialization 1.9.0, coroutines 1.10.2, JUnit 4.13.2.

**Spec:** `docs/superpowers/specs/2026-12-31-prancha-livre-design.md`

---

## Estrutura de arquivos

- `settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `gradle.properties`, `gradlew*`, `gradle/wrapper/*` — build.
- `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `app/src/main/res/**` — app e recursos.
- `app/src/main/java/br/com/pranchalivre/app/`
  - `PranchaLivreApp.kt`, `AppContainer.kt`, `MainActivity.kt`
  - `data/db/Entities.kt`, `data/db/Daos.kt`, `data/db/AppDatabase.kt`
  - `data/settings/SettingsStore.kt`
  - `data/assets/AssetFiles.kt`
  - `data/PranchaRepository.kt`
  - `data/backup/ArchiveModels.kt`, `PranchaArchiveCodec.kt`, `PranchaArchive.kt`, `BoardPdfWriter.kt`
  - `domain/Models.kt`, `RoutineProgress.kt`, `PinLock.kt`, `SpeechTarget.kt`, `SeedContent.kt`
  - `speech/Speaker.kt`, `AndroidSpeaker.kt`, `ClipRecorder.kt`
  - `platform/ChildMode.kt`, `MediaVolumeProbe.kt`
  - `ui/theme/Theme.kt`, `ui/Root.kt`, `ui/Components.kt`
  - `ui/onboarding/OnboardingScreen.kt`, `OnboardingViewModel.kt`
  - `ui/kid/KidScreen.kt`, `KidViewModel.kt`, `PinGate.kt`
  - `ui/routine/RoutineScreen.kt`, `RoutineViewModel.kt`
  - `ui/caregiver/CaregiverHomeScreen.kt`, `CardsScreen.kt`, `CardEditScreen.kt`, `RoutineEditScreen.kt`, `VoiceScreen.kt`, `SettingsScreen.kt`, `CaregiverViewModel.kt`
- `app/src/test/java/br/com/pranchalivre/app/**` — testes JVM.
- `app/src/androidTest/java/br/com/pranchalivre/app/**` — testes Compose instrumentados.

---

### Task 1: Esqueleto Gradle + app Compose vazio

**Files:**
- Create: `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `app/build.gradle.kts`, `app/proguard-rules.pro`, `app/src/main/AndroidManifest.xml`, `app/src/main/res/values/strings.xml`, `app/src/main/res/values/themes.xml`, `app/src/main/java/br/com/pranchalivre/app/MainActivity.kt`, `app/src/main/java/br/com/pranchalivre/app/PranchaLivreApp.kt`
- Test: `app/src/test/java/br/com/pranchalivre/app/BuildSanityTest.kt`

- [ ] **Step 1: Criar version catalog e arquivos Gradle**

`gradle/libs.versions.toml`:
```toml
[versions]
agp = "8.10.1"
kotlin = "2.2.21"
ksp = "2.2.21-2.0.5"
composeBom = "2025.12.01"
activityCompose = "1.11.0"
lifecycle = "2.9.4"
navigation = "2.9.6"
coreKtx = "1.17.0"
room = "2.8.3"
datastore = "1.1.7"
serialization = "1.9.0"
coroutines = "1.10.2"
junit = "4.13.2"
androidxJunit = "1.2.1"
espresso = "3.6.1"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycle" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycle" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigation" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-compose-material-icons-core = { group = "androidx.compose.material", name = "material-icons-core" }
androidx-compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }
androidx-compose-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }
kotlinx-serialization-json = { group = "org.jetbrains.kotlinx", name = "kotlinx-serialization-json", version.ref = "serialization" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "coroutines" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "androidxJunit" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espresso" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

`settings.gradle.kts`:
```kotlin
pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "Prancha Livre"
include(":app")
```

`build.gradle.kts` (raiz):
```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
}
```

`gradle.properties`:
```properties
org.gradle.jvmargs=-Xmx2g -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true
```

`app/build.gradle.kts`:
```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

android {
    namespace = "br.com.pranchalivre.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "br.com.pranchalivre.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}
```

- [ ] **Step 2: Criar manifesto, recursos mínimos e Activity de sanity**

`AndroidManifest.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:name=".PranchaLivreApp"
        android:allowBackup="false"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@style/Theme.PranchaLivre">
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```
`strings.xml`: `app_name = Prancha Livre`. `themes.xml`: `Theme.PranchaLivre` parent `android:Theme.Material.Light.NoActionBar`.

`MainActivity.kt` mínimo: `ComponentActivity` com `setContent { Text("Prancha Livre") }`. `PranchaLivreApp.kt`: `Application()`.

- [ ] **Step 3: Gerar wrapper e compilar**

Run:
```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17
export ANDROID_HOME=/opt/homebrew/share/android-commandlinetools
"$HOME/.gradle/wrapper/dists/gradle-8.11.1-bin/"*/gradle-8.11.1/bin/gradle wrapper --gradle-version 8.11.1
./gradlew assembleDebug
```
Expected: BUILD SUCCESSFUL; `app/build/outputs/apk/debug/app-debug.apk` existe.

- [ ] **Step 4: Commit**

```bash
git add settings.gradle.kts build.gradle.kts gradle.properties gradle/ gradlew gradlew.bat app/ .gitignore
git commit -m "chore: esqueleto Android Compose do Prancha Livre"
```

---

### Task 2: Domínio puro + testes (modelos, seed, fala, rotina, PIN)

**Files:**
- Create: `domain/Models.kt`, `domain/SeedContent.kt`, `domain/SpeechTarget.kt`, `domain/RoutineProgress.kt`, `domain/PinLock.kt`
- Test: `app/src/test/java/br/com/pranchalivre/app/domain/*Test.kt`

- [ ] **Step 1: Escrever os testes falhando**

`SpeechTargetTest.kt`:
```kotlin
class SpeechTargetTest {
    @Test fun `usa texto falado quando existe`() {
        val card = Card(id = "1", boardId = "b", label = "água", spokenText = "agua", imageKind = ImageKind.EMOJI, emoji = "💧", photoFile = null, audioFile = null, position = 0)
        assertEquals("agua", spokenTextFor(card))
    }
    @Test fun `cai para o rotulo quando spokenText e nulo ou vazio`() {
        val card = Card(id = "1", boardId = "b", label = "xixi", spokenText = "  ", imageKind = ImageKind.EMOJI, emoji = "🚽", photoFile = null, audioFile = null, position = 0)
        assertEquals("xixi", spokenTextFor(card))
    }
}
```

`RoutineProgressTest.kt`:
```kotlin
class RoutineProgressTest {
    @Test fun `avanca e termina`() {
        val steps = listOf(step("a"), step("b"))
        val at0 = RoutineProgress.normalize(stored = StoredRoutine(stepIndex = 0, epochDay = 10), today = 10, stepCount = 2)
        assertEquals(0, at0.stepIndex); assertFalse(at0.finished)
        val at1 = RoutineProgress.advance(at0, 2); assertEquals(1, at1.stepIndex); assertFalse(at1.finished)
        val at2 = RoutineProgress.advance(at1, 2); assertEquals(2, at2.stepIndex); assertTrue(at2.finished)
    }
    @Test fun `reseta em dia novo ou indice invalido`() {
        val old = RoutineProgress.normalize(StoredRoutine(stepIndex = 2, epochDay = 10), today = 11, stepCount = 2)
        assertEquals(RoutineProgressState(stepIndex = 0, finished = false), old)
        val bad = RoutineProgress.normalize(StoredRoutine(stepIndex = 99, epochDay = 11), today = 11, stepCount = 2)
        assertEquals(0, bad.stepIndex)
    }
    @Test fun `rotina vazia fica finished sem crash`() {
        val state = RoutineProgress.normalize(StoredRoutine(stepIndex = 0, epochDay = 10), today = 10, stepCount = 0)
        assertTrue(state.finished)
    }
}
```

`PinLockTest.kt`:
```kotlin
class PinLockTest {
    @Test fun `hash e verify funcionam e rejeitam errado`() {
        val hashed = PinLock.hashPin("1234")
        assertTrue(PinLock.verify("1234", hashed))
        assertFalse(PinLock.verify("4321", hashed))
        assertFalse(PinLock.verify("1234", PinLock.hashPin("1234").copy(salt = hashed.salt + "x")))
    }
    @Test fun `pin precisa ter 4 digitos`() {
        assertFailsWith<IllegalArgumentException> { PinLock.hashPin("12a4") }
    }
}
```

`SeedContentTest.kt`:
```kotlin
class SeedContentTest {
    @Test fun `seed tem 29 cartoes unicos e rotina com 6 passos`() {
        assertEquals(29, SeedContent.cards.size)
        assertEquals(29, SeedContent.cards.map { it.label.lowercase() }.toSet().size)
        assertEquals(6, SeedContent.routineSteps.size)
        assertEquals("Rotina do dia", SeedContent.routineName)
    }
}
```

- [ ] **Step 2: Rodar e ver falhar**

Run: `./gradlew testDebugUnitTest --tests 'br.com.pranchalivre.app.domain.*'`
Expected: FAIL (classes não existem).

- [ ] **Step 3: Implementar**

`domain/Models.kt`:
```kotlin
enum class ImageKind { EMOJI, PHOTO }

data class Board(val id: String, val name: String, val position: Int)
data class Card(
    val id: String, val boardId: String, val label: String, val spokenText: String?,
    val imageKind: ImageKind, val emoji: String?, val photoFile: String?, val audioFile: String?, val position: Int,
)
data class Routine(val id: String, val name: String)
data class RoutineStep(val id: String, val routineId: String, val label: String, val imageKind: ImageKind, val emoji: String?, val photoFile: String?, val position: Int)
```

`SpeechTarget.kt`:
```kotlin
fun spokenTextFor(card: Card): String = card.spokenText?.trim()?.takeIf { it.isNotEmpty() } ?: card.label

data class SpeechTarget(val text: String, val audioFile: String?)
fun speechTargetFor(card: Card): SpeechTarget = SpeechTarget(spokenTextFor(card), card.audioFile)
```

`RoutineProgress.kt`:
```kotlin
data class StoredRoutine(val stepIndex: Int, val epochDay: Long)
data class RoutineProgressState(val stepIndex: Int, val finished: Boolean)

object RoutineProgress {
    fun normalize(stored: StoredRoutine?, today: Long, stepCount: Int): RoutineProgressState {
        if (stepCount <= 0) return RoutineProgressState(0, true)
        if (stored == null || stored.epochDay != today) return RoutineProgressState(0, false)
        if (stored.stepIndex < 0 || stored.stepIndex > stepCount) return RoutineProgressState(0, false)
        return RoutineProgressState(stored.stepIndex, stored.stepIndex >= stepCount)
    }
    fun advance(state: RoutineProgressState, stepCount: Int): RoutineProgressState {
        if (stepCount <= 0) return RoutineProgressState(0, true)
        val next = (state.stepIndex + 1).coerceAtMost(stepCount)
        return RoutineProgressState(next, next >= stepCount)
    }
}
```

`PinLock.kt`:
```kotlin
data class PinHash(val hash: String, val salt: String)

object PinLock {
    private const val ITERATIONS = 120_000
    private const val KEY_BITS = 256
    private val digits = Regex("^\\d{4}$")

    fun hashPin(pin: String, salt: String = newSalt()): PinHash {
        require(digits.matches(pin)) { "PIN deve ter exatamente 4 dígitos, recebido='$pin'" }
        return PinHash(derive(pin, salt), salt)
    }

    fun verify(pin: String, stored: PinHash): Boolean {
        if (!digits.matches(pin)) return false
        val candidate = derive(pin, stored.salt)
        return MessageDigest.isEqual(candidate.toByteArray(), stored.hash.toByteArray())
    }

    private fun derive(pin: String, salt: String): String {
        val spec = PBEKeySpec(pin.toCharArray(), salt.toByteArray(), ITERATIONS, KEY_BITS)
        val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        return Base64.getEncoder().encodeToString(key)
    }

    private fun newSalt(): String {
        val bytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        return Base64.getEncoder().encodeToString(bytes)
    }
}
```

`SeedContent.kt`: os 29 cartões do spec (id `seed-01`…`seed-29`, board `board-falar`), `routineName = "Rotina do dia"`, `routineSteps` = Chegar, Comer, Folhas, Banho, McDonald's, Voltar para casa (emojis 🚪 🍽️ 📄 🛁 🍟 🏠).

- [ ] **Step 4: Rodar testes**

Run: `./gradlew testDebugUnitTest --tests 'br.com.pranchalivre.app.domain.*'`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/br/com/pranchalivre/app/domain app/src/test/java/br/com/pranchalivre/app/domain
git commit -m "feat: dominio de cartoes, rotina, PIN e conteudo seed"
```

---

### Task 3: Room, DataStore, AssetFiles e repositório

**Files:**
- Create: `data/db/Entities.kt`, `data/db/Daos.kt`, `data/db/AppDatabase.kt`, `data/settings/SettingsStore.kt`, `data/assets/AssetFiles.kt`, `data/PranchaRepository.kt`
- Modify: `PranchaLivreApp.kt`, `AppContainer.kt` (novo)

- [ ] **Step 1: Entidades e DAOs**

`Entities.kt`:
```kotlin
@Entity(tableName = "boards")
data class BoardEntity(@PrimaryKey val id: String, val name: String, val position: Int)

@Entity(tableName = "cards", foreignKeys = [ForeignKey(entity = BoardEntity::class, parentColumns = ["id"], childColumns = ["boardId"], onDelete = ForeignKey.CASCADE)], indices = [Index("boardId")])
data class CardEntity(
    @PrimaryKey val id: String, val boardId: String, val label: String, val spokenText: String?,
    val imageKind: String, val emoji: String?, val photoFile: String?, val audioFile: String?, val position: Int,
)

@Entity(tableName = "routines")
data class RoutineEntity(@PrimaryKey val id: String, val name: String)

@Entity(tableName = "routine_steps", foreignKeys = [ForeignKey(entity = RoutineEntity::class, parentColumns = ["id"], childColumns = ["routineId"], onDelete = ForeignKey.CASCADE)], indices = [Index("routineId")])
data class RoutineStepEntity(
    @PrimaryKey val id: String, val routineId: String, val label: String,
    val imageKind: String, val emoji: String?, val photoFile: String?, val position: Int,
)
```

`Daos.kt`: `BoardDao` (`observeBoards`, `observeCards(boardId)`, `getCards`, `upsertBoards`, `upsertCard`, `deleteCard`, `replaceAll` via `@Transaction` in DB), `RoutineDao` (`observeRoutine`, `observeSteps(routineId)`, `upsertRoutine`, `upsertStep`, `deleteStep`), `PranchaDao` with `@Query` + `@Transaction` functions:
```kotlin
@Transaction suspend fun replaceAll(boards: List<BoardEntity>, cards: List<CardEntity>, routines: List<RoutineEntity>, steps: List<RoutineStepEntity>) {
    clearCards(); clearBoards(); clearRoutines(); clearSteps()
    insertBoards(boards); insertCards(cards); insertRoutines(routines); insertSteps(steps)
}
```
com queries `DELETE FROM ...` na ordem inversa das FKs e `@Insert(onConflict = REPLACE)`.

`AppDatabase.kt`: `@Database(entities = [...], version = 1, exportSchema = false)` — `exportSchema=false` para simplificar o v1 (o spec fala em schemas; anotar no código que migrações entram quando houver v2). `Room.databaseBuilder(context, AppDatabase::class.java, "prancha.db").build()`.

- [ ] **Step 2: SettingsStore (DataStore Preferences)**

Chaves do spec: `onboarded`, `pinHash`, `pinSalt`, `activeBoardId`, `activeRoutineId`, `routineStepIndex`, `routineDate`, `gridColumns`, `keepScreenOn`, `lockTaskEnabled`.
Métodos: `flow: Flow<AppSettings>` (data class), `setOnboarded`, `setPin(PinHash)`, `clearAll`, `setActiveBoard`, `setRoutineProgress`, `setGridColumns`, `setKeepScreenOn`, `setLockTaskEnabled`.

- [ ] **Step 3: AssetFiles e PranchaRepository**

`AssetFiles`:
- `savePhoto(uri: Uri): String` — copia via `contentResolver.openInputStream`, decodifica bounds + sample para lado maior ≤ 768, comprime WebP qualidade 80 em `filesDir/images/<uuid>.webp`, devolve nome do arquivo.
- `savePhotoBytes(bytes: ByteArray): String` — mesmo para import.
- `saveAudio(bytes: ByteArray, ext: String): String` — `filesDir/audio/<uuid>.m4a`.
- `fileFor(kind, name): File?` — resolve dentro de `images/` ou `audio/`; rejeita `..`/`/`.
- `delete(kind, name)`, `imageFile(name)`, `audioFile(name)`, `imagesDir()`, `audioDir()`.

`PranchaRepository` (construtor `(db: AppDatabase, assets: AssetFiles, settings: SettingsStore)`):
- `observeCards(boardId): Flow<List<Card>>`, `observeBoard(id)`, `observeActiveBoard()`, `observeRoutine()`, `observeRoutineSteps(routineId)`.
- `ensureSeedIfEmpty()` (cria board + 29 cards + routine + steps quando DB vazio).
- `createSeed()` / `clearAndCreateSeed()`.
- `addCard(label, spokenText, imageKind, emoji, photoUri?)`, `updateCard(...)`, `deleteCard(id)`, `moveCard(id, direction)` — reordena posições em transação.
- `addStep(label, imageKind, emoji, photoUri?)`, `updateStep`, `deleteStep`, `moveStep`.
- `replaceAll(...)` usado pela importação.
- `snapshot(): DomainSnapshot` (boards, cards, routine, steps) para export/PDF.
- `setPhotoFromUri`: orquestra AssetFiles + DB.

- [ ] **Step 4: AppContainer e PranchaLivreApp**

`AppContainer(context)` cria `db`, `settings`, `assets`, `repository`. `PranchaLivreApp` expõe `container`. `onCreate` não cria TTS ainda (Activity/Compose fará via `AndroidSpeaker`).

- [ ] **Step 5: Compilar**

Run: `./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/br/com/pranchalivre/app/data app/src/main/java/br/com/pranchalivre/app/AppContainer.kt app/src/main/java/br/com/pranchalivre/app/PranchaLivreApp.kt
git commit -m "feat: persistencia Room, DataStore, assets e repositorio"
```

---

### Task 4: Backup `.prancha.zip` (codec + segurança) com testes

**Files:**
- Create: `data/backup/ArchiveModels.kt`, `data/backup/PranchaArchiveCodec.kt`, `data/backup/PranchaArchive.kt`
- Test: `app/src/test/java/br/com/pranchalivre/app/data/backup/PranchaArchiveCodecTest.kt`, `PranchaArchiveSafetyTest.kt`

- [ ] **Step 1: Testes falhando**

`PranchaArchiveCodecTest.kt`:
```kotlin
class PranchaArchiveCodecTest {
    private val manifest = PranchaManifest(
        schemaVersion = 1, appVersion = "0.1.0", exportedAt = "2026-12-31T12:00:00-03:00",
        boards = listOf(BoardDto("b1", "Falar", 0)),
        cards = listOf(CardDto("c1", "b1", "água", null, "EMOJI", "💧", null, null, 0)),
        routines = listOf(RoutineDto("r1", "Rotina do dia")),
        routineSteps = listOf(RoutineStepDto("s1", "r1", "Comer", "EMOJI", "🍽️", null, 0)),
    )
    @Test fun `round trip preserva o manifest`() {
        val json = PranchaArchiveCodec.encode(manifest)
        assertEquals(manifest, PranchaArchiveCodec.decode(json))
    }
    @Test fun `rejeita versao desconhecida`() {
        val err = assertFailsWith<ArchiveValidationException> { PranchaArchiveCodec.decode("""{"schemaVersion":2}""") }
        assertTrue(err.message!!.contains("schemaVersion"))
    }
    @Test fun `rejeita referencia quebrada de cartao`() {
        val bad = manifest.copy(cards = listOf(manifest.cards.first().copy(boardId = "nao-existe")))
        assertFailsWith<ArchiveValidationException> { PranchaArchiveCodec.validate(bad) }
    }
}
```

`PranchaArchiveSafetyTest.kt`:
```kotlin
class PranchaArchiveSafetyTest {
    @Test fun `rejeita nome de entrada com zip slip`() {
        assertFailsWith<ArchiveValidationException> { ArchiveSafety.validateEntryName("../evil.txt") }
        assertFailsWith<ArchiveValidationException> { ArchiveSafety.validateEntryName("/abs/path") }
    }
    @Test fun `aceita nomes da lista branca`() {
        ArchiveSafety.validateEntryName("manifest.json")
        ArchiveSafety.validateEntryName("images/2f1c3b9e-0a4d-4a53-9f9e-1f2a3b4c5d6e.webp")
        ArchiveSafety.validateEntryName("audio/2f1c3b9e-0a4d-4a53-9f9e-1f2a3b4c5d6e.m4a")
    }
    @Test fun `rejeita entrada fora da lista branca e limites`() {
        assertFailsWith<ArchiveValidationException> { ArchiveSafety.validateEntryName("images/../x.webp") }
        assertFailsWith<ArchiveValidationException> { ArchiveSafety.validateEntryName("other/x.webp") }
    }
}
```

- [ ] **Step 2: Implementar**

`ArchiveModels.kt`: `@Serializable` data classes `PranchaManifest`, `BoardDto`, `CardDto`, `RoutineDto`, `RoutineStepDto` (nomes dos campos iguais ao JSON do spec).

`PranchaArchiveCodec.kt`:
- `ArchiveValidationException(message: String) : IllegalArgumentException(message)`
- `encode(manifest): String` (Json { prettyPrint = true; encodeDefaults = true })
- `decode(json): PranchaManifest` — primeiro lê `schemaVersion` com `JsonElement`; se != 1 lança `ArchiveValidationException("schemaVersion não suportado: ... (esperado 1)")`; depois decodifica; `validate` e devolve.
- `validate(manifest)`: ids únicos; todo `card.boardId` existe; todo `step.routineId` existe; `imageKind` ∈ {EMOJI, PHOTO}; para EMOJI exige `emoji` não vazio; para PHOTO exige `photoFile` em lista branca; `audioFile` se presente em lista branca; limites de contagem (cards ≤ 2000 etc.).

`PranchaArchive.kt`:
- `ArchiveSafety` com `validateEntryName(name)` e `safeExtract` — aceita somente `manifest.json`, `images/<uuid>.(webp|png|jpg)`, `audio/<uuid>.m4a`; rejeita `\`, `..`, caminho absoluto, entradas acima de 10 MB e total > 150 MB e > 500 entradas.
- `PranchaArchive(repository, assets)`:
  - `exportTo(outputStream)`: monta manifest do `repository.snapshot()`, escreve `ZipOutputStream` com `manifest.json` + arquivos referenciados (se existirem); lança `ArchiveValidationException` se um asset referenciado faltar? Não: omite e zera referência no manifest? Regra: omite e mantém referência? Melhor falhar com motivo claro para não exportar zip quebrado. `exportTo` lança `IllegalStateException("Foto ausente: ...")` se falta.
  - `importFrom(inputStream, onProgress?)`: lê zip para diretório temp, valida limites e nomes, extrai, valida manifest, verifica referências (assets presentes), faz backup pré-importação com `exportTo` para `filesDir/backups/pre-import-<epoch>.zip` (mantém 3), copia assets com novos nomes, reescreve referências, `repository.replaceAll(...)` em transação, apaga órfãos, devolve `ImportSummary(boards, cards, routines, steps, audios, photos)`.

- [ ] **Step 3: Rodar testes**

Run: `./gradlew testDebugUnitTest --tests '*PranchaArchive*'`
Expected: PASS.

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/br/com/pranchalivre/app/data/backup app/src/test/java/br/com/pranchalivre/app/data/backup
git commit -m "feat: backup prancha.zip com codec e validacao de seguranca"
```

---

### Task 5: Voz (Speaker, AndroidSpeaker, ClipRecorder) e volume

**Files:**
- Create: `speech/Speaker.kt`, `speech/AndroidSpeaker.kt`, `speech/ClipRecorder.kt`, `platform/MediaVolumeProbe.kt`, `platform/ChildMode.kt`

- [ ] **Step 1: Interface e estados**

`Speaker.kt`:
```kotlin
enum class VoiceState { LOADING, READY, LANGUAGE_MISSING, ENGINE_MISSING, ERROR }

data class TestResult(val cardId: String, val label: String, val ok: Boolean, val message: String? = null)

interface Speaker {
    val state: StateFlow<VoiceState>
    val speakingCardId: StateFlow<String?>
    fun speak(card: Card, audioFile: File?)
    fun speakText(text: String)
    fun stop()
    suspend fun testAll(cards: List<Card>, audioFile: (Card) -> File?): List<TestResult>
    fun shutdown()
}
```

`AndroidSpeaker(context)`:
- `TextToSpeech` init; `setLanguage(Locale("pt","BR"))`; `setSpeechRate(0.88f)`; `AudioAttributes` com `USAGE_ASSISTANCE_ACCESSIBILITY`/`CONTENT_TYPE_SPEECH`; `UtteranceProgressListener` atualiza `speakingCardId`/`CompletableDeferred`.
- `speak(card, audioFile)`: debounce 400 ms; pede foco (AudioManager.requestAudioFocus com AudioFocusRequest GAIN_TRANSIENT_MAY_DUCK); se `audioFile` válido → `MediaPlayer` com mesmas AudioAttributes; senão TTS `speak(spokenTextFor(card))`; libera foco ao terminar.
- `speakText(text)`: TTS direto (usado no onboarding e na rotina).
- `testAll`: para cada card, toca e aguarda até 6 s; retorna `TestResult`. Se estado != READY, retorna todos falhos com mensagem.
- `ClipRecorder(context)`: `start(file): Boolean` com `MediaRecorder` (AAC, MPEG_4, 44.1k mono 96k), `stop()`, `cancel()`; teto 5 s controlado na UI/Chamada.
- `MediaVolumeProbe(context)`: `isMuted(): Boolean` (stream STREAM_MUSIC volume == 0) e `levelText(): String`.
- `ChildMode`: funções `applyImmersive(activity)`, `clearImmersive(activity)`, `setKeepScreenOn(window, enabled)`, `startPinned(activity): Boolean`, `stopPinned(activity)` (try/catch).

- [ ] **Step 2: Compilar**

Run: `./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/br/com/pranchalivre/app/speech app/src/main/java/br/com/pranchalivre/app/platform
git commit -m "feat: motor de voz TTS, gravacao de clipe e modo crianca"
```

---

### Task 6: Tema, shell e onboarding

**Files:**
- Create: `ui/theme/Theme.kt`, `ui/Root.kt`, `ui/Components.kt`, `ui/onboarding/OnboardingScreen.kt`, `ui/onboarding/OnboardingViewModel.kt`
- Modify: `MainActivity.kt`

- [ ] **Step 1: Tema e Root**

`Theme.kt`: `PranchaLivreTheme` (Material3, light/dark; paleta calma: fundo claro `#F7F3EC`, primária `#2F5D62`, destaque `#F2B134`, texto `#1F2933`; cantos generosos). `Root.kt`: coleta `settings.flow`; se `!onboarded` → `OnboardingScreen`; senão → `MainShell` (abas Falar/Rotina + gate do cuidador + NavHost do cuidador).

- [ ] **Step 2: Onboarding**

`OnboardingViewModel(repository, settings, speaker)` expõe `voiceState`, `mediaMuted`, `step`, ações: `testVoice()` (speaker.speakText("Oi! O Prancha Livre está pronto.")), `finish(startWithSeed: Boolean, withRoutine: Boolean, pin: String)` — cria seed (ou board vazio), cria rotina se escolhido, salva `PinLock.hashPin(pin)`, `onboarded = true`, `activeBoardId`, `activeRoutineId`.

`OnboardingScreen`: 4 passos (boas-vindas; teste de voz com botão e aviso de TTS/volume; escolha de conteúdo e rotina; criar PIN duas vezes). Estilo grande, acessível, texto curto.

- [ ] **Step 3: Compilar e commit**

Run: `./gradlew assembleDebug`
```bash
git add app/src/main/java/br/com/pranchalivre/app/ui app/src/main/java/br/com/pranchalivre/app/MainActivity.kt
git commit -m "feat: tema, shell e onboarding com teste de voz e PIN"
```

---

### Task 7: Tela Falar + modo criança + gate do cuidador

**Files:**
- Create: `ui/kid/KidScreen.kt`, `ui/kid/KidViewModel.kt`, `ui/kid/PinGate.kt`
- Modify: `ui/Root.kt`

- [ ] **Step 1: KidViewModel**

Coleta board ativo + cards + rotina ativa/steps + progresso normalizado para hoje (`LocalDate.now().toEpochDay()`). Expõe `speak(card)`, `advanceRoutine()`, `resetRoutine()`. `speaker.speakingCardId` ilumina o cartão. `speak` resolve `audioFile` via `AssetFiles`.

- [ ] **Step 2: KidScreen**

`LazyVerticalGrid(GridCells.Fixed(columns))` com colunas por `BoxWithConstraints`: < 600dp → 3, < 840dp → 4, senão 5 (override de `gridColumns` se > 0). Cartão: altura mínima 96dp, imagem/emoji 56dp, rótulo 2 linhas, `clickable` com `role = Role.Button` e `contentDescription = "Falar ${card.label}"`; fala no toque; destaque quando `speakingCardId == card.id`. Barra superior 48dp: `Falar | Rotina` (segmented) + último texto + alvo 32dp do cadeado (combinedClickable com long press 1.5s → `PinGate`). 

`PinGate.kt`: diálogo com teclado numérico grande, 4 dígitos, verifica `PinLock.verify` contra `settings.flow.value.pinHash/pinSalt`; 3 erros → espera 5 s; sucesso → chama `onUnlocked` (Root chama `ChildMode.stopPinned`, sai do modo criança e abre `caregiver`). 

`KidViewModel`/Root aplicam imersivo, keep-screen-on e `startLockTask` quando `lockTaskEnabled` e (re)entra no modo criança.

- [ ] **Step 3: Compilar e commit**

Run: `./gradlew assembleDebug`
```bash
git add app/src/main/java/br/com/pranchalivre/app/ui/kid app/src/main/java/br/com/pranchalivre/app/ui/Root.kt
git commit -m "feat: tela Falar com grade responsiva, modo crianca e gate por PIN"
```

---

### Task 8: Tela Rotina

**Files:**
- Create: `ui/routine/RoutineScreen.kt`, `ui/routine/RoutineViewModel.kt`
- Modify: `ui/Root.kt`

- [ ] **Step 1: Implementar**

`RoutineViewModel`: observa routine ativa + steps; calcula `RoutineProgress.normalize(StoredRoutine(stepIndex, epochDay), today, steps.size)`; `advance()` persiste `RoutineProgress.advance(...)` em DataStore e atualiza `epochDay`; `reset()` grava índice 0; `speakStep(step)` via `speaker.speakText(step.label)`. Em `onResume`/recomposição com mudança de dia, normaliza.

`RoutineScreen`: lista/coluna de passos com imagem + rótulo; “Agora” destacado (cor primária, borda grossa, texto “Agora”), anteriores com check/riscado, próximos neutros; toque no passo fala; botão grande “Feito ✓” (ocupa largura) chama `advance()`; quando `finished`, tela “Fim” com botão calmo “Voltar ao começo” (reset) — sem animação agitada.

- [ ] **Step 2: Compilar e commit**

```bash
./gradlew assembleDebug
git add app/src/main/java/br/com/pranchalivre/app/ui/routine app/src/main/java/br/com/pranchalivre/app/ui/Root.kt
git commit -m "feat: rotina visual diaria com progresso persistido"
```

---

### Task 9: Modo cuidador — home, cartões e edição (foto, emoji, voz)

**Files:**
- Create: `ui/caregiver/CaregiverHomeScreen.kt`, `ui/caregiver/CardsScreen.kt`, `ui/caregiver/CardEditScreen.kt`, `ui/caregiver/RoutineEditScreen.kt`, `ui/caregiver/CaregiverViewModel.kt`
- Modify: `ui/Root.kt`

- [ ] **Step 1: Home do cuidador**

Lista de seções: Cartões, Rotina, Voz e som, Tela e trava, Exportar/Importar/Imprimir, Sobre; botão “Voltar ao modo criança”.

- [ ] **Step 2: Cartões e edição**

`CardsScreen`: lista ordenada com reordenar ↑/↓, editar, excluir (confirmação).
`CardEditScreen`: campos rótulo, “falar diferente?” (spokenText), escolha de imagem (Emoji picker simples com coleção pré-definida + campo livre; Foto via `ActivityResultContracts.TakePicture`/`PickVisualMedia`), gravação de voz (`RECORD_AUDIO` runtime; `ClipRecorder`; máx 5 s; tocar; apagar), pré-visualização. Salvar chama repository.

- [ ] **Step 3: Rotina edição**

`RoutineEditScreen`: edita nome? Não no v1 (fixo “Rotina do dia”); lista passos, adicionar com rótulo + emoji/foto, “puxar cartão” (seleciona cartão e copia rótulo/imagem/emoji), reordenar, excluir; “Resetar rotina”.

- [ ] **Step 4: Compilar e commit**

```bash
./gradlew assembleDebug
git add app/src/main/java/br/com/pranchalivre/app/ui/caregiver app/src/main/java/br/com/pranchalivre/app/ui/Root.kt
git commit -m "feat: modo cuidador com CRUD de cartoes, fotos, voz e rotina"
```

---

### Task 10: Voz e som, tela/trava, exportar/importar/PDF e sobre

**Files:**
- Create: `ui/caregiver/VoiceSettingsScreen.kt`, `ui/caregiver/SettingsScreen.kt`, `data/backup/BoardPdfWriter.kt`
- Modify: `ui/caregiver/CaregiverHomeScreen.kt`, `ui/Root.kt`

- [ ] **Step 1: VoiceSettingsScreen**

Mostra estado do TTS (`VoiceState`), volume de mídia (aviso se 0), botão “Testar voz”, botão “Falar todas as figuras” (roda `speaker.testAll`, lista resultados OK/falhou, progresso), botão “Configurações de TTS” (`Intent("com.android.settings.TTS_SETTINGS")` com fallback).

- [ ] **Step 2: SettingsScreen**

Colunas (auto/3/4/5/6), manter tela acesa, travar na tela, trocar PIN, Exportar `.prancha.zip` (`rememberLauncherForActivityResult(CreateDocument("application/zip"))`), Importar (`OpenDocument`; mostra prévia de contagens + “Substituir”/“Cancelar”; chama `PranchaArchive.importFrom`; feedback), Imprimir PDF (`PdfDocument` A4, até 12 cartões/página; salvar/compartilhar via FileProvider), Sobre.

- [ ] **Step 3: Compilar e commit**

```bash
./gradlew assembleDebug
git add app/src/main/java/br/com/pranchalivre/app/ui/caregiver app/src/main/java/br/com/pranchalivre/app/data/backup/BoardPdfWriter.kt app/src/main/java/br/com/pranchalivre/app/ui/Root.kt
git commit -m "feat: tela de voz, backup zip, importacao com previa e PDF"
```

---

### Task 11: Testes instrumentados, aceitação e polimento

**Files:**
- Create: `app/src/androidTest/java/br/com/pranchalivre/app/KidFlowTest.kt`, `app/src/androidTest/java/br/com/pranchalivre/app/CaregiverGateTest.kt`, `app/src/androidTest/java/br/com/pranchalivre/app/RoutineFlowTest.kt`
- Modify: `README.md` se comandos mudarem.

- [ ] **Step 1: Testes Compose com fakes**

Injetar `FakeSpeaker` no `AppContainer` de teste; renderizar `Root`. Testar:
- onboarding leva ao board seed; toque em cartão chama `FakeSpeaker` com o texto certo e marca o cartão.
- PIN errado não abre o cuidador; PIN certo abre; back não sai do modo criança.
- rotina avança até “Fim”; reset manual volta ao passo 0.

- [ ] **Step 2: Rodar lint, testes e build**

```bash
./gradlew test lint assembleDebug assembleDebugAndroidTest
```
Expected: todos PASS; lint sem erros (warnings documentados se houver).

- [ ] **Step 3: Verificar manifesto sem INTERNET**

```bash
/opt/homebrew/share/android-commandlinetools/build-tools/36.0.0/aapt2 dump permissions app/build/outputs/apk/debug/app-debug.apk
```
Expected: `android.permission.RECORD_AUDIO` apenas (e nenhuma `INTERNET`).

- [ ] **Step 4: Commit final e push**

```bash
git add -A
git commit -m "test: testes instrumentados e polimento do v1"
git push origin main
```

---

## Verificação final (definição de pronto do v1)

1. `./gradlew test lint assembleDebug assembleDebugAndroidTest` passa.
2. APK instala via `adb install -r` em aparelho Android 8+.
3. Manifesto sem `INTERNET`; só `RECORD_AUDIO`.
4. Em modo avião: falar todos os cartões, tocar clipes, avançar rotina, exportar/importar.
5. Checklist manual do spec (partida fria, tela dividida, screen pinning, export→limpar→importar).
