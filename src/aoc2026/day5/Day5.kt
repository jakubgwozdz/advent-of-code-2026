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
//    go("part 1 ex", 4268) { part1(exampleA) }
    go("part 1", 23672) { part1(input) }
    go("part 2", 40676585) { part2(input) }
}

typealias Op = (Long) -> Long

private fun parse(data: String) = data.splitToSequence(Regex("""\s"""))
    .filter(String::isNotBlank)
    .map { s ->
        when {
            s.length == 3 -> { v: Long -> v * 10 + s[1].digitToInt() }
            s[1] == '*' -> { v: Long -> v * s[2].digitToInt() }
            s[1] == '/' -> { v: Long -> v / s[2].digitToInt() }
            s.substring(2..3) == "->" -> { v: Long -> v.toString().replace(s[1], s[4]).toLong() }
            s == "[bksp]" -> { v: Long -> v / 10 }
            s == "[oct]" -> { v: Long -> v.toString(8).toLong() }
            else -> error("Invalid op: $s")
        }
    }
    .toList()

private fun tryAll(prev: List<Long>, ops: List<Op>, visited: MutableSet<Long>, limit: Long? = null) =
    prev.flatMap { v ->
        ops.mapNotNull { op ->
            val n = op(v)
            if (n !in visited && (limit == null || n < limit)) n.also { visited += n }
            else null
        }
    }
        .also {println(it.size to visited.size) }

fun part1(data: String): Any {
    val ops: List<Op> = parse(data)
    val visited = mutableSetOf(0L)

    var l = listOf(0L)
    repeat(3) {
        l = tryAll(l, ops, visited)
    }

    return visited.sum()
}

fun part2(data: String): Any {
    val ops: List<Op> = parse(data)
    val visited = mutableSetOf(0L)

    var l = listOf(0L)
    while (l.isNotEmpty()) {
        l = tryAll(l, ops, visited, 10000)
    }

    return visited.sum()
}
