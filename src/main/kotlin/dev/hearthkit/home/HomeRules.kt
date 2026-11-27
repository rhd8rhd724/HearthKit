package dev.hearthkit.home

/** Pure rules for home names and limits — no Bukkit types, so they are easy to unit test. */
object HomeRules {
    const val DEFAULT_NAME = "home"
    const val MAX_NAME_LENGTH = 16

    private val VALID_NAME = Regex("[a-z0-9_-]{1,$MAX_NAME_LENGTH}")

    /** Returns the cleaned-up name, the default name when none is given, or null if it is invalid. */
    fun normalize(raw: String?): String? {
        val name = raw?.trim()?.lowercase()?.ifEmpty { null } ?: DEFAULT_NAME
        return name.takeIf { VALID_NAME.matches(it) }
    }

    /** Overwriting an existing home is always allowed; a new one needs a free slot. */
    fun canCreate(existing: Set<String>, name: String, limit: Int): Boolean =
        name in existing || existing.size < limit
}
