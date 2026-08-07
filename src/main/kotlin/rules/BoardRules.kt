package rules

import model.BoardSpace
import model.Card

class BoardRules(private val cards: List<Card>) {

    fun board(): List<BoardSpace> = listOf(
        BoardSpace.Go,                  // 0
        BoardSpace.Property(cards[0]),  // 1 (Brown 1)
        BoardSpace.CommunityChest,      // 2
        BoardSpace.Property(cards[1]),  // 3 (Brown 2)
        BoardSpace.Tax(200),            // 4
        BoardSpace.Property(cards[22]), // 5 (Railroad 1)
        BoardSpace.Property(cards[2]),  // 6 (Light Blue 1)
        BoardSpace.Chance,              // 7
        BoardSpace.Property(cards[3]),  // 8 (Light Blue 2)
        BoardSpace.Property(cards[4]),  // 9 (Light Blue 3)
        BoardSpace.Jail,                // 10
        BoardSpace.Property(cards[5]),  // 11 (Pink 1)
        BoardSpace.Property(cards[26]), // 12 (Utility 1 - Electric)
        BoardSpace.Property(cards[6]),  // 13 (Pink 2)
        BoardSpace.Property(cards[7]),  // 14 (Pink 3)
        BoardSpace.Property(cards[23]), // 15 (Railroad 2)
        BoardSpace.Property(cards[8]),  // 16 (Orange 1)
        BoardSpace.CommunityChest,      // 17
        BoardSpace.Property(cards[9]),  // 18 (Orange 2)
        BoardSpace.Property(cards[10]), // 19 (Orange 3)
        BoardSpace.FreeParking,         // 20
        BoardSpace.Property(cards[11]), // 21 (Red 1)
        BoardSpace.Chance,              // 22
        BoardSpace.Property(cards[12]), // 23 (Red 2)
        BoardSpace.Property(cards[13]), // 24 (Red 3)
        BoardSpace.Property(cards[24]), // 25 (Railroad 3)
        BoardSpace.Property(cards[14]), // 26 (Yellow 1)
        BoardSpace.Property(cards[15]), // 27 (Yellow 2)
        BoardSpace.Property(cards[27]), // 28 (Utility 2 - Water)
        BoardSpace.Property(cards[16]), // 29 (Yellow 3)
        BoardSpace.GoToJail,            // 30
        BoardSpace.Property(cards[17]), // 31 (Green 1)
        BoardSpace.Property(cards[18]), // 32 (Green 2)
        BoardSpace.CommunityChest,      // 33
        BoardSpace.Property(cards[19]), // 34 (Green 3)
        BoardSpace.Property(cards[25]), // 35 (Railroad 4)
        BoardSpace.Chance,              // 36
        BoardSpace.Property(cards[20]), // 37 (Blue 1)
        BoardSpace.Tax(100),            // 38 (Luxury Tax)
        BoardSpace.Property(cards[21])  // 39 (Blue 2)
    )
}