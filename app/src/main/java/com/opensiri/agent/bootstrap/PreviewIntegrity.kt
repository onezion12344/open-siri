package com.opensiri.agent.bootstrap

import java.io.InputStream
import java.security.MessageDigest

/** Verifies inert packaged bytes. It never opens, extracts, or executes archive entries. */
internal object PreviewIntegrity {
    enum class Result { MATCH, MISSING, MISMATCH, UNREADABLE }

    fun check(open: () -> InputStream, size: Long, sha256: String): Result {
        val input = try {
            open()
        } catch (_: java.io.FileNotFoundException) {
            return Result.MISSING
        } catch (_: java.io.IOException) {
            return Result.UNREADABLE
        }
        return try {
            input.use { stream ->
                val digest = MessageDigest.getInstance("SHA-256")
                val buffer = ByteArray(64 * 1024)
                var received = 0L
                while (true) {
                    val count = stream.read(buffer)
                    if (count < 0) break
                    if (count == 0) return Result.UNREADABLE
                    received += count
                    if (received > size) return Result.MISMATCH
                    digest.update(buffer, 0, count)
                }
                val hex = digest.digest().joinToString("") { "%02x".format(it) }
                if (received == size && hex == sha256) Result.MATCH else Result.MISMATCH
            }
        } catch (_: java.io.IOException) {
            Result.UNREADABLE
        }
    }
}
