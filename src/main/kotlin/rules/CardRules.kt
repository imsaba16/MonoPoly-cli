package rules

import configs.Language.t
import constants.CardSetType
import constants.BoardTheme
import model.Card

class CardRules(private val theme: BoardTheme = BoardTheme.INDIA) {
    fun cardList(): List<Card> {
        val names = theme.propertyNames
        return listOf(
            Card(names[0], t(CardSetType.BROWN.name), 60, listOf(2, 10, 30, 90, 160, 250)),
            Card(names[1], t(CardSetType.BROWN.name), 60, listOf(4, 20, 60, 180, 320, 450)),

            Card(names[2], t(CardSetType.LIGHT_BLUE.name), 100, listOf(6, 30, 90, 270, 400, 550)),
            Card(names[3], t(CardSetType.LIGHT_BLUE.name), 100, listOf(6, 30, 90, 270, 400, 550)),
            Card(names[4], t(CardSetType.LIGHT_BLUE.name), 120, listOf(8, 40, 100, 300, 450, 600)),

            Card(names[5], t(CardSetType.PINK.name), 140, listOf(10, 50, 150, 450, 625, 750)),
            Card(names[6], t(CardSetType.PINK.name), 140, listOf(10, 50, 150, 450, 625, 750)),
            Card(names[7], t(CardSetType.PINK.name), 160, listOf(12, 60, 180, 500, 700, 900)),

            Card(names[8], t(CardSetType.ORANGE.name), 180, listOf(14, 70, 200, 550, 750, 950)),
            Card(names[9], t(CardSetType.ORANGE.name), 180, listOf(14, 70, 200, 550, 750, 950)),
            Card(names[10], t(CardSetType.ORANGE.name), 200, listOf(16, 80, 220, 600, 800, 1000)),

            Card(names[11], t(CardSetType.RED.name), 220, listOf(18, 90, 250, 700, 875, 1050)),
            Card(names[12], t(CardSetType.RED.name), 220, listOf(18, 90, 250, 700, 875, 1050)),
            Card(names[13], t(CardSetType.RED.name), 240, listOf(20, 100, 300, 750, 925, 1100)),

            Card(names[14], t(CardSetType.YELLOW.name), 260, listOf(22, 110, 330, 800, 975, 1150)),
            Card(names[15], t(CardSetType.YELLOW.name), 260, listOf(22, 110, 330, 800, 975, 1150)),
            Card(names[16], t(CardSetType.YELLOW.name), 280, listOf(24, 120, 360, 850, 1025, 1200)),

            Card(names[17], t(CardSetType.GREEN.name), 300, listOf(26, 130, 390, 900, 1100, 1275)),
            Card(names[18], t(CardSetType.GREEN.name), 300, listOf(26, 130, 390, 900, 1100, 1275)),
            Card(names[19], t(CardSetType.GREEN.name), 320, listOf(28, 150, 450, 1000, 1200, 1400)),

            Card(names[20], t(CardSetType.BLUE.name), 350, listOf(35, 175, 500, 1100, 1300, 1500)),
            Card(names[21], t(CardSetType.BLUE.name), 400, listOf(50, 200, 600, 1400, 1700, 2000)),
            Card(
                name = names[22],
                cardSetType = t(CardSetType.TRANSPORT.name),
                price = 200,
            ),
            Card(
                name = names[23],
                cardSetType = t(CardSetType.TRANSPORT.name),
                price = 200,
            ),
            Card(
                name = names[24],
                cardSetType = t(CardSetType.TRANSPORT.name),
                price = 200,
            ),
            Card(
                name = names[25],
                cardSetType = t(CardSetType.TRANSPORT.name),
                price = 200,
            ),

            Card(
                name = names[26],
                cardSetType = t(CardSetType.UTILITIES.name),
                price = 150,
            ),
            Card(
                name = names[27],
                cardSetType = t(CardSetType.UTILITIES.name),
                price = 150,
            )
        )
    }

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