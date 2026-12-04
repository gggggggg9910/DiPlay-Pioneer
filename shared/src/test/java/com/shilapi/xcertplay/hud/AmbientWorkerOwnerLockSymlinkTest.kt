package com.shilapi.xcertplay.hud

import java.io.File
import java.io.IOException
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.fail
import org.junit.Assume
import org.junit.Test

class AmbientWorkerOwnerLockSymlinkTest {
    private fun tempDir() = Files.createTempDirectory("ambient-lock-symlink").toFile()

    companion object {
        /** Creating symlinks needs admin rights or Developer Mode on Windows; Linux CI has them. */
        private val symlinksAvailable: Boolean by lazy {
            val dir = Files.createTempDirectory("ambient-lock-symlink-probe").toFile()
            try {
                Files.createSymbolicLink(File(dir, "probe").toPath(), File(dir, "target").toPath())
                true
            } catch (_: IOException) {
                false
            } catch (_: UnsupportedOperationException) {
                false
            } finally { dir.deleteRecursively() }
        }
    }

    private fun assumeSymlinks() = Assume.assumeTrue("this host cannot create symlinks", symlinksAvailable)

    @Test fun aPlantedSymlinkIsRefusedAndItsTargetIsNotCreated() {
        assumeSymlinks()
        val dir = tempDir()
        try {
            val victim = File(dir, "victim")
            val lock = File(dir, "lock")
            Files.createSymbolicLink(lock.toPath(), victim.toPath())
            try {
                AmbientWorkerOwnerLock.tryAcquire(lock)?.close()
                fail("a symlinked lock path must be refused")
            } catch (_: IOException) { }
            assertFalse("the worker created a file through the symlink", victim.exists())
        } finally { dir.deleteRecursively() }
    }

    @Test fun aSymlinkToAnExistingFileIsRefused() {
        assumeSymlinks()
        val dir = tempDir()
        try {
            val victim = File(dir, "victim").apply { writeText("keep") }
            val lock = File(dir, "lock")
            Files.createSymbolicLink(lock.toPath(), victim.toPath())
            try {
                AmbientWorkerOwnerLock.tryAcquire(lock)?.close()
                fail("a symlinked lock path must be refused")
            } catch (_: IOException) { }
            assertEquals("keep", victim.readText())
        } finally { dir.deleteRecursively() }
    }

    @Test fun aRegularFileInsideASymlinkedDirectoryStillLocks() {
        assumeSymlinks()
        val dir = tempDir()
        try {
            val real = File(dir, "real").apply { mkdir() }
            val linked = File(dir, "linked")
            Files.createSymbolicLink(linked.toPath(), real.toPath())
            AmbientWorkerOwnerLock.tryAcquire(File(linked, "lock")).also { assertNotNull(it) }?.close()
        } finally { dir.deleteRecursively() }
    }
}
