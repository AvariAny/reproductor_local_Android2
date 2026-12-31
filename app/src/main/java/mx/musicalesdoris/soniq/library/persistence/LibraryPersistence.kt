package mx.musicalesdoris.soniq.library.persistence

import android.content.Context
import androidx.room.Room
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase

internal object LibraryPersistence {
    fun open(context: Context): SoniqDatabase =
        Room.databaseBuilder(context.applicationContext, SoniqDatabase::class.java, "soniq.db")
            .addMigrations(
                LibraryMigration.MIGRATION_1_2, LibraryMigration.MIGRATION_2_3,
                LibraryMigration.MIGRATION_3_4, LibraryMigration.MIGRATION_4_5,
                LibraryMigration.MIGRATION_5_6, LibraryMigration.MIGRATION_6_7,
                LibraryMigration.MIGRATION_7_8
            ).build()
}
