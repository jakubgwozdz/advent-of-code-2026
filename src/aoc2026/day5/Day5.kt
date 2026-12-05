@file:OptIn(ExperimentalSerializationApi::class)

package aoc2026.day5

import go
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

private fun nextGen(buttons: List<Button>, found: ByteArray, generation: Byte): Int {
    var added = 0
    val notFound = 0.toByte()
    found.indices.forEach { v ->
        if (found[v] == generation) {
            buttons.map { it(v) }.forEach { n ->
                if (n < found.size && found[n] == notFound) {
                    found[n] = (generation + 1).toByte()
                    added += n
                }
            }
        }
    }
    return added
}

fun part1(data: String): Any {
    val buttons: List<Button> = parse(data)
    val found = ByteArray(1000) // 999 is max in three presses if all numbers are single-digit
    var generation = 1.toByte()
    found[0] = generation
    var result = 0
    while (generation <= 3) result += nextGen(buttons, found, generation++)
    return result
}

fun part2(data: String): Any {
    val buttons: List<Button> = parse(data)
    val found = ByteArray(10000)
    var generation = 1.toByte()
    found[0] = generation
    var result = 0
    var done = false
    while (!done) result += nextGen(buttons, found, generation++).also { if (it == 0) done = true }
    return result
}
