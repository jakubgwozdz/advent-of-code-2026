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
    go("part 2") { part2(input) }
}

fun part1(data: String): Any {
    return data.reader().readLines().sumOf { line -> solve1(line) }
}

fun solve1(line: String): Int {
    val usedColors = line.filter { it != '?' }.toSet()
    if (usedColors.isEmpty()) return 1
    if (usedColors.size == 1) return 1
    val trimmed = line.trim('?')
    val l = trimmed.length
    val toDo = usedColors.map { it.toString() }.toMutableList()
    while (true) {
        val pattern = toDo.removeFirst()
        if (matches(trimmed, pattern, trimmed.length)) return pattern.length
        if (matches(trimmed, pattern, pattern.length)) toDo += usedColors.map { "$pattern$it" }
    }
}

fun matches(string: String, pattern: String, length: Int): Boolean {
    repeat(length) { i ->
        if (string[i] != '?' && string[i] != pattern[i % pattern.length]) return false
    }
    return true
}

fun part2(data: String): Any {
    return solve1(data.reader().readLines().joinToString(""))
}
