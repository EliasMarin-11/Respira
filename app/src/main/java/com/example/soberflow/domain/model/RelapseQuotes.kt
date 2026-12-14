package com.example.soberflow.domain.model

/**
 * Provides the collection of 22 empathetic and resilient motivational quotes
 * displayed during the relapse reflection screen (HU-23).
 */
object RelapseQuotes {
    private val quotes = listOf(
        "Registrar este momento ya es parte de cuidarte.",
        "Un tropiezo es un dato, no una sentencia.",
        "No estás volviendo a cero; estás continuando con más información.",
        "Hoy ha sido así. Mañana es otro punto de partida.",
        "Aceptar lo que pasó sin castigarte también es avanzar.",
        "La honestidad contigo mismo aquí cuenta más que la racha.",
        "Una pausa no borra todo lo que has recorrido.",
        "Lo importante no es no caer nunca, sino volver a elegir tu rumbo.",
        "Cada día ofrece una nueva oportunidad de empezar de nuevo.",
        "Soltar la culpa abre espacio para el siguiente paso.",
        "Seguimos desde aquí, con calma y sin prisas.",
        "Volver a intentarlo hoy sigue siendo un avance.",
        "Un paso atrás no anula el camino.",
        "Respira. Sigues aquí.",
        "Registrar es avanzar.",
        "Hoy cuenta. Mañana también.",
        "Calma y continuidad.",
        "Vuelve a empezar, a tu ritmo.",
        "¿Qué te ayudaría hoy a dar un pequeño paso seguro?",
        "Anotar lo ocurrido te ayuda a entender qué necesitas ahora.",
        "No hace falta resolver todo hoy; basta con cuidar el siguiente momento.",
        "Cada registro es una forma de acompañarte, no de juzgarte."
    )

    /**
     * Returns a random motivational quote from the catalog.
     */
    fun getRandomQuote(): String {
        return quotes.random()
    }
}
