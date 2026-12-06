package com.example.finalproject.data.impl

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.finalproject.data.SiteIcon
import com.example.finalproject.data.SiteIconDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

private val supportedSites = mapOf(
    "reddit.com" to "reddit.com",
    "rxddit.com" to "reddit.com",
    "redd.it" to "reddit.com",
    "chudx.com" to "x.com",
    "twitter.com" to "x.com",
    "x.com" to "x.com",
    "instagram.com" to "instagram.com",
    "vxinstagram.com" to "instagram.com",
    "tiktok.com" to "tiktok.com",
    "tiktokez.com" to "tiktok.com",
    "threads.com" to "threads.com",
    "vxthread.com" to "threads.com",
    "threads.net" to "threads.com",
    "youtube.com" to "youtube.com",
    "youtu.be" to "youtube.com"
)

class SiteIconRepository(
    private val dao: SiteIconDao,
    private val client: OkHttpClient
) {
    // Share this repository across the list so duplicate requests use the same lock.
    private val siteLocks = supportedSites.values.toSet().associateWith { Mutex() }

    suspend fun findIcon(linkUrl: String): Bitmap? = withContext(Dispatchers.IO) {
        val host = linkUrl.toHttpUrlOrNull()?.host ?: return@withContext null
        val site = supportedSites.entries.firstOrNull { (domain, _) ->
            host == domain || host.endsWith(".$domain")
        }?.value ?: return@withContext null

        siteLocks.getValue(site).withLock {
            try {
                dao.findBytes(site)?.let { bytes ->
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                }?.let { return@withLock it }

                val request = Request.Builder()
                    .url("https://www.google.com/s2/favicons?domain=$site&sz=64")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@withLock null

                    val source = response.body?.source() ?: return@withLock null
                    if (source.request(64 * 1024L + 1)) return@withLock null

                    val bytes = source.readByteArray()
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        ?: return@withLock null

                    dao.save(SiteIcon(site, bytes))
                    bitmap
                }
            } catch (x: IOException) {
                null
            }
        }
    }
}