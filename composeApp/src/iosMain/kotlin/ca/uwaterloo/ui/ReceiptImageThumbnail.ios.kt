package ca.uwaterloo.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import ca.uwaterloo.utils.toByteArray
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.Foundation.NSURL
import platform.Foundation.dataWithContentsOfFile
import platform.Foundation.dataWithContentsOfURL

@Composable
actual fun ReceiptImageThumbnail(imagePath: String, modifier: Modifier) {
    val bitmapState = produceState<ImageBitmap?>(null, imagePath) {
        value = withContext(Dispatchers.IO) {
            try {
                val nsData = if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
                    NSURL.URLWithString(imagePath)?.let { NSData.dataWithContentsOfURL(it) }
                } else {
                    NSData.dataWithContentsOfFile(imagePath)
                } ?: return@withContext null
                val bytes = nsData.toByteArray()
                Image.makeFromEncoded(bytes).toComposeImageBitmap()
            } catch (e: Exception) {
                null
            }
        }
    }

    bitmapState.value?.let {
        Image(
            bitmap = it,
            contentDescription = "Receipt image",
            modifier = modifier
                .fillMaxWidth()
                .heightIn(max = 200.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
    }
}
