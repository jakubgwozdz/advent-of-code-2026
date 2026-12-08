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
    repeat(length) { i -> // 1-based
        val shortIndex = shortenIndex(start + i, seed.length)
        append(seed[shortIndex - 1])
    }
}

private fun findSection(elem: Long): Long {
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

// 1-based index
private fun shortenIndex(offset: Long, seedLength: Int): Int {
    var o0 = offset
    while (o0 > seedLength) {
        val o1 = o0 - seedLength
        val i = findSection(o1)
        o0 = (i + 1) * i / 2 - o1 + i
    }
    return o0.toInt()
}
