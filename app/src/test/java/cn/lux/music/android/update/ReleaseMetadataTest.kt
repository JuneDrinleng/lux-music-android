package cn.lux.music.android.update

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException

class ReleaseMetadataTest {
    private val sha256 = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"

    @Test
    fun selectsTheInstalledChannelAndRequiresMetadata() {
        val stable = release("v0.1.0", development = false)
        val development = release("v0.1.0-dev.2", development = true)
        assertEquals("v0.1.0", updateTag(stable, false))
        assertEquals("v0.1.0-dev.2", updateTag(development, true))
        assertNull(updateTag(stable, true))
        assertNull(updateTag(development, false))
        assertNull(updateTag(stable.put("draft", true), false))
        assertNull(updateTag(development.put("assets", JSONArray()), true))
        assertNull(updateTag(release("v0.1.0-dev.2", development = false), false))
    }

    @Test
    fun acceptsOnlyHigherInstalledVersionCodes() {
        val metadata = metadata()
        val update = checkNotNull(parseUpdate("v0.1.0-dev.2", metadata, 100001))
        assertEquals("0.1.0-dev.2", update.versionName)
        assertEquals(100002L, update.versionCode)
        assertEquals(sha256, update.sha256)
        assertNull(parseUpdate("v0.1.0-dev.2", metadata, 100002))
        assertNull(parseUpdate("v0.1.0-dev.2", metadata, 100003))
    }

    @Test
    fun rejectsInvalidAssetMetadata() {
        assertThrows(IllegalArgumentException::class.java) {
            parseUpdate("v0.1.0-dev.2", metadata().put("apk", "wrong.apk"), 100001)
        }
        assertThrows(IllegalArgumentException::class.java) {
            parseUpdate("v0.1.0-dev.2", metadata().put("sha256", "invalid"), 100001)
        }
    }

    @Test
    fun verifiesDownloadedBytesAndReportsProgress() {
        val output = ByteArrayOutputStream()
        val progress = mutableListOf<Int>()
        copyVerifiedApk(ByteArrayInputStream("abc".toByteArray()), output, sha256, 3) { progress.add(it) }
        assertEquals("abc", output.toString(Charsets.UTF_8.name()))
        assertEquals(listOf(100), progress)
    }

    @Test
    fun rejectsCorruptedDownloadedBytes() {
        assertThrows(IOException::class.java) {
            copyVerifiedApk(ByteArrayInputStream("bad".toByteArray()), ByteArrayOutputStream(), sha256, 3) {}
        }
    }

    private fun release(
        tag: String,
        development: Boolean,
    ): JSONObject = JSONObject()
        .put("tag_name", tag)
        .put("draft", false)
        .put("prerelease", development)
        .put("assets", JSONArray().put(JSONObject().put("name", "update.json")))

    private fun metadata(): JSONObject = JSONObject()
        .put("apk", "lux-music-android-0.1.0-dev.2.apk")
        .put("versionCode", 100002)
        .put("sha256", sha256.uppercase())
}
