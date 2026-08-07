package rules

import model.BoardSpace

class BoardRules {

    private val cards = CardRules().cardList().associateBy { it.name }

    fun board(): List<BoardSpace> = listOf(

        BoardSpace.Go,

        BoardSpace.Property(cards.getValue("Guwahati")),
        BoardSpace.CommunityChest,
        BoardSpace.Property(cards.getValue("Bhubaneshwar")),
        BoardSpace.Tax(200),

        BoardSpace.Property(cards.getValue("Chennai Central")),

        BoardSpace.Property(cards.getValue("Panaji")),
        BoardSpace.Chance,
        BoardSpace.Property(cards.getValue("Agra")),
        BoardSpace.Property(cards.getValue("Vadodara")),

        BoardSpace.Jail,

        BoardSpace.Property(cards.getValue("Ludhiana")),
        BoardSpace.Property(cards.getValue("Electric Company")),
        BoardSpace.Property(cards.getValue("Patna")),
        BoardSpace.Property(cards.getValue("Bhopal")),

        BoardSpace.Property(cards.getValue("Howrah")),

        BoardSpace.Property(cards.getValue("Indore")),
        BoardSpace.CommunityChest,
        BoardSpace.Property(cards.getValue("Nagpur")),
        BoardSpace.Property(cards.getValue("Kochi")),

        BoardSpace.FreeParking,

        BoardSpace.Property(cards.getValue("Lucknow")),
        BoardSpace.Chance,
        BoardSpace.Property(cards.getValue("Chandigarh")),
        BoardSpace.Property(cards.getValue("Jaipur")),

        BoardSpace.Property(cards.getValue("New Delhi")),

        BoardSpace.Property(cards.getValue("Pune")),
        BoardSpace.Property(cards.getValue("Hyderabad")),
        BoardSpace.Property(cards.getValue("Water Works")),
        BoardSpace.Property(cards.getValue("Ahmedabad")),

        BoardSpace.GoToJail,

        BoardSpace.Property(cards.getValue("Kolkata")),
        BoardSpace.Property(cards.getValue("Chennai")),
        BoardSpace.CommunityChest,
        BoardSpace.Property(cards.getValue("Bengaluru")),

        BoardSpace.Property(cards.getValue("Chhatrapati Shivaji Terminus")),

        BoardSpace.Chance,
        BoardSpace.Property(cards.getValue("Delhi")),
        BoardSpace.Tax(100), // Luxury Tax
        BoardSpace.Property(cards.getValue("Mumbai"))
    )
}