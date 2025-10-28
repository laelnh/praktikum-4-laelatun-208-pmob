package com.laelatun.postest4laelatun

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface PendudukDao {
    @Insert
    fun insert(data: Penduduk)

    @Query("DELETE FROM penduduk")
    fun deleteAll()

    @Query("SELECT * FROM penduduk ORDER BY id ASC")
    fun getAllPenduduk(): LiveData<List<Penduduk>>
}
