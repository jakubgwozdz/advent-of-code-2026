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

typealias Op = (Int) -> Int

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

private fun nextGen(prev: List<Int>, ops: List<Op>, visited: MutableSet<Int>, limit: Int? = null) =
    prev.flatMap { v ->
        ops.mapNotNull { op ->
            val n = op(v)
            if (n !in visited && (limit == null || n < limit)) n.also { visited += n }
            else null
        }
    }

private fun nextGen(ops: List<Op>, found: IntArray, generation: Int): Int {
    var added = 0
    found.indices.forEach { v ->
        if (found[v] == generation) {
            ops.forEach { op ->
                val n = op(v)
                if (n < found.size && found[n] == 0) {
                    found[n] = generation + 1
                    added += n
                }
            }
        }
    }
    return added
}

fun part1(data: String): Any {
    val ops: List<Op> = parse(data)
    val found = IntArray(1000) // 999 is max in three presses if all numbers are single-digit
    found[0] = 1

    var result = 0
    (1..3).forEach { result += nextGen(ops, found, it) }

    return result
}

fun part2(data: String): Any {
    val ops: List<Op> = parse(data)
    val found = IntArray(10000)
    var generation = 1
    found[0] = generation
    var result = 0

    while (true) {
        val new = nextGen(ops, found, generation)
        if (new == 0) return result
        result += new
        generation++
    }
}
