package br.com.pranchalivre.app

import android.content.Context
import br.com.pranchalivre.app.data.PranchaRepository
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.data.db.AppDatabase
import br.com.pranchalivre.app.data.settings.SettingsStore

class AppContainer(context: Context) {
    val database: AppDatabase = AppDatabase.open(context)
    val settings: SettingsStore = SettingsStore(context)
    val assets: AssetFiles = AssetFiles(context)
    val repository: PranchaRepository = PranchaRepository(database, assets, settings)
}
