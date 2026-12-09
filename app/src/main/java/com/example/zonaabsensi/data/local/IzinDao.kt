package com.example.zonaabsensi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface IzinDao {
    @Query("SELECT * FROM izin WHERE nim = :nim ORDER BY tanggalMillis DESC, dibuatPada DESC")
    fun observeByNim(nim: String): Flow<List<IzinEntity>>

    @Query("SELECT * FROM izin WHERE id = :id")
    fun observeById(id: Long): Flow<IzinEntity?>

    @Query("SELECT * FROM izin WHERE id = :id")
    suspend fun getById(id: Long): IzinEntity?

    @Query(
        """
        SELECT COUNT(*) FROM izin
        WHERE nim = :nim
          AND mataKuliah = :mataKuliah
          AND tanggalMillis >= :startOfDay
          AND tanggalMillis < :endOfDay
        """
    )
    suspend fun countForCourseOnDay(
        nim: String,
        mataKuliah: String,
        startOfDay: Long,
        endOfDay: Long
    ): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: IzinEntity): Long

    @Update
    suspend fun update(entity: IzinEntity)
}
