package app.multicopy

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns

/** Hilfsfunktionen rund um das Storage Access Framework. */
object Saf {

    data class Node(
        val uri: Uri,
        val name: String,
        val mimeType: String,
        val size: Long,
        val isDir: Boolean
    )

    private val PROJECTION = arrayOf(
        DocumentsContract.Document.COLUMN_DOCUMENT_ID,
        DocumentsContract.Document.COLUMN_DISPLAY_NAME,
        DocumentsContract.Document.COLUMN_MIME_TYPE,
        DocumentsContract.Document.COLUMN_SIZE
    )

    /**
     * Dokument-Uri, bei der ein Ordner beginnt. Ein über die Häkchen-Auswahl gewählter Unterordner
     * ist als „tree/…/document/…“ gespeichert: Er behält die Berechtigung des Basisordners, startet aber
     * bei sich selbst – sonst würde versehentlich der ganze Basisordner kopiert.
     */
    fun treeRootDocUri(treeUri: Uri): Uri {
        val parts = treeUri.pathSegments
        return if (parts.size >= 4 && parts[0] == "tree" && parts[2] == "document") {
            DocumentsContract.buildDocumentUriUsingTree(treeUri, DocumentsContract.getDocumentId(treeUri))
        } else {
            DocumentsContract.buildDocumentUriUsingTree(treeUri, DocumentsContract.getTreeDocumentId(treeUri))
        }
    }

    /** Eindeutige Kennung eines Ordners, unabhängig davon, über welchen Basisordner er gewählt wurde. */
    fun identity(uri: Uri): String = try {
        uri.authority + ":" + DocumentsContract.getDocumentId(treeRootDocUri(uri))
    } catch (_: Throwable) {
        uri.toString()
    }

    /** Anzeigename einer beliebigen Dokument-Uri. */
    fun displayName(cr: ContentResolver, uri: Uri): String {
        try {
            cr.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst() && !c.isNull(0)) return c.getString(0)
            }
        } catch (_: Throwable) {
        }
        try {
            cr.query(uri, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst() && !c.isNull(0)) return c.getString(0)
            }
        } catch (_: Throwable) {
        }
        return uri.lastPathSegment?.substringAfterLast('/') ?: "?"
    }

    fun fileSize(cr: ContentResolver, uri: Uri): Long {
        try {
            cr.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst() && !c.isNull(0)) return c.getLong(0)
            }
        } catch (_: Throwable) {
        }
        return 0L
    }

    fun mimeType(cr: ContentResolver, uri: Uri): String =
        cr.getType(uri) ?: "application/octet-stream"

    /** Listet die Kinder eines Verzeichnisses innerhalb eines Trees. */
    fun children(cr: ContentResolver, treeUri: Uri, parentDocUri: Uri): List<Node> {
        val result = ArrayList<Node>()
        val parentId = DocumentsContract.getDocumentId(parentDocUri)
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentId)
        val cursor = cr.query(childrenUri, PROJECTION, null, null, null)
            ?: throw IllegalStateException("No answer from storage provider")
        cursor.use { c ->
            while (c.moveToNext()) {
                val docId = c.getString(0) ?: continue
                val name = if (c.isNull(1)) docId.substringAfterLast('/') else c.getString(1)
                val mime = if (c.isNull(2)) "" else c.getString(2)
                val size = if (c.isNull(3)) 0L else c.getLong(3)
                val isDir = mime == DocumentsContract.Document.MIME_TYPE_DIR
                result.add(
                    Node(
                        uri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId),
                        name = name,
                        mimeType = if (mime.isEmpty()) "application/octet-stream" else mime,
                        size = size,
                        isDir = isDir
                    )
                )
            }
        }
        return result
    }

    /** Nur die direkten Unterordner eines Verzeichnisses, alphabetisch sortiert. */
    fun childDirs(cr: ContentResolver, treeUri: Uri, parentDocUri: Uri): List<Node> =
        children(cr, treeUri, parentDocUri)
            .filter { it.isDir }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })

    fun createDir(cr: ContentResolver, parentDocUri: Uri, name: String): Uri? =
        DocumentsContract.createDocument(cr, parentDocUri, DocumentsContract.Document.MIME_TYPE_DIR, name)

    fun createFile(cr: ContentResolver, parentDocUri: Uri, mime: String, name: String): Uri? =
        DocumentsContract.createDocument(cr, parentDocUri, mime, name)

    /** "Bericht.pdf" -> "Bericht (1).pdf" */
    fun uniqueName(existing: Set<String>, name: String): String {
        if (name !in existing) return name
        val dot = name.lastIndexOf('.')
        val base = if (dot > 0) name.substring(0, dot) else name
        val ext = if (dot > 0) name.substring(dot) else ""
        var i = 1
        while (true) {
            val candidate = "$base ($i)$ext"
            if (candidate !in existing) return candidate
            i++
        }
    }

    private fun treeKey(uri: Uri): String? = try {
        if (DocumentsContract.isTreeUri(uri)) uri.authority + "|" + DocumentsContract.getTreeDocumentId(uri) else null
    } catch (_: Throwable) {
        null
    }

    /**
     * Gibt dauerhaft gespeicherte Ordner-/Dateirechte zurück, die keine der noch ausgewählten
     * Quellen oder Ziele mehr braucht.
     * @return Anzahl der zurückgegebenen Rechte
     */
    fun releaseUnusedPermissions(context: Context, stillUsed: Collection<Uri>): Int {
        val cr = context.contentResolver
        val keepTrees = stillUsed.mapNotNull { treeKey(it) }.toSet()
        val keepDocs = stillUsed.map { it.toString() }.toSet()
        var released = 0
        for (p in cr.persistedUriPermissions) {
            val u = p.uri
            val key = treeKey(u)
            val used = if (key != null) key in keepTrees else u.toString() in keepDocs
            if (used) continue
            var flags = 0
            if (p.isReadPermission) flags = flags or Intent.FLAG_GRANT_READ_URI_PERMISSION
            if (p.isWritePermission) flags = flags or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            try {
                cr.releasePersistableUriPermission(u, flags)
                released++
            } catch (_: Throwable) {
            }
        }
        return released
    }
}
