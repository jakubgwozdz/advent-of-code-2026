@file:OptIn(ExperimentalSerializationApi::class)

package aoc2026.day5

import go
import helpers.collections.BitArray
import kotlinx.serialization.ExperimentalSerializationApi
import yearAndDayFromPackage
import provideInput

val exampleA = """
    [9] [*9] [/2] [1->9] [oct] [bksp]
""".trimIndent()


fun main() {
    val (event, day) = yearAndDayFromPackage { }
    val input = provideInput(event, day)
    go("part 1 ex", 4268) { part1(exampleA) }
    go("part 1", 23672) { part1(input) }
    go("part 2", 40676585) { part2(input) }
}

typealias Button = (Int) -> Int

private fun parse(data: String) = data.splitToSequence(Regex("""\s"""))
    .filter(String::isNotBlank)
    .map { s ->
        when {
            s.length == 3 -> { v: Int -> v * 10 + s[1].digitToInt() }
            s[1] == '*' -> { v: Int -> v * s[2].digitToInt() }
            s[1] == '/' -> { v: Int -> v / s[2].digitToInt() }
            s.substring(2..3) == "->" -> { v: Int -> v.toString().replace(s[1], s[4]).toInt() }
            s == "[bksp]" -> { v: Int -> v / 10 }
            s == "[oct]" -> { v: Int -> v.toString(8).toInt() }
            else -> error("Invalid op: $s")
        }
    }
    .toList()

private fun nextGen(buttons: List<Button>, found: BitArray, foundRecently: BitArray): Int {
    var added = 0
    val foundNow = BitArray(found.size)
    repeat(found.size) { v ->
        if (foundRecently[v]) {
            buttons.map { it(v) }.forEach { n ->
                if (n < found.size && !found[n]) {
                    found[n] = true
                    foundNow[n] = true
                    added += n
                }
            }
        }
    }
    foundNow.copyInto(foundRecently)
    return added
}

fun part1(data: String): Any {
    val buttons: List<Button> = parse(data)
    val found = BitArray(1000) // 999 is max in three presses if all numbers are single-digit
    val foundRecently = BitArray(found.size).also { it[0] = true }
    var result = 0
    repeat(3) { result += nextGen(buttons, found, foundRecently) }
    return result
}

fun part2(data: String): Any {
    val buttons: List<Button> = parse(data)
    val found = BitArray(10000)
    val foundRecently = BitArray(found.size).also { it[0] = true }
    var result = 0
    var done = false
    while (!done) result += nextGen(buttons, found, foundRecently).also { if (it == 0) done = true }
    return result
}
