package game

import model.Player

class TurnManager(
    players: List<Player>
) {

    private val players = players.toMutableList()
    private var currentIndex = 0

    private var doublesCount = 0

    fun reorderPlayers(newOrder: List<Player>) {
        players.clear()
        players.addAll(newOrder)
        currentIndex = 0
    }


    val currentPlayer: Player
        get() = players[currentIndex]

    fun nextPlayer(): Player {

        if (players.isEmpty())
            throw IllegalStateException("No players remaining.")

        currentIndex = (currentIndex + 1) % players.size

        return currentPlayer
    }

    fun removePlayer(player: Player) {

        val index = players.indexOf(player)

        if (index == -1)
            return

        players.removeAt(index)

        if (players.isEmpty()) {
            currentIndex = 0
            return
        }

        if (currentIndex >= players.size)
            currentIndex = 0

        if (index < currentIndex)
            currentIndex--
    }

    fun activePlayers(): List<Player> =
        players.toList()

    fun winner(): Player? =
        if (players.size == 1) players.first() else null

    fun isGameOver(): Boolean =
        players.size <= 1

    fun endTurn(rolledDouble: Boolean) {

        if (rolledDouble) {

            doublesCount++

            if (doublesCount == 3) {
                // Send player to jail
                doublesCount = 0
                currentIndex = (currentIndex + 1) % players.size
            }

            // otherwise same player rolls again

        } else {

            doublesCount = 0
            currentIndex = (currentIndex + 1) % players.size
        }
    }
}