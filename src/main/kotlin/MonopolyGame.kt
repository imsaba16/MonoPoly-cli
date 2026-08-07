import model.Player
import game.TurnManager
import model.BoardSpace
import model.Card
import model.ChanceCard
import constants.PropertyState
import rules.BoardRules
import rules.CardRules
import rules.ChancesRules
import rules.Dice
import rules.PlayerFactory
import rules.PlayerRules
import kotlin.math.abs
import configs.Language.t

object Color {
    const val RESET = "\u001b[0m"
    const val BOLD = "\u001b[1m"
    
    // UI elements
    const val HEADER = "\u001b[38;5;51m"  // Cyan
    const val CASH = "\u001b[38;5;82m"    // Bright Green
    const val ALERT = "\u001b[38;5;196m"   // Red
    const val GOLD = "\u001b[38;5;220m"    // Gold/Yellow
    const val MUTED = "\u001b[38;5;245m"   // Muted Gray
    
    fun forGroup(group: String): String {
        val g = group.lowercase()
        return when {
            g.contains("brown") || g.contains("marrón") -> "\u001b[38;5;94m"        // Brown
            g.contains("light blue") || g.contains("azul claro") -> "\u001b[38;5;117m" // Light Blue
            g.contains("pink") || g.contains("rosa") -> "\u001b[38;5;201m"          // Pink
            g.contains("orange") || g.contains("naranja") -> "\u001b[38;5;208m"     // Orange
            g.contains("red") || g.contains("rojo") -> "\u001b[38;5;196m"           // Red
            g.contains("yellow") || g.contains("amarillo") -> "\u001b[38;5;226m"     // Yellow
            g.contains("green") || g.contains("verde") -> "\u001b[38;5;46m"          // Green
            g.contains("blue") || g.contains("azul") -> "\u001b[38;5;27m"           // Blue
            else -> "\u001b[38;5;246m" // gray for railroads/utilities
        }
    }
}

class MonopolyGame {

    private var selectedTheme = constants.BoardTheme.INDIA
    private var cards: List<Card> = emptyList()
    private var board: List<BoardSpace> = emptyList()

    private val chanceDeck = ChancesRules()
        .chanceList()
        .shuffled()
        .toMutableList()

    private val communityChestDeck = ChancesRules()
        .chanceList()
        .shuffled()
        .toMutableList()

    private val players =
        PlayerFactory().createPlayers()

    private val turnManager =
        TurnManager(players)

    private val dice = Dice()
    private var consecutiveDoubles = 0
    private var lastPlayer: Player? = null
    private var bankHouses = 32
    private var bankHotels = 12
    private val chanceDiscard = mutableListOf<ChanceCard>()
    private val communityChestDiscard = mutableListOf<ChanceCard>()
    private var isShortGame = false

    fun start() {
        println("${Color.HEADER}${Color.BOLD}=== Monopoly ===${Color.RESET}")
        chooseBoardTheme()
        cards = CardRules(selectedTheme).cardList()
        board = BoardRules(cards).board()

        println("Select Game Mode:")
        println("1. Standard Monopoly Rules")
        println("2. Short Game Rules (3 random properties dealt, hotels require only 3 houses)")
        print("> ")
        val modeChoice = readln().trim().toIntOrNull()
        isShortGame = (modeChoice == 2)

        determineTurnOrder()

        if (isShortGame) {
            println("\n⚡ Dealing 3 random properties to each player...")
            val shuffledProps = cards.shuffled().toMutableList()
            for (p in turnManager.activePlayers()) {
                for (i in 0 until 3) {
                    if (shuffledProps.isNotEmpty()) {
                        val card = shuffledProps.removeFirst()
                        card.owner = p
                        card.propertyState = PropertyState.OWNED
                        p.properties.add(card)
                        val color = Color.forGroup(card.cardSetType)
                        println("  - ${p.name} received ${color}${card.name}${Color.RESET}")
                    }
                }
            }
            println()
        }

        while (!turnManager.isGameOver()) {
            val player = turnManager.currentPlayer
            if (player.cash >= 0) {
                playTurn(player)
            } else {
                endPlayerTurn(player, false)
            }
        }

        println()
        println("${Color.HEADER}==================================================${Color.RESET}")
        println("${Color.HEADER}🏆🏆🏆 GAME OVER 🏆🏆🏆${Color.RESET}")
        val winner = turnManager.winner()
        if (winner != null) {
            println("Winner: ${winner.name}! 🎉")
        }
        println()
        println("${Color.HEADER}=== FINAL LEADERBOARD & STATS ===${Color.RESET}")
        val sortedPlayers = players.sortedByDescending { p ->
            if (p.cash < 0) -1 else p.cash + p.properties.sumOf { it.price } + p.properties.sumOf { it.buildingCount * getHouseCost(it) }
        }
        sortedPlayers.forEachIndexed { idx, p ->
            val netWorth = if (p.cash < 0) "BANKRUPT" else "$${p.cash + p.properties.sumOf { it.price } + p.properties.sumOf { it.buildingCount * getHouseCost(it) }}"
            val status = if (p.isAi) "AI (${p.personality})" else "Human"
            println("${idx + 1}. ${p.name} ($status)")
            println("   Net Worth      : ${Color.GOLD}$netWorth${Color.RESET}")
            println("   Final Cash     : ${Color.CASH}$${if (p.cash < 0) 0 else p.cash}${Color.RESET}")
            println("   Cash Earned    : ${Color.CASH}$${p.statsCashEarned}${Color.RESET}")
            println("   Rent Paid      : ${Color.ALERT}$${p.statsRentPaid}${Color.RESET}")
            println("   Rent Collected : ${Color.CASH}$${p.statsRentCollected}${Color.RESET}")
            println("   Times in Jail  : ${p.statsTimesInJail}")
            println("   Mortgaged Props: ${p.statsPropertiesMortgaged}")
            println()
        }
        println("${Color.HEADER}==================================================${Color.RESET}")
    }

    private fun playTurn(player: Player) {
        clearScreen(player)
        if (player.isAi) {
            val oldPers = player.personality
            val newPers = determineAdaptivePersonality(player)
            if (newPers != oldPers) {
                player.personality = newPers
            }
        }

        if (!player.isAi) {
            println()
            println("==================================================")
            println("🔄 NEXT UP: ${player.name}'s turn (Token: ${player.token})")
            println("Pass the control/keyboard to ${player.name}.")
            println("Press ENTER when ${player.name} is ready...")
            println("==================================================")
            readln(player)
        }

        if (player != lastPlayer) {
            consecutiveDoubles = 0
            lastPlayer = player
        }

        println()
        println("${Color.HEADER}==================================================${Color.RESET}")
        println("${Color.BOLD}${player.name}${Color.RESET}'s turn (Token: ${Color.BOLD}${player.token}${Color.RESET})")
        println("Cash     : ${Color.CASH}$${player.cash}${Color.RESET}")
        println("Position : ${player.position} (${getSpaceNameColor(board[player.position])})")
        println("${Color.HEADER}--------------------------------------------------${Color.RESET}")

        if (player.inJail) {
            handleJailTurn(player)
            return
        }

        if (player.isAi) {
            runAiUnmortgageCheck(player)
            runAiTradeProposal(player)
            runAiBuildCheck(player)
        } else {
            runHumanPreRollMenu(player)
        }

        val (d1, d2) = rollDiceWithAnimation()
        val total = d1 + d2

        if (d1 == d2) {
            consecutiveDoubles++
            if (consecutiveDoubles == 3) {
                println("${Color.ALERT}${Color.BOLD}Three doubles in a row! Going directly to Jail! ⛓️${Color.RESET}")
                consecutiveDoubles = 0
                sendToJail(player)
                endPlayerTurn(player, false)
                return
            }
        } else {
            consecutiveDoubles = 0
        }

        move(player, total)
        resolveSpace(player, total)

        endPlayerTurn(player, d1 == d2)
    }

    private fun endPlayerTurn(player: Player, rolledDouble: Boolean) {
        if (!player.isAi && player.cash >= 0) {
            println("${Color.MUTED}Press ENTER to end your turn...${Color.RESET}")
            readln()
        }
        turnManager.endTurn(rolledDouble)
    }

    private fun handleJailTurn(player: Player) {
        var choice = 3
        if (player.isAi) {
            choice = when (player.personality) {
                model.AiPersonality.AGGRESSIVE -> {
                    when {
                        player.jailCards > 0 -> 2
                        player.cash >= 50 -> 1
                        else -> 3
                    }
                }
                model.AiPersonality.CONSERVATIVE -> {
                    val unownedCount = board.filterIsInstance<BoardSpace.Property>().count { it.card.owner == null }
                    if (unownedCount < 4) {
                        3
                    } else {
                        when {
                            player.jailCards > 0 -> 2
                            player.cash >= 50 -> 1
                            else -> 3
                        }
                    }
                }
                model.AiPersonality.BALANCED -> {
                    if (isEarlyGame()) {
                        when {
                            player.jailCards > 0 -> 2
                            player.cash >= 50 -> 1
                            else -> 3
                        }
                    } else {
                        3
                    }
                }
            }
            println("AI ${player.name} chooses option $choice to get out of Jail.")
        } else {
            println("${Color.ALERT}${Color.BOLD}You are in Jail.${Color.RESET} Choose an option:")
            println("1. Pay $50")
            println("2. Use Get Out of Jail Free card (Cards: ${player.jailCards})")
            println("3. Roll for doubles")
            while (true) {
                print("> ")
                val input = readln().trim().toIntOrNull()
                if (input != null && input in 1..3) {
                    if (input == 2 && player.jailCards == 0) {
                        println("${Color.ALERT}You don't have any Get Out of Jail Free cards.${Color.RESET}")
                        continue
                    }
                    choice = input
                    break
                }
                println("Invalid option.")
            }
        }

        when (choice) {
            1 -> {
                player.cash -= 50
                player.inJail = false
                player.jailTurns = 0
                println("${player.name} paid ${Color.ALERT}$50${Color.RESET} and is out of Jail!")
                val (d1, d2) = rollDiceWithAnimation()
                val total = d1 + d2
                move(player, total)
                resolveSpace(player, total)
                endPlayerTurn(player, d1 == d2)
            }
            2 -> {
                player.jailCards--
                player.inJail = false
                player.jailTurns = 0
                println("${player.name} used a ${Color.GOLD}Get Out of Jail Free${Color.RESET} card!")
                val (d1, d2) = rollDiceWithAnimation()
                val total = d1 + d2
                move(player, total)
                resolveSpace(player, total)
                endPlayerTurn(player, d1 == d2)
            }
            3 -> {
                val (d1, d2) = rollDiceWithAnimation()
                val total = d1 + d2
                consecutiveDoubles = 0
                if (d1 == d2) {
                    player.inJail = false
                    player.jailTurns = 0
                    println("Doubles! ${player.name} is ${Color.CASH}out of Jail!${Color.RESET}")
                    move(player, total)
                    resolveSpace(player, total)
                    endPlayerTurn(player, false)
                } else {
                    player.jailTurns++
                    if (player.jailTurns == 3) {
                        println("${Color.ALERT}${Color.BOLD}${player.name} failed doubles for the 3rd time! Forced to pay $50 fine to leave Jail.${Color.RESET}")
                        if (resolveDebt(player, 50)) {
                            player.cash -= 50
                            player.inJail = false
                            player.jailTurns = 0
                            move(player, total)
                            resolveSpace(player, total)
                            endPlayerTurn(player, false)
                        } else {
                            declareBankruptcy(player, null)
                        }
                    } else {
                        println("No doubles. ${player.name} stays in Jail (Turns in Jail: ${player.jailTurns}/3).")
                        endPlayerTurn(player, false)
                    }
                }
            }
        }
    }

