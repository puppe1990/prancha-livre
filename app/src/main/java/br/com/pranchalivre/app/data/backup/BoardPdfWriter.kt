package br.com.pranchalivre.app.data.backup

import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import br.com.pranchalivre.app.data.PranchaRepository
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.domain.Card
import br.com.pranchalivre.app.domain.ImageKind
import java.io.OutputStream
import kotlin.math.min

class BoardPdfWriter(private val repository: PranchaRepository, private val assets: AssetFiles) {
    suspend fun writeTo(output: OutputStream) {
        val snapshot = repository.snapshot()
        val board = snapshot.boards.minByOrNull { it.position }
        val boardCards = snapshot.cards.filter { it.boardId == board?.id }.sortedBy { it.position }
        val cards = boardCards.ifEmpty { snapshot.cards.sortedBy { it.position } }
        val title = board?.name ?: "Prancha Livre"
        val document = PdfDocument()
        try {
            if (cards.isEmpty()) {
                renderEmpty(document, title)
            } else {
                cards.chunked(CARDS_PER_PAGE).forEachIndexed { index, pageCards ->
                    renderPage(document, title, index + 1, pageCards)
                }
            }
            document.writeTo(output)
        } finally {
            document.close()
        }
    }

    private fun renderEmpty(document: PdfDocument, title: String) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val paint = Paint().apply {
            isAntiAlias = true
            color = Color.BLACK
            textSize = 20f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        page.canvas.drawText(title, PAGE_WIDTH / 2f, 120f, paint)
        paint.textSize = 14f
        paint.isFakeBoldText = false
        page.canvas.drawText("Sem cartões para imprimir", PAGE_WIDTH / 2f, 160f, paint)
        document.finishPage(page)
    }

    private fun renderPage(document: PdfDocument, title: String, pageNumber: Int, cards: List<Card>) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint().apply { isAntiAlias = true }
        paint.color = Color.BLACK
        paint.textSize = 16f
        paint.isFakeBoldText = true
        canvas.drawText(title, MARGIN, MARGIN + 16f, paint)
        paint.textSize = 9f
        paint.isFakeBoldText = false
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(
            "Prancha Livre · página $pageNumber",
            PAGE_WIDTH - MARGIN,
            MARGIN + 16f,
            paint
        )

        cards.forEachIndexed { index, card ->
            val row = index / COLUMNS
            val column = index % COLUMNS
            val left = MARGIN + column * (CELL_WIDTH + GAP)
            val top = MARGIN + HEADER_HEIGHT + row * (CELL_HEIGHT + GAP)
            drawCard(canvas, card, left, top, paint)
        }
        document.finishPage(page)
    }

    private fun drawCard(canvas: android.graphics.Canvas, card: Card, left: Float, top: Float, paint: Paint) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.4f
        paint.color = Color.LTGRAY
        canvas.drawRoundRect(left, top, left + CELL_WIDTH, top + CELL_HEIGHT, 10f, 10f, paint)

        val imageTop = top + 6f
        val imageHeight = CELL_HEIGHT - 34f
        val imageRect = RectF(left + 6f, imageTop, left + CELL_WIDTH - 6f, imageTop + imageHeight)
        var drewPhoto = false
        if (card.imageKind == ImageKind.PHOTO && card.photoFile != null) {
            val bitmap = assets.imageFile(card.photoFile)?.let {
                BitmapFactory.decodeFile(it.absolutePath)
            }
            if (bitmap != null) {
                val scale =
                    min(imageRect.width() / bitmap.width, imageRect.height() / bitmap.height)
                val drawWidth = bitmap.width * scale
                val drawHeight = bitmap.height * scale
                val dest = RectF(
                    imageRect.centerX() - drawWidth / 2f,
                    imageRect.centerY() - drawHeight / 2f,
                    imageRect.centerX() + drawWidth / 2f,
                    imageRect.centerY() + drawHeight / 2f
                )
                paint.style = Paint.Style.FILL
                canvas.drawBitmap(bitmap, null, dest, paint)
                bitmap.recycle()
                drewPhoto = true
            }
        }
        if (!drewPhoto) {
            paint.style = Paint.Style.FILL
            paint.color = Color.BLACK
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = 42f
            paint.isFakeBoldText = false
            val emoji = card.emoji?.takeIf { it.isNotBlank() } ?: card.label.take(1).uppercase()
            val metrics = paint.fontMetrics
            val baseline = imageRect.centerY() - (metrics.ascent + metrics.descent) / 2f
            canvas.drawText(emoji, imageRect.centerX(), baseline, paint)
        }

        paint.style = Paint.Style.FILL
        paint.color = Color.BLACK
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 12f
        paint.isFakeBoldText = true
        val label = card.label.take(26)
        canvas.drawText(label, left + CELL_WIDTH / 2f, top + CELL_HEIGHT - 11f, paint)
    }

    private companion object {
        const val PAGE_WIDTH = 595
        const val PAGE_HEIGHT = 842
        const val MARGIN = 28f
        const val HEADER_HEIGHT = 36f
        const val COLUMNS = 3
        const val ROWS = 4
        const val CARDS_PER_PAGE = COLUMNS * ROWS
        const val GAP = 10f
        val USABLE_WIDTH = PAGE_WIDTH - 2 * MARGIN
        val USABLE_HEIGHT = PAGE_HEIGHT - 2 * MARGIN - HEADER_HEIGHT
        val CELL_WIDTH = (USABLE_WIDTH - (COLUMNS - 1) * GAP) / COLUMNS
        val CELL_HEIGHT = (USABLE_HEIGHT - (ROWS - 1) * GAP) / ROWS
    }
}
