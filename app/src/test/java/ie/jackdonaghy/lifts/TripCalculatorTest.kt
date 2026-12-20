package ie.jackdonaghy.lifts

import java.math.BigDecimal
import org.junit.Assert.*
import org.junit.Test

class TripCalculatorTest {
    private fun b(s: String) = BigDecimal(s)
    @Test fun oneWayWithDriver() {
        val c = TripCalculator.calculate(b("100"), false, b("6"), b("1.80"), b("0"), 2, true)
        assertEquals(1080L, c.totalCents)
        assertEquals(360L, c.baseShareCents)
        assertEquals(3, c.payers)
    }
    @Test fun returnAndExtrasPassengerOnly() {
        val c = TripCalculator.calculate(b("100"), true, b("6"), b("1.80"), b("2.40"), 2, false)
        assertEquals(2400L, c.totalCents)
        assertEquals(1200L, c.baseShareCents)
    }
    @Test fun sharesSumExactly() {
        val c = TripCalculator.calculate(b("1"), false, b("5"), b("2"), b("0"), 2, true)
        assertEquals(10L, c.totalCents)
        assertEquals(3L, c.baseShareCents)
        assertEquals(1, c.higherShares)
        assertEquals(c.totalCents, c.baseShareCents * c.payers + c.higherShares)
    }
    @Test(expected = IllegalArgumentException::class)
    fun noPayersRejected() {
        TripCalculator.calculate(b("100"), false, b("6"), b("1.80"), b("0"), 0, false)
    }
    @Test(expected = IllegalArgumentException::class)
    fun negativeDistanceRejected() {
        TripCalculator.calculate(b("-1"), false, b("6"), b("1.80"), b("0"), 1, true)
    }
}