    private fun move(player: Player, steps: Int) {
        val old = player.position
        player.position = (player.position + steps) % board.size

        if (old + steps >= board.size) {
            println("${player.name} passed ${Color.HEADER}${Color.BOLD}GO${Color.RESET} and collected ${Color.CASH}$200${Color.RESET}.")
            player.cash += 200
        }
        println("Landed on ${getSpaceNameColor(board[player.position])}")
    }

    private fun getSpaceNameColor(space: BoardSpace): String {
        return when (space) {
            is BoardSpace.Go -> "${Color.BOLD}${Color.HEADER}GO${Color.RESET}"
            is BoardSpace.Property -> {
                val color = Color.forGroup(space.card.cardSetType)
                "${color}${Color.BOLD}${space.card.name}${Color.RESET}"
            }
            is BoardSpace.Chance -> "${Color.GOLD}${Color.BOLD}Chance 🎲${Color.RESET}"
            is BoardSpace.CommunityChest -> "${Color.GOLD}${Color.BOLD}Community Chest 💼${Color.RESET}"
            is BoardSpace.Tax -> "${Color.ALERT}Tax ($${space.amount})${Color.RESET}"
            is BoardSpace.Jail -> "${Color.ALERT}${Color.BOLD}Jail ⛓️${Color.RESET}"
            is BoardSpace.FreeParking -> "${Color.HEADER}${Color.BOLD}Free Parking 🅿️${Color.RESET}"
            is BoardSpace.GoToJail -> "${Color.ALERT}${Color.BOLD}Go To Jail 🚨${Color.RESET}"
        }
    }

    private fun resolveSpace(player: Player, rollTotal: Int) {
        when(val tile = board[player.position]) {
            is BoardSpace.Property ->
                handleProperty(player, tile.card, rollTotal)
            is BoardSpace.Chance ->
                drawChance(player)
            is BoardSpace.CommunityChest ->
                drawCommunityChest(player)
            is BoardSpace.Tax -> {
                val taxAmt = if (tile.amount == 200) {
                    val netWorth = player.cash + player.properties.sumOf { it.price } + player.properties.sumOf { it.buildingCount * getHouseCost(it) }
                    val tenPercent = netWorth / 10
                    if (player.isAi) {
                        val choice = if (tenPercent < 200) tenPercent else 200
                        println("AI ${player.name} chooses to pay $${choice} Income Tax (10% net worth: $${tenPercent} vs flat $200).")
                        choice
                    } else {
                        println()
                        println("Income Tax! Choose payment option (Your Net Worth: ${Color.CASH}$${netWorth}${Color.RESET}):")
                        println("1. Pay flat $200")
                        println("2. Pay 10% of Net Worth ($${tenPercent})")
                        var amt = 200
                        while (true) {
                            print("> ")
                            val choice = readln().trim().toIntOrNull()
                            if (choice == 1) {
                                amt = 200
                                break
                            } else if (choice == 2) {
                                amt = tenPercent
                                break
                            }
                            println("Invalid selection. Enter 1 or 2.")
                        }
                        amt
                    }
                } else {
                    tile.amount
                }
                if (resolveDebt(player, taxAmt)) {
                    player.cash -= taxAmt
                    println("Paid ${Color.ALERT}$${taxAmt}${Color.RESET} tax.")
                } else {
                    declareBankruptcy(player, null)
                }
            }
            is BoardSpace.Go ->
                println("Landed on GO.")
            is BoardSpace.Jail ->
                println("Just Visiting Jail.")
            is BoardSpace.FreeParking ->
                println("Enjoying Free Parking.")
            is BoardSpace.GoToJail ->
                sendToJail(player)
        }
    }

    private fun handleProperty(player: Player, card: Card, rollTotal: Int) {
        val owner = card.owner
        val cardColor = Color.forGroup(card.cardSetType)
        if (owner == null) {
            var buy = false
            if (player.isAi) {
                if (player.cash >= card.price) {
                    val remainingCash = player.cash - card.price
                    val completesSet = completesSetForPlayer(player, card)
                    val blocksOpponent = blocksOpponentSet(player, card)
                    val safetyMargin = when (player.personality) {
                        model.AiPersonality.AGGRESSIVE -> 50
                        model.AiPersonality.CONSERVATIVE -> 300
                        model.AiPersonality.BALANCED -> 150
                    }
                    if (remainingCash >= safetyMargin || completesSet || blocksOpponent) {
                        buy = true
                    } else {
                        println("AI ${player.name} decides not to buy ${cardColor}${card.name}${Color.RESET} to preserve cash reserve (Safety buffer: ${Color.CASH}$${safetyMargin}${Color.RESET}, Cash: ${Color.CASH}$${player.cash}${Color.RESET}).")
                    }
                }
            } else {
                println("${cardColor}${card.name}${Color.RESET} (${card.cardSetType}) is unowned. Buy it for ${Color.CASH}$${card.price}${Color.RESET}? (Y/N)")
                while (true) {
                    print("> ")
                    val ans = readln().trim().lowercase()
                    if (ans.startsWith("y")) {
                        buy = true
                        break
                    } else if (ans.startsWith("n")) {
                        break
                    }
                    println("Please enter Y or N.")
                }
            }

            if (buy && player.cash >= card.price) {
                player.cash -= card.price
                card.owner = player
                card.propertyState = PropertyState.OWNED
                player.properties.add(card)
                println("${Color.BOLD}${player.name}${Color.RESET} bought ${cardColor}${Color.BOLD}${card.name}${Color.RESET} for ${Color.CASH}$${card.price}${Color.RESET}!")
            } else {
                if (buy) {
                    println("${player.name} does not have enough cash to buy ${cardColor}${card.name}${Color.RESET}.")
                } else {
                    println("${player.name} declined to buy ${cardColor}${card.name}${Color.RESET}.")
                }
                runAuction(card)
            }
        } else if (owner == player) {
            if (player.isAi) {
                println("${player.name} already owns ${cardColor}${card.name}${Color.RESET}.")
            } else {
                println("You already own ${cardColor}${card.name}${Color.RESET}.")
            }
        } else if (card.isInMortgage) {
            println("${cardColor}${card.name}${Color.RESET} owned by ${owner.name} is mortgaged. No rent is due.")
        } else {
            val rent = if (card.cardSetType == t("UTILITIES")) {
                println("${player.name} landed on ${cardColor}${card.name}${Color.RESET} owned by ${owner.name}.")
                println("Rolling dice again on the spot to determine Utility rent...")
                val (u1, u2) = dice.roll()
                val total = u1 + u2
                println("Utility roll: $u1 + $u2 = $total")
                calculateRent(card, owner, total)
            } else {
                calculateRent(card, owner, rollTotal)
            }
            println("${player.name} landed on ${cardColor}${card.name}${Color.RESET} owned by ${owner.name}. Rent: ${Color.ALERT}$${rent}${Color.RESET}")
            if (resolveDebt(player, rent)) {
                player.cash -= rent
                owner.cash += rent
                player.statsRentPaid += rent
                owner.statsRentCollected += rent
                owner.statsCashEarned += rent
                println("${player.name} paid ${Color.CASH}$${rent}${Color.RESET} to ${owner.name}.")
            } else {
                declareBankruptcy(player, owner)
            }
        }
    }

    private fun calculateRent(card: Card, owner: Player, rollTotal: Int): Int {
        val rules = CardRules()
        return when (card.cardSetType) {
            t("TRANSPORT") -> {
                val count = owner.properties.count { it.cardSetType == t("TRANSPORT") }
                rules.transportRent(count)
            }
            t("UTILITIES") -> {
                val count = owner.properties.count { it.cardSetType == t("UTILITIES") }
                if (count == 1) rollTotal * 4 else rollTotal * 10
            }
            else -> {
                if (card.buildingCount > 0) {
                    val idx = if (isShortGame && card.buildingCount == 4) 5 else card.buildingCount
                    card.rents.getOrNull(idx) ?: card.rents.lastOrNull() ?: 0
                } else {
                    val totalInGroup = cards.count { it.cardSetType == card.cardSetType }
                    val ownedInGroup = owner.properties.count { it.cardSetType == card.cardSetType }
                    if (totalInGroup == ownedInGroup) card.rents.first() * 2 else card.rents.first()
                }
            }
        }
    }

    private fun drawChance(player: Player) {
        if (chanceDeck.isEmpty()) {
            if (chanceDiscard.isEmpty()) return
            chanceDeck.addAll(chanceDiscard.shuffled())
            chanceDiscard.clear()
            println("Reshuffled the Chance deck discard pile into the drawing deck.")
        }
        val card = chanceDeck.removeFirst()
        println("${player.name} drew ${Color.GOLD}Chance${Color.RESET}: ${card.cardEffect}")
        resolveCardEffect(player, card)
        if (card.chanceCardType != constants.ChanceCardType.SPECIAL) {
            chanceDiscard.add(card)
        }
    }

