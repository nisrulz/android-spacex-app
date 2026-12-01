package com.nisrulz.example.spacexapi.storage.roomdb

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

internal val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE LaunchInfoEntity ADD COLUMN position INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE LaunchInfoEntity ADD COLUMN isInLaunchFeed INTEGER NOT NULL DEFAULT 1")
        db.execSQL("UPDATE LaunchInfoEntity SET position = rowid - 1")
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_LaunchInfoEntity_position " +
                "ON LaunchInfoEntity(position)"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS LaunchesRemoteStateEntity (" +
                "id TEXT NOT NULL PRIMARY KEY, " +
                "nextOffset INTEGER NOT NULL, " +
                "endReached INTEGER NOT NULL)"
        )
    }
}

internal val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE LaunchInfoEntity ADD COLUMN extraDataJson TEXT")
    }
}

internal val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS RocketBookmarkEntity (" +
                "id TEXT NOT NULL PRIMARY KEY, " +
                "rocketJson TEXT NOT NULL)"
        )
    }
}
