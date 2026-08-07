package constants

enum class BuildingType {
    HOUSE,
    HOTEL;

    override fun toString(): String {
        return name.lowercase()
            .replaceFirstChar { it.uppercase() }
    }
}