    private fun drawCommunityChest(player: Player) {
        if (communityChestDeck.isEmpty()) {
            if (communityChestDiscard.isEmpty()) return
            communityChestDeck.addAll(communityChestDiscard.shuffled())
            communityChestDiscard.clear()
            println("Reshuffled the Community Chest discard pile into the drawing deck.")
        }
        val card = communityChestDeck.removeFirst()
        println("${player.name} drew ${Color.GOLD}Community Chest${Color.RESET}: ${card.cardEffect}")
        resolveCardEffect(player, card)
        if (card.chanceCardType != constants.ChanceCardType.SPECIAL) {
            communityChestDiscard.add(card)
        }
    }

    private fun resolveCardEffect(player: Player, card: ChanceCard) {
        when (card.chanceCardType) {
            constants.ChanceCardType.MOVEMENT -> {
                if (card.value == 200) {
                    player.position = 0
                    player.cash += 200
                    println("${player.name} is now on GO and collected ${Color.CASH}$200${Color.RESET}.")
                } else {
                    if (card.cardEffect.contains("Jail") || card.cardEffect.contains("cárcel")) {
                        sendToJail(player)
                    }
                }
            }
            constants.ChanceCardType.RECEIVE_MONEY -> {
                val amt = card.value ?: 0
                player.cash += amt
                println("${player.name} received ${Color.CASH}$${amt}${Color.RESET}.")
            }
            constants.ChanceCardType.PAY_MONEY -> {
                val amt = abs(card.value ?: 0)
                if (resolveDebt(player, amt)) {
                    player.cash -= amt
                    println("${player.name} paid ${Color.ALERT}$${amt}${Color.RESET}.")
                } else {
                    declareBankruptcy(player, null)
                }
            }
            constants.ChanceCardType.RECEIVE_MONEY_PLAYERS -> {
                val amt = card.value ?: 50
                var totalCollected = 0
                turnManager.activePlayers().forEach { other: Player ->
                    if (other != player) {
                        other.cash -= amt
                        totalCollected += amt
                    }
                }
                player.cash += totalCollected
                println("${player.name} collected ${Color.CASH}$${amt}${Color.RESET} from each player.")
            }
            constants.ChanceCardType.PROPERTY_PAY -> {
                val maxBuildings = if (isShortGame) 4 else 5
                val cost = player.properties.sumOf { card ->
                    if (card.buildingCount == maxBuildings) 100 else card.buildingCount * 25
                }
                if (resolveDebt(player, cost)) {
                    player.cash -= cost
                    println("${player.name} paid ${Color.ALERT}$${cost}${Color.RESET} for street repairs.")
                } else {
                    declareBankruptcy(player, null)
                }
            }
            constants.ChanceCardType.SPECIAL -> {
                player.jailCards++
                println("${player.name} received a ${Color.GOLD}Get Out of Jail Free${Color.RESET} card.")
            }
            constants.ChanceCardType.MOVEMENT_UTILITY -> {
                var steps = 1
                var targetPos = (player.position + steps) % board.size
                while (true) {
                    val space = board[targetPos]
                    if (space is BoardSpace.Property && space.card.cardSetType == t("UTILITIES")) {
                        break
                    }
                    steps++
                    targetPos = (player.position + steps) % board.size
                }
                move(player, steps)
                val space = board[player.position] as BoardSpace.Property
                val card = space.card
                val owner = card.owner
                val cardColor = Color.forGroup(card.cardSetType)
                if (owner == null) {
                    handleProperty(player, card, 0)
                } else if (owner == player) {
                    if (player.isAi) {
                        println("${player.name} already owns ${cardColor}${card.name}${Color.RESET}.")
                    } else {
                        println("You already own ${cardColor}${card.name}${Color.RESET}.")
                    }
                } else if (card.isInMortgage) {
                    println("${cardColor}${card.name}${Color.RESET} owned by ${owner.name} is mortgaged. No rent is due.")
                } else {
                    println("Rolling dice to determine Utility rent (10x the roll)...")
                    val (r1, r2) = dice.roll()
                    val total = r1 + r2
                    val rent = total * 10
                    println("Utility roll: $r1 + $r2 = $total. Rent: ${Color.ALERT}$${rent}${Color.RESET}")
                    if (resolveDebt(player, rent)) {
                        player.cash -= rent
                        owner.cash += rent
                        player.statsRentPaid += rent
                        owner.statsRentCollected += rent
                        owner.statsCashEarned += rent
                        println("${player.name} paid ${Color.CASH}$${rent}${Color.RESET} to ${owner.name}.")
                    } else {
                        declareBankruptcy(player, owner)
                    }
                }
            }
            constants.ChanceCardType.MOVEMENT_RAILROAD -> {
                var steps = 1
                var targetPos = (player.position + steps) % board.size
                while (true) {
                    val space = board[targetPos]
                    if (space is BoardSpace.Property && space.card.cardSetType == t("TRANSPORT")) {
                        break
                    }
                    steps++
                    targetPos = (player.position + steps) % board.size
                }
                move(player, steps)
                val space = board[player.position] as BoardSpace.Property
                val card = space.card
                val owner = card.owner
                val cardColor = Color.forGroup(card.cardSetType)
                if (owner == null) {
                    handleProperty(player, card, 0)
                } else if (owner == player) {
                    if (player.isAi) {
                        println("${player.name} already owns ${cardColor}${card.name}${Color.RESET}.")
                    } else {
                        println("You already own ${cardColor}${card.name}${Color.RESET}.")
                    }
                } else if (card.isInMortgage) {
                    println("${cardColor}${card.name}${Color.RESET} owned by ${owner.name} is mortgaged. No rent is due.")
                } else {
                    val standardRent = calculateRent(card, owner, 0)
                    val rent = standardRent * 2
                    println("Landed on owned Railroad. Rent is doubled: standard rent $standardRent -> ${Color.ALERT}$${rent}${Color.RESET}")
                    if (resolveDebt(player, rent)) {
                        player.cash -= rent
                        owner.cash += rent
                        player.statsRentPaid += rent
                        owner.statsRentCollected += rent
                        owner.statsCashEarned += rent
                        println("${player.name} paid ${Color.CASH}$${rent}${Color.RESET} to ${owner.name}.")
                    } else {
                        declareBankruptcy(player, owner)
                    }
                }
            }
        }
    }

    private fun sendToJail(player: Player) {
        player.position = 10
        player.inJail = true
        player.jailTurns = 0
        player.statsTimesInJail++
        println("${player.name} was sent directly to ${Color.ALERT}${Color.BOLD}Jail!${Color.RESET}")
    }

    private fun checkBankruptcy(player: Player) {
        // Obsolete; replaced by declareBankruptcy
    }

    private fun isEarlyGame(): Boolean {
        return board.filterIsInstance<BoardSpace.Property>().count { it.card.owner == null } > 5
    }

    private fun completesSetForPlayer(player: Player, card: Card): Boolean {
        val totalInGroup = cards.count { it.cardSetType == card.cardSetType }
        val ownedInGroup = player.properties.count { it.cardSetType == card.cardSetType }
        return ownedInGroup == totalInGroup - 1
    }

    private fun getEligiblePropertiesToSellHouse(player: Player): List<Card> {
        val eligible = mutableListOf<Card>()
        val groupedProperties = player.properties.groupBy { it.cardSetType }
        for ((group, myCards) in groupedProperties) {
            val maxBuildings = myCards.maxOf { it.buildingCount }
            if (maxBuildings > 0) {
                for (card in myCards) {
                    if (card.buildingCount > 0 && card.buildingCount == maxBuildings) {
                        eligible.add(card)
                    }
                }
            }
        }
        return eligible
    }

    private fun blocksOpponentSet(player: Player, card: Card): Boolean {
        val totalInGroup = cards.count { it.cardSetType == card.cardSetType }
        val otherPlayers = turnManager.activePlayers().filter { it != player }
        for (opponent in otherPlayers) {
            val ownedByOpponent = opponent.properties.count { it.cardSetType == card.cardSetType }
            if (ownedByOpponent == totalInGroup - 1) {
                return true
            }
        }
        return false
    }

