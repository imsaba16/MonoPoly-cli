package rules

import kotlin.random.Random

class Dice {

    fun roll(): Pair<Int, Int> {
        return Random.nextInt(1,7) to Random.nextInt(1,7)
    }

}