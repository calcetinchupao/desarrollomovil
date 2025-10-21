package cl.gallardo.luminapro.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProyectoDao {
    @Query("SELECT * FROM Proyecto ORDER BY fecha ASC")
    fun observeAll(): Flow<List<Proyecto>>
    @Insert suspend fun insert(p: Proyecto)
    @Update suspend fun update(p: Proyecto)
    @Delete suspend fun delete(p: Proyecto)
}

@Dao
interface ClienteDao {
    @Query("SELECT * FROM Cliente ORDER BY nombre ASC")
    fun observeAll(): Flow<List<Cliente>>

    @Insert
    suspend fun insert(c: Cliente)

    @Update
    suspend fun update(c: Cliente)

    @Delete
    suspend fun delete(c: Cliente)
}


@Dao
interface UsuarioDao {
    @Query("SELECT * FROM Usuario WHERE id = 1")
    fun observe(): Flow<Usuario?>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(u: Usuario)
}