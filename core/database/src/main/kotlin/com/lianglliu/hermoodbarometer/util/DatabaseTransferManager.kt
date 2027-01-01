package com.lianglliu.hermoodbarometer.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.sqlite.db.SupportSQLiteOpenHelper
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import java.io.File
import java.io.IOException
import java.nio.file.Files
import kotlin.system.exitProcess
import net.lingala.zip4j.ZipFile
import timber.log.Timber

class DatabaseTransferManager
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val databaseOpenHelper: SupportSQLiteOpenHelper,
) {

    fun export(backupFileUri: Uri) {
        val dbFiles = dbFiles()
        val backupZipFile = dbFiles.backupZipFile
        try {
            backupZipFile.delete()
            checkpoint()

            val filesToZip =
                buildList {
                    add(dbFiles.dbFile)
                    dbFiles.walFile.takeIf { it.exists() }?.let(::add)
                    dbFiles.shmFile.takeIf { it.exists() }?.let(::add)
                }
            ZipFile(backupZipFile).addFiles(filesToZip)

            val outputStream =
                context.contentResolver.openOutputStream(backupFileUri)
                    ?: throw IOException("Unable to open output stream for backup URI")
            outputStream.use { Files.copy(backupZipFile.toPath(), it) }
        } catch (e: IOException) {
            Timber.e(e, "Failed to export the database.")
        } finally {
            backupZipFile.delete()
        }
    }

    fun import(backupFileUri: Uri, restart: Boolean = true) {
        val dbFiles = dbFiles()
        val backupZipFile = dbFiles.backupZipFile
        var importSucceeded = false
        try {
            backupZipFile.delete()

            val inputStream =
                context.contentResolver.openInputStream(backupFileUri)
                    ?: throw IOException("Unable to open input stream for backup URI")
            inputStream.use { Files.copy(it, backupZipFile.toPath()) }

            val targetDir =
                dbFiles.dbFile.parentFile
                    ?: throw IOException("Database directory is unavailable")
            val zipFile = ZipFile(backupZipFile)
            validateZipEntries(zipFile, targetDir)

            dbFiles.dbFile.delete()
            dbFiles.walFile.delete()
            dbFiles.shmFile.delete()

            zipFile.extractAll(targetDir.absolutePath)
            checkpoint()
            importSucceeded = true
        } catch (e: Exception) {
            Timber.e(e, "Failed to import the database.")
        } finally {
            backupZipFile.delete()
        }

        if (restart && importSucceeded) {
            val intent =
                context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
            if (intent != null) {
                context.startActivity(intent)
                exitProcess(0)
            }
        }
    }

    private fun checkpoint() {
        val db = databaseOpenHelper.writableDatabase
        db.query("PRAGMA wal_checkpoint(FULL);").use { it.moveToFirst() }
        db.query("PRAGMA wal_checkpoint(TRUNCATE);").use { it.moveToFirst() }
    }

    private fun dbFiles(): DbFiles {
        val dbPath =
            databaseOpenHelper.readableDatabase.path
                ?: throw IOException("Database path is unavailable")
        return DbFiles(
            dbFile = File(dbPath),
            walFile = File("$dbPath-wal"),
            shmFile = File("$dbPath-shm"),
            backupZipFile = File("$dbPath.zip"),
        )
    }
}

internal fun validateZipEntries(zipFile: ZipFile, targetDir: File) {
    val targetCanonicalPath = targetDir.canonicalPath + File.separator
    for (header in zipFile.fileHeaders) {
        val resolvedCanonicalPath = File(targetDir, header.fileName).canonicalPath
        if (!resolvedCanonicalPath.startsWith(targetCanonicalPath)) {
            throw SecurityException("Invalid zip entry path: ${header.fileName}")
        }
    }
}

data class DbFiles(
    val dbFile: File,
    val walFile: File,
    val shmFile: File,
    val backupZipFile: File,
)
