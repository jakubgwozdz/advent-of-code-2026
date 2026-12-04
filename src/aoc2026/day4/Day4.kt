package aoc2026.day4

import go
import yearAndDayFromPackage
import provideInput

val exampleA = """
    rgbrgbrgbr
    ?rv
    o??v???y
    ??bg?v??
    ??b?????
    ???
""".trimIndent()


fun main() {
    val (event, day) = yearAndDayFromPackage { }
    val input = provideInput(event, day)
    go("part 1 ex", 16) { part1(exampleA) }
    go("part 1", 7956) { part1(input) }
    go("part 2", 1768) { part2(input) }
}

fun part1(data: String): Any = data.reader().readLines().sumOf { line -> solveLine(line) }

fun part2(data: String): Any = solveLine(data.reader().readLines().joinToString(""))

fun solveLine(line: String): Int {
    var length = 0
    loop@ while (true) {
        length += 1
        val chunks = line.chunked(length)
        repeat(length) { i ->
            val t = chunks.map { if (i < it.length) it[i] else '?' }.toSet().filter { it != '?' }
            if (t.size > 1) continue@loop
        }
        return length
    }
}
