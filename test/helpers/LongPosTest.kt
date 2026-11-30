package helpers

import kotlin.test.Test
import kotlin.test.assertEquals

class LongPosTest {
    @Test
    fun testLongPos() {
        testCases.forEach { pair ->
            val pos = longPos(pair.first, pair.second)
            assertEquals(pair, pos.row to pos.col)
        }
    }

    companion object {
        val testCases = listOf(
            0 to 0,
            1 to 2,
            -2 to -1,
            -1 to 4,
            5 to -6,
            Int.MAX_VALUE to Int.MAX_VALUE,
            Int.MAX_VALUE to Int.MIN_VALUE,
            Int.MIN_VALUE to Int.MAX_VALUE,
            Int.MIN_VALUE to Int.MIN_VALUE,
        )
    }

}
