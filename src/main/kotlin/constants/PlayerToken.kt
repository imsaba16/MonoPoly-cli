package constants

enum class PlayerToken(val emoji: String) {
    CAR("🚗"),
    BIKE("🏍️"),
    PLANE("✈️"),
    SHIP("🚢"),
    BUS("🚌"),
    TRAIN("🚂"),
    DOVE("🕊️"),
    EAGLE("🦅"),
    LION("🦁"),
    WOLF("🐺"),
    DOG("🐕"),
    CAT("🐈"),
    HAT("🎩"),
    CROWN("👑");

    override fun toString(): String {
        return "$emoji ${name.lowercase().replaceFirstChar { it.uppercase() }}"
    }
}