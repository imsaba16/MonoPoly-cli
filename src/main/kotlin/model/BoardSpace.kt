package model

sealed class BoardSpace {

    data object Go : BoardSpace()

    data class Property(val card: Card) : BoardSpace()

    data object Chance : BoardSpace()

    data object CommunityChest : BoardSpace()

    data class Tax(val amount: Int) : BoardSpace()

    data object Jail : BoardSpace()

    data object FreeParking : BoardSpace()

    data object GoToJail : BoardSpace()
}