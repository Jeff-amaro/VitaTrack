package com.amaro.vitatrack

import com.amaro.vitatrack.domain.model.WeightRecord
import com.amaro.vitatrack.domain.weight.WeightAnalytics
import com.amaro.vitatrack.domain.weight.WeightReminderMessage
import org.junit.Assert.assertEquals
import org.junit.Test

class WeightReminderMessageTest {

    private val dayMillis =
        24L * 60 * 60 * 1000

    private fun recordsFor(
        currentKg: Double?,
        previousKg: Double?
    ): Pair<List<WeightRecord>, Long> {

        val now =
            System.currentTimeMillis()

        val currentWeekStart =
            WeightAnalytics.weekStartMillis(now)

        val records = buildList {

            previousKg?.let { weight ->

                add(
                    WeightRecord(
                        weightKg = weight,
                        recordedAtMillis =
                            currentWeekStart -
                                    7 * dayMillis +
                                    60 * 60 * 1000
                    )
                )
            }

            currentKg?.let { weight ->

                add(
                    WeightRecord(
                        weightKg = weight,
                        recordedAtMillis =
                            currentWeekStart +
                                    60 * 60 * 1000
                    )
                )
            }
        }

        return records to now
    }

    private fun messageFor(
        currentKg: Double?,
        previousKg: Double?
    ): String {

        val (records, now) =
            recordsFor(currentKg, previousKg)

        return WeightReminderMessage.build(
            records = records,
            nowMillis = now
        )
    }

    @Test
    fun message_reportsDecrease() {

        assertEquals(
            "Tu promedio fue 70.2 kg: bajó 0.4 kg frente a la semana anterior.",
            messageFor(
                currentKg = 70.2,
                previousKg = 70.6
            )
        )
    }

    @Test
    fun message_reportsIncrease() {

        assertEquals(
            "Tu promedio fue 70.6 kg: subió 0.4 kg frente a la semana anterior.",
            messageFor(
                currentKg = 70.6,
                previousKg = 70.2
            )
        )
    }

    @Test
    fun message_reportsStableWeek() {

        assertEquals(
            "Tu promedio fue 70.3 kg: se mantiene estable.",
            messageFor(
                currentKg = 70.3,
                previousKg = 70.2
            )
        )
    }

    @Test
    fun message_invitesFirstRecordWhenEmpty() {

        assertEquals(
            "Es un buen momento para registrar tu peso y ver tu resumen semanal.",
            messageFor(
                currentKg = null,
                previousKg = null
            )
        )
    }

    @Test
    fun message_handlesWeekWithoutComparison() {

        assertEquals(
            "Tu promedio fue 70.2 kg. Registra tu peso para comparar con la semana anterior.",
            messageFor(
                currentKg = 70.2,
                previousKg = null
            )
        )
    }
}
