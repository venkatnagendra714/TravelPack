package uk.ac.tees.mad.s3623092.util

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import java.io.File
import java.io.IOException

object TripFileUtils {

    private const val PHOTO_DIRECTORY =
        "trip_photos"

    private const val DOCUMENT_DIRECTORY =
        "trip_documents"

    fun createCameraImageFile(
        context: Context
    ): File {
        val directory =
            File(
                context.filesDir,
                PHOTO_DIRECTORY
            )

        if (
            !directory.exists() &&
            !directory.mkdirs()
        ) {
            throw IOException(
                "Unable to create the photo directory."
            )
        }

        return File.createTempFile(
            "trip_photo_",
            ".jpg",
            directory
        )
    }

    fun getFileProviderUri(
        context: Context,
        file: File
    ): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun copyUriToPrivateStorage(
        context: Context,
        sourceUri: Uri
    ): File? {
        return try {
            val resolver =
                context.contentResolver

            val originalFileName =
                getFileName(
                    context,
                    sourceUri
                )

            val mimeType =
                getMimeType(
                    context,
                    sourceUri
                )

            val extension =
                getFileExtension(
                    fileName = originalFileName,
                    mimeType = mimeType
                )

            val directory =
                File(
                    context.filesDir,
                    DOCUMENT_DIRECTORY
                )

            if (
                !directory.exists() &&
                !directory.mkdirs()
            ) {
                return null
            }

            val baseName =
                originalFileName
                    .substringBeforeLast(
                        ".",
                        originalFileName
                    )
                    .let { name ->
                        sanitiseFileName(name)
                    }

            val destination =
                File(
                    directory,
                    "${baseName}_${System.currentTimeMillis()}$extension"
                )

            val inputStream =
                resolver.openInputStream(
                    sourceUri
                ) ?: return null

            inputStream.use { input ->
                destination.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            destination
        } catch (_: Exception) {
            null
        }
    }

    fun getFileName(
        context: Context,
        uri: Uri
    ): String {
        var fileName: String? = null

        if (uri.scheme == "content") {
            val projection =
                arrayOf(
                    OpenableColumns.DISPLAY_NAME
                )

            context.contentResolver
                .query(
                    uri,
                    projection,
                    null,
                    null,
                    null
                )
                ?.use { cursor: Cursor ->
                    val nameIndex =
                        cursor.getColumnIndex(
                            OpenableColumns.DISPLAY_NAME
                        )

                    if (
                        nameIndex >= 0 &&
                        cursor.moveToFirst()
                    ) {
                        fileName =
                            cursor.getString(
                                nameIndex
                            )
                    }
                }
        }

        return fileName
            .orEmpty()
            .ifBlank {
                uri.lastPathSegment
                    .orEmpty()
                    .ifBlank {
                        "attachment"
                    }
            }
    }

    fun getMimeType(
        context: Context,
        uri: Uri
    ): String {
        val resolverType =
            context.contentResolver.getType(uri)

        if (!resolverType.isNullOrBlank()) {
            return resolverType
        }

        val extension =
            MimeTypeMap
                .getFileExtensionFromUrl(
                    uri.toString()
                )
                .lowercase()

        return MimeTypeMap
            .getSingleton()
            .getMimeTypeFromExtension(
                extension
            )
            ?: "application/octet-stream"
    }

    fun getFileExtension(
        fileName: String,
        mimeType: String
    ): String {
        val lastDotIndex =
            fileName.lastIndexOf('.')

        val hasValidExtension =
            lastDotIndex > 0 &&
                    lastDotIndex < fileName.length - 1

        if (hasValidExtension) {
            return fileName.substring(
                lastDotIndex
            )
        }

        val mimeExtension =
            MimeTypeMap
                .getSingleton()
                .getExtensionFromMimeType(
                    mimeType
                )

        return mimeExtension
            .orEmpty()
            .ifBlank {
                ""
            }
            .let { extension ->
                if (extension.isBlank()) {
                    ""
                } else {
                    ".$extension"
                }
            }
    }

    fun sanitiseFileName(
        fileName: String
    ): String {
        val cleanedName =
            fileName
                .replace(
                    Regex("[^A-Za-z0-9_-]"),
                    "_"
                )
                .trim('_')

        return cleanedName.ifBlank {
            "attachment"
        }
    }

    fun deleteFile(
        file: File?
    ): Boolean {
        return file != null &&
                file.exists() &&
                file.delete()
    }

    fun deleteStoredFile(
        context: Context,
        uriString: String
    ): Boolean {
        val uri =
            uriString.toUri()

        return when (uri.scheme) {
            "file" -> {
                val path =
                    uri.path
                        ?: return false

                deleteFile(
                    File(path)
                )
            }

            "content" -> {
                if (
                    uri.authority ==
                    "${context.packageName}.fileprovider"
                ) {
                    try {
                        context.contentResolver.delete(
                            uri,
                            null,
                            null
                        ) > 0
                    } catch (_: Exception) {
                        false
                    }
                } else {
                    false
                }
            }

            else -> {
                false
            }
        }
    }
}