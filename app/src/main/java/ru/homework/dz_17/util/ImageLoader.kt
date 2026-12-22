package ru.homework.dz_17.util

import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

object ImageLoader {

    private const val CHUNK_SIZE = 8 * 1024

    private const val CONNECT_TIMEOUT_MS = 15_000L
    private const val READ_TIMEOUT_MS = 10_000L
    private const val MAX_CHUNKS = 256
    private const val CHUNK_RETRIES = 3

    private const val USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/126.0 Safari/537.36"

    private val client = OkHttpClient.Builder()
        .connectTimeout(CONNECT_TIMEOUT_MS, TimeUnit.MILLISECONDS)
        .readTimeout(READ_TIMEOUT_MS, TimeUnit.MILLISECONDS)
        .build()

    private val cache = object : LruCache<String, ByteArray>(4 * 1024 * 1024) {
        override fun sizeOf(key: String, value: ByteArray): Int = value.size
    }

    suspend fun get(url: String): ByteArray? = withContext(Dispatchers.IO) {
        cache.get(url)?.let { return@withContext it }
        val bytes = download(url) ?: return@withContext null
        cache.put(url, bytes)
        bytes
    }

    // сеть обрывает соединения больше ~26 кб, поэтому качаем кусками
    private fun download(url: String): ByteArray? {
        val total = probeTotal(url)
        val result = ByteArrayOutputStream()
        var offset = 0L
        var chunks = 0

        while (chunks < MAX_CHUNKS) {
            val expected = if (total != null && total > offset) {
                minOf(CHUNK_SIZE.toLong(), total - offset).toInt()
            } else if (total != null) {
                break
            } else {
                CHUNK_SIZE
            }

            val chunk = fetchChunkWithRetries(url, offset, expected)
            if (chunk == null) {
                return result.toByteArray().takeIf { it.isNotEmpty() }
            }

            result.write(chunk)
            offset += chunk.size
            chunks++

            if (total == null && chunk.size < CHUNK_SIZE) break
        }
        return result.toByteArray().takeIf { it.isNotEmpty() }
    }

    private fun fetchChunkWithRetries(url: String, offset: Long, expected: Int): ByteArray? {
        repeat(CHUNK_RETRIES) {
            val chunk = fetchRange(url, offset)
            if (chunk != null && chunk.size == expected) return chunk
            if (chunk != null && chunk.size < expected && expected == CHUNK_SIZE) {
                return chunk
            }
        }
        return null
    }

    private fun fetchRange(url: String, offset: Long): ByteArray? = try {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Range", "bytes=$offset-${offset + CHUNK_SIZE - 1}")
            .build()
        client.newCall(request).execute().use { response ->
            val code = response.code()
            val ok = code == 206 || code == 200
            if (!ok) null else response.body()?.bytes()
        }
    } catch (e: Exception) {
        null
    }

    private fun probeTotal(url: String): Long? = try {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Range", "bytes=0-0")
            .build()
        client.newCall(request).execute().use { response ->
            response.header("Content-Range")
                ?.substringAfterLast('/')
                ?.toLongOrNull()
        }
    } catch (e: Exception) {
        null
    }
}