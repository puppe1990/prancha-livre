package br.com.pranchalivre.app.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.domain.ImageKind

@Composable
inline fun <reified VM : ViewModel> pranchaViewModel(key: String? = null, crossinline create: () -> VM): VM = viewModel(
    key = key,
    factory = viewModelFactory { initializer { create() } },
)

@Composable
fun Pictogram(
    emoji: String?,
    modifier: Modifier = Modifier,
    emojiSize: Int = 40,
) {
    val drawable = pictogramForEmoji(emoji)
    if (drawable != null) {
        Image(
            painter = painterResource(drawable),
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Fit,
        )
        return
    }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = emoji?.takeIf { it.isNotBlank() } ?: "?",
            fontSize = emojiSize.sp,
            textAlign = TextAlign.Center,
            lineHeight = (emojiSize * 1.15f).sp,
        )
    }
}

@Composable
fun AssetImage(
    imageKind: ImageKind,
    emoji: String?,
    photoFile: String?,
    assets: AssetFiles,
    modifier: Modifier = Modifier,
    emojiSize: Int = 40,
) {
    if (imageKind == ImageKind.PHOTO && photoFile != null) {
        val file = remember(photoFile) { assets.imageFile(photoFile) }
        val bitmap = remember(photoFile, file?.lastModified()) {
            file?.takeIf { it.isFile }?.let { BitmapFactory.decodeFile(it.absolutePath) }
        }
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                modifier = modifier,
                contentScale = ContentScale.Fit,
            )
            return
        }
    }
    if (imageKind == ImageKind.EMOJI) {
        Pictogram(emoji = emoji, modifier = modifier, emojiSize = emojiSize)
        return
    }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = emoji?.takeIf { it.isNotBlank() } ?: "?",
            fontSize = emojiSize.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun SoundBars(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(width = 22.dp, height = 18.dp)) {
        val barWidth = 4.dp.toPx()
        val gap = 3.dp.toPx()
        val fractions = floatArrayOf(0.45f, 1f, 0.66f)
        val totalWidth = barWidth * fractions.size + gap * (fractions.size - 1)
        val startX = (size.width - totalWidth) / 2f
        fractions.forEachIndexed { index, fraction ->
            val height = size.height * fraction
            val left = startX + index * (barWidth + gap)
            drawRoundRect(
                color = color,
                topLeft = Offset(left, size.height - height),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth / 2f),
            )
        }
    }
}

@Composable
fun VoiceWaveform(
    color: Color,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val bars = remember {
        listOf(
            0.18f, 0.34f, 0.52f, 0.38f, 0.74f, 0.92f, 0.62f, 0.44f, 0.8f,
            1f, 0.66f, 0.36f, 0.56f, 0.84f, 0.97f, 0.7f, 0.46f, 0.62f,
            0.86f, 0.54f, 0.34f, 0.68f, 0.42f, 0.26f, 0.16f,
        )
    }
    Canvas(modifier = modifier.height(56.dp).fillMaxWidth()) {
        val count = bars.size
        val barWidth = 4.dp.toPx()
        val gap = ((size.width - count * barWidth) / (count - 1)).coerceAtLeast(2.dp.toPx())
        val totalWidth = count * barWidth + gap * (count - 1)
        val startX = (size.width - totalWidth) / 2f
        val center = size.height / 2f
        val centerIndex = (count - 1) / 2f
        bars.forEachIndexed { index, fraction ->
            val height = size.height * 0.92f * fraction
            val left = startX + index * (barWidth + gap)
            val distance = kotlin.math.abs(index - centerIndex) / centerIndex
            val alpha = 1f - distance * 0.55f
            val barColor = if (index == 9 || index == 15) accent else color.copy(alpha = alpha)
            drawRoundRect(
                color = barColor,
                topLeft = Offset(left, center - height / 2f),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth / 2f),
            )
        }
    }
}

@Composable
fun ScreenHeader(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar",
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
        } else {
            Spacer(Modifier.width(20.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        actions()
    }
}

@Composable
fun BigButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 56.dp,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 24.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 17.sp),
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun SecondaryBigButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 56.dp,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = if (enabled) 0.75f else 0.25f)),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onBackground,
            disabledContentColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
        ),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 17.sp),
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        content = content,
    )
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String = "Confirmar",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(text, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}
