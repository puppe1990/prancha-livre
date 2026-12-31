package br.com.pranchalivre.app.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import br.com.pranchalivre.app.R
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.domain.ImageKind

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
    "🚪" to R.drawable.om_1f6aa
)

fun pictogramForEmoji(emoji: String?): Int? {
    val clean = emoji?.trim()?.removeSuffix("\uFE0F") ?: return null
    return pictogramByEmoji[clean] ?: pictogramByEmoji[emoji?.trim() ?: clean]
}

@Composable
fun Pictogram(emoji: String?, modifier: Modifier = Modifier, emojiSize: Int = 40) {
    val drawable = pictogramForEmoji(emoji)
    if (drawable != null) {
        Image(
            painter = painterResource(drawable),
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Fit
        )
        return
    }
    EmojiFallback(emoji = emoji, modifier = modifier, emojiSize = emojiSize)
}

@Composable
fun AssetImage(
    imageKind: ImageKind,
    emoji: String?,
    photoFile: String?,
    assets: AssetFiles,
    modifier: Modifier = Modifier,
    emojiSize: Int = 40
) {
    val photoBitmap = rememberPhotoBitmap(photoFile, assets, imageKind)
    if (photoBitmap != null) {
        Image(
            bitmap = photoBitmap.asImageBitmap(),
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Fit
        )
        return
    }
    if (imageKind == ImageKind.EMOJI) {
        Pictogram(emoji = emoji, modifier = modifier, emojiSize = emojiSize)
        return
    }
    EmojiFallback(emoji = emoji, modifier = modifier, emojiSize = emojiSize)
}

@Composable
private fun rememberPhotoBitmap(photoFile: String?, assets: AssetFiles, imageKind: ImageKind) =
    if (imageKind != ImageKind.PHOTO || photoFile == null) {
        null
    } else {
        val file = remember(photoFile) { assets.imageFile(photoFile) }
        remember(photoFile, file?.lastModified()) {
            file?.takeIf { it.isFile }?.let { BitmapFactory.decodeFile(it.absolutePath) }
        }
    }

@Composable
private fun EmojiFallback(emoji: String?, modifier: Modifier, emojiSize: Int) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = emoji?.takeIf { it.isNotBlank() } ?: "?",
            fontSize = emojiSize.sp,
            textAlign = TextAlign.Center,
            lineHeight = (emojiSize * 1.15f).sp
        )
    }
}
