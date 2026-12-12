package com.sleepflow.app.domain.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class SleepCycleCalculatorTest {

    @Test
    fun `calculateWakeUpOptions returns 3, 4, 5, 6 cycles with midnight transition`() {
        val bedtime = LocalDateTime.of(2026, 12, 11, 23, 0)
        val options = SleepCycleCalculator.calculateWakeUpOptions(
            bedtime = bedtime,
            latencyMinutes = 15,
            cycleDurationMinutes = 90
        )

        assertEquals(4, options.size)

        // 23:00 + 15m = 23:15 onset
        assertEquals(LocalDateTime.of(2026, 12, 11, 23, 15), options[0].sleepOnset)

        // 3 cycles: 03:45 next day
        assertEquals(3, options[0].cycles)
        assertEquals(LocalDateTime.of(2026, 12, 12, 3, 45), options[0].wakeUpTime)
        assertEquals(270, options[0].totalSleepMinutes)
        assertFalse(options[0].isRecommended)

        // 4 cycles: 05:15 next day
        assertEquals(4, options[1].cycles)
        assertEquals(LocalDateTime.of(2026, 12, 12, 5, 15), options[1].wakeUpTime)
        assertEquals(360, options[1].totalSleepMinutes)

        // 5 cycles: 06:45 next day (recommended)
        assertEquals(5, options[2].cycles)
        assertEquals(LocalDateTime.of(2026, 12, 12, 6, 45), options[2].wakeUpTime)
        assertEquals(450, options[2].totalSleepMinutes)
        assertTrue(options[2].isRecommended)

        // 6 cycles: 08:15 next day
        assertEquals(6, options[3].cycles)
        assertEquals(LocalDateTime.of(2026, 12, 12, 8, 15), options[3].wakeUpTime)
        assertEquals(540, options[3].totalSleepMinutes)
    }

    @Test
    fun `calculateWakeUpOptions respects different latency values`() {
        val bedtime = LocalDateTime.of(2026, 12, 11, 22, 30)
        val options = SleepCycleCalculator.calculateWakeUpOptions(
            bedtime = bedtime,
            latencyMinutes = 30,
            cycleDurationMinutes = 90
        )

        // Onset = 23:00, 5 cycles = 7h30m -> 06:30 next day
        val fiveCycles = options.first { it.cycles == 5 }
        assertEquals(LocalDateTime.of(2026, 12, 11, 23, 0), fiveCycles.sleepOnset)
        assertEquals(LocalDateTime.of(2026, 12, 12, 6, 30), fiveCycles.wakeUpTime)
    }

    @Test
    fun `calculateWakeUpOptions respects custom cycle duration`() {
        val bedtime = LocalDateTime.of(2026, 12, 11, 23, 0)
        val options = SleepCycleCalculator.calculateWakeUpOptions(
            bedtime = bedtime,
            latencyMinutes = 15,
            cycleDurationMinutes = 80
        )

        // Onset = 23:15, 4 cycles * 80m = 320m (5h 20m) -> 04:35
        val fourCycles = options.first { it.cycles == 4 }
        assertEquals(320, fourCycles.totalSleepMinutes)
        assertEquals(LocalDateTime.of(2026, 12, 12, 4, 35), fourCycles.wakeUpTime)
    }

    @Test
    fun `calculateBedtimeOptions subtracts cycles and latency across midnight`() {
        val wakeUp = LocalDateTime.of(2026, 12, 12, 6, 45)
        val options = SleepCycleCalculator.calculateBedtimeOptions(
            desiredWakeUpTime = wakeUp,
            latencyMinutes = 15,
            cycleDurationMinutes = 90
        )

        val fiveCycles = options.first { it.cycles == 5 }
        assertEquals(LocalDateTime.of(2026, 12, 11, 23, 15), fiveCycles.sleepOnset)
        assertEquals(LocalDateTime.of(2026, 12, 11, 23, 0), fiveCycles.bedtime)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `calculateWakeUpOptions throws on negative latency`() {
        SleepCycleCalculator.calculateWakeUpOptions(
            bedtime = LocalDateTime.of(2026, 12, 11, 23, 0),
            latencyMinutes = -5
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `calculateBedtimeOptions throws on invalid cycle duration`() {
        SleepCycleCalculator.calculateBedtimeOptions(
            desiredWakeUpTime = LocalDateTime.of(2026, 12, 12, 7, 0),
            cycleDurationMinutes = 10
        )
    }
}
