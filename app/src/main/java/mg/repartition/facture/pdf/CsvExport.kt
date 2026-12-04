package mg.repartition.facture.pdf

import mg.repartition.facture.logic.CalcResult
import java.io.File
import java.math.BigDecimal
import java.math.RoundingMode

object CsvExport {
    private fun plain(v: BigDecimal): String =
        v.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',')

    private fun esc(s: String): String =
        if (s.contains(';') || s.contains('"') || s.contains('\n'))
            "\"" + s.replace("\"", "\"\"") + "\""
        else s

    /** CSV UTF-8 (avec BOM) séparé par des points-virgules, compatible Excel en français. */
    fun write(file: File, month: String, calc: CalcResult, date: String) {
        val sb = StringBuilder("\uFEFF")
        fun row(vararg c: String) {
            sb.append(c.joinToString(";")).append("\r\n")
        }
        row("Mois", esc(month))
        row("Date", date)
        row("Montant total (Ar)", plain(calc.total))
        row("Frais fixes par personne (Ar)", plain(calc.fixedFee))
        row("Nombre total d'appareils", calc.totalDevices.toString())
        row("Cout par appareil (Ar)", plain(calc.perDevice))
        row()
        row("Nom", "Appareils", "Part des appareils (Ar)", "Frais fixes (Ar)", "Total brut (Ar)", "Montant final (Ar)")
        calc.rows.forEach { r ->
            row(esc(r.name), r.devices.toString(), plain(r.share), plain(r.fixedFee), plain(r.gross), plain(r.rounded))
        }
        row("TOTAL", calc.totalDevices.toString(), "", "", "", plain(calc.grandTotal))
        file.writeText(sb.toString(), Charsets.UTF_8)
    }
}
