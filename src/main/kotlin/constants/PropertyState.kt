package constants

enum class PropertyState {
    UNOWNED,
    OWNED,
    MORTGAGE;

    override fun toString(): String {
        return name.lowercase()
            .replaceFirstChar { it.uppercase() }
    }
}