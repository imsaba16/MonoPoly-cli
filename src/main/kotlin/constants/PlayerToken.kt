package constants

enum class PlayerToken {
    CAR,
    BIKE,
    PLANE,
    SHIP,
    BUS,
    TRAIN,
    DOVE,
    EAGLE,
    LION,
    WOLF,
    DOG,
    CAT,
    HAT,
    CROWN;

    override fun toString(): String {
        return name.lowercase()
            .replaceFirstChar { it.uppercase() }
    }
}