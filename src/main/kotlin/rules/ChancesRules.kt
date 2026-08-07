package rules

import configs.Language.t
import constants.ChanceCardType
import model.ChanceCard

class ChancesRules {
    fun chanceList(): List<ChanceCard> = listOf(
        ChanceCard(t("chance1"), ChanceCardType.MOVEMENT, 200),
        ChanceCard(t("chance2"), ChanceCardType.RECEIVE_MONEY, 100),
        ChanceCard(t("chance3"), ChanceCardType.PAY_MONEY, -50),
        ChanceCard(t("chance4"), ChanceCardType.RECEIVE_MONEY, 50),
        ChanceCard(t("chance5"), ChanceCardType.SPECIAL),
        ChanceCard(t("chance6"), ChanceCardType.MOVEMENT),
        ChanceCard(t("chance7"), ChanceCardType.RECEIVE_MONEY, 50),
        ChanceCard(t("chance8"), ChanceCardType.RECEIVE_MONEY, 100),
        ChanceCard(t("chance9"), ChanceCardType.RECEIVE_MONEY_PLAYERS,),
        ChanceCard(t("chance10"), ChanceCardType.RECEIVE_MONEY, 50),
        ChanceCard(t("chance11"), ChanceCardType.PAY_MONEY, 100),
        ChanceCard(t("chance12"), ChanceCardType.PAY_MONEY, 50),
        ChanceCard(t("chance13"), ChanceCardType.RECEIVE_MONEY, 100),
        ChanceCard(t("chance14"), ChanceCardType.PROPERTY_PAY),
        ChanceCard(t("chance15"), ChanceCardType.RECEIVE_MONEY, 50),
        ChanceCard(t("chance16"), ChanceCardType.RECEIVE_MONEY, 100),
        ChanceCard(t("chance17"), ChanceCardType.MOVEMENT_UTILITY),
        ChanceCard(t("chance18"), ChanceCardType.MOVEMENT_RAILROAD)
    )

}