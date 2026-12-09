package cn.lux.music.android.update

import android.app.Application
import android.content.pm.PackageManager
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URI
import java.security.MessageDigest

internal data class ReleaseUpdate(
    val versionName: String,
    val versionCode: Long,
    val apkName: String,
    val sha256: String,
)

class UpdateFileProvider : FileProvider()

private const val RELEASE_API = "https://api.github.com/repos/JuneDrinleng/lux-music-android/releases"
private const val RELEASE_DOWNLOADS = "https://github.com/JuneDrinleng/lux-music-android/releases/download"
private const val PAGE_SIZE = 30
private const val UPDATE_ASSET = "update.json"
private val stableTag = Regex("v[0-9]+\\.[0-9]+\\.[0-9]+")
private val developmentTag = Regex("${stableTag.pattern}-dev\\.[0-9]+")
private val sha256Pattern = Regex("[0-9a-fA-F]{64}")

internal fun updateTag(
    release: JSONObject,
    development: Boolean,
): String? {
    val tag = release.getString("tag_name")
    val pattern = if (development) developmentTag else stableTag
    if (release.getBoolean("draft") || release.getBoolean("prerelease") != development || !pattern.matches(tag)) {
        return null
    }
    val assets = release.getJSONArray("assets")
    return tag.takeIf { (0 until assets.length()).any { assets.getJSONObject(it).getString("name") == UPDATE_ASSET } }
}

internal fun parseUpdate(
    tag: String,
    metadata: JSONObject,
    installedCode: Long,
): ReleaseUpdate? {
    val versionCode = metadata.getLong("versionCode")
    require(versionCode > 0)
    if (versionCode <= installedCode) return null
    val versionName = tag.removePrefix("v")
    val apk = metadata.getString("apk")
    val sha256 = metadata.getString("sha256")
    require(apk == "lux-music-android-$versionName.apk" && sha256Pattern.matches(sha256))
    return ReleaseUpdate(versionName, versionCode, apk, sha256.lowercase())
}

internal fun copyVerifiedApk(
    input: InputStream,
    output: OutputStream,
    sha256: String,
    contentLength: Long,
    onProgress: (Int) -> Unit,
) {
    val digest = MessageDigest.getInstance("SHA-256")
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    var received = 0L
    var read = input.read(buffer)
    while (read != -1) {
        output.write(buffer, 0, read)
        digest.update(buffer, 0, read)
        received += read
        if (contentLength > 0) onProgress((received * 100 / contentLength).coerceAtMost(100).toInt())
        read = input.read(buffer)
    }
    val actual = digest.digest().joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }
    if (actual != sha256) throw IOException("APK checksum mismatch")
}

internal class UpdateRepository(private val application: Application) {
    private val packageManager = application.packageManager
    private val signingFlags = PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
    private val installed by lazy { packageManager.getPackageInfo(application.packageName, signingFlags) }

    suspend fun check(): ReleaseUpdate? = withContext(Dispatchers.IO) {
        val development = "-dev" in checkNotNull(installed.versionName)
        val tag =
            if (development) {
                developmentRelease()
            } else {
                request("$RELEASE_API/latest") {
                    if (it.responseCode == HttpURLConnection.HTTP_NOT_FOUND) {
                        null
                    } else {
                        updateTag(JSONObject(it.readText()), false)
                    }
                }
            }
        tag?.let {
            val metadata = request("$RELEASE_DOWNLOADS/$tag/$UPDATE_ASSET") { JSONObject(it.readText()) }
            parseUpdate(tag, metadata, installed.longVersionCode)
        }
    }

    suspend fun download(
        update: ReleaseUpdate,
        onProgress: (Int) -> Unit,
    ): File = withContext(Dispatchers.IO) {
        val directory = File(application.cacheDir, "updates").apply { mkdirs() }
        val apk = File(directory, update.apkName)
        var verified = false
        try {
            request("$RELEASE_DOWNLOADS/v${update.versionName}/${update.apkName}") { connection ->
                connection.inputStream.use { input ->
                    apk.outputStream().use { output ->
                        copyVerifiedApk(input, output, update.sha256, connection.contentLengthLong, onProgress)
                    }
                }
            }
            val candidate = packageManager.getPackageArchiveInfo(apk.absolutePath, signingFlags)
            val installedSigners = checkNotNull(installed.signingInfo).apkContentsSigners.toSet()
            requireNotNull(candidate)
            require(candidate.packageName == application.packageName && candidate.longVersionCode == update.versionCode)
            require(candidate.signingInfo?.apkContentsSigners?.toSet() == installedSigners)
            verified = true
            apk
        } finally {
            if (!verified) apk.delete()
        }
    }

    private fun developmentRelease(): String? {
        var page = 1
        while (true) {
            val releases = request("$RELEASE_API?per_page=$PAGE_SIZE&page=$page") { JSONArray(it.readText()) }
            for (index in 0 until releases.length()) {
                updateTag(releases.getJSONObject(index), true)?.let { return it }
            }
            if (releases.length() < PAGE_SIZE) return null
            page++
        }
    }

    private fun HttpURLConnection.readText(): String = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }

    private inline fun <T> request(
        url: String,
        read: (HttpURLConnection) -> T,
    ): T {
        val connection =
            (URI.create(url).toURL().openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 20_000
            }
        return try {
            read(connection)
        } finally {
            connection.disconnect()
        }
    }
}
