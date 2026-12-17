package aoc2026.day7

import go
import helpers.Pos
import helpers.col
import helpers.collections.increment
import helpers.div
import helpers.gcd
import helpers.minus
import helpers.plus
import helpers.row
import helpers.times
import provideInput
import yearAndDayFromPackage

const val exampleA = """
    A is at 10606,13707
    B is +17,-161 from A
    C is -91,+60 from D
    E is at 10379,13888
    G is +0,-0 from H
    SHOVEL is between F and C
    F is at 9960,13817
    D is between E and B
""".trimIndent()

fun main() {
    val [event, day] = yearAndDayFromPackage { }
    val input = provideInput(event, day)
    go("part 1 ex", "10185,13797") { part1(exampleA) }
    go("part 1", "14478,11722") { part1(input) }
    go("part 2", "15654,19830") { part2(input) }
}

fun part1(data: String) = parseAsLinearSystem(data.reader().readLines())
    .solve("SHOVEL")

fun part2(data: String) = parseAsLinearSystem(data.reader().readLines())
    .solve("X")

data class Equation(val coeffs: Map<String, Int>, val rhs: Pos) {

    operator fun plus(other: Equation): Equation {
        val newCoeffs = buildMap {
            putAll(coeffs)
            other.coeffs.forEach { [id, coeff] -> this[id] = (this[id] ?: 0) + coeff }
        }.filterValues { it != 0 }
        return Equation(newCoeffs, rhs + other.rhs)
    }

    operator fun minus(other: Equation): Equation {
        val newCoeffs = buildMap {
            putAll(coeffs)
            other.coeffs.forEach { [id, coeff] -> this[id] = (this[id] ?: 0) - coeff }
        }.filterValues { it != 0 }
        return Equation(newCoeffs, rhs - other.rhs)
    }

    operator fun times(other: Int): Equation {
        val newCoeffs = coeffs.mapValues { [_, v] -> v * other }
        return Equation(newCoeffs, rhs * other)
    }

    operator fun div(other: Int): Equation {
        check(coeffs.values.all { it % other == 0 })
        check(rhs.row % other == 0)
        check(rhs.col % other == 0)
        return Equation(coeffs.mapValues { [_, v] -> v / other }, rhs / other)
    }

    fun normalized(): Equation {
        val gcd = coeffs.values.fold(gcd(rhs.row, rhs.col)) { a, b -> gcd(a, b) }
        return this / gcd
    }
}

fun List<Equation>.solve(item: String): Pos = this
//    .pruneIrrelevant(item)
    .reduceEquations(item)
    .findSolution(item)
    ?: error("no solution")

fun List<Equation>.pruneIrrelevant(relevant: String): List<Equation> {
    var done = false
    var pruned = this
    while (!done) {
        done = true
        val counters = mutableMapOf<String, Int>().apply { increment(relevant) }
        pruned.forEach { [coeffs, _] ->
            coeffs.keys.forEach { counters.increment(it) }
        }
        pruned = pruned.filter { [coeffs, _] ->
            coeffs.keys.all { counters[it]!! > 1 }.also { done = done && it }
        }
    }
    return pruned
}

fun List<Equation>.reduceEquations(itemToSolve: String): List<Equation> {
    val result = toMutableSet()
    val toGo = flatMap { it.coeffs.keys }.toMutableSet()
    toGo -= itemToSolve
    while (toGo.isNotEmpty()) {
        val id = toGo.first()
        val eqs = result.filter { id in it.coeffs }
        if (eqs.size <= 2) toGo -= id
        if (eqs.size >= 2) {
            val [eq0, eq1] = eqs
            if (eqs.size == 2) result -= eq0
            result -= eq1
            result += (eq0 * eq1.coeffs[id]!! - eq1 * eq0.coeffs[id]!!).normalized()
        } else result -= eqs.toSet() // equations with one are irrelevant
    }
    return result.toList()
}

fun List<Equation>.findSolution(item: String) = firstOrNull { [coeffs, _] -> coeffs.keys.singleOrNull() == item }
    ?.let { (coeffs, rhs) -> rhs / coeffs.values.single().also { check(rhs.row % it == 0 && rhs.col % it == 0) } }


private fun parseAsLinearSystem(instructions: List<String>): List<Equation> = instructions.map { line ->
    val [id, where] = line.split(" is ")
    if (where.startsWith("at ")) {
        val [r, c] = where.substringAfter("at ").split(",")
        Equation(mapOf(id to 1), Pos(r.toInt(), c.toInt()))
    } else if (where.startsWith("between ")) {
        val [a, b] = where.substringAfter("between ").split(" and ")
        Equation(mapOf(id to 2, a to -1, b to -1), Pos(0, 0))
    } else if (where.contains(" from ")) {
        val [offset, a] = where.split(" from ")
        val [r, c] = offset.split(',').map { it.removePrefix("+").toInt() }
        Equation(mapOf(id to 1, a to -1), Pos(r, c))
    } else error("bad line: $line")
}

fun List<Equation>.printAsMatrix() {

    val ids: Array<String> = buildSet { this@printAsMatrix.forEach { addAll(it.coeffs.keys) } }.toTypedArray()
    val matrixA: Array<IntArray> = Array(size) { i ->
        IntArray(ids.size) { j ->
            this[i].coeffs[ids[j]] ?: 0
        }
    }
    val matrixB: Array<Pos> = Array(size) { i -> this[i].rhs }

    repeat(ids.maxOf { it.length }) { i ->
        println(ids.joinToString(" ") { it.getOrElse(i) { ' ' }.toString().padStart(2) })
    }
    println()
    matrixA.forEachIndexed { i, a ->
        println("${a.joinToString(" ") { it.toString().padStart(2) }} = ${matrixB[i]}")
    }

    println("${ids.size} variables, $size equations")
}
