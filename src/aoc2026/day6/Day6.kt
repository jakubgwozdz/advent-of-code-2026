package aoc2026.day6

import go
import helpers.Pos
import helpers.col
import helpers.e
import helpers.n
import helpers.row
import helpers.s
import helpers.w
import yearAndDayFromPackage
import provideInput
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

private fun findCenter(graph: Map<String, Set<String>>): String {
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
}.mapValues { it.value.toSet() }

class Grid {
    private val posById: MutableMap<String, Pos> = mutableMapOf()
    private val idByPos: MutableMap<Pos, String> = mutableMapOf()
    operator fun get(id: String): Pos? = posById[id]
    operator fun get(pos: Pos): String? = idByPos[pos]
    operator fun set(id: String, pos: Pos) {
        val prevPos = posById[id]
        val prevId = idByPos[pos]
        prevPos?.let { idByPos.remove(it) }
        prevId?.let { posById.remove(it) }
        posById[id] = pos
        idByPos[pos] = id
    }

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
    val corners = graph.filterValues { v -> v.size == 2 }.keys
    val borders = graph.filterValues { v -> v.size == 3 }.keys
    val middle = graph.filterValues { v -> v.size == 4 }.keys

    check(corners + borders + middle == graph.keys)

    val toGo = graph.keys.toMutableSet()
    val grid = Grid()

    fun place(id: String, pos: Pos): String {
        grid[id] = pos
        toGo -= id
        return id
    }

    fun fillBorder(start: String, op: (Pos) -> Pos): String {
        var curr = start
        var pos = grid[curr] ?: Pos(0, 0)
        var done = false
        while (!done) {
            val next = graph[curr]?.lastOrNull { it in borders && it in toGo }
            if (next != null) {
                pos = op(pos)
                curr = next
                place(curr, pos)
            } else done = true
        }
        curr = place(graph[curr]!!.single { it in corners && it in toGo }, op(pos))
        return curr
    }

    // top-left
    val corner0 = corners.first()

    val corner1 = fillBorder(corner0) { p: Pos -> p.e() }
    val corner2 = fillBorder(corner1) { p: Pos -> p.s() }
    val corner3 = fillBorder(corner2) { p: Pos -> p.w() }
    val corner4 = fillBorder(corner3) { p: Pos -> p.n() }

    check(corner0 == corner4)
    val rowRange = grid[corner0]!!.row + 1..<grid[corner2]!!.row
    val colRange = grid[corner0]!!.col + 1..<grid[corner2]!!.col

    rowRange.forEach { row ->
        colRange.forEach { col ->
            val p = Pos(row, col)
            val above = grid[p.n()]!!
            val before = grid[p.w()]!!
            val id = graph[above]!!.single { it in graph[before]!! && it in toGo }
            place(id, p)
        }
    }

    val [r1, c1] = grid["1"]!!
    val [r2, c2] = grid["2"]!!
    val [rX, cX] = grid["2026"]!!

    // desired, distance is -18,29
    val [dr1, dc1] = Pos(47, 30)
    val [dr2, dc2] = Pos(29, 59)

    if ((dr2 - dr1).absoluteValue == (r2 - r1).absoluteValue) {
        val drX = dr1 + (rX - r1) * ((dr2 - dr1) / (r2 - r1))
        val dcX = dc1 + (cX - c1) * ((dc2 - dc1) / (c2 - c1))
        return "$drX,$dcX"
    } else { // diagonal flip
        val drX = dr1 + (cX - c1) * ((dr2 - dr1) / (c2 - c1))
        val dcX = dc1 + (rX - r1) * ((dc2 - dc1) / (r2 - r1))
        return "$drX,$dcX"
    }
}
