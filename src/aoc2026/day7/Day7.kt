package aoc2026.day7

import go
import helpers.Pos
import helpers.plus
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

    val connections = mutableMapOf<String, MutableSet<()->Pos>>()

    init {
        instructions.forEach { line ->
            val [id, where] = line.split(" is ")
            if (where.startsWith("at ")) {
                val [r, c] = where.substringAfter("at ").split(",")
                known[id] = Pos(r.toInt(), c.toInt())
            } else if (where.startsWith("between ")) {
                val [a, b] = where.substringAfter("between ").split(" and ")
                connections.getOrPut(id) { mutableSetOf() }
                    .add {
                        val [rA, cA] = solve(a)
                        val [rB, cB] = solve(b)
                        Pos((rA + rB) / 2, (cA + cB) / 2)
                    }
            } else if (where.contains(" from ")) {
                val [offset, a] = where.split(" from ")
                val o = offset.split(',').let { [r, c] ->
                    Pos(r.removePrefix("+").toInt(), c.removePrefix("+").toInt())
                }
                connections.getOrPut(id) { mutableSetOf() }
                    .add { solve(a) + o }
            } else error("bad line: $line")
        }
    }

    fun solve(id: String): Pos = known.getOrPut(id) {
        connections[id]!!.firstNotNullOf { it.invoke() }
    }
}

private fun parse(data: String) = data.reader().readLines().map { line ->
    val id = line.substringBefore(" is ")
    val node = when {
        line.contains("is at ") -> line.substringAfter("is at ").split(",")
            .let { [r, c] -> Node.At(Pos(r.toInt(), c.toInt())) }
        line.contains("is between ") -> line.substringAfter("is between ").split(" and ")
            .let { [a, b] -> Node.Between(a, b) }
        line.contains(" from ") -> line.substringAfter("is ").split(" from ")
            .let { [offset, id] ->
                Node.From(id, offset.split(',').let { [r, c] ->
                    Pos(r.removePrefix("+").toInt(), c.removePrefix("+").toInt())
                })
            }
        else -> TODO("`$line` not implemented")
    }
    id to node
}
