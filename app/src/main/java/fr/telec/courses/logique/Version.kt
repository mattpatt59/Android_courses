package fr.telec.courses.logique

/** Comparaison des numéros de version (« 1.2.0 », avec ou sans « v » devant). */
object Version {

    /** Renvoie les nombres du numéro de version, ou null s'il est illisible. */
    fun lire(texte: String): List<Int>? {
        val morceaux = texte.trim().removePrefix("v").split(".")
        val nombres = morceaux.map { it.toIntOrNull() }
        if (nombres.any { it == null || it < 0 }) {
            return null
        }
        return nombres.filterNotNull()
    }

    /** Vrai si [publiee] est plus récente que [installee]. Les nombres absents valent 0 (1.2 = 1.2.0). */
    fun plusRecente(publiee: List<Int>, installee: List<Int>): Boolean {
        for (i in 0 until maxOf(publiee.size, installee.size)) {
            val a = publiee.getOrElse(i) { 0 }
            val b = installee.getOrElse(i) { 0 }
            if (a != b) {
                return a > b
            }
        }
        return false
    }
}
