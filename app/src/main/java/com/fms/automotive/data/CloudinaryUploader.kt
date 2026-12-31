package com.fms.automotive.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Subida multipart unsigned de imágenes a Cloudinary.
 */
object CloudinaryUploader {
    private const val UPLOAD_URL = "https://api.cloudinary.com/v1_1/gswwda6m/image/upload"
    private const val UPLOAD_PRESET = "Comunidad MA"
    private const val LINE_END = "\r\n"
    private const val TWO_HYPHENS = "--"

    suspend fun uploadMultiple(
        context: Context,
        uris: List<Uri>,
        onProgress: (uploaded: Int, total: Int) -> Unit = { _, _ -> }
    ): List<String> = withContext(Dispatchers.IO) {
        val urls = mutableListOf<String>()
        uris.forEachIndexed { index, uri ->
            val secureUrl = uploadSingle(context, uri, index)
            urls.add(secureUrl)
            onProgress(index + 1, uris.size)
        }
        urls
    }

    private fun uploadSingle(context: Context, uri: Uri, index: Int): String {
        val resolver = context.applicationContext.contentResolver
        val mimeType = resolver.getType(uri)?.takeIf { it.isNotBlank() } ?: "image/jpeg"
        val ext = when {
            mimeType.contains("png", ignoreCase = true) -> "png"
            mimeType.contains("webp", ignoreCase = true) -> "webp"
            else -> "jpg"
        }
        val imageBytes = resolver.openInputStream(uri)?.use { input ->
            val buffer = ByteArrayOutputStream()
            val data = ByteArray(8192)
            var read = input.read(data)
            while (read != -1) {
                buffer.write(data, 0, read)
                read = input.read(data)
            }
            buffer.toByteArray()
        } ?: throw IOException("No se pudo leer la imagen #${index + 1}.")

        val boundary = "FmsBoundary-${UUID.randomUUID()}"
        val connection = (URL(UPLOAD_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            doInput = true
            useCaches = false
            connectTimeout = 20_000
            readTimeout = 30_000
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        }

        try {
            DataOutputStream(connection.outputStream).use { output ->
                // Campo: upload_preset
                output.writeBytes("$TWO_HYPHENS$boundary$LINE_END")
                output.writeBytes("Content-Disposition: form-data; name=\"upload_preset\"$LINE_END$LINE_END")
                output.writeBytes("$UPLOAD_PRESET$LINE_END")

                // Campo: file
                output.writeBytes("$TWO_HYPHENS$boundary$LINE_END")
                output.writeBytes(
                    "Content-Disposition: form-data; name=\"file\"; filename=\"fms_${System.currentTimeMillis()}_$index.$ext\"$LINE_END"
                )
                output.writeBytes("Content-Type: $mimeType$LINE_END$LINE_END")
                output.write(imageBytes)
                output.writeBytes(LINE_END)

                // Cierre boundary
                output.writeBytes("$TWO_HYPHENS$boundary$TWO_HYPHENS$LINE_END")
                output.flush()
            }

            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (code !in 200..299) {
                val errorDetail = try {
                    JSONObject(body).optJSONObject("error")?.optString("message")
                        ?.takeIf { it.isNotBlank() } ?: body.take(180)
                } catch (_: Exception) {
                    body.take(180)
                }
                throw IOException("Error Cloudinary ($code): $errorDetail")
            }

            val secureUrl = JSONObject(body).optString("secure_url")
            if (secureUrl.isBlank()) {
                throw IOException("Cloudinary no devolvió secure_url para la imagen #${index + 1}.")
            }
            return secureUrl
        } finally {
            connection.disconnect()
        }
    }
}
