package cn.lux.music.android.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Size
import androidx.media3.common.util.BitmapLoader
import androidx.media3.common.util.UnstableApi
import coil3.ImageLoader
import coil3.Uri
import coil3.asImage
import coil3.decode.DataSource
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.ImageFetchResult
import coil3.request.Options
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import android.net.Uri as AndroidUri

private const val THUMBNAIL_SIZE_PX = 512

class LocalAudioCoverFetcher(
    private val context: Context,
    private val uri: AndroidUri,
) : Fetcher {
    override suspend fun fetch(): FetchResult? = withContext(Dispatchers.IO) {
        val bitmap =
            try {
                context.contentResolver.loadThumbnail(
                    uri,
                    Size(THUMBNAIL_SIZE_PX, THUMBNAIL_SIZE_PX),
                    null,
                )
            } catch (_: IOException) {
                null
            } catch (_: SecurityException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }
        bitmap?.let {
            ImageFetchResult(
                image = it.asImage(),
                isSampled = true,
                dataSource = DataSource.DISK,
            )
        }
    }

    class Factory(private val context: Context) : Fetcher.Factory<Uri> {
        override fun create(
            data: Uri,
            options: Options,
            imageLoader: ImageLoader,
        ): Fetcher? = if (data.scheme == "content") {
            LocalAudioCoverFetcher(context, AndroidUri.parse(data.toString()))
        } else {
            null
        }
    }
}

@UnstableApi
class LuxBitmapLoader(private val context: Context) : BitmapLoader {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun supportsMimeType(mimeType: String): Boolean = mimeType.startsWith("image/")

    override fun decodeBitmap(data: ByteArray): ListenableFuture<Bitmap> {
        val future = SettableFuture.create<Bitmap>()
        val decoded = BitmapFactory.decodeByteArray(data, 0, data.size)
        if (decoded != null) {
            future.set(decoded)
        } else {
            future.setException(IOException("Unable to decode artwork bytes"))
        }
        return future
    }

    override fun loadBitmap(uri: AndroidUri): ListenableFuture<Bitmap> {
        val future = SettableFuture.create<Bitmap>()
        scope.launch {
            try {
                val bitmap =
                    context.contentResolver.loadThumbnail(
                        uri,
                        Size(THUMBNAIL_SIZE_PX, THUMBNAIL_SIZE_PX),
                        null,
                    )
                future.set(bitmap)
            } catch (e: IOException) {
                future.setException(e)
            } catch (e: SecurityException) {
                future.setException(e)
            } catch (e: IllegalArgumentException) {
                future.setException(e)
            }
        }
        return future
    }
}
