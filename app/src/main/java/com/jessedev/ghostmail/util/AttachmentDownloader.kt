package com.jessedev.ghostmail.util

import android.content.Context
import android.net.Uri
import com.jessedev.ghostmail.data.model.EmailAddress
import com.jessedev.ghostmail.data.model.EmailAttachment
import com.jessedev.ghostmail.data.provider.NetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request
import java.io.File
import java.io.IOException

object AttachmentDownloader {
    private const val MAX_BYTES = 25L * 1024L * 1024L
    suspend fun save(context: Context, address: EmailAddress, attachment: EmailAttachment, destination: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(address.providerId == "mailtm")
            require(attachment.size <= MAX_BYTES)
            val url = "https://api.mail.tm/".toHttpUrl().resolve(attachment.downloadUrl) ?: throw IOException("Invalid download address")
            require(url.scheme == "https" && url.host == "api.mail.tm" && url.port == 443 && url.username.isEmpty() && url.password.isEmpty())
            require(url.encodedPath.startsWith("/messages/") || url.encodedPath.startsWith("/attachments/"))
            require(destination.scheme == "content")
            val client = NetworkClient.client.newBuilder().followRedirects(false).followSslRedirects(false).build()
            val request = Request.Builder().url(url).header("Authorization", "Bearer ${address.tokenOrSid}").get().build()
            val temporary = File.createTempFile("mail-attachment-", ".tmp", context.cacheDir)
            try {
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) throw IOException("Attachment unavailable")
                    val body = response.body ?: throw IOException("Empty attachment")
                    if (body.contentLength() > MAX_BYTES) throw IOException("Attachment too large")
                    body.byteStream().use { input -> temporary.outputStream().use { output ->
                        val buffer = ByteArray(8192)
                        var total = 0L
                        while (true) {
                            val n = input.read(buffer)
                            if (n < 0) break
                            total += n
                            if (total > MAX_BYTES) throw IOException("Attachment too large")
                            output.write(buffer, 0, n)
                        }
                    } }
                }
                val output = context.contentResolver.openOutputStream(destination, "w") ?: throw IOException("Cannot write file")
                output.use { target -> temporary.inputStream().use { it.copyTo(target) } }
            } finally {
                temporary.delete()
            }
            Unit
        }
    }
}
