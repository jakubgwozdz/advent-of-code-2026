package aoc2026.day9

import go
import helpers.Pos
import helpers.e
import helpers.get
import helpers.n
import helpers.s
import helpers.set
import helpers.w
import provideInput
import yearAndDayFromPackage

const val exampleA = """
    ...#..
    ......
    F...F.
    L..7..
    ......
    ...#..
""".trimIndent()


fun main() {
    val [event, day] = yearAndDayFromPackage { }
    val input = provideInput(event, day)
    go("part 1 ex", 290521) { part1(exampleA) }
    go("part 1", 7963537566) { part1(input) }
    go("part 2 ex", 662985) { part2(exampleA) }
    go("part 2") { part2(input) }
}

fun Char?.goN() = when (this) {
    '.' -> null
    'L', 'J', '|' -> true
    else -> false
}

fun Char?.goS() = when (this) {
    '.' -> null
    '7', 'F', '|' -> true
    else -> false
}

fun Char?.goW() = when (this) {
    '.' -> null
    '7', 'J', '-' -> true
    else -> false
}

fun Char?.goE() = when (this) {
    '.' -> null
    'L', 'F', '-' -> true
    else -> false
}

//class Board(data: String) {
//    val board = data.reader().readLines().map { it.toCharArray() }.toTypedArray()
//    fun score() =
//}
//
fun part1(data: String): Any {
    val board = data.reader().readLines().map { it.toMutableList() }
    var done = false
    while (!done) {
        done = true
        board.forEachIndexed { r, line ->
            line.forEachIndexed { c, ch ->
                if (ch == '.') {
                    val pos = Pos(r, c)
                    val goN = board[pos.n()].goS()
                    val goS = board[pos.s()].goN()
                    val goW = board[pos.w()].goE()
                    val goE = board[pos.e()].goW()
                    val possible = mutableSetOf('F', '7', 'J', 'L', '-', '|')
                    if (goN == false) possible.removeIf { it.goN() == true }
                    else if (goN == true) possible.removeIf { it.goN() == false }
                    if (goS == false) possible.removeIf { it.goS() == true }
                    else if (goS == true) possible.removeIf { it.goS() == false }
                    if (goW == false) possible.removeIf { it.goW() == true }
                    else if (goW == true) possible.removeIf { it.goW() == false }
                    if (goE == false) possible.removeIf { it.goE() == true }
                    else if (goE == true) possible.removeIf { it.goE() == false }

                    if (possible.isEmpty()) error("invalid")
                    val new = possible.singleOrNull()
                    if (new != null) {
                        board[pos] = new
                        done = false
                    }
                }
            }
        }
    }
    var cost = 0L
    board.forEachIndexed { r, line ->
        line.forEachIndexed { c, ch ->
            val base = when (ch) {
                '|' -> 2
                '-' -> 3
                'F' -> 5
                '7' -> 7
                'L' -> 11
                'J' -> 13
                else -> 0
            }
            val factor = 1 + r + c * 1000
            cost += base * factor
        }
    }
    return cost
}

fun part2(data: String): Any {
    return data.length to data.lines().size
}
