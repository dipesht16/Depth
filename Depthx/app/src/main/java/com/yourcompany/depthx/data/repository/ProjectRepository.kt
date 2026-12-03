package com.yourcompany.depthx.data.repository

import android.content.Context
import com.yourcompany.depthx.data.model.WallpaperProject
import com.yourcompany.depthx.data.service.FileManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import java.io.File
import java.util.UUID

/**
 * JSON-backed CRUD repository for WallpaperProject objects stored in app filesDir.
 */
class ProjectRepository(private val context: Context) {

    private val mutex = Mutex()
    private val json = WallpaperProject.projectJson
    private val storageFile: File
        get() = File(context.filesDir, "projects.json")

    private fun readProjectsLocked(): MutableList<WallpaperProject> {
        val file = storageFile
        if (!file.exists()) return mutableListOf()
        return try {
            val raw = file.readText()
            if (raw.isBlank()) mutableListOf()
            else json.decodeFromString<List<WallpaperProject>>(raw).toMutableList()
        } catch (_: Exception) {
            mutableListOf()
        }
    }

    private fun writeProjectsLocked(projects: List<WallpaperProject>) {
        val tmp = File(context.filesDir, "projects.json.tmp")
        tmp.writeText(json.encodeToString(projects))
        tmp.renameTo(storageFile)
    }

    suspend fun getAllProjects(): List<WallpaperProject> = withContext(Dispatchers.IO) {
        mutex.withLock {
            readProjectsLocked().sortedByDescending { it.modifiedAtMillis }
        }
    }

    suspend fun saveProject(project: WallpaperProject) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val list = readProjectsLocked()
            val idx = list.indexOfFirst { it.id == project.id }
            if (idx >= 0) {
                list[idx] = project
            } else {
                list.add(project)
            }
            writeProjectsLocked(list)
        }
    }

    suspend fun setActive(id: String) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val list = readProjectsLocked().map { p ->
                p.copy(isActive = p.id == id)
            }
            writeProjectsLocked(list)
        }
    }

    suspend fun duplicateProject(project: WallpaperProject) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val newOriginal = copyFile(project.originalImagePath, "original")
        val newForeground = copyFile(project.foregroundImagePath, "foreground")
        val newThumb = copyFile(project.thumbnailPath, "thumb")

        val copy = project.copy(
            id = UUID.randomUUID().toString(),
            name = "${project.name} Copy",
            createdAtMillis = now,
            modifiedAtMillis = now,
            isActive = false,
            thumbnailPath = newThumb,
            originalImagePath = newOriginal,
            foregroundImagePath = newForeground
        )
        saveProject(copy)
    }

    suspend fun deleteProject(id: String) = withContext(Dispatchers.IO) {
        var toDelete: WallpaperProject? = null
        mutex.withLock {
            val list = readProjectsLocked()
            val idx = list.indexOfFirst { it.id == id }
            if (idx >= 0) {
                toDelete = list.removeAt(idx)
                writeProjectsLocked(list)
            }
        }
        toDelete?.let { project ->
            FileManager.deleteImage(project.thumbnailPath)
            FileManager.deleteImage(project.originalImagePath)
            FileManager.deleteImage(project.foregroundImagePath)
        }
    }

    suspend fun getProject(id: String): WallpaperProject? = withContext(Dispatchers.IO) {
        mutex.withLock {
            readProjectsLocked().firstOrNull { it.id == id }
        }
    }

    suspend fun getActiveProject(): WallpaperProject? = withContext(Dispatchers.IO) {
        mutex.withLock {
            readProjectsLocked().firstOrNull { it.isActive }
        }
    }

    private fun copyFile(sourcePath: String?, prefix: String): String? {
        if (sourcePath.isNullOrEmpty()) return null
        return try {
            val sourceFile = File(sourcePath)
            if (!sourceFile.exists()) return null
            val wallpapersDir = FileManager.getAppDirectory(context)
            val timestamp = System.currentTimeMillis()
            val uid = UUID.randomUUID().toString().take(8)
            val ext = sourceFile.extension.lowercase().let {
                if (it.isNotEmpty()) ".$it" else if (prefix == "original") ".jpg" else ".png"
            }
            val destFile = File(wallpapersDir, "${prefix}_${timestamp}_$uid$ext")
            sourceFile.copyTo(destFile, overwrite = true)
            destFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }
}
