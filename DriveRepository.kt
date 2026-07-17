package com.example.drivemanager.drive

import android.content.Context
import android.net.Uri
import com.google.api.client.extensions.android.http.AndroidHttp
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.model.File as DriveFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream

data class DriveItem(
    val id: String,
    val name: String,
    val mimeType: String,
    val size: Long?,
    val thumbnailLink: String?
)

enum class Category(val queryClause: String) {
    IMAGES("mimeType contains 'image/'"),
    VIDEOS("mimeType contains 'video/'"),
    DOCUMENTS(
        "(mimeType contains 'application/' or mimeType contains 'text/') " +
            "and not mimeType contains 'video/' and not mimeType contains 'image/'"
    )
}

class DriveRepository(private val context: Context, credential: GoogleAccountCredential) {

    // credential.selectedAccountName must already be set by SignInManager
    private val service: Drive = Drive.Builder(
        AndroidHttp.newCompatibleTransport(),
        GsonFactory.getDefaultInstance(),
        credential
    ).setApplicationName("Drive Manager").build()

    /** The bearer token to attach to raw HTTP streaming requests (e.g. for ExoPlayer). */
    fun accessToken(credential: GoogleAccountCredential): String? = credential.token

    suspend fun listFiles(category: Category): List<DriveItem> = withContext(Dispatchers.IO) {
        val result = service.files().list()
            .setQ("${category.queryClause} and trashed = false")
            .setFields("files(id, name, mimeType, size, thumbnailLink)")
            .setPageSize(100)
            .execute()

        result.files.map {
            DriveItem(
                id = it.id,
                name = it.name,
                mimeType = it.mimeType,
                size = it.getSize(),
                thumbnailLink = it.thumbnailLink
            )
        }
    }

    /** Direct streamable URL for a file. Requires "Authorization: Bearer <token>" header. */
    fun streamUrl(fileId: String): String =
        "https://www.googleapis.com/drive/v3/files/$fileId?alt=media"

    suspend fun upload(uri: Uri, displayName: String, mimeType: String): DriveItem =
        withContext(Dispatchers.IO) {
            val metadata = DriveFile().setName(displayName)
            val stream: InputStream = context.contentResolver.openInputStream(uri)
                ?: error("Could not open file")
            val content = com.google.api.client.http.InputStreamContent(mimeType, stream)
            val created = service.files().create(metadata, content)
                .setFields("id, name, mimeType, size, thumbnailLink")
                .execute()
            DriveItem(created.id, created.name, created.mimeType, created.getSize(), created.thumbnailLink)
        }
}