    private fun resolveDebt(player: Player, amountNeeded: Int): Boolean {
        if (player.cash >= amountNeeded) return true
        println("${player.name} needs to pay ${Color.ALERT}$${amountNeeded}${Color.RESET} but only has ${Color.CASH}$${player.cash}${Color.RESET}.")

        if (player.isAi) {
            // 1. Sell houses first to raise cash
            while (player.cash < amountNeeded) {
                val housesToSell = getEligiblePropertiesToSellHouse(player)
                if (housesToSell.isEmpty()) break
                val sorted = housesToSell.sortedWith(compareBy<Card> {
                    val g = it.cardSetType.lowercase()
                    when {
                        g.contains("blue") || g.contains("azul") -> 4
                        g.contains("green") || g.contains("verde") || g.contains("yellow") || g.contains("amarillo") || g.contains("red") || g.contains("rojo") -> 3
                        g.contains("orange") || g.contains("naranja") || g.contains("pink") || g.contains("rosa") -> 2
                        else -> 1
                    }
                }.thenBy { it.price })
                val cardToSell = sorted.first()
                val sellValue = getHouseCost(cardToSell) / 2
                val color = Color.forGroup(cardToSell.cardSetType)
                val maxBuildings = if (isShortGame) 4 else 5
                val housesNeeded = maxBuildings - 1
                if (cardToSell.buildingCount == maxBuildings) {
                    if (bankHouses >= housesNeeded) {
                        cardToSell.buildingCount = housesNeeded
                        bankHouses -= housesNeeded
                        bankHotels++
                        player.cash += sellValue
                        println("AI ${player.name} downgraded hotel to $housesNeeded houses on ${color}${cardToSell.name}${Color.RESET} for ${Color.CASH}$${sellValue}${Color.RESET}. Cash now: ${Color.CASH}$${player.cash}${Color.RESET}.")
                    } else {
                        val totalVal = sellValue * maxBuildings
                        cardToSell.buildingCount = 0
                        bankHotels++
                        player.cash += totalVal
                        println("AI ${player.name} sold hotel completely to 0 on ${color}${cardToSell.name}${Color.RESET} due to bank house shortage, received ${Color.CASH}$${totalVal}${Color.RESET}. Cash now: ${Color.CASH}$${player.cash}${Color.RESET}.")
                    }
                } else {
                    cardToSell.buildingCount--
                    bankHouses++
                    player.cash += sellValue
                    println("AI ${player.name} sold a house from ${color}${cardToSell.name}${Color.RESET} for ${Color.CASH}$${sellValue}${Color.RESET}. Cash now: ${Color.CASH}$${player.cash}${Color.RESET}.")
                }
            }

            // 2. Mortgage properties if still in debt
            if (player.cash < amountNeeded) {
                val unmortgaged = player.properties.filter { !it.isInMortgage }
                val eligibleToMortgage = unmortgaged.filter { card ->
                    val siblings = player.properties.filter { it.cardSetType == card.cardSetType }
                    siblings.none { it.buildingCount > 0 }
                }
                val sortedProperties = eligibleToMortgage.sortedWith(compareBy(
                    { player.properties.count { other -> other.cardSetType == it.cardSetType } },
                    { it.price }
                ))
                for (card in sortedProperties) {
                    val mortgageValue = card.price / 2
                    card.isInMortgage = true
                    player.cash += mortgageValue
                    player.statsPropertiesMortgaged++
                    player.statsCashEarned += mortgageValue
                    println("AI ${player.name} mortgaged ${Color.forGroup(card.cardSetType)}${card.name}${Color.RESET} for ${Color.CASH}$${mortgageValue}${Color.RESET}. Cash now: ${Color.CASH}$${player.cash}${Color.RESET}.")
                    if (player.cash >= amountNeeded) {
                        return true
                    }
                }
            }
        } else {
            // 1. Sell houses first to raise cash
            while (player.cash < amountNeeded) {
                val housesToSell = getEligiblePropertiesToSellHouse(player)
                if (housesToSell.isEmpty()) break
                val maxBuildings = if (isShortGame) 4 else 5
                val housesNeeded = maxBuildings - 1
                println("You must sell houses/hotels to raise cash (You need ${Color.ALERT}$${amountNeeded - player.cash}${Color.RESET} more):")
                housesToSell.forEachIndexed { idx, card ->
                    val color = Color.forGroup(card.cardSetType)
                    val typeStr = if (card.buildingCount == maxBuildings) "Hotel" else "House"
                    val sellValue = getHouseCost(card) / 2
                    println("${idx + 1}. Sell $typeStr on ${color}${card.name}${Color.RESET} for ${Color.CASH}$${sellValue}${Color.RESET}")
                }
                println("${housesToSell.size + 1}. Declare Bankruptcy")
                print("> ")
                val choice = readln().trim().toIntOrNull()
                if (choice != null && choice in 1..housesToSell.size) {
                    val card = housesToSell[choice - 1]
                    val sellValue = getHouseCost(card) / 2
                    val color = Color.forGroup(card.cardSetType)
                    if (card.buildingCount == maxBuildings) {
                        if (bankHouses >= housesNeeded) {
                            card.buildingCount = housesNeeded
                            bankHouses -= housesNeeded
                            bankHotels++
                            player.cash += sellValue
                            println("You downgraded hotel to $housesNeeded houses on ${color}${card.name}${Color.RESET} and received ${Color.CASH}$${sellValue}${Color.RESET}. Cash now: ${Color.CASH}$${player.cash}${Color.RESET}.")
                        } else {
                            val totalVal = sellValue * maxBuildings
                            card.buildingCount = 0
                            bankHotels++
                            player.cash += totalVal
                            println("Bank house shortage! You sold hotel completely to 0 on ${color}${card.name}${Color.RESET} and received ${Color.CASH}$${totalVal}${Color.RESET}. Cash now: ${Color.CASH}$${player.cash}${Color.RESET}.")
                        }
                    } else {
                        card.buildingCount--
                        bankHouses++
                        player.cash += sellValue
                        println("You sold a building on ${color}${card.name}${Color.RESET} and received ${Color.CASH}$${sellValue}${Color.RESET}. Cash now: ${Color.CASH}$${player.cash}${Color.RESET}.")
                    }
                } else if (choice == housesToSell.size + 1) {
                    break
                } else {
                    println("Invalid selection.")
                }
            }

            // 2. Mortgage properties if still in debt
            while (player.cash < amountNeeded) {
                val unmortgaged = player.properties.filter { !it.isInMortgage }
                val eligibleToMortgage = unmortgaged.filter { card ->
                    val siblings = player.properties.filter { it.cardSetType == card.cardSetType }
                    siblings.none { it.buildingCount > 0 }
                }
                if (eligibleToMortgage.isEmpty()) break
                println("Select a property to mortgage to raise cash (You need ${Color.ALERT}$${amountNeeded - player.cash}${Color.RESET} more):")
                eligibleToMortgage.forEachIndexed { idx, card ->
                    val color = Color.forGroup(card.cardSetType)
                    println("${idx + 1}. ${color}${card.name}${Color.RESET} (Mortgage value: ${Color.CASH}$${card.price / 2}${Color.RESET})")
                }
                println("${eligibleToMortgage.size + 1}. Declare Bankruptcy")
                print("> ")
                val choice = readln().trim().toIntOrNull()
                if (choice != null && choice in 1..eligibleToMortgage.size) {
                    val card = eligibleToMortgage[choice - 1]
                    val color = Color.forGroup(card.cardSetType)
                    val mortgageValue = card.price / 2
                    card.isInMortgage = true
                    player.cash += mortgageValue
                    player.statsPropertiesMortgaged++
                    player.statsCashEarned += mortgageValue
                    println("You mortgaged ${color}${card.name}${Color.RESET} for ${Color.CASH}$${mortgageValue}${Color.RESET}. Cash now: ${Color.CASH}$${player.cash}${Color.RESET}.")
                } else if (choice == eligibleToMortgage.size + 1) {
                    break
                } else {
                    println("Invalid selection.")
                }
            }
        }
        return player.cash >= amountNeeded
    }

    private fun declareBankruptcy(player: Player, creditor: Player?) {
        if (creditor != null) {
            creditor.cash += player.cash.coerceAtLeast(0)
            val props = player.properties.toList()
            for (card in props) {
                bankHouses += card.buildingCount
                card.buildingCount = 0
                card.owner = creditor
                card.propertyState = PropertyState.OWNED
                creditor.properties.add(card)
                if (card.isInMortgage) {
                    val tax = (card.price * 0.10).toInt()
                    val color = Color.forGroup(card.cardSetType)
                    println("${creditor.name} received mortgaged property ${color}${card.name}${Color.RESET}. 10% transfer tax due: ${Color.ALERT}$${tax}${Color.RESET}")
                    if (resolveDebt(creditor, tax)) {
                        creditor.cash -= tax
                        if (creditor.isAi) {
                            val cost = card.price / 2
                            val safety = when (creditor.personality) {
                                model.AiPersonality.AGGRESSIVE -> 50
                                model.AiPersonality.CONSERVATIVE -> 300
                                model.AiPersonality.BALANCED -> 150
                            }
                            if (creditor.cash - cost >= safety) {
                                creditor.cash -= cost
                                card.isInMortgage = false
                                println("AI ${creditor.name} unmortgaged ${color}${card.name}${Color.RESET} immediately.")
                            }
                        } else {
                            println("Would you like to unmortgage ${color}${card.name}${Color.RESET} immediately for an additional ${Color.CASH}$${card.price / 2}${Color.RESET}? (Y/N)")
                            while (true) {
                                print("> ")
                                val ans = readln().trim().lowercase()
                                if (ans.startsWith("y")) {
                                    if (creditor.cash >= card.price / 2) {
                                        creditor.cash -= card.price / 2
                                        card.isInMortgage = false
                                        println("You unmortgaged ${color}${card.name}${Color.RESET}!")
                                    } else {
                                        println("Insufficient cash to unmortgage immediately.")
                                    }
                                    break
                                } else if (ans.startsWith("n")) {
                                    break
                                }
                                println("Please enter Y or N.")
                            }
                        }
                    } else {
                        declareBankruptcy(creditor, null)
                    }
                }
            }
        } else {
            player.properties.forEach {
                bankHouses += it.buildingCount
                it.owner = null
                it.propertyState = PropertyState.UNOWNED
                it.buildingCount = 0
                it.isInMortgage = false
            }
        }
        player.cash = -1
        player.properties.clear()
        println("${Color.ALERT}${Color.BOLD}${player.name} went bankrupt and is out of the game!${Color.RESET}")
        turnManager.removePlayer(player)
    }

    private fun runAiUnmortgageCheck(player: Player) {
        val mortgaged = player.properties.filter { it.isInMortgage }
        if (mortgaged.isEmpty()) return
        val sorted = mortgaged.sortedWith(compareByDescending<Card> {
            player.properties.count { other -> other.cardSetType == it.cardSetType }
        }.thenBy { it.price })
        for (card in sorted) {
            val cost = (card.price * 0.55).toInt()
            val color = Color.forGroup(card.cardSetType)
            if (player.cash - cost >= 300) {
                player.cash -= cost
                card.isInMortgage = false
                println("AI ${player.name} unmortgaged ${color}${card.name}${Color.RESET} for ${Color.CASH}$${cost}${Color.RESET}. Remaining cash: ${Color.CASH}$${player.cash}${Color.RESET}.")
            }
        }
    }

    private fun runHumanPreRollMenu(player: Player) {
        while (true) {
            println()
            println("${Color.HEADER}--- Actions ---${Color.RESET}")
            println("1. Roll Dice")
            println("2. Manage Mortgages (Mortgage/Unmortgage)")
            println("3. Propose Trade")
            println("4. Build Houses/Hotels")
            println("5. View Board Status (Dashboard)")
            print("> ")
            val choice = readln().trim().toIntOrNull()
            when (choice) {
                1 -> break
                2 -> runHumanMortgageMenu(player)
                3 -> runHumanTradeMenu(player)
                4 -> runHumanBuildMenu(player)
                5 -> printBoardStatus()
                else -> println("Invalid selection.")
            }
        }
    }

