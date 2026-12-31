package br.com.pranchalivre.app.ui

import br.com.pranchalivre.app.R

/**
 * Pictogramas OpenMoji (CC BY-SA 4.0) usados nos cartões seed.
 * O texto do emoji continua sendo o dado salvo; aqui só resolvemos o desenho.
 */
private val pictogramByEmoji: Map<String, Int> = mapOf(
    "🚽" to R.drawable.om_1f6bd,
    "💧" to R.drawable.om_1f4a7,
    "🍽️" to R.drawable.om_1f37d,
    "🍽" to R.drawable.om_1f37d,
    "🆘" to R.drawable.om_1f198,
    "🛁" to R.drawable.om_1f6c1,
    "😴" to R.drawable.om_1f634,
    "▶️" to R.drawable.om_25b6,
    "▶" to R.drawable.om_25b6,
    "📄" to R.drawable.om_1f4c4,
    "🐶" to R.drawable.om_1f436,
    "🧩" to R.drawable.om_1f9e9,
    "🎨" to R.drawable.om_1f3a8,
    "⏹️" to R.drawable.om_23f9,
    "⏹" to R.drawable.om_23f9,
    "🍟" to R.drawable.om_1f35f,
    "🍗" to R.drawable.om_1f357,
    "🧃" to R.drawable.om_1f9c3,
    "🍌" to R.drawable.om_1f34c,
    "🍞" to R.drawable.om_1f35e,
    "🥚" to R.drawable.om_1f95a,
    "🍪" to R.drawable.om_1f36a,
    "👨" to R.drawable.om_1f468,
    "👩" to R.drawable.om_1f469,
    "👍" to R.drawable.om_1f44d,
    "👎" to R.drawable.om_1f44e,
    "👕" to R.drawable.om_1f455,
    "🧷" to R.drawable.om_1f9f7,
    "👟" to R.drawable.om_1f45f,
    "🪥" to R.drawable.om_1faa5,
    "🤗" to R.drawable.om_1f917,
    "🏠" to R.drawable.om_1f3e0,
    "🚪" to R.drawable.om_1f6aa,
)

fun pictogramForEmoji(emoji: String?): Int? {
    val clean = emoji?.trim()?.removeSuffix("\uFE0F") ?: return null
    return pictogramByEmoji[clean] ?: pictogramByEmoji[emoji?.trim() ?: clean]
}
