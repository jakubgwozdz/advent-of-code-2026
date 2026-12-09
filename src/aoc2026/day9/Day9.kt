package aoc2026.day9

import go
import helpers.Direction
import helpers.Pos
import helpers.col
import helpers.move
import helpers.row
import provideInput
import yearAndDayFromPackage

const val exampleA = """
    ...#..
    ......
    F...F.
    L..7..
    ......
    ...#..
""".trimIndent()


fun main() {
    val [event, day] = yearAndDayFromPackage { }
    val input = provideInput(event, day)
    go("part 1 ex", 290521) { part1(exampleA) }
    go("part 1", 7963537566) { part1(input) }
    go("part 2 ex", 662985) { part2(exampleA) }
    go("part 2") { part2(input) }
}

fun Char?.go(d: Direction) = when (d) {
    Direction.N -> goN()
    Direction.E -> goE()
    Direction.S -> goS()
    Direction.W -> goW()
}

fun Char?.goN() = when (this) {
    '.' -> null
    'L', 'J', '|' -> true
    else -> false
}

fun Char?.goS() = when (this) {
    '.' -> null
    '7', 'F', '|' -> true
    else -> false
}

fun Char?.goW() = when (this) {
    '.' -> null
    '7', 'J', '-' -> true
    else -> false
}

fun Char?.goE() = when (this) {
    '.' -> null
    'L', 'F', '-' -> true
    else -> false
}

class Segment(val pieces: MutableList<Pos>, var dirStart: Direction, var dirEnd: Direction) {

}

fun parse(data: String): Board {
    val board = data.reader().readLines().map { it.toCharArray() }.toTypedArray()
    val visited = mutableMapOf<Pos, Segment>()
    return Board(board, Pos(0, 0))
}

class Board(
    private val board: Array<CharArray>,
    private val splitOn: Pos,
//            private val segments: MutableList<MutableList<Pos>>
) {

    val totalSize: Int


    init {
        check(board[splitOn.row][splitOn.col] != '#') // for loops detection
        totalSize = board.sumOf { row ->
            row.count { it != '#' }
        }
    }

    operator fun get(p: Pos) = board.getOrNull(p.row)?.getOrNull(p.col)
    operator fun set(p: Pos, ch: Char) = board.getOrNull(p.row)?.takeIf { p.col in it.indices }?.set(p.col, ch)

    // true - finished, false - not finished, null - illegal
    fun solve(): Boolean? {
        var done = false
        while (!done) {
            done = true
            board.forEachIndexed { r, line ->
                line.forEachIndexed { c, ch ->
                    if (ch == '.') {
                        val pos = Pos(r, c)
                        val possible = possible(pos)

                        if (possible.isEmpty()) return null
                        val new = possible.singleOrNull()
                        if (new != null) {
                            this[pos] = new
                            done = false
                        }
                    }
                }
            }
        }
        // smaller loops detection
        val loop = mutableSetOf(splitOn)
        val toCheck = mutableListOf(splitOn)
        while (toCheck.isNotEmpty()) {
            val pos = toCheck.removeFirst()
            val ch = this[pos]
            if (ch == '.') return false
            Direction.entries.forEach { d->
                if (ch.go(d) == true) pos.move(d).takeIf { it !in loop }?.let { loop += it; toCheck += it }
            }
        }
        return if (loop.size == totalSize) true else null
//        return board.none { '.' in it }
    }

    fun splitOnFirstUnknown(): List<Board> {
        val pos = board.indices.firstNotNullOf { r ->
            val row = board[r]
            row.indices.firstNotNullOfOrNull { c -> if (board[r][c] == '.') Pos(r, c) else null }
        }
        return possible(pos)
//            .logged("Possible splits on $pos")
            .map { ch -> Board(Array(board.size) { board[it].clone() }, pos).also { it[pos] = ch } }
            .filter { it.solve() != null }
    }

    private fun possible(pos: Pos): MutableSet<Char> {
        val possible = mutableSetOf('F', '7', 'J', 'L', '-', '|')
        Direction.entries.forEach { d ->
            val go = this[pos.move(d)].go(d.opposite())
            if (go == false) possible.removeIf { it.go(d) == true }
            else if (go == true) possible.removeIf { it.go(d) == false }
        }
        return possible
    }

    fun score(): Long {
        var cost = 0L
        board.forEachIndexed { r, line ->
            line.forEachIndexed { c, ch ->
                val base = when (ch) {
                    '|' -> 2
                    '-' -> 3
                    'F' -> 5
                    '7' -> 7
                    'L' -> 11
                    'J' -> 13
                    else -> 0
                }
                val factor = 1 + r + c * 1000L
                cost += base * factor
            }
        }
        return cost
    }

    override fun toString(): String = buildString {
        board.forEachIndexed { r, line ->
            appendLine(line.joinToString(""))
        }
    }
}

fun part1(data: String): Any {
    val board = parse(data)
    board.solve()
    return board.score()
}

fun part2(data: String): Any {
    val toGo = mutableListOf(parse(data))
    var minimum = Long.MAX_VALUE
    while (toGo.isNotEmpty()) {
        val board = toGo.removeFirst()
        val done = board.solve()
        if (done == true) minimum = minimum.coerceAtMost(board.score())
            .also {
                println("got $it for")
                println(board)
                println()
            }
        if (done == false) toGo += board.splitOnFirstUnknown()
    }
    return minimum
}
