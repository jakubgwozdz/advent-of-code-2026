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

fun part1(data: String): Any {
    val board = data.reader().readLines().map { it.toMutableList() }
    var done = false
    while (!done) {
        done = true
        board.forEachIndexed { r, line ->
            line.forEachIndexed { c, ch ->
                if (ch == '.') {
                    val pos = Pos(r, c)
                    val above = when (board[pos.n()]) {
                        '.' -> null
                        null -> false
                        '#' -> false
                        'L', 'J', '-' -> false
                        '7', 'F', '|' -> true
                        else -> error("'${board[pos.n()]}' at ${pos.n()}")
                    }
                    val below = when (board[pos.s()]) {
                        null -> false
                        '#' -> false
                        '.' -> null
                        '7', 'F', '-' -> false
                        'L', 'J', '|' -> true
                        else -> error("'${board[pos.s()]}' at ${pos.s()}")
                    }
                    val left = when (board[pos.w()]) {
                        null -> false
                        '#' -> false
                        '.' -> null
                        '7', 'J', '|' -> false
                        'L', 'F', '-' -> true
                        else -> error("'${board[pos.w()]}' at ${pos.w()}")
                    }
                    val right = when (board[pos.e()]) {
                        null -> false
                        '#' -> false
                        '.' -> null
                        'L', 'F', '|' -> false
                        '7', 'J', '-' -> true
                        else -> error("'${board[pos.e()]}' at ${pos.e()}")
                    }
                    val new = when {
                        above == false && left == false -> 'F'
                        above == false && right == false -> '7'
                        below == false && left == false -> 'L'
                        below == false && right == false -> 'J'
                        above == false && below == false -> '-'
                        right == false && left == false -> '|'
                        above == true && left == true -> 'J'
                        above == true && right == true -> 'L'
                        below == true && left == true -> '7'
                        below == true && right == true -> 'F'
                        above == true && below == true -> '|'
                        right == true && left == true -> '-'
                        else -> null
                    }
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
            val factor = 1 + r + c*1000
            cost += base * factor
        }
    }
    return cost
}

fun part2(data: String): Any {
    return data.length to data.lines().size
}
