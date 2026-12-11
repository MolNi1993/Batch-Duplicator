package app.multicopy

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract

/**
 * Führt das eigentliche Kopieren aus: mehrere Quellen (Ordner und/oder Dateien)
 * werden nacheinander in jedes ausgewählte Zielverzeichnis kopiert.
 */
class CopyEngine(
    context: Context,
    private val onProgress: (CopyState.() -> CopyState) -> Unit
) {

    private val cr: ContentResolver = context.contentResolver

    sealed class Entry {
        abstract val name: String

        data class FileEntry(
            override val name: String,
            val uri: Uri,
            val mime: String,
            val size: Long
        ) : Entry()

        data class DirEntry(
            override val name: String,
            val children: MutableList<Entry> = mutableListOf()
        ) : Entry()
    }

    class Plan(
        val entries: List<Entry>,
        val fileCount: Int,
        val totalBytes: Long
    )

    class Result(
        val copiedFiles: Int,
        val processedFiles: Int,
        val copiedBytes: Long,
        val skipped: Int,
        val errors: Int,
        val cancelled: Boolean
    )

    // ---------------------------------------------------------------- Analyse

    private var scanned = 0
    private var lastScanUpdate = 0L

    fun scan(sources: List<SourceItem>): Plan {
        val entries = ArrayList<Entry>()
        scanned = 0

        for (s in sources) {
            if (CopyBus.cancelRequested) break
            if (s.isTree) {
                val rootDoc = Saf.treeRootDocUri(s.uri)
                val name = runCatching { Saf.displayName(cr, rootDoc) }.getOrDefault(s.displayName)
                val dir = Entry.DirEntry(name)
                DebugLog.line("Scanning folder: $name")
                scanDir(s.uri, rootDoc, dir)
                entries.add(dir)
            } else {
                val size = Saf.fileSize(cr, s.uri)
                entries.add(Entry.FileEntry(s.displayName, s.uri, Saf.mimeType(cr, s.uri), size))
                noteScanned()
            }
        }

        var files = 0
        var bytes = 0L
        fun count(e: Entry) {
            when (e) {
                is Entry.FileEntry -> {
                    files++; bytes += e.size
                }
                is Entry.DirEntry -> e.children.forEach { count(it) }
            }
        }
        entries.forEach { count(it) }
        onProgress { copy(scannedFiles = files) }

        DebugLog.line("Scan finished: $files file(s), ${Formats.bytes(bytes)}")
        return Plan(entries, files, bytes)
    }

    private fun noteScanned() {
        scanned++
        val now = System.currentTimeMillis()
        if (now - lastScanUpdate >= 200L) {
            lastScanUpdate = now
            val n = scanned
            onProgress { copy(scannedFiles = n) }
        }
    }

    private fun scanDir(treeUri: Uri, dirDocUri: Uri, into: Entry.DirEntry) {
        if (CopyBus.cancelRequested) return
        val kids = try {
            Saf.children(cr, treeUri, dirDocUri)
        } catch (t: Throwable) {
            DebugLog.error("Folder could not be read: ${into.name}", t)
            return
        }
        for (k in kids) {
            if (CopyBus.cancelRequested) return
            if (k.isDir) {
                val sub = Entry.DirEntry(k.name)
                into.children.add(sub)
                scanDir(treeUri, k.uri, sub)
            } else {
                into.children.add(Entry.FileEntry(k.name, k.uri, k.mimeType, k.size))
                noteScanned()
            }
        }
    }

    // ---------------------------------------------------------------- Kopieren

    /** name -> Eintrag je Zielverzeichnis; vermeidet eine Abfrage pro Datei. */
    private val dirCache = HashMap<String, HashMap<String, Saf.Node>>()

    private fun dirIndex(treeUri: Uri, dirUri: Uri): HashMap<String, Saf.Node> =
        dirCache.getOrPut(dirUri.toString()) {
            val m = HashMap<String, Saf.Node>()
            try {
                Saf.children(cr, treeUri, dirUri).forEach { m[it.name] = it }
            } catch (t: Throwable) {
                DebugLog.error("Destination folder could not be read", t)
            }
            m
        }

    private fun noteCreated(
        index: HashMap<String, Saf.Node>, name: String, uri: Uri, mime: String, isDir: Boolean
    ) {
        index[name] = Saf.Node(uri, name, mime, 0L, isDir)
    }

    private var copiedFiles = 0
    private var processedFiles = 0
    private var progressBytes = 0L
    private var copiedBytes = 0L
    private var skipped = 0
    private var errors = 0
    private var lastUiUpdate = 0L

    fun run(
        plan: Plan,
        destinations: List<DestItem>,
        createSubfolder: Boolean,
        policy: ConflictPolicy
    ): Result {
        copiedFiles = 0; processedFiles = 0; progressBytes = 0L; copiedBytes = 0L
        skipped = 0; errors = 0
        dirCache.clear()

        for ((index, dest) in destinations.withIndex()) {
            if (CopyBus.cancelRequested) break
            DebugLog.section("Destination ${index + 1}/${destinations.size}: ${dest.displayName}")
            val destRoot = dest.docUri
            onProgress { copy(currentDest = dest.displayName) }

            for (entry in plan.entries) {
                if (CopyBus.cancelRequested) break
                try {
                    when (entry) {
                        is Entry.FileEntry -> copyFile(dest.treeUri, destRoot, entry, policy)
                        is Entry.DirEntry ->
                            if (createSubfolder) {
                                val target = ensureDir(dest.treeUri, destRoot, entry.name)
                                if (target != null) copyDirContents(dest.treeUri, target, entry, policy)
                                else failTree(entry)
                            } else {
                                copyDirContents(dest.treeUri, destRoot, entry, policy)
                            }
                    }
                } catch (t: Throwable) {
                    errors++
                    DebugLog.error("Item '${entry.name}' could not be copied", t)
                }
            }
        }
        pushProgress(true)
        return Result(copiedFiles, processedFiles, copiedBytes, skipped, errors, CopyBus.cancelRequested)
    }

    /** Ein Ordner konnte nicht angelegt werden: seine Dateien zählen als verarbeitet (fehlgeschlagen). */
    private fun failTree(dir: Entry.DirEntry) {
        fun walk(e: Entry) {
            when (e) {
                is Entry.FileEntry -> {
                    errors++; processedFiles++; progressBytes += e.size
                }
                is Entry.DirEntry -> e.children.forEach { walk(it) }
            }
        }
        DebugLog.error("Folder could not be created, skipping its content: ${dir.name}")
        walk(dir)
        pushProgress(true)
    }

    private fun copyDirContents(
        treeUri: Uri,
        destDirUri: Uri,
        dir: Entry.DirEntry,
        policy: ConflictPolicy
    ) {
        for (child in dir.children) {
            if (CopyBus.cancelRequested) return
            try {
                when (child) {
                    is Entry.FileEntry -> copyFile(treeUri, destDirUri, child, policy)
                    is Entry.DirEntry -> {
                        val sub = ensureDir(treeUri, destDirUri, child.name)
                        if (sub != null) copyDirContents(treeUri, sub, child, policy)
                        else failTree(child)
                    }
                }
            } catch (t: Throwable) {
                errors++
                DebugLog.error("Error at '${child.name}'", t)
            }
        }
    }

    private fun ensureDir(treeUri: Uri, parentDocUri: Uri, name: String): Uri? {
        val index = dirIndex(treeUri, parentDocUri)
        val existing = index[name]
        if (existing != null && existing.isDir) {
            DebugLog.line("Folder exists: $name")
            return existing.uri
        }
        var targetName = name
        if (existing != null) {
            targetName = Saf.uniqueName(index.keys, name)
            DebugLog.line("Name taken by a file, using: $name -> $targetName")
        }
        val created = try {
            Saf.createDir(cr, parentDocUri, targetName)
        } catch (t: Throwable) {
            DebugLog.error("Creating folder failed: $targetName", t)
            null
        }
        if (created != null) {
            noteCreated(index, targetName, created, DocumentsContract.Document.MIME_TYPE_DIR, true)
            DebugLog.line("Folder created: $targetName")
        } else {
            DebugLog.line("Folder FAILED: $targetName")
        }
        return created
    }

    private fun copyFile(
        treeUri: Uri,
        destDirUri: Uri,
        file: Entry.FileEntry,
        policy: ConflictPolicy
    ) {
        onProgress { copy(currentFile = file.name) }

        val index = dirIndex(treeUri, destDirUri)
        val existing = index[file.name]

        var targetUri: Uri?
        var targetName = file.name

        if (existing != null) {
            when (policy) {
                ConflictPolicy.SKIP -> {
                    skipped++
                    processedFiles++
                    progressBytes += file.size
                    DebugLog.line("skipped (already exists): ${file.name}")
                    pushProgress(force = true)
                    return
                }
                ConflictPolicy.OVERWRITE -> {
                    targetUri = existing.uri
                    DebugLog.line("overwriting: ${file.name}")
                }
                ConflictPolicy.RENAME -> {
                    targetName = Saf.uniqueName(index.keys, file.name)
                    targetUri = Saf.createFile(cr, destDirUri, file.mime, targetName)
                    DebugLog.line("renamed to: $targetName")
                }
            }
        } else {
            targetUri = Saf.createFile(cr, destDirUri, file.mime, targetName)
        }
        targetUri?.let { noteCreated(index, targetName, it, file.mime, false) }

        val target: Uri? = targetUri
        if (target == null) {
            errors++
            processedFiles++
            progressBytes += file.size
            DebugLog.error("Destination file could not be created: $targetName")
            pushProgress(true)
            return
        }

        val started = System.currentTimeMillis()
        var written = 0L
        try {
            cr.openInputStream(file.uri).use { input ->
                if (input == null) throw IllegalStateException("Source not readable")
                val mode = if (existing != null && policy == ConflictPolicy.OVERWRITE) "wt" else "w"
                cr.openOutputStream(target, mode).use { output ->
                    if (output == null) throw IllegalStateException("Destination not writable")
                    val buffer = ByteArray(256 * 1024)
                    while (true) {
                        if (CopyBus.cancelRequested) throw InterruptedException("Cancelled")
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        written += read
                        copiedBytes += read
                        progressBytes += read
                        pushProgress(false)
                    }
                    output.flush()
                }
            }
            copiedFiles++
            processedFiles++
            val ms = System.currentTimeMillis() - started
            DebugLog.line("copied: $targetName  (${Formats.bytes(written)}, $ms ms)")
        } catch (ie: InterruptedException) {
            DebugLog.line("Cancelled during: $targetName – removing incomplete file")
            runCatching { DocumentsContract.deleteDocument(cr, target) }
            index.remove(targetName)
            progressBytes -= written
            copiedBytes -= written
            pushProgress(true)
            return
        } catch (t: Throwable) {
            errors++
            processedFiles++
            DebugLog.error("Copy failed: $targetName", t)
        }
        // Größenabweichung ausgleichen, damit der Fortschritt nicht driftet.
        if (written != file.size) progressBytes += (file.size - written)
        pushProgress(true)
    }

    private fun pushProgress(force: Boolean) {
        val now = System.currentTimeMillis()
        if (!force && now - lastUiUpdate < 120L) return
        lastUiUpdate = now
        val pb = progressBytes
        val cb = copiedBytes
        val pf = processedFiles
        val cf = copiedFiles
        val er = errors
        val sk = skipped
        onProgress {
            copy(
                bytesDone = pb.coerceIn(0L, if (bytesTotal > 0L) bytesTotal else Long.MAX_VALUE),
                copiedBytes = cb,
                filesDone = pf,
                copiedFiles = cf,
                errors = er,
                skipped = sk
            )
        }
    }
}
