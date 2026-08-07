package rules

import constants.PlayerToken
import model.Player

class PlayerRules {

    fun playersList() = listOf(
        Player("Aarav Sharma", PlayerToken.entries.random()),
        Player("Priya Patel", PlayerToken.entries.random()),
        Player("Rohan Mehta", PlayerToken.entries.random()),
        Player("Ananya Singh", PlayerToken.entries.random()),
        Player("Vikram Nair", PlayerToken.entries.random()),
        Player("Sneha Iyer", PlayerToken.entries.random()),
        Player("Arjun Gupta", PlayerToken.entries.random()),
        Player("Kavya Reddy", PlayerToken.entries.random()),

        Player("John Smith", PlayerToken.entries.random()),
        Player("Emily Johnson", PlayerToken.entries.random()),
        Player("Michael Brown", PlayerToken.entries.random()),
        Player("Sophia Davis", PlayerToken.entries.random()),
        Player("James Wilson", PlayerToken.entries.random()),
        Player("Olivia Miller", PlayerToken.entries.random()),
        Player("Daniel Anderson", PlayerToken.entries.random()),

        Player("Oliver Taylor", PlayerToken.entries.random()),
        Player("Charlotte Harris", PlayerToken.entries.random()),
        Player("George Walker", PlayerToken.entries.random()),
        Player("Amelia White", PlayerToken.entries.random()),
        Player("Harry Thompson", PlayerToken.entries.random()),
        Player("Isla Clark", PlayerToken.entries.random()),
        Player("Jack Lewis", PlayerToken.entries.random()),

        Player("Lucas Silva", PlayerToken.entries.random()),
        Player("Gabriel Santos", PlayerToken.entries.random()),
        Player("Mateus Oliveira", PlayerToken.entries.random()),
        Player("Pedro Costa", PlayerToken.entries.random()),
        Player("Ana Souza", PlayerToken.entries.random()),
        Player("Julia Ferreira", PlayerToken.entries.random()),
        Player("Beatriz Lima", PlayerToken.entries.random()),
        Player("Rafael Almeida", PlayerToken.entries.random())
    )

    private val aiNames = listOf(
        "Aarav",
        "Priya",
        "Rohan",
        "Ananya",
        "Vikram",
        "Sneha",
        "Arjun",
        "Kavya",
        "John",
        "Emily",
        "Michael",
        "Sophia",
        "James",
        "Olivia"
    )
}