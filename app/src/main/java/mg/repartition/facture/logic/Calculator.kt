package mg.repartition.facture.logic

import mg.repartition.facture.data.BillData
import java.math.BigDecimal
import java.math.RoundingMode

data class PersonInput(val name: String, val devices: Int)

data class PersonResult(
    val name: String,
    val devices: Int,
    /** Part des appareils (affichage, 2 décimales). */
    val share: BigDecimal,
    val fixedFee: BigDecimal,
    /** Total brut (affichage, 2 décimales). */
    val gross: BigDecimal,
    /** Montant final arrondi à la centaine supérieure. */
    val rounded: BigDecimal
)

data class CalcResult(
    val total: BigDecimal,
    val fixedFee: BigDecimal,
    val totalDevices: Int,
    /** Coût par appareil (affichage, 2 décimales). */
    val perDevice: BigDecimal,
    val rows: List<PersonResult>
) {
    val grandTotal: BigDecimal
        get() = rows.fold(BigDecimal.ZERO) { acc, r -> acc + r.rounded }
}

object Calculator {
    private val HUNDRED = BigDecimal(100)

    /** ARRONDI = plafond(brut / 100) x 100 */
    fun roundUp100(gross: BigDecimal): BigDecimal =
        gross.divide(HUNDRED, 0, RoundingMode.CEILING).multiply(HUNDRED)

    /**
     * Calcul exact en BigDecimal :
     *  brut = appareils x (total / totalAppareils) + frais
     * Pour éviter toute erreur d'arrondi intermédiaire, le brut est calculé comme une fraction
     * exacte (appareils x total + frais x totalAppareils) / totalAppareils avant l'arrondi final.
     * Retourne null si le nombre total d'appareils est 0.
     */
    fun calculate(total: BigDecimal, fee: BigDecimal, persons: List<PersonInput>): CalcResult? {
        val totalDevices = persons.sumOf { it.devices }
        if (totalDevices <= 0) return null
        val td = BigDecimal(totalDevices)
        val rows = persons.map { p ->
            val d = BigDecimal(p.devices)
            val shareNum = total.multiply(d)
            val share = shareNum.divide(td, 2, RoundingMode.HALF_UP)
            val grossNum = shareNum.add(fee.multiply(td))
            val gross = grossNum.divide(td, 2, RoundingMode.HALF_UP)
            val rounded = grossNum
                .divide(td.multiply(HUNDRED), 0, RoundingMode.CEILING)
                .multiply(HUNDRED)
            PersonResult(p.name, p.devices, share, fee, gross, rounded)
        }
        return CalcResult(
            total = total,
            fixedFee = fee,
            totalDevices = totalDevices,
            perDevice = total.divide(td, 2, RoundingMode.HALF_UP),
            rows = rows
        )
    }
}

/** Calcule la répartition d'une facture enregistrée (null si données invalides ou 0 appareil). */
fun BillData.calc(): CalcResult? {
    val t = Money.parse(bill.total) ?: return null
    val f = Money.parse(bill.fixedFee) ?: return null
    return Calculator.calculate(t, f, persons.map { PersonInput(it.name, it.devices) })
}
