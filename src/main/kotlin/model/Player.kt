package model

import constants.PlayerToken
import network.PlayerConnection

enum class AiPersonality {
    AGGRESSIVE,
    CONSERVATIVE,
    BALANCED
}

data class Player(
    val name: String,
    val token: PlayerToken,
    var isAi: Boolean = true,
    var cash: Int = 1500,
    val properties: MutableList<Card> = mutableListOf(),
    var position: Int = 0,
    var inJail: Boolean = false,
    var jailCards: Int = 0,
    var jailTurns: Int = 0,
    var personality: AiPersonality = AiPersonality.BALANCED,
    val originalPersonality: AiPersonality = personality,
    
    // Custom highlight coloring
    var customColor: String = "\u001b[0m",
    
    // Game stats
    var statsCashEarned: Int = 1500,
    var statsRentPaid: Int = 0,
    var statsRentCollected: Int = 0,
    var statsTimesInJail: Int = 0,
    var statsPropertiesMortgaged: Int = 0,

    // Networking
    var connection: PlayerConnection = PlayerConnection(),
    
    // UI Capabilities
    var supportsAnsi: Boolean = true
)