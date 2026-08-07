package rules

import constants.PlayerToken
import model.Player
import model.AiPersonality

class PlayerFactory {

    fun createPlayers(): List<Player> {
        println("Enter your name:")
        val name = readln().trim()

        val token = chooseToken()
        val customColor = chooseColor()

        println()
        println("Enter number of AI opponents (1 to 5):")
        var opponentCount = 3
        while (true) {
            print("> ")
            val input = readln().trim().toIntOrNull()
            if (input != null && input in 1..5) {
                opponentCount = input
                break
            }
            println("Please enter a number between 1 and 5.")
        }

        val availableTokens = PlayerToken.entries.toMutableList()
        availableTokens.remove(token)

        val colorsPool = mutableListOf(
            "\u001b[32m", // Green
            "\u001b[36m", // Cyan
            "\u001b[35m", // Magenta
            "\u001b[33m", // Yellow
            "\u001b[34m", // Blue
            "\u001b[31m", // Red
            "\u001b[95m", // Light Pink
            "\u001b[96m"  // Light Cyan
        )
        colorsPool.remove(customColor)
        colorsPool.shuffle()

        val aiNames = mutableListOf(
            "Aarav", "Priya", "Rohan", "Ananya", "Vikram",
            "Sneha", "Arjun", "Kavya", "John", "Emily",
            "Michael", "Sophia", "James", "Olivia"
        ).apply { shuffle() }

        val players = mutableListOf<Player>()

        players += Player(
            name = name,
            token = token,
            isAi = false,
            customColor = customColor
        )

        repeat(opponentCount) {
            val aiName = aiNames.removeFirst()
            val personality = when (aiName) {
                "Rohan", "Aarav", "Arjun", "Michael", "James" -> AiPersonality.AGGRESSIVE
                "Priya", "Sneha", "Kavya", "Emily", "Sophia", "Olivia" -> AiPersonality.CONSERVATIVE
                else -> AiPersonality.BALANCED
            }
            players += Player(
                name = aiName,
                token = availableTokens.removeAt(
                    (availableTokens.indices).random()
                ),
                isAi = true,
                personality = personality,
                customColor = colorsPool.removeFirstOrNull() ?: "\u001b[0m"
            )
        }

        return players.shuffled()
    }

    private fun chooseToken(): PlayerToken {
        println()
        println("Choose your token:")
        PlayerToken.entries.forEachIndexed { index, token ->
            println("${index + 1}. $token")
        }
        while (true) {
            print("> ")
            val choice = readln().toIntOrNull()
            if (choice != null && choice in 1..PlayerToken.entries.size) {
                return PlayerToken.entries[choice - 1]
            }
            println("Invalid choice.")
        }
    }

    private fun chooseColor(): String {
        println()
        println("Choose your highlighted text color:")
        val colors = listOf(
            "\u001b[32m" to "Green",
            "\u001b[36m" to "Cyan",
            "\u001b[35m" to "Magenta",
            "\u001b[33m" to "Yellow",
            "\u001b[34m" to "Blue"
        )
        colors.forEachIndexed { index, pair ->
            println("${index + 1}. ${pair.first}${pair.second}\u001b[0m")
        }
        while (true) {
            print("> ")
            val choice = readln().toIntOrNull()
            if (choice != null && choice in 1..colors.size) {
                return colors[choice - 1].first
            }
            println("Invalid choice.")
        }
    }
}