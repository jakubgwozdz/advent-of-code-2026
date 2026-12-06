package aoc2026.day3

import go
import helpers.Pos
import helpers.get
import yearAndDayFromPackage
import provideInput
import kotlin.math.min

const val exampleA = """
    #####
    #####
    #####
    #####
    #####
""".trimIndent()

const val exampleB = """
    #.###
    .##.#
    ##.##
    .#.#.
    .##.#
""".trimIndent()

fun main() {
    val [event, day] = yearAndDayFromPackage { }
    val input = provideInput(event, day)
    go("part 1 ex", 30) { part1(exampleA) }
    go("part 1") { part1(input) }
    go("part 2 ex", 5) { part2(exampleB) }
    go("part 2", 1147) { part2(input) }
}

fun part1(data: String): Any {
    val map = data.reader().readLines()
    var result = 0
    map.forEachIndexed { r0, row ->
        row.forEachIndexed { c0, ch ->
            if (ch == '#') {
                val max = min(map.lastIndex - r0, row.lastIndex - c0)
                result += (1..max).count { length -> map.hasSquare(r0, c0, length, 0) }
            }
        }
    }
    return result
}

fun part2(data: String): Any {
    val map = data.reader().readLines()
    var result = 0
    map.forEachIndexed { r0, row ->
        row.forEachIndexed { c0, ch ->
            if (ch == '#') {
                val max = min(map.lastIndex - r0, row.lastIndex - c0)
                repeat(map.lastIndex - r0) { skew ->
                    result += (1..max).count { length -> map.hasSquare(r0, c0, length, skew) }
                }
            }
        }
    }
    return result
}

private fun List<String>.hasSquare(r0: Int, c0: Int, length: Int, skew: Int) =
    this[Pos(r0 + skew, c0 + length)] == '#' &&
            this[Pos(r0 + skew + length, c0 + length - skew)] == '#' &&
            this[Pos(r0 + length, c0 - skew)] == '#'
