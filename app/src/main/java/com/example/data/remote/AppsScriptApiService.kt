package com.example.data.remote

import com.example.data.model.AddEntryResult
import com.example.data.model.ExistingEntry
import com.example.data.model.FetchEntriesResult
import com.example.data.model.MutationResult
import com.example.data.model.NevtaEntry
import com.example.data.model.SyncStatus
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class AppsScriptApiService {

    companion object {
        private val TEXT_PLAIN_MEDIA_TYPE = "text/plain; charset=utf-8".toMediaType()
    }

    @Volatile
    private var currentBaseUrl: String = ""

    @Volatile
    private var currentLanguage: AppLanguage = AppLanguage.HINDI

    fun setBaseUrl(url: String) {
        currentBaseUrl = url.trim()
    }

    fun setLanguage(language: AppLanguage) {
        currentLanguage = language
    }

    fun hasConfiguredUrl(): Boolean = currentBaseUrl.startsWith("https://")

    fun getBaseUrl(): String = currentBaseUrl

    private val client: OkHttpClient = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun fetchAllEntries(): FetchEntriesResult = withContext(Dispatchers.IO) {
        val strings = stringsFor(currentLanguage)
        if (!hasConfiguredUrl()) {
            return@withContext FetchEntriesResult.ServerError(strings.errUrlNotConfigured)
        }
        try {
            val request = Request.Builder()
                .url(currentBaseUrl)
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext FetchEntriesResult.ServerError(strings.errServerHttp(response.code))
                }
                val json = JSONObject(bodyStr)
                if (json.optString("status") != "ok") {
                    return@withContext FetchEntriesResult.ServerError(
                        json.optString("message", strings.errLoadDataFailed)
                    )
                }
                val arr = json.optJSONArray("entries")
                val entries = mutableListOf<NevtaEntry>()
                if (arr != null) {
                    val now = System.currentTimeMillis()
                    for (i in 0 until arr.length()) {
                        val item = arr.optJSONObject(i) ?: continue
                        val id = item.optString("id", "").trim().ifEmpty { null }
                        val naam = item.optString("naam", "").trim()
                        val pata = item.optString("pata", "").trim()
                        val rakam = parseIntFlexible(item, "rakam")
                        val addedBy = item.optString("addedBy", "").trim()
                        if (naam.isNotEmpty() || rakam > 0) {
                            entries.add(
                                NevtaEntry(
                                    remoteId = id,
                                    naam = naam,
                                    pata = pata,
                                    rakam = rakam,
                                    addedBy = addedBy,
                                    syncStatus = SyncStatus.SYNCED,
                                    createdAt = now + i
                                )
                            )
                        }
                    }
                }
                FetchEntriesResult.Success(entries)
            }
        } catch (e: IOException) {
            FetchEntriesResult.NetworkError(strings.errNetworkConnectFailed)
        } catch (e: Exception) {
            FetchEntriesResult.ServerError(e.localizedMessage ?: strings.errUnknown)
        }
    }

    suspend fun addEntry(
        naam: String,
        pata: String,
        rakam: Int,
        addedBy: String,
        force: Boolean
    ): AddEntryResult = withContext(Dispatchers.IO) {
        val strings = stringsFor(currentLanguage)
        if (!hasConfiguredUrl()) {
            return@withContext AddEntryResult.NetworkError(strings.errUrlNotConfigured)
        }
        try {
            val payload = JSONObject().apply {
                put("action", "add")
                put("naam", naam.trim())
                put("pata", pata.trim())
                put("rakam", rakam)
                put("addedBy", addedBy.trim())
                put("force", force)
            }
            val bodyStr = executePost(payload)
            val json = JSONObject(bodyStr)
            when (json.optString("status")) {
                "ok" -> AddEntryResult.Success
                "duplicate" -> {
                    val existingObj = json.optJSONObject("existing")
                    val existing = ExistingEntry(
                        naam = existingObj?.optString("naam", naam).orEmpty().ifBlank { naam },
                        pata = existingObj?.optString("pata", pata).orEmpty(),
                        rakam = if (existingObj != null) parseIntFlexible(existingObj, "rakam") else rakam
                    )
                    AddEntryResult.Duplicate(existing)
                }
                else -> AddEntryResult.ServerError(
                    json.optString("message", strings.errSaveServerFailed)
                )
            }
        } catch (e: IOException) {
            AddEntryResult.NetworkError(strings.errNoInternet)
        } catch (e: Exception) {
            AddEntryResult.ServerError(e.localizedMessage ?: strings.errUnknown)
        }
    }

    suspend fun updateEntry(
        remoteId: String,
        naam: String,
        pata: String,
        rakam: Int
    ): MutationResult = withContext(Dispatchers.IO) {
        val strings = stringsFor(currentLanguage)
        if (!hasConfiguredUrl()) {
            return@withContext MutationResult.ServerError(strings.errUrlNotConfigured)
        }
        try {
            val payload = JSONObject().apply {
                put("action", "update")
                put("id", remoteId)
                put("naam", naam.trim())
                put("pata", pata.trim())
                put("rakam", rakam)
            }
            val bodyStr = executePost(payload)
            val json = JSONObject(bodyStr)
            if (json.optString("status") == "ok") {
                MutationResult.Success
            } else {
                MutationResult.ServerError(json.optString("message", strings.errUpdateFailedGeneric))
            }
        } catch (e: IOException) {
            MutationResult.NetworkError(strings.errNoInternet)
        } catch (e: Exception) {
            MutationResult.ServerError(e.localizedMessage ?: strings.errUpdateFailedGeneric)
        }
    }

    suspend fun deleteEntry(remoteId: String): MutationResult = withContext(Dispatchers.IO) {
        val strings = stringsFor(currentLanguage)
        if (!hasConfiguredUrl()) {
            return@withContext MutationResult.ServerError(strings.errUrlNotConfigured)
        }
        try {
            val payload = JSONObject().apply {
                put("action", "delete")
                put("id", remoteId)
            }
            val bodyStr = executePost(payload)
            val json = JSONObject(bodyStr)
            if (json.optString("status") == "ok") {
                MutationResult.Success
            } else {
                MutationResult.ServerError(json.optString("message", strings.errDeleteFailedGeneric))
            }
        } catch (e: IOException) {
            MutationResult.NetworkError(strings.errNoInternet)
        } catch (e: Exception) {
            MutationResult.ServerError(e.localizedMessage ?: strings.errDeleteFailedGeneric)
        }
    }

    private fun executePost(payload: JSONObject): String {
        val body = payload.toString().toRequestBody(TEXT_PLAIN_MEDIA_TYPE)
        val request = Request.Builder()
            .url(currentBaseUrl)
            .header("Content-Type", "text/plain")
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->
            val responseBody = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code}")
            }
            return responseBody
        }
    }

    private fun parseIntFlexible(obj: JSONObject, key: String): Int {
        val raw = obj.opt(key) ?: return 0
        return when (raw) {
            is Number -> raw.toInt()
            is String -> raw.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0
            else -> 0
        }
    }
}
