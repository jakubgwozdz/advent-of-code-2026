package aoc2026.day10

import go
import helpers.Direction
import helpers.Pos
import helpers.collections.PriorityQueue
import helpers.findAll
import helpers.move
import provideInput
import yearAndDayFromPackage

const val exampleA = """
    ###################
    #@#...#@....#@....#
    #.#.#.#.###.#.#####
    #...#.#.#.#.#.#...#
    #.#####.#.#.#.#.#.#
    #....S#...#S#...#S#
    ###################

    #########################
    #@..#.#@....#@..#.#@....#
    #.###.#.#####.#.#.#####.#
    #.....#.#...#.#.#.#.#...#
    #####.#.#.###.###.#.#.###
    #....S#....S#....S#....S#
    #########################

    #########################
    #@..#...#@....#.#@......#
    #.#.#.#.#.#####.#.#.#####
    #.#...#.#.#.....#.#.....#
    #.#######.#.###.#.#####.#
    #...#...#.#...#.#.#...#.#
    #.#.#.###.###.#.#.###.#.#
    #.#....S#.....#S#...#..S#
    #########################
""".trimIndent()


fun main() {
    val [event, day] = yearAndDayFromPackage { }
    val input = provideInput(event, day)
    go("part 1 ex", 48384) { part1(exampleA) }
    go("part 1", 32281804800) { part1(input) }
    go("part 2 ex", 21 * 16 * 34) { part2(exampleA) }
    go("part 2") { part2(input) }
}

fun part1(data: String) = data.split("\n\n").fold(1L) { acc, region ->
    val lines = region.reader().readLines()
    val starts = lines.findAll('@')
    val ends = lines.findAll('S')
    val paths = lines.findAll('.') + ends + starts
    acc * starts.sumOf { solveSingle(it, ends, paths) }
}

fun part2(data: String) = data.split("\n\n").fold(1L) { acc, region ->
    val lines = region.reader().readLines()
    val starts = lines.findAll('@').toList()
    val ends = lines.findAll('S')
    val paths = lines.findAll('.') + ends + starts

    acc * solveTogether(starts, ends, paths)
}

fun solveSingle(start: Pos, ends: Set<Pos>, paths: Set<Pos>): Int {
    val visited = mutableSetOf<Pos>()
    val toGo = mutableListOf(start to 1)
    while (toGo.isNotEmpty()) {
        val [curr, count] = toGo.removeFirst()
        Direction.entries.forEach { d ->
            val next = curr.move(d).takeIf { it in paths } ?: curr
            if (next in ends) return count
            else if (next !in visited) {
                visited += next
                toGo += next to count + 1
            }
        }
    }
    error("not found")
}

private fun solveTogether(
    starts: List<Pos>,
    ends: Set<Pos>,
    paths: Set<Pos>
): Int {
    val distances = distances(ends, paths)
    fun List<Pos>.distance() = maxOf { distances[it]!! }

    val visited = mutableMapOf<List<Pos>, Int>()
    val toGo =
        PriorityQueue<Pair<Pair<List<Pos>, Int>, Int>>(compareBy { it.first.second + it.second })
            .apply { add(starts to starts.distance() to 1) }
    var result = Int.MAX_VALUE
    while (toGo.isNotEmpty()) {
        val [curr0, count] = toGo.removeFirst()
        val [curr, _] = curr0
        if (count < result) Direction.entries.forEach { d ->
            val next = curr.map { it.move(d).takeIf { it in paths } ?: it }.distinct()
            if (next.all { it in ends }) result = result.coerceAtMost(count).also {
                toGo.removeIf { it.first.second + it.second > count }
            }
            else if ((visited[next] ?: Int.MAX_VALUE) > count) {
                visited[next] = count
                toGo.add(next to next.distance() to count + 1)
            }
        }
    }
    return result
}

fun distances(ends: Set<Pos>, paths: Set<Pos>): Map<Pos, Int> = buildMap {
    var d = 0
    var curr = ends
    while (curr.isNotEmpty()) {
        curr.forEach { this[it] = this[it]?.coerceAtMost(d) ?: d }
        curr = buildSet {
            Direction.entries.forEach { d ->
                addAll(curr.mapNotNull { it.move(d).takeIf { it in paths && it !in this@buildMap } })
            }
        }
        d++
    }
}
