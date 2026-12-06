package aoc2026.day0

import debug
import go
import yearAndDayFromPackage
import provideInput

const val exampleA = """
    
""".trimIndent()


fun main() {
    val [event, day] = yearAndDayFromPackage { }
    val input = provideInput(event, day)
    go("part 1 ex", exampleA) { part1(exampleA) }
    go("part 1") { part1(input) }
    go("part 2") { part2(input) }
}

fun part1(data: String): Any {
    debug { "length ${data.length} in ${data.lines().size} lines" }
    return data
}

fun part2(data: String): Any {
    return data.length to data.lines().size
}