    private fun printBoardStatus() {
        val sb = StringBuilder()
        sb.append("\n")
        sb.append("${Color.HEADER}==================== BOARD STATUS ====================${Color.RESET}\n")
        sb.append("Bank Inventory: Houses Left: ${Color.BOLD}$bankHouses${Color.RESET} | Hotels Left: ${Color.BOLD}$bankHotels${Color.RESET}\n")
        sb.append("${Color.HEADER}------------------------------------------------------${Color.RESET}\n")
        for (p in turnManager.activePlayers()) {
            val tokenStr = "${Color.BOLD}${p.token}${Color.RESET}"
            val cashStr = "${Color.CASH}$${p.cash}${Color.RESET}"
            val netWorth = p.cash + p.properties.sumOf { it.price } + p.properties.sumOf { it.buildingCount * getHouseCost(it) }
            val netWorthStr = "${Color.GOLD}$${netWorth}${Color.RESET}"
            val jailStr = if (p.inJail) " ${Color.ALERT}[IN JAIL ⛓️]${Color.RESET}" else ""
            val cardsStr = if (p.jailCards > 0) " (Jail Cards: ${p.jailCards})" else ""
            sb.append("• ${Color.BOLD}${p.name}${Color.RESET} (Token: $tokenStr) | Cash: $cashStr | Net Worth: $netWorthStr | Position: ${p.position}$jailStr$cardsStr\n")
            if (p.properties.isEmpty()) {
                sb.append("  ${Color.MUTED}No properties owned.${Color.RESET}\n")
            } else {
                sb.append("  Properties: ")
                val propList = p.properties.map { card ->
                    val color = Color.forGroup(card.cardSetType)
                    val maxBuildings = if (isShortGame) 4 else 5
                    val status = if (card.isInMortgage) " ${Color.ALERT}(Mortgaged)${Color.RESET}" else ""
                    val buildings = when (card.buildingCount) {
                        0 -> ""
                        maxBuildings -> " [${Color.GOLD}Hotel${Color.RESET}]"
                        else -> " [${Color.BOLD}${card.buildingCount}H${Color.RESET}]"
                    }
                    "${color}${card.name}${Color.RESET}$buildings$status"
                }
                sb.append(propList.joinToString(", ") + "\n")
            }
            sb.append("${Color.HEADER}------------------------------------------------------${Color.RESET}\n")
        }
        println(sb.toString().trimEnd())
    }

    private fun runHumanMortgageMenu(player: Player) {
        while (true) {
            println()
            println("${Color.HEADER}=== Mortgage Management ===${Color.RESET}")
            println("Cash: ${Color.CASH}$${player.cash}${Color.RESET}")
            if (player.properties.isEmpty()) {
                println("You do not own any properties.")
                break
            }
            player.properties.forEachIndexed { idx, card ->
                val status = if (card.isInMortgage) "${Color.ALERT}MORTGAGED${Color.RESET}" else "${Color.CASH}ACTIVE${Color.RESET}"
                val value = if (card.isInMortgage) (card.price * 0.55).toInt() else card.price / 2
                val actionLabel = if (card.isInMortgage) "Unmortgage Cost" else "Mortgage Value"
                val color = Color.forGroup(card.cardSetType)
                println("${idx + 1}. ${color}${card.name}${Color.RESET} ($status) | $actionLabel: $${value}")
            }
            println("${player.properties.size + 1}. Back")
            print("> ")
            val choice = readln().trim().toIntOrNull()
            if (choice == null || choice !in 1..(player.properties.size + 1)) {
                println("Invalid selection.")
                continue
            }
            if (choice == player.properties.size + 1) break
            val card = player.properties[choice - 1]
            val color = Color.forGroup(card.cardSetType)
            if (card.isInMortgage) {
                val cost = (card.price * 0.55).toInt()
                if (player.cash >= cost) {
                    player.cash -= cost
                    card.isInMortgage = false
                    println("You unmortgaged ${color}${card.name}${Color.RESET} for ${Color.CASH}$${cost}${Color.RESET}!")
                } else {
                    println("Insufficient cash to unmortgage ${color}${card.name}${Color.RESET}. You need ${Color.ALERT}$${cost}${Color.RESET}.")
                }
            } else {
                val siblingProperties = player.properties.filter { it.cardSetType == card.cardSetType }
                val hasHouses = siblingProperties.any { it.buildingCount > 0 }
                if (hasHouses) {
                    println("${Color.ALERT}Cannot mortgage ${color}${card.name}${Color.RESET}. You must sell all houses in this color group first!${Color.RESET}")
                    continue
                }
                val valToReceive = card.price / 2
                card.isInMortgage = true
                player.cash += valToReceive
                player.statsPropertiesMortgaged++
                player.statsCashEarned += valToReceive
                println("You mortgaged ${color}${card.name}${Color.RESET} and received ${Color.CASH}$${valToReceive}${Color.RESET}!")
            }
        }
    }

    private fun getHouseCost(card: Card): Int {
        val g = card.cardSetType.lowercase()
        return when {
            g.contains("brown") || g.contains("marrón") || g.contains("light blue") || g.contains("azul claro") -> 50
            g.contains("pink") || g.contains("rosa") || g.contains("orange") || g.contains("naranja") -> 100
            g.contains("red") || g.contains("rojo") || g.contains("yellow") || g.contains("amarillo") -> 150
            g.contains("green") || g.contains("verde") || g.contains("blue") || g.contains("azul") -> 200
            else -> 0
        }
    }

    private fun getEligiblePropertiesToBuild(player: Player): List<Card> {
        val eligible = mutableListOf<Card>()
        val groupedProperties = player.properties.groupBy { it.cardSetType }
        for ((group, myCards) in groupedProperties) {
            val totalInGroup = cards.count { it.cardSetType == group }
            if (myCards.size == totalInGroup) {
                val anyMortgaged = myCards.any { it.isInMortgage }
                if (!anyMortgaged) {
                    if (myCards.firstOrNull()?.let { getHouseCost(it) } ?: 0 > 0) {
                        val minBuildings = myCards.minOf { it.buildingCount }
                        val maxBuildings = if (isShortGame) 4 else 5
                        for (card in myCards) {
                            if (card.buildingCount < maxBuildings && card.buildingCount == minBuildings) {
                                val canUpgrade = if (card.buildingCount == (maxBuildings - 1)) bankHotels > 0 else bankHouses > 0
                                if (canUpgrade) {
                                    eligible.add(card)
                                }
                            }
                        }
                    }
                }
            }
        }
        return eligible
    }

    private fun runHumanBuildMenu(player: Player) {
        while (true) {
            println()
            println("${Color.HEADER}=== Build Houses/Hotels ===${Color.RESET}")
            println("Cash: ${Color.CASH}$${player.cash}${Color.RESET}")
            val eligible = getEligiblePropertiesToBuild(player)
            if (eligible.isEmpty()) {
                println("No properties are currently eligible for building upgrades.")
                println("(To build, you must own all properties of a color group, none can be mortgaged, and building must be done evenly).")
                break
            }
            eligible.forEachIndexed { idx, card ->
                val cost = getHouseCost(card)
                val maxBuildings = if (isShortGame) 4 else 5
                val typeStr = if (card.buildingCount == (maxBuildings - 1)) "Hotel Upgrade" else "House #${card.buildingCount + 1}"
                val currentStr = when (card.buildingCount) {
                    0 -> "No buildings"
                    1 -> "1 House"
                    2 -> "2 Houses"
                    3 -> "3 Houses"
                    4 -> if (isShortGame) "Hotel" else "4 Houses"
                    5 -> "Hotel"
                    else -> ""
                }
                val color = Color.forGroup(card.cardSetType)
                println("${idx + 1}. ${color}${card.name}${Color.RESET} ($currentStr) | Buy $typeStr: ${Color.CASH}$${cost}${Color.RESET}")
            }
            println("${eligible.size + 1}. Back")
            print("> ")
            val choice = readln().trim().toIntOrNull()
            if (choice == null || choice !in 1..(eligible.size + 1)) {
                println("Invalid selection.")
                continue
            }
            if (choice == eligible.size + 1) break
            val card = eligible[choice - 1]
            val cost = getHouseCost(card)
            val color = Color.forGroup(card.cardSetType)
            val maxBuildings = if (isShortGame) 4 else 5
            if (player.cash >= cost) {
                player.cash -= cost
                if (card.buildingCount == (maxBuildings - 1)) {
                    bankHotels--
                    bankHouses += maxBuildings - 1
                } else {
                    bankHouses--
                }
                card.buildingCount++
                val newStr = if (card.buildingCount == maxBuildings) "${Color.GOLD}${Color.BOLD}Hotel${Color.RESET}" else "${Color.BOLD}${card.buildingCount} Houses${Color.RESET}"
                println("You built on ${color}${card.name}${Color.RESET}! It now has $newStr.")
            } else {
                println("Insufficient cash. Building costs ${Color.ALERT}$${cost}${Color.RESET} but you only have ${Color.CASH}$${player.cash}${Color.RESET}.")
            }
        }
    }

    private fun runAiBuildCheck(player: Player) {
        while (true) {
            val eligible = getEligiblePropertiesToBuild(player)
            if (eligible.isEmpty()) break
            val sorted = eligible.sortedWith(compareByDescending<Card> {
                val g = it.cardSetType.lowercase()
                when {
                    g.contains("blue") || g.contains("azul") -> 4
                    g.contains("green") || g.contains("verde") || g.contains("yellow") || g.contains("amarillo") || g.contains("red") || g.contains("rojo") -> 3
                    g.contains("orange") || g.contains("naranja") || g.contains("pink") || g.contains("rosa") -> 2
                    else -> 1
                }
            }.thenByDescending { it.price })
            val cardToBuild = sorted.first()
            val cost = getHouseCost(cardToBuild)
            val safetyMargin = when (player.personality) {
                model.AiPersonality.AGGRESSIVE -> 100
                model.AiPersonality.CONSERVATIVE -> 450
                model.AiPersonality.BALANCED -> 250
            }
            val maxBuildings = if (isShortGame) 4 else 5
            if (player.cash - cost >= safetyMargin) {
                player.cash -= cost
                if (cardToBuild.buildingCount == (maxBuildings - 1)) {
                    bankHotels--
                    bankHouses += maxBuildings - 1
                } else {
                    bankHouses--
                }
                cardToBuild.buildingCount++
                val color = Color.forGroup(cardToBuild.cardSetType)
                val newStr = if (cardToBuild.buildingCount == maxBuildings) "Hotel" else "${cardToBuild.buildingCount} Houses"
                println("AI ${player.name} built on ${color}${cardToBuild.name}${Color.RESET}. It now has $newStr.")
            } else {
                break
            }
        }
    }

