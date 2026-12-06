package aoc2026.day6

import go
import helpers.Direction
import helpers.Pos
import helpers.col
import helpers.move
import helpers.row
import provideInput
import yearAndDayFromPackage
import kotlin.math.absoluteValue

const val exampleA = """
    7-8
    6-9,8
    1-4,6
    5-7,6,2
    9-2,4
    3-1
    8-3
""".trimIndent()


fun main() {
    val [event, day] = yearAndDayFromPackage { }
    val input = provideInput(event, day)
    go("part 1 ex", 6) { part1(exampleA) }
    go("part 1", 1298) { part1(input) }
    go("part 2", "44,57") { part2(input) }
}

fun part1(data: String): Any {
    val graph = buildGraph(data)
    val center = findCenter(graph)
    return center
}

private fun findCenter(graph: Map<String, Collection<String>>): String {
    val g = graph.mapValues { it.value.toMutableSet() }.toMutableMap()
    while (g.size > 1) {
        val border = g.filterValues { it.size < 4 }.keys
        border.forEach { v ->
            g.remove(v)!!.forEach { v2 -> g[v2]!!.remove(v) }
        }
    }
    val center = g.keys.single()
    return center
}

private fun buildGraph(data: String) = buildMap {
    data.reader().readLines().forEach { line ->
        val v1 = line.substringBefore("-")
        line.substringAfter("-").split(',').forEach { v2 ->
            getOrPut(v1) { mutableSetOf() }.add(v2)
            getOrPut(v2) { mutableSetOf() }.add(v1)
        }
    }
}.mapValues { it.value.toList() }

class Grid {
    private val posById: MutableMap<String, Pos> = mutableMapOf()
    private val idByPos: MutableMap<Pos, String> = mutableMapOf()
    operator fun get(id: String): Pos? = posById[id]
    operator fun get(pos: Pos): String? = idByPos[pos]
    operator fun set(id: String, pos: Pos) = set(pos, id)

    operator fun set(pos: Pos, id: String) {
        val prevPos = posById[id]
        val prevId = idByPos[pos]
        prevPos?.let { idByPos.remove(it) }
        prevId?.let { posById.remove(it) }
        posById[id] = pos
        idByPos[pos] = id
    }

    operator fun contains(pos: Pos): Boolean = pos in idByPos
    operator fun contains(id: String): Boolean = id in posById
}

fun part2(data: String): Any {
    val graph = buildGraph(data)
    val grid = Grid()

    fun fillBorder(d: Direction): Pos {
        val back = d.opposite()
        var pos = Pos(0, 0).move(d)
        while (true) {
            val curr = grid[pos]!!
            val next = graph[curr]?.firstOrNull { graph[it]!!.size == 3 && it != grid[pos.move(back)] }
            pos = pos.move(d)
            if (next != null) grid[pos] = next
            else {
                grid[pos] = graph[curr]!!.single { graph[it]!!.size == 2 }
                return pos
            }
        }
    }

    // top-left
    val corner0 = graph.entries.first { [_, v] -> v.size == 2 }
    val pos0 = Pos(0, 0)
    val [left, down] = corner0.value
    grid[pos0] = corner0.key
    grid[pos0.move(Direction.E)] = left
    grid[pos0.move(Direction.S)] = down

    val lastCol = fillBorder(Direction.E).col
    val lastRow = fillBorder(Direction.S).row

    (1..lastRow).forEach { row ->
        (1..lastCol).forEach { col ->
            val above = grid[Pos(row - 1, col)]!!
            val before = grid[Pos(row, col - 1)]!!
            @Suppress("ConvertArgumentToSet") // 4 element list is still faster than linkedHashSet lookup
            val id = graph[above]!!.intersect(graph[before]!!)
                .single { it != grid[Pos(row - 1, col - 1)]!! }
            grid[Pos(row, col)] = id
        }
    }

    // found
    val [r1, c1] = grid["1"]!!
    val [r2, c2] = grid["2"]!!
    val [r2026, c2026] = grid["2026"]!!

    // desired, distance is -18,29
    val [dr1, dc1] = Pos(47, 30)
    val [dr2, dc2] = Pos(29, 59)

    if ((dr2 - dr1).absoluteValue == (r2 - r1).absoluteValue) {
        val dr2026 = dr1 + (r2026 - r1) * ((dr2 - dr1) / (r2 - r1))
        val dc2026 = dc1 + (c2026 - c1) * ((dc2 - dc1) / (c2 - c1))
        return "$dr2026,$dc2026"
    } else { // diagonal flip
        val dr2026 = dr1 + (c2026 - c1) * ((dr2 - dr1) / (c2 - c1))
        val dc2026 = dc1 + (r2026 - r1) * ((dc2 - dc1) / (r2 - r1))
        return "$dr2026,$dc2026"
    }
}
