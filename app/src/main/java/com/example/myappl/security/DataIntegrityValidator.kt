package com.example.myappl.security

import java.util.zip.CRC32

/**
 * Módulo 3.1.1.2:
 * Evalúa si los datos enviados y recibidos mantienen su integridad mediante CRC32.
 */
object DataIntegrityValidator {

    data class PacketWithChecksum(
        val payload: String,
        val checksum: Long
    )

    fun createSignedPacket(payload: String): PacketWithChecksum {
        val crc = CRC32()
        crc.update(payload.toByteArray(Charsets.UTF_8))
        return PacketWithChecksum(payload = payload, checksum = crc.value)
    }

    fun verifyPacketIntegrity(packet: PacketWithChecksum): Boolean {
        val crc = CRC32()
        crc.update(packet.payload.toByteArray(Charsets.UTF_8))
        return crc.value == packet.checksum
    }
}
