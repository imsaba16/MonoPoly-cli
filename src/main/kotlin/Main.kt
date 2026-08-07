import configs.Language
import constants.CardSetType
import rules.BoardRules
import rules.CardRules
import rules.ChancesRules
import rules.PlayerRules
import java.util.Locale

fun main() {
    Language.init(Locale.UK)
    MonopolyGame().start()
}