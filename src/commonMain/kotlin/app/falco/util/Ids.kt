package app.falco.util

import app.falco.platform.currentTimeMillis
import app.falco.platform.secureRandomBytes

fun generateUuidV7(): String {
    val timestamp = currentTimeMillis()
    val bytes = secureRandomBytes(16)
    check(bytes.size == 16) { "UUIDv7 generation requires 16 random bytes" }

    bytes[0] = (timestamp ushr 40).toByte()
    bytes[1] = (timestamp ushr 32).toByte()
    bytes[2] = (timestamp ushr 24).toByte()
    bytes[3] = (timestamp ushr 16).toByte()
    bytes[4] = (timestamp ushr 8).toByte()
    bytes[5] = timestamp.toByte()
    bytes[6] = ((bytes[6].toInt() and 0x0F) or 0x70).toByte()
    bytes[8] = ((bytes[8].toInt() and 0x3F) or 0x80).toByte()

    val hexadecimal = "0123456789abcdef"
    return buildString(36) {
        bytes.forEachIndexed { index, byte ->
            if (index == 4 || index == 6 || index == 8 || index == 10) append('-')
            val value = byte.toInt() and 0xFF
            append(hexadecimal[value ushr 4])
            append(hexadecimal[value and 0x0F])
        }
    }
}
