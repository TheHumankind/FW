package com.example.flowerworld.data.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import java.io.File
import java.io.IOException

/**
 * A folder the user picked with the system folder picker. It is outside the app, so the files in it survive
 * uninstalling; no storage permission is needed. All functions block and throw only [IOException].
 */
class DocumentFolder(context: Context, private val treeUri: Uri) {
    private val resolver = context.contentResolver
    private val folderUri: Uri
        get() = DocumentsContract.buildDocumentUriUsingTree(treeUri, DocumentsContract.getTreeDocumentId(treeUri))

    /** Keeps the access to the folder after a restart of the app and of the phone. */
    fun keepAccess() = io { resolver.takePersistableUriPermission(treeUri, AccessFlags) }

    fun releaseAccess() = io { resolver.releasePersistableUriPermission(treeUri, AccessFlags) }

    fun displayName(): String = io {
        query(folderUri, Document.COLUMN_DISPLAY_NAME) { it.first() }.firstOrNull()
            ?: throw IOException("No folder at $treeUri")
    }

    /** Copies [source] into the folder as [name]; a half-written copy is removed. */
    fun save(source: File, name: String) = io {
        val target = DocumentsContract.createDocument(resolver, folderUri, ZipMimeType, name)
            ?: throw IOException("Cannot create $name")
        try {
            val output = resolver.openOutputStream(target) ?: throw IOException("Cannot write $name")
            output.use { out -> source.inputStream().use { it.copyTo(out) } }
        } catch (e: Exception) {
            runCatching { DocumentsContract.deleteDocument(resolver, target) }
            throw e
        }
    }

    /** Deletes the files whose names [select] picks from all names in the folder. */
    fun delete(select: (List<String>) -> List<String>) = io {
        val children =
            DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, DocumentsContract.getTreeDocumentId(treeUri))
        val files = query(children, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_DOCUMENT_ID) { (name, id) -> name to id }
        val names = select(files.map { it.first }).toSet()
        files.filter { it.first in names }.forEach { (_, id) ->
            DocumentsContract.deleteDocument(resolver, DocumentsContract.buildDocumentUriUsingTree(treeUri, id))
        }
    }

    private fun <T> query(uri: Uri, vararg columns: String, row: (List<String>) -> T): List<T> =
        resolver.query(uri, columns, null, null, null)?.use { cursor ->
            buildList {
                while (cursor.moveToNext()) add(row(columns.indices.map { cursor.getString(it).orEmpty() }))
            }
        }.orEmpty()

    /** Storage providers report problems (no access, folder is gone) with various runtime exceptions. */
    private fun <T> io(block: () -> T): T = try {
        block()
    } catch (e: IOException) {
        throw e
    } catch (e: RuntimeException) {
        throw IOException(e)
    }

    private companion object {
        const val ZipMimeType = "application/zip"
        const val AccessFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
    }
}
