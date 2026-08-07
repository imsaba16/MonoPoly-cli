package rules

import constants.PlayerToken
import model.Player
import model.AiPersonality
import network.PlayerConnection
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.ServerSocket
import java.net.Socket

class PlayerFactory {

    fun createPlayers(): List<Player> {
        println()
        println("=== Select Game Mode ===")
        println("1. Solo (vs AI)")
        println("2. Local Multiplayer (Same Keyboard / Hotseat)")
        println("3. LAN Multiplayer (Local Network)")
        var mode = 1
        while (true) {
            print("> ")
            val input = readln().trim().toIntOrNull()
            if (input != null && input in 1..3) {
                mode = input
                break
            }
            println("Please choose 1, 2, or 3.")
        }

        return when (mode) {
            1 -> createSoloGame()
            2 -> createHotseatGame()
            else -> createLanGame()
        }
    }

    private fun createSoloGame(): List<Player> {
        println("\n--- Player Setup ---")
        println("Enter your name:")
        val name = readln().trim()
        val token = chooseToken(PlayerToken.entries.toMutableList())
        val color = chooseColor(emptyList())
        val supportsAnsi = chooseAnsiSupport()

        println("\nEnter number of AI opponents (1 to 5):")
        var aiCount = 3
        while (true) {
            print("> ")
            val input = readln().trim().toIntOrNull()
            if (input != null && input in 1..5) {
                aiCount = input
                break
            }
            println("Please enter a number between 1 and 5.")
        }

        val players = mutableListOf<Player>()
        players += Player(name = name, token = token, isAi = false, customColor = color, supportsAnsi = supportsAnsi)

        val availableTokens = PlayerToken.entries.toMutableList()
        availableTokens.remove(token)

        val colorsPool = getColorsPool(listOf(color))
        val aiNames = getAiNamesPool()

        repeat(aiCount) {
            val aiName = aiNames.removeFirst()
            val personality = getAiPersonality(aiName)
            players += Player(
                name = aiName,
                token = availableTokens.removeAt((availableTokens.indices).random()),
                isAi = true,
                personality = personality,
                customColor = colorsPool.removeFirstOrNull() ?: "\u001b[0m",
                supportsAnsi = true // AIs can parse formatting/handling internally
            )
        }

        return players.shuffled()
    }

    private fun createHotseatGame(): List<Player> {
        println("\n--- Hotseat Player Setup ---")
        println("Enter number of human players (2 to 6):")
        var humanCount = 2
        while (true) {
            print("> ")
            val input = readln().trim().toIntOrNull()
            if (input != null && input in 2..6) {
                humanCount = input
                break
            }
            println("Please enter a number between 2 and 6.")
        }

        val players = mutableListOf<Player>()
        val availableTokens = PlayerToken.entries.toMutableList()
        val chosenColors = mutableListOf<String>()

        for (i in 1..humanCount) {
            println("\nSetup Player $i:")
            println("Enter name:")
            val name = readln().trim()
            val token = chooseToken(availableTokens)
            availableTokens.remove(token)
            val color = chooseColor(chosenColors)
            chosenColors.add(color)
            val supportsAnsi = chooseAnsiSupport()

            players += Player(name = name, token = token, isAi = false, customColor = color, supportsAnsi = supportsAnsi)
        }

        println("\nEnter number of AI opponents (0 to ${6 - humanCount}):")
        var aiCount = 0
        val maxAllowedAi = 6 - humanCount
        if (maxAllowedAi > 0) {
            while (true) {
                print("> ")
                val input = readln().trim().toIntOrNull()
                if (input != null && input in 0..maxAllowedAi) {
                    aiCount = input
                    break
                }
                println("Please enter a number between 0 and $maxAllowedAi.")
            }
        }

        val colorsPool = getColorsPool(chosenColors)
        val aiNames = getAiNamesPool()

        repeat(aiCount) {
            val aiName = aiNames.removeFirst()
            val personality = getAiPersonality(aiName)
            players += Player(
                name = aiName,
                token = availableTokens.removeAt((availableTokens.indices).random()),
                isAi = true,
                personality = personality,
                customColor = colorsPool.removeFirstOrNull() ?: "\u001b[0m",
                supportsAnsi = true
            )
        }

        return players.shuffled()
    }

