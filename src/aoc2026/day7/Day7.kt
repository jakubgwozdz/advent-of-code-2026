package aoc2026.day7

import go
import helpers.Pos
import helpers.col
import helpers.minus
import helpers.plus
import helpers.row
import helpers.unaryMinus
import logged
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
    go("part 2") { part2(input) }
}

sealed interface Node {
    data class At(val pos: Pos) : Node {
        override fun needs(): List<String> = emptyList()
        override fun calculate(graph: Map<String, Node>): Pos = pos
    }

    data class From(val node: String, val offset: Pos) : Node {
        private var cached: Pos? = null
        override fun needs(): List<String> = listOf(node)
        override fun calculate(graph: Map<String, Node>): Pos = cached
            ?: ((graph[node] ?: error("no $node")).calculate(graph) + offset).also { cached = it }
    }

    data class Between(val nodeA: String, val nodeB: String) : Node {
        private var cached: Pos? = null
        override fun needs(): List<String> = listOf(nodeA, nodeB)
        override fun calculate(graph: Map<String, Node>): Pos {
            cached?.let { return it }
            val [rA, cA] = (graph[nodeA] ?: error("no $nodeA")).calculate(graph)
            val [rB, cB] = (graph[nodeB] ?: error("no $nodeB")).calculate(graph)
            return Pos((rA + rB) / 2, (cA + cB) / 2).also { cached = it }
        }
    }

    fun needs(): List<String>
    fun calculate(graph: Map<String, Node>): Pos
}

fun part1(data: String) = Graph(data.reader().readLines()).solve("SHOVEL")
fun part2(data: String) = Graph(data.reader().readLines()).solve("X")

private class Graph(instructions: List<String>) {
    val known = mutableMapOf<String, Pos>()

    val offsetRules = mutableListOf<Triple<String, Pos, String>>()
    val midpointRules = mutableListOf<Triple<String, String, String>>()

    override fun toString(): String {
        return "known: ${known.size}; midpoint rules: ${midpointRules.size}; offset rules: ${offsetRules.size}"
    }

    init {
        instructions.forEach { line ->
            val [id, where] = line.split(" is ")
            if (where.startsWith("at ")) {
                val [r, c] = where.substringAfter("at ").split(",")
                known[id] = Pos(r.toInt(), c.toInt())
            } else if (where.startsWith("between ")) {
                val [a, b] = where.substringAfter("between ").split(" and ")
                midpointRules.add(Triple(a, id, b))
                midpointRules.add(Triple(b, id, a))
            } else if (where.contains(" from ")) {
                val [offset, a] = where.split(" from ")
                val [r, c] = offset.split(',').map { it.removePrefix("+").toInt() }
                offsetRules.add(Triple(a, Pos(r, c), id))
                offsetRules.add(Triple(id, Pos(-r, -c), a))
            } else error("bad line: $line")
        }
    }

    fun solveEasy(id: String): Pos? {
        var k = known.size
        while (true) {
            known[id]?.let { return it }
            midpointRules.removeIf { [a, b, c] -> a in known && b in known && c in known }
            midpointRules.forEach { [a, b, c] ->
                val pA = known[a]
                val pB = known[b]
                val pC = known[c]
                when {
                    pA != null && pC != null -> known[b] = Pos((pA.row + pC.row) / 2, (pA.col + pC.col) / 2)
                    pA != null && pB != null -> known[c] = pB + (pB - pA)
                    pB != null && pC != null -> known[a] = pB + (pB - pC)
                }
            }
            offsetRules.removeIf { [a, _, b] -> a in known && b in known }
            offsetRules.forEach { [a, o, b] ->
                val pA = known[a]
                val pB = known[b]
                when {
                    pA != null -> known[b] = pA + o
                    pB != null -> known[a] = pB - o
                }
            }
            if (k == known.size) return null
            k = known.size
        }
    }

    fun limitToImportant(id: String) {
        val important = findImportant(id)
        midpointRules.removeIf { [a, b, c] -> a !in important && b !in important && c !in important }
        offsetRules.removeIf { [a, _, b] -> a !in important && b !in important }
        midpointRules.removeIf { [a, b, c] -> a in known && b in known && c in known }
        offsetRules.removeIf { [a, _, b] -> a in known && b in known }
        known.filterKeys { it in important }.let { known.clear(); known += it }
    }

    private fun findImportant(id: String) = if (id in known) setOf(id) else buildSet {
        val toGo = mutableSetOf(id)
        while (toGo.isNotEmpty()) {
            val next = toGo.first().also { toGo.remove(it) }
            var added = false
            midpointRules.forEach { [a, b, c] ->
                if ((a == next || b == next || c == next) && (a !in known || b !in known || c !in known)) {
                    if (a !in this) toGo += a
                    if (b !in this) toGo += b
                    if (c !in this) toGo += c
                    added = true
                }
            }
            offsetRules.forEach { [a, _, b] ->
                if ((a == next || b == next) && (a !in known || b !in known)) {
                    if (a !in this) toGo += a
                    if (b !in this) toGo += b
                    added = true
                }
            }
            if (added) add(next)
        }
    }

    // without xcheck : known: 65; midpoint rules: 291; offset rules: 220

    fun crossCheckOffsetsAndMidpoints() {
        val new = mutableListOf<Triple<String, Pos, String>>()
        offsetRules.forEach { [a0, o, b0] ->
            midpointRules.removeIf { [a1, b1, c1] ->
                if (a0 in listOf(a1, b1, c1) && b0 in listOf(a1, b1, c1)) {
                    TODO("$a0+$o->$b0 in $a1--$b1--$c1")
                }
                when {
                    a0 == a1 && b0 == b1 -> new.add(Triple(b1, o, c1))
                    a0 == b1 && b0 == c1 -> new.add(Triple(a1, o, b1))
                    else -> false
                }
            }
        }
        offsetRules.addAll(new.map {
            if (it.first < it.third) it
            else Triple(it.third, -it.second, it.first)
        })
    }

    fun crossCheckThreeMidpoints() {
        val new = mutableListOf<Triple<String, String, String>>()
        midpointRules.forEach { [a0, b0, c0] ->
            midpointRules.filter { [b1, c1, _] -> b0 == b1 && c0 == c1 }.forEach { [_, _, d1] ->
                println("$a0--$b0--$c0--$d1")
                midpointRules.filter { [c2, d2, _] -> c0 == c2 && d1 == d2 }.forEach { [_, _, e2] ->
                    TODO("$a0--$b0--$c0--$d1--$e2")
                    new.add(Triple(a0, c0, e2))
                }
            }
        }
        midpointRules.addAll(new)
    }

    fun solve(id: String): Pos {
        this.logged("initial")
        while (true) {
            val p = known.keys.toSet()
            limitToImportant(id)
            this.logged("limited")
            crossCheckOffsetsAndMidpoints()
            crossCheckThreeMidpoints()
            this.logged("crossed")
            solveEasy(id)?.let { return it }
            this.logged(" solved")
            check(p != known.keys) {
//                known.forEach { [id, pos] -> debug { "$id@$pos" } }
//                offsetRules.forEach { [a, o, b] -> debug { "$a+$o->$b" } }
//                midpointRules.forEach { [a, b, c] -> debug { "$a--$b--$c" } }
                "pos not found"
            }
        }
    }
}
