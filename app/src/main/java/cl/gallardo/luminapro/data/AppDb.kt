package cl.gallardo.luminapro.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Proyecto::class, Cliente::class, Usuario::class], version = 1)
abstract class AppDb : RoomDatabase() {
    abstract fun proyectoDao(): ProyectoDao
    abstract fun clienteDao(): ClienteDao
    abstract fun usuarioDao(): UsuarioDao

    companion object {
        fun build(context: Context) = Room.databaseBuilder(
            context.applicationContext, AppDb::class.java, "lumina.db"
        ).build()
    }
}