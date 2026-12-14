package com.example.soberflow.util

import java.util.Locale

/**
 * Funciones de extensión y utilidades para el formateo elegante de métricas financieras y temporales (HU-02, HU-04, HU-11).
 */
object Formatters {

    /**
     * Convierte un valor numérico de dinero a cadena formateada con símbolo de moneda.
     * Ejemplo: formatCurrency(150.5, "€") -> "150,50 €"
     */
    fun formatCurrency(amount: Double, currencySymbol: String = "€"): String {
        val formattedNumber = String.format(Locale.getDefault(), "%.2f", amount)
        return "$formattedNumber $currencySymbol"
    }

    /**
     * Convierte una cantidad de minutos a formato compuesto legible (días, horas, minutos).
     * Ejemplo: formatMinutes(120) -> "2h 0m"
     * Ejemplo: formatMinutes(1500) -> "1d 1h 0m"
     * Ejemplo: formatMinutes(45) -> "45m"
     */
    fun formatMinutes(totalMinutes: Long): String {
        if (totalMinutes <= 0) return "0m"

        val days = totalMinutes / (24 * 60)
        val hours = (totalMinutes % (24 * 60)) / 60
        val mins = totalMinutes % 60

        return when {
            days > 0 -> "${days}d ${hours}h ${mins}m"
            hours > 0 -> "${hours}h ${mins}m"
            else -> "${mins}m"
        }
    }
}
