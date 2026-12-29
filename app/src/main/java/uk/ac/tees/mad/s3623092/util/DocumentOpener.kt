package uk.ac.tees.mad.s3623092.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import java.io.File

object DocumentOpener {

    fun openAttachment(
        context: Context,
        uriString: String,
        mimeType: String
    ): Boolean {
        return try {
            val originalUri =
                uriString.toUri()

            val openableUri =
                convertToOpenableUri(
                    context = context,
                    uri = originalUri
                )

            val resolvedMimeType =
                if (
                    mimeType.isBlank() ||
                    mimeType == "application/octet-stream"
                ) {
                    TripFileUtils.getMimeType(
                        context = context,
                        uri = originalUri
                    )
                } else {
                    mimeType
                }

            val intent =
                Intent(
                    Intent.ACTION_VIEW
                ).apply {
                    setDataAndType(
                        openableUri,
                        resolvedMimeType
                    )

                    addFlags(
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )

                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK
                    )
                }

            context.startActivity(
                Intent.createChooser(
                    intent,
                    "Open attachment"
                )
            )

            true
        } catch (_: ActivityNotFoundException) {
            showMessage(
                context,
                "No application can open this file."
            )

            false
        } catch (_: Exception) {
            showMessage(
                context,
                "Unable to open this attachment."
            )

            false
        }
    }

    private fun convertToOpenableUri(
        context: Context,
        uri: android.net.Uri
    ): android.net.Uri {
        if (uri.scheme != "file") {
            return uri
        }

        val filePath =
            uri.path
                ?: return uri

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            File(filePath)
        )
    }

    private fun showMessage(
        context: Context,
        message: String
    ) {
        android.widget.Toast.makeText(
            context,
            message,
            android.widget.Toast.LENGTH_SHORT
        ).show()
    }
}