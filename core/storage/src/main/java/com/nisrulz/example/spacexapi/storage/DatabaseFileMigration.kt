package com.nisrulz.example.spacexapi.storage

import android.content.Context

private val sqliteSidecarSuffixes = listOf("-journal", "-wal", "-shm")

/** Call before opening the database so SQLite can upgrade the moved file in place. */
fun Context.migrateDatabaseFileName(legacyName: String, currentName: String): String {
    val legacyDatabase = getDatabasePath(legacyName)
    val currentDatabase = getDatabasePath(currentName)
    if (currentDatabase.exists() || !legacyDatabase.exists()) return currentName

    // Move the main file last so an interrupted rename resumes before the database is opened.
    for (suffix in sqliteSidecarSuffixes) {
        val legacySidecar = getDatabasePath(legacyName + suffix)
        val currentSidecar = getDatabasePath(currentName + suffix)
        if (legacySidecar.exists()) {
            check(!currentSidecar.exists() && legacySidecar.renameTo(currentSidecar)) {
                "Could not move SQLite sidecar ${legacySidecar.name}"
            }
        }
    }
    check(legacyDatabase.renameTo(currentDatabase)) {
        "Could not rename database $legacyName to $currentName"
    }
    return currentName
}