    private fun createLanGame(): List<Player> {
        println("\n--- LAN Network Setup ---")
        println("1. Host a Game")
        println("2. Join a Game")
        var choice = 1
        while (true) {
            print("> ")
            val input = readln().trim().toIntOrNull()
            if (input != null && input in 1..2) {
                choice = input
                break
            }
            println("Please choose 1 or 2.")
        }

        if (choice == 2) {
            runClientConnection()
            java.lang.System.exit(0)
            return emptyList()
        }

        val localIp = getLocalIpAddress()
        println("\nHosting LAN Server...")
        println("Local IP Address: \u001b[1m$localIp\u001b[0m")
        println("Port: 5050")
        println("Waiting for players to connect...")

        println("\nEnter total number of players in this game (Humans + AIs, 2 to 6):")
        var totalPlayers = 4
        while (true) {
            print("> ")
            val input = readln().trim().toIntOrNull()
            if (input != null && input in 2..6) {
                totalPlayers = input
                break
            }
            println("Please enter a number between 2 and 6.")
        }

        println("Enter number of remote network players to wait for:")
        var remoteCount = 1
        while (true) {
            print("> ")
            val input = readln().trim().toIntOrNull()
            if (input != null && input in 1 until totalPlayers) {
                remoteCount = input
                break
            }
            println("Please enter a number between 1 and ${totalPlayers - 1}.")
        }

        val players = mutableListOf<Player>()
        val availableTokens = PlayerToken.entries.toMutableList()
        val chosenColors = mutableListOf<String>()

        println("\nSetup Host Player:")
        println("Enter name:")
        val hostName = readln().trim()
        val hostToken = chooseToken(availableTokens)
        availableTokens.remove(hostToken)
        val hostColor = chooseColor(chosenColors)
        chosenColors.add(hostColor)
        val hostAnsi = chooseAnsiSupport()

        players += Player(name = hostName, token = hostToken, isAi = false, customColor = hostColor, supportsAnsi = hostAnsi)

        val serverSocket = ServerSocket(5050)
        
        for (i in 1..remoteCount) {
            println("Waiting for remote player $i / $remoteCount to connect...")
            val socket = serverSocket.accept()
            println("Connected: ${socket.remoteSocketAddress}")
            
            val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
            val writer = PrintWriter(socket.getOutputStream(), true)
            val conn = PlayerConnection(socket, reader, writer)

            conn.send("\n--- Setup Your Player ---")
            conn.send("Enter name:")
            conn.send("[READ]")
            val name = conn.read().trim()

            conn.send("Does your terminal support colors/clear screens? (Y/N)")
            var clientAnsi = true
            while (true) {
                conn.send("[READ]")
                val ans = conn.read().trim().lowercase()
                if (ans.startsWith("y")) {
                    clientAnsi = true
                    break
                } else if (ans.startsWith("n")) {
                    clientAnsi = false
                    break
                }
                conn.send("Please enter Y or N.")
            }

            conn.send("Choose your token:")
            availableTokens.forEachIndexed { index, token ->
                conn.send("${index + 1}. $token")
            }
            var remoteToken: PlayerToken
            while (true) {
                conn.send("[READ]")
                val tokChoice = conn.read().trim().toIntOrNull()
                if (tokChoice != null && tokChoice in 1..availableTokens.size) {
                    remoteToken = availableTokens[tokChoice - 1]
                    break
                }
                conn.send("Invalid choice.")
            }
            availableTokens.remove(remoteToken)

            conn.send("Choose your highlighted text color:")
            val colors = listOf(
                "\u001b[32m" to "Green",
                "\u001b[36m" to "Cyan",
                "\u001b[35m" to "Magenta",
                "\u001b[33m" to "Yellow",
                "\u001b[34m" to "Blue"
            )
            val filteredColors = colors.filter { it.first !in chosenColors }
            filteredColors.forEachIndexed { index, pair ->
                conn.send("${index + 1}. ${pair.second}")
            }
            var remoteColor: String
            while (true) {
                conn.send("[READ]")
                val colChoice = conn.read().trim().toIntOrNull()
                if (colChoice != null && colChoice in 1..filteredColors.size) {
                    remoteColor = filteredColors[colChoice - 1].first
                    break
                }
                conn.send("Invalid choice.")
            }
            chosenColors.add(remoteColor)

            conn.send("Setup complete! Waiting for game to start...")

            players += Player(
                name = name,
                token = remoteToken,
                isAi = false,
                customColor = remoteColor,
                connection = conn,
                supportsAnsi = clientAnsi
            )
        }

        val aiCount = totalPlayers - 1 - remoteCount
        if (aiCount > 0) {
            val colorsPool = getColorsPool(chosenColors)
            val aiNames = getAiNamesPool()
            repeat(aiCount) {
                val aiName = aiNames.removeFirst()
                val personality = getAiPersonality(aiName)
                players += Player(
                    name = aiName,
                    token = availableTokens.removeAt((availableTokens.indices).random()),
                    isAi = true,
                    personality = personality,
                    customColor = colorsPool.removeFirstOrNull() ?: "\u001b[0m",
                    supportsAnsi = true
                )
            }
        }

        return players.shuffled()
    }

