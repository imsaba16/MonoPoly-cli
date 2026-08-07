package model

import constants.ChanceCardType

data class ChanceCard(
    val cardEffect: String,
    val chanceCardType: ChanceCardType,
    val value: Int? = null
)
