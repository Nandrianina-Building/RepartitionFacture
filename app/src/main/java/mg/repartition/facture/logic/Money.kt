package mg.repartition.facture.logic

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object Money {
    private val symbols = DecimalFormatSymbols(Locale.FRANCE).apply {
        groupingSeparator = ' '
        decimalSeparator = ','
    }

    private fun clean(input: String): String =
        input.trim()
            .replace(" ", "")
            .replace("\u00A0", "")
            .replace("\u202F", "")
            .replace(',', '.')

    /** Retourne un message d'erreur, ou null si la saisie est un montant valide (>= 0). */
    fun check(input: String): String? {
        val s = clean(input)
        if (s.isEmpty()) return "Champ obligatoire"
        if (s.startsWith("-")) return "Les montants négatifs sont refusés"
        if (!Regex("^\\d+(\\.\\d+)?$").matches(s)) return "Valeur non numérique"
        return null
    }

    fun parse(input: String): BigDecimal? =
        if (check(input) == null) clean(input).toBigDecimal() else null

    fun fmt(v: BigDecimal, decimals: Int): String {
        val pattern = if (decimals > 0) "#,##0." + "0".repeat(decimals) else "#,##0"
        val df = DecimalFormat(pattern, symbols)
        df.roundingMode = RoundingMode.HALF_UP
        return df.format(v)
    }

    /** 77000 -> "77 000" ; 5882.35 -> "5 882,35". */
    fun amount(v: BigDecimal): String {
        val s = v.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros()
        return if (s.scale() <= 0) fmt(s.setScale(0), 0) else fmt(s, 2)
    }

    fun ar(v: BigDecimal): String = amount(v) + " Ar"
}