    private fun runHumanTradeMenu(player: Player) {
        val activeOpponents = turnManager.activePlayers().filter { it != player }
        if (activeOpponents.isEmpty()) {
            println("No opponents available to trade with.")
            return
        }
        println()
        println("${Color.HEADER}=== Trade Proposal ===${Color.RESET}")
        println("Select opponent to trade with:")
        activeOpponents.forEachIndexed { idx, opp ->
            println("${idx + 1}. ${opp.name} (Token: ${opp.token}, Cash: ${Color.CASH}$${opp.cash}${Color.RESET})")
        }
        println("${activeOpponents.size + 1}. Back")
        print("> ")
        val choice = readln().trim().toIntOrNull()
        if (choice == null || choice !in 1..(activeOpponents.size + 1)) {
            println("Invalid selection.")
            return
        }
        if (choice == activeOpponents.size + 1) return
        val opponent = activeOpponents[choice - 1]

        println()
        println("Your properties:")
        val myProperties = player.properties
        myProperties.forEachIndexed { idx, card ->
            val status = if (card.isInMortgage) "(${Color.ALERT}Mortgaged${Color.RESET})" else ""
            val color = Color.forGroup(card.cardSetType)
            println("${idx + 1}. ${color}${card.name}${Color.RESET} [${card.cardSetType}] $status")
        }
        println("${myProperties.size + 1}. None")
        print("Select property to offer: ")
        val offerCardIdx = readln().trim().toIntOrNull()
        val offeredCard = if (offerCardIdx != null && offerCardIdx in 1..myProperties.size) myProperties[offerCardIdx - 1] else null

        print("Enter cash to offer (Your cash: ${Color.CASH}$${player.cash}${Color.RESET}): $")
        val offeredCash = readln().trim().toIntOrNull()?.coerceAtLeast(0) ?: 0
        if (offeredCash > player.cash) {
            println("You don't have that much cash.")
            return
        }

        println()
        println("${opponent.name}'s properties:")
        val oppProperties = opponent.properties
        oppProperties.forEachIndexed { idx, card ->
            val status = if (card.isInMortgage) "(${Color.ALERT}Mortgaged${Color.RESET})" else ""
            val color = Color.forGroup(card.cardSetType)
            println("${idx + 1}. ${color}${card.name}${Color.RESET} [${card.cardSetType}] $status")
        }
        println("${oppProperties.size + 1}. None")
        print("Select property to request: ")
        val reqCardIdx = readln().trim().toIntOrNull()
        val requestedCard = if (reqCardIdx != null && reqCardIdx in 1..oppProperties.size) oppProperties[reqCardIdx - 1] else null

        print("Enter cash to request from ${opponent.name} (Opponent cash: ${Color.CASH}$${opponent.cash}${Color.RESET}): $")
        val requestedCash = readln().trim().toIntOrNull()?.coerceAtLeast(0) ?: 0
        if (requestedCash > opponent.cash) {
            println("${opponent.name} doesn't have that much cash.")
            return
        }

        print("Enter number of Get Out of Jail Free cards to offer (Your cards: ${player.jailCards}): ")
        val offeredJailCards = readln().trim().toIntOrNull()?.coerceAtLeast(0) ?: 0
        if (offeredJailCards > player.jailCards) {
            println("You don't have that many Get Out of Jail Free cards.")
            return
        }

        print("Enter number of Get Out of Jail Free cards to request (Opponent cards: ${opponent.jailCards}): ")
        val requestedJailCards = readln().trim().toIntOrNull()?.coerceAtLeast(0) ?: 0
        if (requestedJailCards > opponent.jailCards) {
            println("${opponent.name} doesn't have that many Get Out of Jail Free cards.")
            return
        }

        if (offeredCard == null && offeredCash == 0 && requestedCard == null && requestedCash == 0 && offeredJailCards == 0 && requestedJailCards == 0) {
            println("You must offer or request something.")
            return
        }

        val offerColor = offeredCard?.let { Color.forGroup(it.cardSetType) } ?: ""
        val reqColor = requestedCard?.let { Color.forGroup(it.cardSetType) } ?: ""
        println()
        println("Proposing trade to ${opponent.name}:")
        println("You offer  : ${offerColor}${offeredCard?.name ?: "No property"}${Color.RESET} + ${Color.CASH}$${offeredCash}${Color.RESET} + ${offeredJailCards} Jail Cards")
        println("You request: ${reqColor}${requestedCard?.name ?: "No property"}${Color.RESET} + ${Color.CASH}$${requestedCash}${Color.RESET} + ${requestedJailCards} Jail Cards")
        println("Evaluating trade...")
        Thread.sleep(1500)

        val accepted = if (opponent.isAi) {
            evaluateAiTrade(opponent, player, offeredCard, offeredCash, requestedCard, requestedCash, offeredJailCards, requestedJailCards)
        } else {
            opponent.connection.send("\n--- Trade Offer Received from ${player.name} ---")
            opponent.connection.send("Offered  : ${offerColor}${offeredCard?.name ?: "No property"}${Color.RESET} + ${Color.CASH}$${offeredCash}${Color.RESET} + ${offeredJailCards} Jail Cards")
            opponent.connection.send("Requested: ${reqColor}${requestedCard?.name ?: "No property"}${Color.RESET} + ${Color.CASH}$${requestedCash}${Color.RESET} + ${requestedJailCards} Jail Cards")
            opponent.connection.send("Do you accept this trade? (Y/N)")
            var result = false
            while (true) {
                opponent.connection.send("[READ]")
                val ans = opponent.connection.read().trim().lowercase()
                if (ans.startsWith("y")) {
                    result = true
                    break
                } else if (ans.startsWith("n")) {
                    result = false
                    break
                }
                opponent.connection.send("Please enter Y or N.")
            }
            result
        }
        if (accepted) {
            println("${opponent.name} ${Color.CASH}ACCEPTED${Color.RESET} the trade!")
            player.cash -= offeredCash
            opponent.cash += offeredCash
            player.cash += requestedCash
            opponent.cash -= requestedCash
            player.jailCards -= offeredJailCards
            opponent.jailCards += offeredJailCards
            player.jailCards += requestedJailCards
            opponent.jailCards -= requestedJailCards

            if (requestedCard != null) {
                opponent.properties.remove(requestedCard)
                requestedCard.owner = player
                player.properties.add(requestedCard)
                if (requestedCard.isInMortgage) {
                    val tax = (requestedCard.price * 0.10).toInt()
                    val color = Color.forGroup(requestedCard.cardSetType)
                    println("You received mortgaged property ${color}${requestedCard.name}${Color.RESET}. 10% transfer tax due: ${Color.ALERT}$${tax}${Color.RESET}")
                    if (resolveDebt(player, tax)) {
                        player.cash -= tax
                        println("Paid $${tax} transfer tax. Would you like to unmortgage it immediately for an additional ${Color.CASH}$${requestedCard.price / 2}${Color.RESET}? (Y/N)")
                        while (true) {
                            print("> ")
                            val ans = readln().trim().lowercase()
                            if (ans.startsWith("y")) {
                                if (player.cash >= requestedCard.price / 2) {
                                    player.cash -= requestedCard.price / 2
                                    requestedCard.isInMortgage = false
                                    println("You unmortgaged ${color}${requestedCard.name}${Color.RESET}!")
                                } else {
                                    println("Insufficient cash to unmortgage immediately.")
                                }
                                break
                            } else if (ans.startsWith("n")) {
                                break
                            }
                            println("Please enter Y or N.")
                        }
                    } else {
                        declareBankruptcy(player, null)
                    }
                }
            }
            if (offeredCard != null) {
                player.properties.remove(offeredCard)
                offeredCard.owner = opponent
                opponent.properties.add(offeredCard)
                if (offeredCard.isInMortgage) {
                    val tax = (offeredCard.price * 0.10).toInt()
                    val color = Color.forGroup(offeredCard.cardSetType)
                    if (opponent.isAi) {
                        println("AI ${opponent.name} received mortgaged property ${color}${offeredCard.name}${Color.RESET}. Paid 10% transfer tax: $${tax}.")
                        if (resolveDebt(opponent, tax)) {
                            opponent.cash -= tax
                            val cost = offeredCard.price / 2
                            val safety = when (opponent.personality) {
                                model.AiPersonality.AGGRESSIVE -> 50
                                model.AiPersonality.CONSERVATIVE -> 300
                                model.AiPersonality.BALANCED -> 150
                            }
                            if (opponent.cash - cost >= safety) {
                                opponent.cash -= cost
                                offeredCard.isInMortgage = false
                                println("AI ${opponent.name} chose to unmortgage ${color}${offeredCard.name}${Color.RESET} immediately.")
                            }
                        } else {
                            declareBankruptcy(opponent, null)
                        }
                    } else {
                        opponent.connection.send("You received mortgaged property ${color}${offeredCard.name}${Color.RESET}. 10% transfer tax due: ${Color.ALERT}$${tax}${Color.RESET}")
                        if (resolveDebt(opponent, tax)) {
                            opponent.cash -= tax
                            opponent.connection.send("Paid $${tax} transfer tax. Would you like to unmortgage it immediately for an additional ${Color.CASH}$${offeredCard.price / 2}${Color.RESET}? (Y/N)")
                            while (true) {
                                opponent.connection.send("[READ]")
                                val ans = opponent.connection.read().trim().lowercase()
                                if (ans.startsWith("y")) {
                                    if (opponent.cash >= offeredCard.price / 2) {
                                        opponent.cash -= offeredCard.price / 2
                                        offeredCard.isInMortgage = false
                                        opponent.connection.send("You unmortgaged ${color}${offeredCard.name}${Color.RESET}!")
                                    } else {
                                        opponent.connection.send("Insufficient cash to unmortgage immediately.")
                                    }
                                    break
                                } else if (ans.startsWith("n")) {
                                    break
                                }
                                opponent.connection.send("Please enter Y or N.")
                            }
                        } else {
                            declareBankruptcy(opponent, null)
                        }
                    }
                }
            }
            println("Trade completed ${Color.CASH}successfully!${Color.RESET}")
        } else {
            println("${opponent.name} ${Color.ALERT}DECLINED${Color.RESET} the trade.")
        }
    }

