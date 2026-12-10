package com.jessedev.ghostmail.data.model

import android.content.Context
import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class FavoriteMail(val detail: EmailDetail) {
    val key: String get() = keyOf(detail)
    fun asMessage() = EmailMessage(
        id = detail.id, sender = detail.sender, recipient = detail.recipient,
        subject = detail.subject, excerpt = detail.textBody.take(160),
        timestamp = detail.timestamp, isRead = true, isStarred = true,
        providerId = detail.providerId, otpCode = detail.extractedOtp
    )
    companion object {
        fun keyOf(detail: EmailDetail): String = "${detail.providerId}|${detail.recipient.lowercase(java.util.Locale.ROOT)}|${detail.id}"
    }
}

/** Local, app-private saved messages; excluded from Android cloud backup. No provider tokens. */
class FavoriteStore(context: Context) {
    private val file = AtomicFile(File(context.noBackupFilesDir, "favorite-mails.json"))
    fun load(): List<FavoriteMail> = runCatching {
        val array = JSONArray(String(file.readFully(), Charsets.UTF_8))
        (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            val links = o.optJSONArray("links") ?: JSONArray()
            FavoriteMail(EmailDetail(
                id = o.getString("id"), sender = o.getString("sender"),
                recipient = o.getString("recipient"), subject = o.getString("subject"),
                textBody = o.getString("body"), htmlBody = o.optString("html").takeIf { it.isNotBlank() },
                timestamp = o.getLong("time"), isStarred = true, providerId = o.getString("provider"),
                extractedOtp = o.optString("otp").takeIf { it.isNotBlank() },
                extractedLinks = (0 until links.length()).map { links.getString(it) },
                attachments = o.optJSONArray("attachments")?.let { a -> (0 until a.length()).mapNotNull { index ->
                    val item = a.optJSONObject(index) ?: return@mapNotNull null
                    EmailAttachment(item.optString("id"), item.optString("filename"), item.optString("contentType"), item.optLong("size", -1L), item.optString("downloadUrl"))
                } }.orEmpty()
            ))
        }
    }.getOrDefault(emptyList())
    fun save(items: List<FavoriteMail>) {
        val array = JSONArray()
        items.forEach { entry ->
            val d = entry.detail
            array.put(JSONObject().put("id", d.id).put("sender", d.sender)
                .put("recipient", d.recipient).put("subject", d.subject).put("body", d.textBody)
                .put("html", d.htmlBody.orEmpty()).put("time", d.timestamp).put("provider", d.providerId)
                .put("otp", d.extractedOtp.orEmpty()).put("links", JSONArray(d.extractedLinks))
                .put("attachments", JSONArray().apply { d.attachments.forEach { a -> put(JSONObject().put("id", a.id).put("filename", a.filename).put("contentType", a.contentType).put("size", a.size).put("downloadUrl", a.downloadUrl)) } }))
        }
        runCatching {
            val out = file.startWrite()
            try { out.write(array.toString().toByteArray(Charsets.UTF_8)); file.finishWrite(out) }
            catch (e: Exception) { file.failWrite(out); throw e }
        }
    }
}
