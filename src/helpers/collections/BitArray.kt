package helpers.collections

class BitArray(val size: Int) {
    private val longs = LongArray((size + 63) ushr 6) // 64 bits per Long

    operator fun get(index: Int): Boolean {
        if (index !in 0..<size) throw IndexOutOfBoundsException()
        val wordIndex = index ushr 6
        val bitMask = 1L shl (index and 63)
        return (longs[wordIndex] and bitMask) != 0L
    }

    operator fun set(index: Int, value: Boolean) {
        if (index !in 0..<size) throw IndexOutOfBoundsException()
        val wordIndex = index ushr 6
        val bitMask = 1L shl (index and 63)
        if (value) {
            longs[wordIndex] = longs[wordIndex] or bitMask
        } else {
            longs[wordIndex] = longs[wordIndex] and bitMask.inv()
        }
    }

    fun copyInto(destination: BitArray) {
        check(longs.size == destination.longs.size) // implement other cases when needed
        longs.copyInto(destination.longs)
    }
}