    private fun evaluateAiTrade(
        ai: Player,
        proposer: Player,
        offeredCard: Card?,
        offeredCash: Int,
        requestedCard: Card?,
        requestedCash: Int,
        offeredJailCards: Int = 0,
        requestedJailCards: Int = 0
    ): Boolean {
        var receiveValue = offeredCash.toDouble() + (offeredJailCards * 50.0)
        if (offeredCard != null) {
            var cardScore = offeredCard.price.toDouble()
            if (completesSetForPlayer(ai, offeredCard)) {
                cardScore += 400.0
            } else {
                val countInGroup = ai.properties.count { it.cardSetType == offeredCard.cardSetType }
                cardScore += countInGroup * 100.0
            }
            if (offeredCard.isInMortgage) cardScore *= 0.7
            receiveValue += cardScore
        }

        var giveValue = requestedCash.toDouble() + (requestedJailCards * 50.0)
        if (requestedCard != null) {
            var cardScore = requestedCard.price.toDouble()
            val totalInGroup = cards.count { it.cardSetType == requestedCard.cardSetType }
            val ownedByProposer = proposer.properties.count { it.cardSetType == requestedCard.cardSetType }
            if (ownedByProposer == totalInGroup - 1) {
                cardScore += 600.0
            }
            val ownedByAi = ai.properties.count { it.cardSetType == requestedCard.cardSetType }
            if (ownedByAi == totalInGroup) {
                cardScore += 800.0
            } else {
                cardScore += ownedByAi * 150.0
            }
            if (requestedCard.isInMortgage) cardScore *= 0.8
            giveValue += cardScore
        }

        val thresholdMultiplier = when (ai.personality) {
            model.AiPersonality.AGGRESSIVE -> 1.05
            model.AiPersonality.CONSERVATIVE -> 1.30
            model.AiPersonality.BALANCED -> 1.15
        }
        val threshold = giveValue * thresholdMultiplier
        return receiveValue >= threshold
    }

    private fun runAuction(card: Card) {
        val color = Color.forGroup(card.cardSetType)
        println()
        println("${Color.HEADER}🔨🔨 AUCTION STARTING FOR ${color}${Color.BOLD}${card.name}${Color.RESET} 🔨🔨")
        println("Starting Bid: ${Color.CASH}$10${Color.RESET}")

        val bidders = turnManager.activePlayers().toMutableList()
        var highestBid = 0
        var highestBidder: Player? = null
        var currentBidderIdx = 0

        while (bidders.size > 1 || (bidders.size == 1 && highestBidder == null)) {
            if (bidders.isEmpty()) break
            val bidder = bidders[currentBidderIdx]
            if (bidder.cash <= highestBid + 10) {
                println("${bidder.name} cannot afford to bid and is dropped from the auction.")
                bidders.removeAt(currentBidderIdx)
                if (bidders.isEmpty()) break
                currentBidderIdx = currentBidderIdx % bidders.size
                continue
            }

            var placedBid = false
            var bidValue = 0

            if (bidder.isAi) {
                var maxValuation = card.price.toDouble()
                if (completesSetForPlayer(bidder, card)) {
                    maxValuation *= 1.5
                } else if (blocksOpponentSet(bidder, card)) {
                    maxValuation *= 1.2
                } else if (bidder.properties.any { it.cardSetType == card.cardSetType }) {
                    maxValuation *= 1.1
                }
                val maxLimit = (bidder.cash - 50).coerceAtLeast(0)
                val finalLimit = minOf(maxValuation.toInt(), maxLimit)
                val nextMinBid = if (highestBid == 0) 10 else highestBid + 10
                if (nextMinBid <= finalLimit) {
                    bidValue = nextMinBid
                    placedBid = true
                    println("AI ${bidder.name} bids ${Color.CASH}$${bidValue}${Color.RESET}.")
                } else {
                    println("AI ${bidder.name} passes.")
                }
            } else {
                println()
                println("${bidder.name}, it is your turn to bid. Cash: ${Color.CASH}$${bidder.cash}${Color.RESET}")
                val nextMinBid = if (highestBid == 0) 10 else highestBid + 10
                println("Current highest bid: ${Color.CASH}$${highestBid}${Color.RESET} by ${highestBidder?.name ?: "None"}")
                println("Enter bid amount (must be >= ${Color.CASH}$${nextMinBid}${Color.RESET}, or 0 to Pass):")
                while (true) {
                    print("> ")
                    val input = readln(bidder).trim().toIntOrNull()
                    if (input == null) {
                        println("Please enter a valid number.")
                        continue
                    }
                    if (input == 0) break
                    if (input < nextMinBid) {
                        println("Bid must be at least ${Color.CASH}$${nextMinBid}${Color.RESET}.")
                        continue
                    }
                    if (input > bidder.cash) {
                        println("You only have ${Color.CASH}$${bidder.cash}${Color.RESET}.")
                        continue
                    }
                    bidValue = input
                    placedBid = true
                    break
                }
            }

            if (placedBid) {
                highestBid = bidValue
                highestBidder = bidder
                currentBidderIdx = (currentBidderIdx + 1) % bidders.size
            } else {
                bidders.removeAt(currentBidderIdx)
                if (bidders.isEmpty()) break
                currentBidderIdx = currentBidderIdx % bidders.size
            }
        }

        println()
        val winner = highestBidder ?: bidders.firstOrNull()
        if (winner != null && highestBid > 0) {
            winner.cash -= highestBid
            card.owner = winner
            card.propertyState = PropertyState.OWNED
            winner.properties.add(card)
            println("${Color.HEADER}${Color.BOLD}🔨 SOLD!${Color.RESET} ${winner.name} won the auction for ${color}${Color.BOLD}${card.name}${Color.RESET} with a bid of ${Color.CASH}$${highestBid}${Color.RESET}!")
        } else {
            println("No bids were placed. ${color}${card.name}${Color.RESET} remains unowned.")
        }
    }

    private fun runAiTradeProposal(ai: Player) {
        val grouped = ai.properties.groupBy { it.cardSetType }
        for ((group, myCards) in grouped) {
            val totalInGroup = cards.count { it.cardSetType == group }
            if (myCards.size == totalInGroup - 1) {
                val missingCard = cards.find { it.cardSetType == group && it.owner != ai && it.owner != null } ?: continue
                val targetPlayer = missingCard.owner ?: continue
                if (targetPlayer.cash < 0) continue

                val spareCards = ai.properties.filter { card ->
                    val siblingCount = ai.properties.count { it.cardSetType == card.cardSetType }
                    siblingCount == 1 && card.buildingCount == 0 && !card.isInMortgage
                }
                
                val offeredCard = spareCards.sortedWith(compareByDescending { card ->
                    val targetsSiblings = targetPlayer.properties.count { it.cardSetType == card.cardSetType }
                    targetsSiblings
                }).firstOrNull()

                var cashOffer = 0
                val safetyReserve = 100
                val maxCashAllowed = (ai.cash - safetyReserve).coerceAtLeast(0)
                var acceptedSimulated = false

                while (cashOffer <= maxCashAllowed) {
                    if (targetPlayer.isAi) {
                        val willAccept = evaluateAiTrade(targetPlayer, ai, offeredCard, cashOffer, missingCard, 0)
                        if (willAccept) {
                            acceptedSimulated = true
                            break
                        }
                    } else {
                        val simulatedAccept = evaluateAiTrade(
                            Player("Simulated", constants.PlayerToken.CAR, isAi = true, personality = model.AiPersonality.BALANCED),
                            ai, offeredCard, cashOffer, missingCard, 0
                        )
                        if (simulatedAccept) {
                            acceptedSimulated = true
                            break
                        }
                    }
                    cashOffer += 50
                }

                if (acceptedSimulated) {
                    val offerColor = offeredCard?.let { Color.forGroup(it.cardSetType) } ?: ""
                    val reqColor = Color.forGroup(missingCard.cardSetType)
                    
                    println()
                    println("🤝 AI ${ai.name} proposes a trade to ${targetPlayer.name}:")
                    println("Offers  : ${offerColor}${offeredCard?.name ?: "No property"}${Color.RESET} + ${Color.CASH}$${cashOffer}${Color.RESET}")
                    println("Requests: ${reqColor}${missingCard.name}${Color.RESET}")

                    var accept = false
                    if (targetPlayer.isAi) {
                        accept = evaluateAiTrade(targetPlayer, ai, offeredCard, cashOffer, missingCard, 0)
                    } else {
                        println("Accept this trade? (Y/N)")
                        while (true) {
                            print("> ")
                            val ans = readln().trim().lowercase()
                            if (ans.startsWith("y")) {
                                accept = true
                                break
                            } else if (ans.startsWith("n")) {
                                accept = false
                                break
                            }
                            println("Please enter Y or N.")
                        }
                    }

                    if (accept) {
                        println("${targetPlayer.name} ${Color.CASH}ACCEPTED${Color.RESET} the trade!")
                        ai.cash -= cashOffer
                        targetPlayer.cash += cashOffer

                        if (offeredCard != null) {
                            ai.properties.remove(offeredCard)
                            offeredCard.owner = targetPlayer
                            targetPlayer.properties.add(offeredCard)
                            if (offeredCard.isInMortgage) {
                                val tax = (offeredCard.price * 0.10).toInt()
                                val color = Color.forGroup(offeredCard.cardSetType)
                                if (targetPlayer.isAi) {
                                    println("AI ${targetPlayer.name} received mortgaged property ${color}${offeredCard.name}${Color.RESET}. Paid 10% transfer tax: $${tax}.")
                                    if (resolveDebt(targetPlayer, tax)) {
                                        targetPlayer.cash -= tax
                                        val cost = offeredCard.price / 2
                                        val safety = when (targetPlayer.personality) {
                                            model.AiPersonality.AGGRESSIVE -> 50
                                            model.AiPersonality.CONSERVATIVE -> 300
                                            model.AiPersonality.BALANCED -> 150
                                        }
                                        if (targetPlayer.cash - cost >= safety) {
                                            targetPlayer.cash -= cost
                                            offeredCard.isInMortgage = false
                                            println("AI ${targetPlayer.name} chose to unmortgage ${color}${offeredCard.name}${Color.RESET} immediately.")
                                        }
                                    } else {
                                        declareBankruptcy(targetPlayer, null)
                                    }
                                } else {
                                    println("You received mortgaged property ${color}${offeredCard.name}${Color.RESET}. 10% transfer tax due: ${Color.ALERT}$${tax}${Color.RESET}")
                                    if (resolveDebt(targetPlayer, tax)) {
                                        targetPlayer.cash -= tax
                                        println("Paid $${tax} transfer tax. Would you like to unmortgage it immediately for an additional ${Color.CASH}$${offeredCard.price / 2}${Color.RESET}? (Y/N)")
                                        while (true) {
                                            print("> ")
                                            val ans = readln().trim().lowercase()
                                            if (ans.startsWith("y")) {
                                                if (targetPlayer.cash >= offeredCard.price / 2) {
                                                    targetPlayer.cash -= offeredCard.price / 2
                                                    offeredCard.isInMortgage = false
                                                    println("You unmortgaged ${color}${offeredCard.name}${Color.RESET}!")
                                                } else {
                                                    println("Insufficient cash to unmortgage immediately.")
                                                }
                                                break
                                            } else if (ans.startsWith("n")) {
                                                break
                                            }
                                            println("Please enter Y or N.")
                                        }
                                    } else {
                                        declareBankruptcy(targetPlayer, null)
                                    }
                                }
                            }
                        }

                        targetPlayer.properties.remove(missingCard)
                        missingCard.owner = ai
                        ai.properties.add(missingCard)
                        if (missingCard.isInMortgage) {
                            val tax = (missingCard.price * 0.10).toInt()
                            val color = Color.forGroup(missingCard.cardSetType)
                            println("AI ${ai.name} received mortgaged property ${color}${missingCard.name}${Color.RESET}. Paid 10% transfer tax: $${tax}.")
                            if (resolveDebt(ai, tax)) {
                                ai.cash -= tax
                                val cost = missingCard.price / 2
                                val safety = when (ai.personality) {
                                    model.AiPersonality.AGGRESSIVE -> 50
                                    model.AiPersonality.CONSERVATIVE -> 300
                                    model.AiPersonality.BALANCED -> 150
                                }
                                if (ai.cash - cost >= safety) {
                                    ai.cash -= cost
                                    missingCard.isInMortgage = false
                                    println("AI ${ai.name} chose to unmortgage ${color}${missingCard.name}${Color.RESET} immediately.")
                                }
                            } else {
                                declareBankruptcy(ai, null)
                            }
                        }
                        println("Trade completed ${Color.CASH}successfully!${Color.RESET}")
                    } else {
                        println("${targetPlayer.name} ${Color.ALERT}DECLINED${Color.RESET} the trade.")
                    }
                    return
                }
            }
        }
    }