    private fun runClientConnection() {
        println("Enter Host IP address (e.g. 192.168.1.42 or 127.0.0.1):")
        print("> ")
        val ip = readln().trim()
        println("Connecting to $ip on port 5050...")
        try {
            val socket = Socket(ip, 5050)
            val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
            val writer = PrintWriter(socket.getOutputStream(), true)
            println("Connected successfully!")
            
            while (true) {
                val line = reader.readLine() ?: break
                if (line == "[READ]") {
                    val input = readln()
                    writer.println(input)
                } else {
                    println(line)
                }
            }
        } catch (e: Exception) {
            println("Error connecting to host: ${e.message}")
        }
    }

    private fun chooseToken(available: List<PlayerToken>): PlayerToken {
        println()
        println("Choose your token:")
        available.forEachIndexed { index, token ->
            println("${index + 1}. $token")
        }
        while (true) {
            print("> ")
            val choice = readln().toIntOrNull()
            if (choice != null && choice in 1..available.size) {
                return available[choice - 1]
            }
            println("Invalid choice.")
        }
    }

    private fun chooseColor(chosen: List<String>): String {
        println()
        println("Choose your highlighted text color:")
        val colors = listOf(
            "\u001b[32m" to "Green",
            "\u001b[36m" to "Cyan",
            "\u001b[35m" to "Magenta",
            "\u001b[33m" to "Yellow",
            "\u001b[34m" to "Blue"
        )
        val filtered = colors.filter { it.first !in chosen }
        filtered.forEachIndexed { index, pair ->
            println("${index + 1}. ${pair.first}${pair.second}\u001b[0m")
        }
        while (true) {
            print("> ")
            val choice = readln().toIntOrNull()
            if (choice != null && choice in 1..filtered.size) {
                return filtered[choice - 1].first
            }
            println("Invalid choice.")
        }
    }

    private fun chooseAnsiSupport(): Boolean {
        println("Does your terminal support colors/clear screens? (Y/N)")
        while (true) {
            print("> ")
            val ans = readln().trim().lowercase()
            if (ans.startsWith("y")) return true
            if (ans.startsWith("n")) return false
            println("Please enter Y or N.")
        }
    }

    private fun getColorsPool(chosen: List<String>): MutableList<String> {
        val pool = mutableListOf(
            "\u001b[32m", "\u001b[36m", "\u001b[35m", "\u001b[33m",
            "\u001b[34m", "\u001b[31m", "\u001b[95m", "\u001b[96m"
        )
        pool.removeAll(chosen)
        pool.shuffle()
        return pool
    }

    private fun getAiNamesPool(): MutableList<String> {
        return mutableListOf(
            "Aarav", "Priya", "Rohan", "Ananya", "Vikram",
            "Sneha", "Arjun", "Kavya", "John", "Emily",
            "Michael", "Sophia", "James", "Olivia"
        ).apply { shuffle() }
    }

    private fun getAiPersonality(name: String): AiPersonality {
        return when (name) {
            "Rohan", "Aarav", "Arjun", "Michael", "James" -> AiPersonality.AGGRESSIVE
            "Priya", "Sneha", "Kavya", "Emily", "Sophia", "Olivia" -> AiPersonality.CONSERVATIVE
            else -> AiPersonality.BALANCED
        }
    }

    private fun getLocalIpAddress(): String {
        return try {
            java.net.DatagramSocket().use {
                it.connect(java.net.InetAddress.getByName("8.8.8.8"), 10002)
                it.localAddress.hostAddress
            }
        } catch (e: Exception) {
            "127.0.0.1"
        }
    }
}