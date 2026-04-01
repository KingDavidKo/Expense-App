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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URI
import javax.imageio.ImageIO

@Composable
actual fun ReceiptImageThumbnail(imagePath: String, modifier: Modifier) {
    val bitmapState = produceState<ImageBitmap?>(null, imagePath) {
        value = withContext(Dispatchers.IO) {
            try {
                val bufferedImage = if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
                    ImageIO.read(URI(imagePath).toURL())
                } else {
                    val file = File(imagePath)
                    if (file.exists()) ImageIO.read(file) else null
                }
                bufferedImage?.toComposeImageBitmap()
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
