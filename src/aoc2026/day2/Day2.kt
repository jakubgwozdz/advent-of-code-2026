package aoc2026.day2

import debug
import go
import yearAndDayFromPackage
import provideInput

fun main() {
    val (event, day) = yearAndDayFromPackage { }
    val input = provideInput(event, day)
    go("part1 ex", 16) { part1("obbvb") }
    go("part 1", 3527) { part1(input) }
    go("part2 ex4", 103) { part2("roygbvroygbvroygbv") }
    go("part 2", 5851) { part2(input) }
}

fun part1(data: String): Any {
    var i = 0
    data.trim().map { c -> "roygbv".indexOf(c) }.forEach { co ->
        val o = i % 6
        if (co <= o) i += 6
        i += (co - o)
    }
    return i
}

fun part2(data: String) = data.trim().length * 6 - 5
