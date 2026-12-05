package helpers.collections

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BitArrayTest {
    @Test
    fun `returns proper size`() {
        val array = BitArray(10)
        assertEquals(10, array.size)
    }

    @Test
    fun `returns false on not set`() {
        val array = BitArray(10)
        assertFalse(array[3])
    }

    @Test
    fun `returns true on set`() {
        val array = BitArray(10).also { it[3] = true }
        assertTrue(array[3])
    }

    @Test
    fun `copies correctly`() {
        val array = BitArray(10).also { it[3] = true }
        val destination = BitArray(10)
        array.copyInto(destination)
        assertTrue(destination[3])
    }

    @Test
    fun `fails with oob`() {
        val array = BitArray(10)
        assertFailsWith<IndexOutOfBoundsException> { array[10] }
    }

}
