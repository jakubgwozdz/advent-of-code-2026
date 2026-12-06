package aoc2026.day4

import go
import yearAndDayFromPackage
import provideInput

const val exampleA = """
    rgbrgbrgbr
    ?rv
    o??v???y
    ??bg?v??
    ??b?????
    ???
""".trimIndent()


fun main() {
    val [event, day] = yearAndDayFromPackage { }
    val input = provideInput(event, day)
    go("part 1 ex", 16) { part1(exampleA) }
    go("part 1", 7956) { part1(input) }
    go("part 2", 1768) { part2(input) }
}

fun part1(data: String): Any = data.reader().readLines().sumOf { line -> solveLine(line) }

fun part2(data: String): Any = solveLine(data.reader().readLines().joinToString(""))

fun solveLine(line: String) = (1..line.length).first { checkPeriod(line, it) }

fun checkPeriod(line: String, period: Int) = (0..<period).all { checkPeriodForOffset(line, period, it) }

fun checkPeriodForOffset(line: String, period: Int, offset: Int): Boolean {
    var ch = '?'
    var i = offset
    while (i < line.length) {
        if (ch == '?') ch = line[i]
        else if (line[i] != '?' && line[i] != ch) return false
        i += period
    }
    return true
}
