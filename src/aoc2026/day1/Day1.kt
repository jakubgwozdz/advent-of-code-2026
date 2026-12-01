package aoc2026.day1

import go
import provideInput
import yearAndDayFromPackage

fun main() {
    val (event, day) = yearAndDayFromPackage { }
    val input = provideInput(event, day)
    go("part 1", 687028804) { part1(input) }
    go("part 1 O(n)", 687028804) { part1superfast(input) }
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

// PoC for O(n) solution
fun part1superfast(data: String): Any {
    val longs = data.longs()
    val sparseCounts = IntArray(longs.max().toInt() + 1)
    longs.forEach { sparseCounts[it.toInt()]++ }

    val used = sparseCounts.count { it > 0 }
    var u = 0
    val ids = IntArray(used)
    val counts = IntArray(used)

    // reduce array
    sparseCounts.forEachIndexed { id, count ->
        if (count > 0) {
            ids[u] = id
            counts[u] = count
            u++
        }
    }

    fun takeMostCommon(): Int {
        var idx0 = 0 // index of most common
        counts.forEachIndexed { idx, count -> if (counts[idx0] < count) idx0 = idx }
        counts[idx0] = 0
        return ids[idx0]
    }

    return takeMostCommon() * takeMostCommon() * takeMostCommon()
}

