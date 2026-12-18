package com.remotku.app.data.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

/** Contents of `remotku-version.json` on the owner's server. */
@Serializable
data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val url: String,
    val notes: String = "",
)

/** Fetches the published version manifest; the APK itself is downloaded by the browser. */
class UpdateChecker(
    private val manifestUrl: String = MANIFEST_URL,
    private val fetch: (String) -> String = ::httpGet,
) {
    /** Newer release info, null when already up to date; failures surface as a failed [Result]. */
    suspend fun check(currentVersionCode: Int): Result<UpdateInfo?> = withContext(Dispatchers.IO) {
        runCatching { newerThan(parse(fetch(manifestUrl)), currentVersionCode) }
    }

    companion object {
        const val MANIFEST_URL = "https://168.110.216.189.sslip.io/unduh/remotku-version.json"

        private val json = Json { ignoreUnknownKeys = true }

        fun parse(body: String): UpdateInfo = json.decodeFromString(UpdateInfo.serializer(), body)

        /** Only offers HTTPS downloads so a tampered manifest cannot point at arbitrary schemes. */
        fun newerThan(info: UpdateInfo, currentVersionCode: Int): UpdateInfo? =
            info.takeIf { it.versionCode > currentVersionCode && it.url.startsWith("https://") }

        private fun httpGet(url: String): String {
            val conn = URL(url).openConnection() as HttpURLConnection
            try {
                conn.connectTimeout = 8_000
                conn.readTimeout = 8_000
                conn.useCaches = false
                conn.setRequestProperty("Cache-Control", "no-cache")
                val code = conn.responseCode
                check(code == HttpURLConnection.HTTP_OK) { "HTTP $code" }
                return conn.inputStream.bufferedReader().use { it.readText() }
            } finally {
                conn.disconnect()
            }
        }
    }
}
