package cl.gallardo.luminapro.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Proyecto::class, Cliente::class, Usuario::class], version = 2)
abstract class AppDb : RoomDatabase() {
    abstract fun proyectoDao(): ProyectoDao
    abstract fun clienteDao(): ClienteDao
    abstract fun usuarioDao(): UsuarioDao

    companion object {
        val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE Proyecto ADD COLUMN remoteId TEXT")
                db.execSQL("ALTER TABLE Cliente ADD COLUMN remoteId TEXT")
            }
        }

        fun build(context: Context) = Room.databaseBuilder(
            context.applicationContext, AppDb::class.java, "lumina.db"
        )
            .addMigrations(MIGRATION_1_2)
            .fallbackToDestructiveMigrationOnDowngrade()
            .build()
    }
}
