package com.amaro.vitatrack.domain.weight

import com.amaro.vitatrack.domain.model.WeightRecord
import java.util.Locale

object WeightReminderMessage {

    fun build(
        records: List<WeightRecord>,
        nowMillis: Long = System.currentTimeMillis()
    ): String {

        val summary = WeightAnalytics.summarize(
            records = records,
            nowMillis = nowMillis
        )

        val currentAverage =
            summary.currentAverageKg
                ?: return "Es un buen momento para registrar tu peso y ver tu resumen semanal."

        val formattedAverage = formatKg(
            currentAverage
        )

        val difference =
            summary.absoluteDifferenceKg

        return when (summary.trend) {

            WeightTrend.DECREASING -> {

                if (difference == null) {

                    "Tu promedio fue $formattedAverage kg."

                } else {

                    "Tu promedio fue $formattedAverage kg: " +
                            "bajó ${formatKg(difference)} kg " +
                            "frente a la semana anterior."
                }
            }

            WeightTrend.INCREASING -> {

                if (difference == null) {

                    "Tu promedio fue $formattedAverage kg."

                } else {

                    "Tu promedio fue $formattedAverage kg: " +
                            "subió ${formatKg(difference)} kg " +
                            "frente a la semana anterior."
                }
            }

            WeightTrend.STABLE ->
                "Tu promedio fue $formattedAverage kg: " +
                        "se mantiene estable."

            WeightTrend.UNKNOWN ->
                "Tu promedio fue $formattedAverage kg. " +
                        "Registra tu peso para comparar con " +
                        "la semana anterior."
        }
    }

    private fun formatKg(
        value: Double
    ): String {

        return String.format(
            Locale.US,
            "%.1f",
            WeightAnalytics.roundToTenths(value)
        )
    }
}
