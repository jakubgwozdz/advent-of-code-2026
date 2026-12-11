package aoc2026.day11

import debug
import go
import logged
import provideInput
import yearAndDayFromPackage

const val exampleA = """
    acc = acc + 48 if acc < 460
    acc = 1538 - acc
    acc = 2109 - acc if acc > 1055
    acc = acc + 513
    acc = acc + -8 if acc > 1554
    acc = 3937 - acc
    acc = 4773 - acc if acc > 2385
    acc = acc + 1 if acc > 2380
    acc = 4765 - acc if acc < 2382
    acc = acc + -1 if acc < 2384
    acc = 4769 - acc if acc < 2385
    acc = acc + -359
""".trimIndent()

fun main() {
    val [event, day] = yearAndDayFromPackage { }
    val input = provideInput(event, day)
    go("part 1 ex", 3545) { part1(exampleA) }
    go("part 1", 87339902) { part1(input) }
    go("part 2 ex", 40) { part2(exampleA) }
    go("part 2", 128465305240422) { part2(input) }
}

fun part1(data: String): Any = data.reader().readLines().fold(2026L) { acc, line ->
    val plusOffset = if (line.contains("acc + ")) plusOffset(line) else null
    val minusFrom = if (line.contains(" - acc")) minusFrom(line) else null
    val gtThreshold = if (line.contains(" if acc > ")) gtThreshold(line) else null
    val ltThreshold = if (line.contains(" if acc < ")) ltThreshold(line) else null
    gtThreshold?.let { if (acc > it) null else acc }
        ?: ltThreshold?.let { if (acc < it) null else acc }
        ?: plusOffset?.let { acc + it }
        ?: minusFrom?.let { it - acc }
        ?: error("invalid line '$line'")
}

fun part2(data: String): Any = data.reader().readLines()
    .reversed().foldIndexed(listOf(2026L..2026L)) { index, nextAcc, line ->
        debug { "index: $index, line: $line" }
        val plusOffset = if (line.contains("acc + ")) plusOffset(line) else null
        val minusFrom = if (line.contains(" - acc")) minusFrom(line) else null
        val gtThreshold = if (line.contains(" if acc > ")) gtThreshold(line) else null
        val ltThreshold = if (line.contains(" if acc < ")) ltThreshold(line) else null

        val op = { acc: Long ->
            gtThreshold?.let { if (acc > it) null else acc }
                ?: ltThreshold?.let { if (acc < it) null else acc }
                ?: plusOffset?.let { acc + it }
                ?: minusFrom?.let { it - acc }
                ?: error("invalid line '$line'")
        }
        val reverseOp = { r0: LongRange ->
            val r1 = plusOffset?.let { r0.first - it..r0.last - it }
                ?: minusFrom?.let { it - r0.last..it - r0.first }
                ?: error("invalid line '$line'")
            val rangesOp = { l: List<Long> ->
                buildList {
                    l.sorted().zipWithNext().forEach { [a, b] ->
                        if (op(a) in r0) add(a..a)
                        if (a < b && (op(b) in r0)) add(b..b)
                        if (a + 1 < b && (op(a + 1) in r0)) add(a + 1..<b)
                    }
                }
            }
            buildList {
                if (gtThreshold != null) {
                    listOf(r1.first, r1.last, r0.first, r0.last, gtThreshold, gtThreshold + 1)
                        .sorted().zipWithNext().forEach { [a, b] ->
                            if (op(a) in r0) add(a..a)
                            if (a < b && (op(b) in r0)) add(b..b)
                            if (a + 1 < b && (op(a + 1) in r0)) add(a + 1..<b)
                        }
                } else if (ltThreshold != null) {
                    listOf(r1.first, r1.last, r0.first, r0.last, ltThreshold - 1, ltThreshold)
                        .sorted().zipWithNext().forEach { [a, b] ->
                            if (op(a) in r0) add(a..a)
                            if (a < b && (op(b) in r0)) add(b..b)
                            if (a + 1 < b && (op(a + 1) in r0)) add(a + 1..<b)
                        }
                } else add(r1)
            }
        }
        var result = buildList {
            nextAcc.forEach {
                addAll(reverseOp(it).logged("$it"))
            }
        }.sortedBy { it.first }
        // compact
        var done = false
        while (!done && result.size > 1) {
            println("compacting $result")
            done = true
            result = buildList {
                add(result.first())
                result.drop(1).forEach { r1 ->
                    val r0 = this.removeLast()
                    if (r1.last in r0) add(r0).also { done = false }
                    else if (r1.first in r0) add(r0.first..r1.last).also { done = false }
                    else if (r1.first == r0.last + 1) add(r0.first..r1.last).also { done = false }
                    else {
                        add(r0); add(r1)
                    }
                }
            }.sortedBy { it.first }
        }
        result
    }
//    .sorted()
//    .onEach { println("$it -> ${solve( data,it)}") }
    .sumOf { it.last - it.first + 1 }

private fun plusOffset(line: String): Long = line.substringAfter("+ ").substringBefore(' ').toLong()
private fun minusFrom(line: String): Long = line.substringAfter("acc = ").substringBefore(" - acc").toLong()
private fun ltThreshold(line: String): Long = line.substringAfter("< ").toLong()
private fun gtThreshold(line: String): Long = line.substringAfter("> ").toLong()
