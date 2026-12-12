package com.cooreo.loftlauncher.core.data

import com.cooreo.loftlauncher.core.model.LoftConfig
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.StandardCopyOption.*
import java.nio.file.StandardOpenOption.READ
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Single writer per process. Publish only committed changes; callers always edit the latest snapshot. */
class ConfigStore(private val directory: File) {
    private val primary = File(directory, "loft_config.json")
    private val backup = File(directory, "loft_config.json.bak")
    private val gate = Mutex()
    private val current = MutableStateFlow<LoftConfig?>(null)
    val state = current.asStateFlow()

    suspend fun load(): LoftConfig = withContext(Dispatchers.IO) { gate.withLock { readLocked() } }

    // Queue edits before dispatching: two rapid UI events must not be reordered by the IO pool.
    suspend fun update(transform: (LoftConfig) -> LoftConfig) = gate.withLock {
        withContext(Dispatchers.IO) {
            val before = readLocked()
            val next = ConfigCodec.normalize(transform(before))
            if (next != before) {
                val data = ConfigCodec.encode(next)
                // Never rotate corrupt bytes over a known-good generation, even after a failed repair.
                replace(backup, ConfigCodec.encode(before))
                replace(primary, data)
                current.value = next
            }
        }
    }

    suspend fun exportTo(destination: OutputStream) = withContext(Dispatchers.IO) {
        val snapshot = gate.withLock { ConfigCodec.encode(readLocked()) }
        destination.write(snapshot)
        destination.flush()
    }

    suspend fun restore(source: InputStream) = withContext(Dispatchers.IO) {
        val imported = ConfigCodec.decode(source.limitedBytes())
        // Importing a file cannot silently opt this device into sensors, network or wallpaper writes.
        update { old ->
            imported.copy(calls = old.calls, place = old.place, mirror = old.mirror, mirrorOverscan = old.mirrorOverscan, alpha = old.alpha)
        }
    }

    private fun readLocked(): LoftConfig {
        current.value?.let { return it }
        val good = read(primary)
        val result = good ?: read(backup) ?: LoftConfig.initial()
        if (good == null) runCatching { replace(primary, ConfigCodec.encode(result)) }
        current.value = result
        return result
    }

    private fun read(file: File) = runCatching {
        file.inputStream().use { ConfigCodec.decode(it.limitedBytes()) }
    }.getOrNull()

    private fun replace(target: File, data: ByteArray) {
        directory.mkdirs()
        val temp = File(directory, "${target.name}.tmp")
        try {
            temp.outputStream().use { it.write(data); it.fd.sync() }
            Files.move(temp.toPath(), target.toPath(), ATOMIC_MOVE, REPLACE_EXISTING)
            // Some Android file systems do not expose a directory fd via java.nio.
            runCatching { FileChannel.open(directory.toPath(), READ).use { it.force(true) } }
        } finally {
            temp.delete()
        }
    }

    private fun InputStream.limitedBytes(): ByteArray {
        val bytes = ByteArrayOutputStream()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        while (true) {
            val count = read(buffer)
            if (count == -1) break
            require(bytes.size() + count <= ConfigCodec.LIMIT) { "Backup exceeds 2 MiB" }
            bytes.write(buffer, 0, count)
        }
        return bytes.toByteArray()
    }
}
