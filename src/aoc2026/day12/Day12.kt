package aoc2026.day12

import go
import provideInput
import yearAndDayFromPackage

const val exampleA = """
    Room "T":

    92tt9
    2929t
    TTt2T
    ttt29
    99t9t

    ##.##
    ##..#
    ..#..
    #...#
    ##.##


    Room "t":

    t9tt9
    9t2tt
    t9t9t
    tt22t
    9tt29

    ##.##
    ##..#
    ..#..
    #..##
    ##.##


    Room "9":

    92229
    ttt9t
    t2ttt
    t9t29
    9tt9t

    ##.##
    ###.#
    ..#..
    #.###
    ##.##


    Room "2":

    92299
    222t2
    222t2
    9t222
    29229

    ##.##
    #..##
    ..#..
    ##..#
    ##.##
""".trimIndent()


fun main() {
    val [event, day] = yearAndDayFromPackage { }
    val input = provideInput(event, day)
    go("part 1 ex", 19472200) { part1(exampleA) }
    go("part 1") { part1(input) }
}

data class Pos(val row: Long, val col: Long) {
    override fun toString(): String = "$row,$col"
    fun move(dr: Long, dc: Long) = Pos(row + dr, col + dc)
}


fun part1(data: String): Any {
    val rooms = data.split("\n\n\n").associate { block ->
        block.split("\n\n").let { [idLine, recursive, mundane] ->
            val id = idLine.substringAfter("Room \"")[0]
            val recursiveGrid = recursive.reader().readLines()
            val mundaneGrid = mundane.reader().readLines()
            id to (recursiveGrid to mundaneGrid)
        }
    }
    val [width, height] = rooms.entries.first().value.first.let { it.first().length.toLong() to it.size.toLong() }
    var currWidth = width
    var currHeight = height
    var cache = rooms.mapValues { [_, grids] ->
        mundaneDistances(grids.second, currWidth, currHeight)
    }

    repeat(8) {
        cache = cache.keys.associateWith { id->
            unfold(rooms[id]!!.first, cache, currWidth, currHeight)
        }
        currWidth *= width
        currHeight *= height
    }

    val lastUnfold = unfold(rooms['T']!!.first, cache, currWidth, currHeight)
    currWidth *= width
    currHeight *= height
    return lastUnfold[Pos(currHeight / 2, 0)]!![Pos(currHeight / 2, currWidth - 1)]!!
}

private fun mundaneDistances(
    mundaneGrid: List<String>,
    width: Long,
    height: Long
): Map<Pos, Map<Pos, Long>> {
    val open = mundaneGrid.flatMapIndexed { r, line ->
        line.mapIndexedNotNull { c, ch1 -> if (ch1 == '.') Pos(r.toLong(), c.toLong()) else null }
    }.toSet()
    val exits = listOf(
        Pos(0, width / 2),
        Pos(height / 2, 0),
        Pos(height / 2, width - 1),
        Pos(height - 1, width / 2),
    )
    return exits.associateWith { s1 ->
        val distances = mutableMapOf(s1 to 0L)
        val queue = mutableListOf(s1 to 0L)
        while (queue.isNotEmpty()) {
            val [pos, count] = queue.removeFirst()
            listOf(
                Pos(pos.row + 1, pos.col),
                Pos(pos.row, pos.col + 1),
                Pos(pos.row - 1, pos.col),
                Pos(pos.row, pos.col - 1),
            ).forEach {
                if (it in open && it !in distances) {
                    distances[it] = count + 1
                    queue.add(it to count + 1)
                }
            }
        }
        distances.filterKeys { it in exits && it != s1 }
    }
}

fun unfold(
    recursiveGrid: List<String>,
    cache: Map<Char, Map<Pos, Map<Pos, Long>>>,
    prevWidth: Long,
    prevHeight: Long,
): Map<Pos, Map<Pos, Long>> {
    val width = prevWidth * recursiveGrid.first().length
    val height = prevHeight * recursiveGrid.size
    val exits = listOf(
        Pos(0, width / 2),
        Pos(height / 2, 0),
        Pos(height / 2, width - 1),
        Pos(height - 1, width / 2),
    )
    val paths = mutableMapOf<Pos, MutableMap<Pos, Long>>()
    recursiveGrid.forEachIndexed { r, line ->
        val dr = r * prevHeight
        line.forEachIndexed { c, ch ->
            val dc = c * prevWidth
            cache[ch]!!.forEach { [s1, p1] ->
                paths.getOrPut(s1.move(dr, dc)) { mutableMapOf() }.putAll(p1.mapKeys { [s2, _] -> s2.move(dr, dc) })
            }
            if (c > 0) {
                paths.getOrPut(Pos(dr + prevHeight / 2, dc - 1)) { mutableMapOf() }[Pos(dr + prevHeight / 2, dc)] = 1
                paths.getOrPut(Pos(dr + prevHeight / 2, dc)) { mutableMapOf() }[Pos(dr + prevHeight / 2, dc - 1)] = 1
            }
            if (r > 0) {
                paths.getOrPut(Pos(dr - 1, dc + prevWidth / 2)) { mutableMapOf() }[Pos(dr, dc + prevWidth / 2)] = 1
                paths.getOrPut(Pos(dr, dc + prevWidth / 2)) { mutableMapOf() }[Pos(dr - 1, dc + prevWidth / 2)] = 1
            }
        }
    }
    return exits.associateWith { s1 ->
        val distances = mutableMapOf(s1 to 0L)
        val queue = mutableListOf(s1 to 0L)
        while (queue.isNotEmpty()) {
            val [pos, len] = queue.removeFirst()
            paths[pos].orEmpty().forEach { [pos2, l] ->
                val nextLen = len + l
                if ((distances[pos2]?:Long.MAX_VALUE) > nextLen) {
                    distances[pos2] = nextLen
                    queue.add(pos2 to nextLen)
                }
            }
        }
        distances.filterKeys { it in exits && it != s1 }
    }
}


fun part2(data: String): Any {
    return data.length to data.lines().size
}
