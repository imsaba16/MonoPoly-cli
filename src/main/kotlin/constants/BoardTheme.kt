package constants

enum class BoardTheme(
    val displayName: String,
    val propertyNames: List<String>
) {
    INDIA(
        "India",
        listOf(
            "Guwahati", "Bhubaneshwar",
            "Panaji", "Agra", "Vadodara",
            "Ludhiana", "Patna", "Bhopal",
            "Indore", "Nagpur", "Kochi",
            "Lucknow", "Chandigarh", "Jaipur",
            "Pune", "Hyderabad", "Ahmedabad",
            "Kolkata", "Chennai", "Bengaluru",
            "Delhi", "Mumbai",
            "Chennai Central", "Howrah", "New Delhi", "Chhatrapati Shivaji Terminus",
            "Electric Company", "Water Works"
        )
    ),
    US_ATLANTIC_CITY(
        "United States (Atlantic City)",
        listOf(
            "Mediterranean Avenue", "Baltic Avenue",
            "Oriental Avenue", "Vermont Avenue", "Connecticut Avenue",
            "St. Charles Place", "States Avenue", "Virginia Avenue",
            "St. James Place", "Tennessee Avenue", "New York Avenue",
            "Kentucky Avenue", "Indiana Avenue", "Illinois Avenue",
            "Atlantic Avenue", "Ventnor Avenue", "Marvin Gardens",
            "Pacific Avenue", "North Carolina Avenue", "Pennsylvania Avenue",
            "Park Place", "Boardwalk",
            "Reading Railroad", "Pennsylvania Railroad", "B. & O. Railroad", "Short Line Railroad",
            "Electric Company", "Water Works"
        )
    ),
    UK_LONDON(
        "United Kingdom (London)",
        listOf(
            "Old Kent Road", "Whitechapel Road",
            "The Angel Islington", "Euston Road", "Pentonville Road",
            "Pall Mall", "Whitehall", "Northumberland Avenue",
            "Bow Street", "Marlborough Street", "Vine Street",
            "Strand", "Fleet Street", "Trafalgar Square",
            "Leicester Square", "Coventry Street", "Piccadilly",
            "Regent Street", "Oxford Street", "Bond Street",
            "Park Lane", "Mayfair",
            "Kings Cross Station", "Marylebone Station", "Fenchurch Street Station", "Liverpool Street Station",
            "Electric Company", "Water Works"
        )
    ),
    SPACE_COLONY(
        "Space Colony (Sci-Fi)",
        listOf(
            "Lunar Base Beta", "Moon Outpost Delta",
            "Mars Dome One", "Valles Marineris", "Olympus Station",
            "Asteroid Belt Mines", "Ceres Station", "Pallas Port",
            "Europa Ice Dome", "Ganymede Colony", "Callisto Hub",
            "Titan Methane Port", "Enceladus Geysers", "Rhea Research Lab",
            "Oberon Cloud Station", "Titania Outpost", "Miranda Mining Station",
            "Triton Deep Core", "Neptune Station", "Nereid Shipyards",
            "Pluto Frontier", "Charon Station",
            "Orion Shuttle Dock", "Alpha Centauri Warp Gate", "Sirius Hyperlane", "Andromeda Space Elevator",
            "Solar Array Power Grid", "Atmosphere Recycler"
        )
    ),
    MYTHICAL_REALMS(
        "Mythical Realms",
        listOf(
            "Goblin Village", "Orc Camp",
            "Elven Woods", "Pixie Meadow", "Fairy Glen",
            "Dwarven Mines", "Stone Giant Peak", "Gnome Workshop",
            "Sirens Cove", "Kraken Abyss", "Poseidon Palace",
            "Camelot Castle", "Avalon Island", "Sherwood Forest",
            "Valhalla Hall", "Asgard Citadel", "Bifrost Bridge",
            "El Dorado City", "Atlantis Ruins", "Shangri-La Valley",
            "Mount Olympus", "Elysian Fields",
            "Pegasus Stables", "Dragon Aerie", "Phoenix Nest", "Gryphon Roost",
            "Alchemy Laboratory", "Wizard Tower Source"
        )
    )
}
