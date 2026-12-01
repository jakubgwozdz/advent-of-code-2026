package aoc2026.day1

import go
import yearAndDayFromPackage
import provideInput

val exampleA = """
    57
    57
    55
    57
    76
    78
    57
    45
    43
    78
    43
    76
    43
    78
    57
    45
    57
    76
    43
    43
    76
""".trimIndent()


fun main() {
    val (event, day) = yearAndDayFromPackage { }
    val input = provideInput(event, day)
    go("part1 ex", 186276) { part1(exampleA) }
    go("part 1", 687028804) { part1(input) }
    go("part 2", 312967830) { part2(input) }
}

fun part1(data: String) = data.longs()
    .groupingBy { it }.eachCount().entries.sortedBy { it.value }
    .takeLast(3).map { it.key }
    .reduce { a, b -> a * b }

fun part2(data: String) = data.longs()
    .groupingBy { it }.eachCount().entries.sortedBy { it.value }
    .take(3).map { it.key }
    .reduce { a, b -> a * b }

private fun String.longs(): List<Long> = reader().readLines().map { it.toLong() }
