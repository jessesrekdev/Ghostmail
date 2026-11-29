package com.jessedev.ghostmail.data.provider

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.TimeUnit

object NetworkClient {
    val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    const val USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
    val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    fun get(url: String, headers: Map<String, String> = emptyMap()): Response {
        val builder = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json")
        for ((k, v) in headers) {
            builder.header(k, v)
        }
        return client.newCall(builder.build()).execute()
    }

    fun post(url: String, jsonBody: String, headers: Map<String, String> = emptyMap()): Response {
        val body: RequestBody = jsonBody.toRequestBody(JSON_MEDIA_TYPE)
        val builder = Request.Builder()
            .url(url)
            .post(body)
            .header("User-Agent", USER_AGENT)
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
        for ((k, v) in headers) {
            builder.header(k, v)
        }
        return client.newCall(builder.build()).execute()
    }

    fun delete(url: String, headers: Map<String, String> = emptyMap()): Response {
        val builder = Request.Builder()
            .url(url)
            .delete()
            .header("User-Agent", USER_AGENT)
        for ((k, v) in headers) {
            builder.header(k, v)
        }
        return client.newCall(builder.build()).execute()
    }
}
