package br.com.pranchalivre.app

import android.content.Context
import br.com.pranchalivre.app.data.PranchaRepository
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.data.backup.PranchaArchive
import br.com.pranchalivre.app.data.db.AppDatabase
import br.com.pranchalivre.app.data.settings.SettingsStore
import br.com.pranchalivre.app.platform.MediaVolumeProbe
import br.com.pranchalivre.app.speech.AndroidSpeaker
import br.com.pranchalivre.app.speech.Speaker

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: AppDatabase = AppDatabase.open(appContext)
    val settings: SettingsStore = SettingsStore(appContext)
    val assets: AssetFiles = AssetFiles(appContext)
    val repository: PranchaRepository = PranchaRepository(database, assets, settings)
    val speaker: Speaker = AndroidSpeaker(appContext)
    val volumeProbe: MediaVolumeProbe = MediaVolumeProbe(appContext)
    val archive: PranchaArchive = PranchaArchive(repository, assets)
}
