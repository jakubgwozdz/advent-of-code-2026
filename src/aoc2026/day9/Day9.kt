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
    go("part 2", 8696103807) { part2(input) }
}

// OVERCOMPLICATED BUT IT TOOK ME TOO LONG ALREADY TO SOLVE IT

fun Char?.go(d: Direction) = when (this) {
    null -> false
    '.' -> null
    in "LJ|" if (d == Direction.N) -> true
    in "LF-" if (d == Direction.E) -> true
    in "7F|" if (d == Direction.S) -> true
    in "7J-" if (d == Direction.W) -> true
    else -> false
}

class Segment(val pieces: MutableList<Pos>, var dirStart: Direction, var dirEnd: Direction) {
    fun first() = pieces.first()
    fun last() = pieces.last()
    fun before() = first().move(dirStart)
    fun after() = last().move(dirEnd)

    override fun toString(): String = "${dirStart}-(${pieces.size} pcs)->${dirEnd}"
}

fun parse(data: String): Board {
    val board = data.reader().readLines().map { it.toCharArray() }.toTypedArray()
    val segments = mutableListOf<Segment>()
    board.forEachIndexed { r, row ->
        row.forEachIndexed { c, ch ->
            val pos = Pos(r, c)
            makeSegment(pos, ch)?.let { segments += it }
        }
    }
    return Board(board, segments)
}

private fun makeSegment(p: Pos, ch: Char): Segment? = when (ch) {
    'F' -> Segment(mutableListOf(p), Direction.S, Direction.E)
    'L' -> Segment(mutableListOf(p), Direction.N, Direction.E)
    '7' -> Segment(mutableListOf(p), Direction.S, Direction.W)
    'J' -> Segment(mutableListOf(p), Direction.N, Direction.W)
    '|' -> Segment(mutableListOf(p), Direction.N, Direction.S)
    '-' -> Segment(mutableListOf(p), Direction.E, Direction.W)
    else -> null
}

class Board(
    private val board: Array<CharArray>,
    private val segments: MutableList<Segment>,
) {

    operator fun get(p: Pos) = board.getOrNull(p.row)?.getOrNull(p.col)
    operator fun set(p: Pos, ch: Char) {
        board.getOrNull(p.row)?.takeIf { p.col in it.indices }?.set(p.col, ch)
        segments += makeSegment(p, ch)!!
    }

    // true - legal, false - illegal
    fun fillObvious(): Boolean {
        var done = false
        while (!done) {
            done = true
            board.forEachIndexed { r, line ->
                line.forEachIndexed { c, ch ->
                    if (ch == '.') {
                        val pos = Pos(r, c)
                        val possible = possible(pos)
                        if (possible.isEmpty()) return false
                        val new = possible.singleOrNull()
                        if (new != null) {
                            this[pos] = new
                            done = false
                        }
                    }
                }
            }
        }
        return true
    }

    fun compact() {
        val ends = mutableMapOf<Pos, Segment>()
        val toGo = segments.toMutableList()
        fun Segment.merge(s1: Segment) {
            if (s1.pieces.isEmpty() || s1 == this) return
            ends.remove(s1.first())
            ends.remove(s1.last())
            if (after() == s1.first() && last() == s1.before()) {
                pieces.addAll(s1.pieces)
                dirEnd = s1.dirEnd
            } else if (after() == s1.last() && last() == s1.after()) {
                pieces.addAll(s1.pieces.reversed())
                dirEnd = s1.dirStart
            } else if (before() == s1.last() && first() == s1.after()) {
                pieces.addAll(0, s1.pieces)
                dirStart = s1.dirStart
            } else if (before() == s1.first() && first() == s1.before()) {
                pieces.addAll(0, s1.pieces.reversed())
                dirStart = s1.dirEnd
            } else error("${this} vs $s1")
            s1.pieces.clear()
            toGo += this
        }
        while (toGo.isNotEmpty()) {
            val s0 = toGo.removeFirst()
            if (s0.pieces.isEmpty()) continue
            val sA = ends[s0.before()]
            val sB = ends[s0.after()]
            sA?.let(s0::merge)
            sB?.let(s0::merge)
            ends[s0.first()] = s0
            ends[s0.last()] = s0
        }
        segments.removeIf { it.pieces.isEmpty() }
    }


    // true - finished, false - not finished, null - illegal
    fun fillAndCheckIfValid(): Boolean? {
        if (!fillObvious()) return null
        compact()
        if (segments.size == 1 && board.none { '.' in it }) return true
        if (segments.any { it.pieces.last().move(it.dirEnd) == it.pieces.first() }) return null
        return false
    }

    fun splitOnFirstUnknown(): List<Board> {
        val pos = board.indices.firstNotNullOf { r ->
            val row = board[r]
            row.indices.firstNotNullOfOrNull { c -> if (board[r][c] == '.') Pos(r, c) else null }
        }
        return possible(pos)
            .map { ch -> clone().also { it[pos] = ch } }
            .filter { it.fillAndCheckIfValid() != null }
    }

    fun splitOnFirstPathEnd(): List<Board> {
        val pos = segments.first().after()
        return possible(pos)
            .map { ch -> clone().also { it[pos] = ch } }
            .filter { it.fillAndCheckIfValid() != null }
    }

    private fun clone(): Board {
        val board1 = Array(board.size) { board[it].clone() }
        val segments1 = segments.map { Segment(it.pieces.toMutableList(), it.dirStart, it.dirEnd) }.toMutableList()
        return Board(board1, segments1)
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
        board.forEachIndexed { r, line -> appendLine(line.joinToString("")) }
    }
}

fun part1(data: String): Any {
    val board = parse(data)
    board.fillObvious()
    return board.score()
}

fun part2(data: String): Any {
    val toGo = mutableListOf(parse(data))
    while (toGo.isNotEmpty()) {
        val board = toGo.removeFirst()
        val done = board.fillAndCheckIfValid()
        if (done == true) {
            println(board)
            return board.score()
        }
//        if (done == false) toGo += board.splitOnFirstPathEnd() // same in a loop
        if (done == false) toGo += board.splitOnFirstUnknown()
    }
    error("solution not found")
}
