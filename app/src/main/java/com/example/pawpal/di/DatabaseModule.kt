package com.example.pawpal.di

import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.pawpal.data.local.database.PawPalDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

private val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            "CREATE TABLE IF NOT EXISTS tips (" +
                "id INTEGER NOT NULL PRIMARY KEY, " +
                "animal TEXT NOT NULL, " +
                "category TEXT NOT NULL, " +
                "title TEXT NOT NULL, " +
                "text TEXT NOT NULL)"
        )
    }
}

val databaseModule = module {

    single {
        Room.databaseBuilder(
            androidContext(),
            PawPalDatabase::class.java,
            "pawpal.db"
        )
            .addMigrations(MIGRATION_1_2)
            .build()
    }

    single { get<PawPalDatabase>().petDao() }

    single { get<PawPalDatabase>().careTaskDao() }

    single { get<PawPalDatabase>().tipDao() }
}
