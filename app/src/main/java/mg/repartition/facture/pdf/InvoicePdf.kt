package mg.repartition.facture.pdf

import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import mg.repartition.facture.logic.CalcResult
import mg.repartition.facture.logic.Money
import mg.repartition.facture.logic.PersonResult
import java.io.File
import java.io.FileOutputStream
import java.math.BigDecimal
import kotlin.math.floor
import kotlin.math.max

enum class PdfFormat(val label: String, val description: String) {
    COMPACT("Compact", "Plusieurs factures par page (jusqu'à 6)"),
    STANDARD("Standard", "Factures plus grandes (2 par page)")
}

/**
 * Génère un PDF A4 (595 x 842 pt) contenant une facture par personne, style ticket / machine à écrire.
 * Les factures sont placées en grille ; aucune facture n'est coupée entre deux pages.
 */
object InvoicePdf {
    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val W = 44 // largeur d'une ligne de ticket, en caractères

    private class Line(val text: String, val bold: Boolean = false)

    private fun dash() = "-".repeat(W)

    private fun center(s: String): String {
        val t = s.take(W)
        return " ".repeat((W - t.length) / 2) + t
    }

    private fun lr(l: String, r: String): String =
        l + " ".repeat((W - l.length - r.length).coerceAtLeast(1)) + r

    private fun ticket(
        month: String,
        r: PersonResult,
        perDevice: BigDecimal,
        date: String,
        compact: Boolean
    ): List<Line> {
        val out = mutableListOf<Line>()
        fun blank() {
            if (!compact) out += Line("")
        }
        out += Line(dash())
        out += Line(center("FACTURE D'ÉLECTRICITÉ"), true)
        out += Line(center(month.uppercase()), true)
        out += Line(dash())
        blank()
        r.name.uppercase().chunked(W - 6).forEachIndexed { i, n ->
            out += Line(if (i == 0) "Nom : $n" else "      $n")
        }
        blank()
        out += Line(lr("Nombre d'appareils :", r.devices.toString()))
        out += Line(lr("Coût par appareil :", Money.ar(perDevice)))
        out += Line(lr("Part des appareils :", Money.ar(r.share)))
        out += Line(lr("Frais fixes :", Money.ar(r.fixedFee)))
        blank()
        out += Line(dash())
        out += Line(lr("TOTAL À PAYER :", Money.ar(r.rounded)), true)
        out += Line(dash())
        blank()
        out += Line("Date : $date")
        blank()
        out += Line(center("Merci pour votre règlement !"))
        out += Line(dash())
        return out
    }

    /** Écrit le PDF dans [file] et retourne le nombre de pages. */
    fun generate(file: File, month: String, calc: CalcResult, format: PdfFormat, date: String): Int {
        require(calc.rows.isNotEmpty()) { "Aucune personne" }
        val compact = format == PdfFormat.COMPACT
        val ts = if (compact) 9f else 12.5f

        val normal = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = Typeface.MONOSPACE
            textSize = ts
        }
        val bold = Paint(normal).apply {
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 0.6f
            pathEffect = DashPathEffect(floatArrayOf(4f, 3f), 0f)
        }

        val charW = normal.measureText("M")
        val pad = ts * (if (compact) 0.9f else 1.3f)
        val lineH = ts * 1.35f

        val tickets = calc.rows.map { ticket(month, it, calc.perDevice, date, compact) }
        val ticketW = charW * W + 2 * pad
        val cellH = tickets.maxOf { it.size } * lineH + 2 * pad

        val margin = 28f
        val gap = 14f
        val usableW = PAGE_W - 2 * margin
        val usableH = PAGE_H - 2 * margin
        val cols = max(1, floor((usableW + gap) / (ticketW + gap)).toInt())
        val rows = max(1, floor((usableH + gap) / (cellH + gap)).toInt())
        val perPage = cols * rows
        val pageCount = (tickets.size + perPage - 1) / perPage
        val gridW = cols * ticketW + (cols - 1) * gap
        val startX = (PAGE_W - gridW) / 2f

        val doc = PdfDocument()
        try {
            for (p in 0 until pageCount) {
                val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, p + 1).create())
                val canvas = page.canvas
                for (k in 0 until perPage) {
                    val idx = p * perPage + k
                    if (idx >= tickets.size) break
                    val x = startX + (k % cols) * (ticketW + gap)
                    val y = margin + (k / cols) * (cellH + gap)
                    // Pointillés = ligne de découpe
                    canvas.drawRect(x, y, x + ticketW, y + cellH, border)
                    tickets[idx].forEachIndexed { i, line ->
                        canvas.drawText(
                            line.text,
                            x + pad,
                            y + pad + ts * 0.9f + i * lineH,
                            if (line.bold) bold else normal
                        )
                    }
                }
                doc.finishPage(page)
            }
            FileOutputStream(file).use { doc.writeTo(it) }
        } finally {
            doc.close()
        }
        return pageCount
    }
}
