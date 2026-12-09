package aoc2026.day8

import go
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
    val [seed, startStr, lengthStr] = data.reader().readLines().map { it.substringAfter(": ") }
    return solve(seed, startStr.toLong(), lengthStr.toInt())
}

fun part2(data: String): Any {
    val [seed, startStr, lengthStr] = data.reader().readLines().map { it.substringAfter(": ") }
    return solve(seed, startStr.toLong() + 100000000000000, lengthStr.toInt())
}

private fun solve(seed: String, start: Long, length: Int) = buildString {
    repeat(length) { append(charAt(start + it, seed)) }
}

// find minimal triangle number's index
private fun findTriangleNumberIndex(elem: Long): Long {
    val op = { i: Long -> (i + 1) * i / 2 }
    var l = -1L
    var r = 1L
    while (op(r) < elem) r = r shl 1 // quick find upper bound
    while (l < r - 1) {
        val mid = (l + r) / 2
        if (op(mid) < elem) l = mid else r = mid
    }
    return r
}

// 1-based offset
private fun charAt(offset: Long, seed: String): Char {
    var o0 = offset
    while (o0 > seed.length) {
        val o1 = o0 - seed.length
        val i = findTriangleNumberIndex(o1)
        o0 = (i + 1) * i / 2 - o1 + i
    }
    return seed[o0.toInt() - 1]
}
