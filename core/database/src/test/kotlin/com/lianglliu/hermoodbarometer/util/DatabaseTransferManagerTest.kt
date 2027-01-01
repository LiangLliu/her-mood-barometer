package com.lianglliu.hermoodbarometer.util

import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.Test
import kotlin.test.assertFailsWith
import net.lingala.zip4j.ZipFile

class DatabaseTransferManagerTest {

    @Test
    fun validateZipEntries_acceptsValidArchive() {
        val tempDir = Files.createTempDirectory("db-transfer-valid").toFile()
        try {
            val zipPath = File(tempDir, "backup.zip")
            ZipOutputStream(zipPath.outputStream()).use { zos ->
                zos.putNextEntry(ZipEntry("mood_database"))
                zos.write(byteArrayOf(1, 2, 3))
                zos.closeEntry()
            }
            val targetDir = File(tempDir, "db").apply { mkdirs() }
            validateZipEntries(ZipFile(zipPath), targetDir)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun validateZipEntries_rejectsPathTraversalEntry() {
        val tempDir = Files.createTempDirectory("db-transfer-slip").toFile()
        try {
            val zipPath = File(tempDir, "evil.zip")
            ZipOutputStream(zipPath.outputStream()).use { zos ->
                zos.putNextEntry(ZipEntry("../escape.txt"))
                zos.write(byteArrayOf(1, 2, 3))
                zos.closeEntry()
            }
            val targetDir = File(tempDir, "db").apply { mkdirs() }
            assertFailsWith<SecurityException> {
                validateZipEntries(ZipFile(zipPath), targetDir)
            }
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
