package aoc2026.day8

import go
import logged
import provideInput
import yearAndDayFromPackage

const val exampleA = """
    Seed: abcde
    Password start: 60
    Password length: 8
""".trimIndent()

fun main() {
    val [event, day] = yearAndDayFromPackage { }
    val input = provideInput(event, day)
    go("part 1 ex", "dceacbed") { part1(exampleA) }
    go("part 1", "hfcwjvcpqhvwjpqh") { part1(input) }
    go("part 2 ex", "edebcaac") { part2(exampleA) }
    go("part 2", "cwjppcvhfcwjhqhf") { part2(input) }
}

fun part1(data: String): Any {
    val [seed, startStr, lengthStr] = data.reader().readLines().map { it.substringAfter(": ") }.logged("parsed")
    return solve(seed, startStr.toLong(), lengthStr.toInt())
}

fun part2(data: String): Any {
    val [seed, startStr, lengthStr] = data.reader().readLines().map { it.substringAfter(": ") }.logged("parsed")
    return solve(seed, startStr.toLong() + 100000000000000, lengthStr.toInt())
}

// extremely inefficient
private fun solve(seed: String, start: Long, length: Int) = buildString {
    val sections = buildSections(seed, start, length)
    repeat(length) { i -> // 1-based
        val o = findIndex(start + i, sections)
        append(seed[o - 1])
    }
}

private fun buildSections(seed: String, start: Long, length: Int) = buildList {
    var p = seed.length.toLong()
    var i = 0L
    while (p <= start + length) {
        i++
        p += i
        add(p )
    }
}

private fun findIndex(o: Long, sections: List<Long>): Int {
    if (o < sections.first()) return o.toInt()
    val index = sections.binarySearch { o1 ->
        when {
            o1 < o -> -1
            o1 > o -> 1
            else -> 0
        }
    }
    val src = if (index >= 0) index + 1L else {
        val i1 = -index - 1
        val o1 = sections[i1]
        o1 - o + i1 +1
    }
    return findIndex(src, sections)
}
