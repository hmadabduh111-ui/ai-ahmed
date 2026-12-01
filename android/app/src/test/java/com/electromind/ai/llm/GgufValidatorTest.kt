package com.electromind.ai.llm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class GgufValidatorTest {

    @Test
    fun acceptsValidGgufV3Under500Mb() {
        val bytes = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN)
            .put("GGUF".toByteArray(Charsets.US_ASCII))
            .putInt(3)
            .array()

        val result = GgufValidator.validateHeaderBytes(bytes, 8, 380L * 1024L * 1024L)
        assertTrue(result.isValid)
        assertEquals(3, result.version)
    }

    @Test
    fun rejectsNonGgufSignature() {
        val bytes = "NOTGGUF!".toByteArray(Charsets.US_ASCII)
        val result = GgufValidator.validateHeaderBytes(bytes, 8, 300L * 1024L * 1024L)
        assertFalse(result.isValid)
    }

    @Test
    fun warnsWhenModelExceeds550Mb() {
        val bytes = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN)
            .put("GGUF".toByteArray(Charsets.US_ASCII))
            .putInt(3)
            .array()

        val result = GgufValidator.validateHeaderBytes(bytes, 8, 700L * 1024L * 1024L)
        assertTrue(result.isValid)
        assertNotNull(result.warningEn)
    }
}
