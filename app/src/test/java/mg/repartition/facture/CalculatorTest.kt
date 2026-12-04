package mg.repartition.facture

import mg.repartition.facture.logic.Calculator
import mg.repartition.facture.logic.Money
import mg.repartition.facture.logic.PersonInput
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculatorTest {
    @Test
    fun exempleDuCahierDesCharges() {
        val r = Calculator.calculate(
            BigDecimal("100000"), BigDecimal("500"),
            listOf(PersonInput("Mino", 13), PersonInput("Rija", 4))
        )!!
        assertEquals(17, r.totalDevices)
        assertEquals("5882.35", r.perDevice.toPlainString())
        assertEquals("76470.59", r.rows[0].share.toPlainString())
        assertEquals("76970.59", r.rows[0].gross.toPlainString())
        assertEquals(0, r.rows[0].rounded.compareTo(BigDecimal(77000)))
        assertEquals("23529.41", r.rows[1].share.toPlainString())
        assertEquals(0, r.rows[1].rounded.compareTo(BigDecimal(24100)))
    }

    @Test
    fun montantDejaMultipleDeCent() {
        val r = Calculator.calculate(
            BigDecimal("1000"), BigDecimal("0"),
            listOf(PersonInput("A", 1), PersonInput("B", 1))
        )!!
        assertEquals(0, r.rows[0].rounded.compareTo(BigDecimal(500)))
    }

    @Test
    fun zeroAppareilPourUnePersonneEstAutorise() {
        val r = Calculator.calculate(
            BigDecimal("1000"), BigDecimal("500"),
            listOf(PersonInput("A", 2), PersonInput("B", 0))
        )!!
        assertEquals(0, r.rows[0].rounded.compareTo(BigDecimal(1500)))
        assertEquals(0, r.rows[1].rounded.compareTo(BigDecimal(500)))
    }

    @Test
    fun aucunAppareilRefuse() {
        assertNull(Calculator.calculate(BigDecimal("1000"), BigDecimal("0"), listOf(PersonInput("A", 0))))
    }

    @Test
    fun validationsDesMontants() {
        assertEquals("Les montants négatifs sont refusés", Money.check("-5"))
        assertEquals("Valeur non numérique", Money.check("abc"))
        assertEquals("Champ obligatoire", Money.check(""))
        assertNull(Money.check("100 000,50"))
        assertEquals("77 000 Ar", Money.ar(BigDecimal("77000")))
        assertEquals("5 882,35 Ar", Money.ar(BigDecimal("5882.35")))
    }
}
