package br.com.pranchalivre.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.pranchalivre.app.ui.PranchaApp
import br.com.pranchalivre.app.ui.theme.PranchaLivreTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as PranchaLivreApp).container
        setContent {
            PranchaLivreTheme {
                PranchaApp(container = container, activity = this)
            }
        }
    }
}
