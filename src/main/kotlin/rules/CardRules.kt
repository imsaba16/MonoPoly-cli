package rules

import configs.Language.t
import constants.CardSetType
import model.Card

class CardRules {
    fun cardList(): List<Card> = listOf(

        Card("Guwahati", t(CardSetType.BROWN.name), 60, listOf(2, 10, 30, 90, 160, 250)),
        Card("Bhubaneshwar", t(CardSetType.BROWN.name), 60, listOf(4, 20, 60, 180, 320, 450)),

        Card("Panaji", t(CardSetType.LIGHT_BLUE.name), 100, listOf(6, 30, 90, 270, 400, 550)),
        Card("Agra", t(CardSetType.LIGHT_BLUE.name), 100, listOf(6, 30, 90, 270, 400, 550)),
        Card("Vadodara", t(CardSetType.LIGHT_BLUE.name), 120, listOf(8, 40, 100, 300, 450, 600)),

        Card("Ludhiana", t(CardSetType.PINK.name), 140, listOf(10, 50, 150, 450, 625, 750)),
        Card("Patna", t(CardSetType.PINK.name), 140, listOf(10, 50, 150, 450, 625, 750)),
        Card("Bhopal", t(CardSetType.PINK.name), 160, listOf(12, 60, 180, 500, 700, 900)),

        Card("Indore", t(CardSetType.ORANGE.name), 180, listOf(14, 70, 200, 550, 750, 950)),
        Card("Nagpur", t(CardSetType.ORANGE.name), 180, listOf(14, 70, 200, 550, 750, 950)),
        Card("Kochi", t(CardSetType.ORANGE.name), 200, listOf(16, 80, 220, 600, 800, 1000)),

        Card("Lucknow", t(CardSetType.RED.name), 220, listOf(18, 90, 250, 700, 875, 1050)),
        Card("Chandigarh", t(CardSetType.RED.name), 220, listOf(18, 90, 250, 700, 875, 1050)),
        Card("Jaipur", t(CardSetType.RED.name), 240, listOf(20, 100, 300, 750, 925, 1100)),

        Card("Pune", t(CardSetType.YELLOW.name), 260, listOf(22, 110, 330, 800, 975, 1150)),
        Card("Hyderabad", t(CardSetType.YELLOW.name), 260, listOf(22, 110, 330, 800, 975, 1150)),
        Card("Ahmedabad", t(CardSetType.YELLOW.name), 280, listOf(24, 120, 360, 850, 1025, 1200)),

        Card("Kolkata", t(CardSetType.GREEN.name), 300, listOf(26, 130, 390, 900, 1100, 1275)),
        Card("Chennai", t(CardSetType.GREEN.name), 300, listOf(26, 130, 390, 900, 1100, 1275)),
        Card("Bengaluru", t(CardSetType.GREEN.name), 320, listOf(28, 150, 450, 1000, 1200, 1400)),

        Card("Delhi", t(CardSetType.BLUE.name), 350, listOf(35, 175, 500, 1100, 1300, 1500)),
        Card("Mumbai", t(CardSetType.BLUE.name), 400, listOf(50, 200, 600, 1400, 1700, 2000)),
        Card(
            name = "Chhatrapati Shivaji Terminus",
            cardSetType = t(CardSetType.TRANSPORT.name),
            price = 200,
        ),
        Card(
            name = "Chennai Central",
            cardSetType = t(CardSetType.TRANSPORT.name),
            price = 200,
        ),
        Card(
            name = "Howrah",
            cardSetType = t(CardSetType.TRANSPORT.name),
            price = 200,
        ),
        Card(
            name = "New Delhi",
            cardSetType = t(CardSetType.TRANSPORT.name),
            price = 200,
        ),

        Card(
            name = "Electric Company",
            cardSetType = t(CardSetType.UTILITIES.name),
            price = 150,
        ),
        Card(
            name = "Water Works",
            cardSetType = t(CardSetType.UTILITIES.name),
            price = 150,
        )
    )

    fun transportRent(countOwned: Int) : Int {
        return when (countOwned) {
            1 -> 25
            2 -> 50
            3 -> 100
            4 -> 200
            else -> 0
        }
    }
}