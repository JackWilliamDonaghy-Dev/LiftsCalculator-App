package ie.jackdonaghy.lifts

import java.math.BigDecimal
import java.math.RoundingMode

data class TripCost(
    val distanceKm: BigDecimal,
    val litres: BigDecimal,
    val fuelCents: Long,
    val extrasCents: Long,
    val totalCents: Long,
    val payers: Int,
    val baseShareCents: Long,
    val higherShares: Int
)

object TripCalculator {
    fun calculate(distance: BigDecimal, returnTrip: Boolean, consumption: BigDecimal,
                  fuelPrice: BigDecimal, extras: BigDecimal, passengers: Int,
                  includeDriver: Boolean): TripCost {
        require(distance > BigDecimal.ZERO && distance <= BigDecimal("100000"))
        require(consumption > BigDecimal.ZERO && consumption <= BigDecimal("100"))
        require(fuelPrice > BigDecimal.ZERO && fuelPrice <= BigDecimal("100"))
        require(extras >= BigDecimal.ZERO && extras <= BigDecimal("100000"))
        require(passengers in 0..99)
        val payers = passengers + if (includeDriver) 1 else 0
        require(payers > 0)
        val km = distance * if (returnTrip) BigDecimal("2") else BigDecimal.ONE
        val litres = km.multiply(consumption).movePointLeft(2)
        fun cents(value: BigDecimal): Long = value.movePointRight(2)
            .setScale(0, RoundingMode.HALF_UP).longValueExact()
        val fuel = cents(litres * fuelPrice)
        val other = cents(extras)
        val total = fuel + other
        return TripCost(km, litres, fuel, other, total, payers, total / payers, (total % payers).toInt())
    }
}
