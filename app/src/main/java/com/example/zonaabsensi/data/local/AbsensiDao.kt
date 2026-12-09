package com.example.zonaabsensi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AbsensiDao {
    @Query("SELECT * FROM absensi WHERE nim = :nim ORDER BY waktu DESC")
    fun observeByNim(nim: String): Flow<List<AbsensiEntity>>

    @Query("SELECT * FROM absensi WHERE id = :id")
    fun observeById(id: Long): Flow<AbsensiEntity?>

    @Query("SELECT * FROM absensi WHERE id = :id")
    suspend fun getById(id: Long): AbsensiEntity?

    @Query(
        """
        SELECT * FROM absensi
        WHERE nim = :nim AND checkOutWaktu IS NULL
        ORDER BY waktu DESC
        LIMIT 1
        """
    )
    fun observeActiveSession(nim: String): Flow<AbsensiEntity?>

    @Query(
        """
        SELECT * FROM absensi
        WHERE nim = :nim AND checkOutWaktu IS NULL
        ORDER BY waktu DESC
        LIMIT 1
        """
    )
    suspend fun getActiveSession(nim: String): AbsensiEntity?

    @Query(
        """
        SELECT COUNT(*) FROM absensi
        WHERE nim = :nim
          AND mataKuliah = :mataKuliah
          AND waktu >= :startOfDay
          AND waktu < :endOfDay
        """
    )
    suspend fun countForCourseOnDay(
        nim: String,
        mataKuliah: String,
        startOfDay: Long,
        endOfDay: Long
    ): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AbsensiEntity): Long

    @Update
    suspend fun update(entity: AbsensiEntity)
}
