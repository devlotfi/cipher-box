package com.github.devlotfi.cipherbox.client.data.receivedpacket

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow


@Dao
interface ReceivedPacketDao {
  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insert(receivedPacketEntity: ReceivedPacketEntity)

  @Update
  suspend fun update(receivedPacketEntity: ReceivedPacketEntity)

  @Delete
  suspend fun delete(receivedPacketEntity: ReceivedPacketEntity)

  @Query("SELECT * FROM ReceivedPacketEntity WHERE id = :id")
  suspend fun getById(id: Int): ReceivedPacketEntity?

  @Query("SELECT * FROM ReceivedPacketEntity ORDER BY id")
  suspend fun getAll(): List<ReceivedPacketEntity>

  @Query("SELECT * FROM ReceivedPacketEntity ORDER BY id")
  fun observeAll(): Flow<List<ReceivedPacketEntity>>
}