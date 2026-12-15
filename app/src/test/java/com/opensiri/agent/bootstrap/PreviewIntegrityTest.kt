package com.opensiri.agent.bootstrap

import java.io.ByteArrayInputStream
import java.io.FileNotFoundException
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Test

class PreviewIntegrityTest {
    private val sample = "abc".toByteArray()
    private val digest = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"

    @Test fun exactBytesPass() = assertEquals(PreviewIntegrity.Result.MATCH,
        PreviewIntegrity.check({ ByteArrayInputStream(sample) }, 3, digest))

    @Test fun changeAtSameLengthRejects() = assertEquals(PreviewIntegrity.Result.MISMATCH,
        PreviewIntegrity.check({ ByteArrayInputStream("abd".toByteArray()) }, 3, digest))

    @Test fun truncatedAndOversizedReject() {
        assertEquals(PreviewIntegrity.Result.MISMATCH,
            PreviewIntegrity.check({ ByteArrayInputStream(sample) }, 4, digest))
        assertEquals(PreviewIntegrity.Result.MISMATCH,
            PreviewIntegrity.check({ ByteArrayInputStream(sample) }, 2, digest))
    }

    @Test fun openErrorsAreVisible() {
        assertEquals(PreviewIntegrity.Result.MISSING,
            PreviewIntegrity.check({ throw FileNotFoundException() }, 3, digest))
        assertEquals(PreviewIntegrity.Result.UNREADABLE,
            PreviewIntegrity.check({ throw IOException() }, 3, digest))
    }
}
