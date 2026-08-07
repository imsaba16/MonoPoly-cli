package model

import constants.PropertyState

data class Card(
    val name: String,
    val cardSetType: String,
    val price: Int,
    val rents: List<Int> = emptyList(),
    var propertyState: PropertyState = PropertyState.UNOWNED,
    var owner: Player? = null,
    var isInMortgage: Boolean = false,
    var buildingCount: Int = 0,
)