    private fun getDiceFace(value: Int): String = when(value) {
        1 -> "⚀"
        2 -> "⚁"
        3 -> "⚂"
        4 -> "⚃"
        5 -> "⚄"
        6 -> "⚅"
        else -> "?"
    }

    private fun rollDiceWithAnimation(): Pair<Int, Int> {
        val (d1, d2) = dice.roll()
        for (i in 0 until 8) {
            val r1 = (1..6).random()
            val r2 = (1..6).random()
            print("\r🎲 Rolling... [ ${getDiceFace(r1)} ] [ ${getDiceFace(r2)} ]")
            System.out.flush()
            Thread.sleep(80)
        }
        val total = d1 + d2
        println("\r🎲 Rolled: [ ${getDiceFace(d1)} ] [ ${getDiceFace(d2)} ] = $total!")
        return Pair(d1, d2)
    }

    private val Player.coloredName: String
        get() = "${this.customColor}${this.name}${Color.RESET}"

    private fun stripAnsi(text: String): String {
        return text.replace(Regex("\u001b\\[[;\\d]*[ -/]*[@-~]"), "")
    }

    private fun clearScreen(player: Player) {
        if (player.supportsAnsi) {
            if (player.connection.socket != null) {
                player.connection.send("\u001b[2J\u001b[H")
            } else {
                kotlin.io.print("\u001b[2J\u001b[H")
                System.out.flush()
            }
        }
    }

    private fun println(message: Any?) {
        var str = message?.toString() ?: ""
        for (p in players) {
            if (p.name.isNotEmpty()) {
                str = str.replace(p.name, p.coloredName)
            }
        }
        for (p in players) {
            if (p.connection.socket != null) {
                val out = if (p.supportsAnsi) str else stripAnsi(str)
                p.connection.send(out)
            }
        }
        val hostPlayer = players.firstOrNull { !it.isAi && it.connection.socket == null }
        val localStr = if (hostPlayer != null && !hostPlayer.supportsAnsi) stripAnsi(str) else str

        val isAi = try { turnManager.currentPlayer.isAi } catch(e: Exception) { false }
        if (isAi && localStr.isNotEmpty() && !localStr.startsWith("\r")) {
            for (char in localStr) {
                kotlin.io.print(char)
                System.out.flush()
                Thread.sleep(8)
            }
            kotlin.io.println()
            Thread.sleep(150)
        } else {
            kotlin.io.println(localStr)
        }
    }

    private fun println() {
        kotlin.io.println()
        for (p in players) {
            if (p.connection.socket != null) {
                p.connection.send("")
            }
        }
        val isAi = try { turnManager.currentPlayer.isAi } catch(e: Exception) { false }
        if (isAi) {
            Thread.sleep(150)
        }
    }

    private fun readln(): String {
        val p = try { turnManager.currentPlayer } catch (e: Exception) { players.first() }
        return readln(p)
    }

    private fun readln(player: Player): String {
        if (player.connection.socket != null) {
            player.connection.send("[READ]")
        }
        val input = player.connection.read()
        if (player.connection.isDisconnected && !player.isAi) {
            player.isAi = true
            // Assign default personality if they were human
            player.personality = model.AiPersonality.BALANCED
            println("\n📢 ${player.name} disconnected! An AI has taken over their controls.")
            try {
                player.connection.socket?.close()
            } catch (e: Exception) {}
        }
        return input
    }

    private fun determineTurnOrder() {
        println()
        println("${Color.HEADER}🎲 Roll to Decide Turn Order!${Color.RESET}")
        println("Each player rolls the dice. The highest total goes first.")
        
        val active = turnManager.activePlayers()
        val finalRolls = mutableMapOf<Player, Int>()
        
        for (p in active) {
            if (p.isAi) {
                val r1 = (1..6).random()
                val r2 = (1..6).random()
                val total = r1 + r2
                println("• AI ${p.name} rolls: $r1 + $r2 = ${Color.BOLD}$total${Color.RESET}")
                finalRolls[p] = total
                Thread.sleep(300)
            } else {
                println("• Press ${Color.BOLD}Enter${Color.RESET} to roll for your turn order...")
                readln(p)
                val r1 = (1..6).random()
                val r2 = (1..6).random()
                val total = r1 + r2
                println("You rolled: $r1 + $r2 = ${Color.CASH}$total${Color.RESET}")
                finalRolls[p] = total
            }
        }
        
        val sortedOrder = active.sortedWith(object : Comparator<Player> {
            override fun compare(p1: Player, p2: Player): Int {
                var roll1 = finalRolls[p1] ?: 0
                var roll2 = finalRolls[p2] ?: 0
                while (roll1 == roll2) {
                    println("\n${Color.ALERT}Tie!${Color.RESET} ${p1.name} and ${p2.name} both rolled $roll1. Rolling off to break the tie...")
                    // Roll for p1
                    val r1_a = (1..6).random()
                    val r1_b = (1..6).random()
                    roll1 = r1_a + r1_b
                    println("• ${p1.name} rolls off: $r1_a + $r1_b = $roll1")
                    Thread.sleep(300)
                    
                    // Roll for p2
                    val r2_a = (1..6).random()
                    val r2_b = (1..6).random()
                    roll2 = r2_a + r2_b
                    println("• ${p2.name} rolls off: $r2_a + $r2_b = $roll2")
                    Thread.sleep(300)
                }
                return roll2.compareTo(roll1) // descending
            }
        })
        
        println()
        println("${Color.HEADER}=== Final Turn Order ===${Color.RESET}")
        sortedOrder.forEachIndexed { idx, p ->
            println("${idx + 1}. ${p.name} (${p.token})")
        }
        println("${Color.HEADER}========================${Color.RESET}")
        println("Press ${Color.BOLD}Enter${Color.RESET} to start the game...")
        readln(sortedOrder.first { !it.isAi })
        
        turnManager.reorderPlayers(sortedOrder)
    }

    private fun chooseBoardTheme() {
        println()
        println("${Color.HEADER}🗺️ Select Board Location Theme:${Color.RESET}")
        constants.BoardTheme.values().forEachIndexed { idx, theme ->
            println("${idx + 1}. ${theme.displayName}")
        }
        while (true) {
            print("> ")
            val choice = readln().trim().toIntOrNull()
            if (choice != null && choice in 1..constants.BoardTheme.values().size) {
                selectedTheme = constants.BoardTheme.values()[choice - 1]
                println("Selected Theme: ${Color.BOLD}${selectedTheme.displayName}${Color.RESET}")
                break
            }
            println("Invalid selection. Please choose a number from 1 to ${constants.BoardTheme.values().size}.")
        }
    }

    private fun determineAdaptivePersonality(player: Player): model.AiPersonality {
        if (player.cash < 200) {
            return model.AiPersonality.CONSERVATIVE
        }
        val activePlayers = turnManager.activePlayers()
        if (activePlayers.size == 2) {
            val opponent = activePlayers.first { it != player }
            val myNet = player.cash + player.properties.sumOf { it.price } + player.properties.sumOf { it.buildingCount * getHouseCost(it) }
            val oppNet = opponent.cash + opponent.properties.sumOf { it.price } + opponent.properties.sumOf { it.buildingCount * getHouseCost(it) }
            return if (myNet < oppNet) {
                model.AiPersonality.AGGRESSIVE
            } else {
                model.AiPersonality.CONSERVATIVE
            }
        }
        val hasMonopoly = cards.any { c ->
            val siblings = cards.filter { it.cardSetType == c.cardSetType }
            siblings.all { it.owner == player }
        }
        if (hasMonopoly && player.cash > 300) {
            return model.AiPersonality.AGGRESSIVE
        }
        return player.originalPersonality
    }
}