package br.com.pranchalivre.app

import android.app.Application

class PranchaLivreApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
