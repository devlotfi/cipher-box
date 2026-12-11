package com.github.devlotfi.cipherbox.client.data.message

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insert(messageEntity: MessageEntity)

  @Update
  suspend fun update(messageEntity: MessageEntity)

  @Delete
  suspend fun delete(messageEntity: MessageEntity)

  @Query("SELECT * FROM MessageEntity WHERE id = :id")
  suspend fun getById(id: Int): MessageEntity?

  @Query("SELECT * FROM MessageEntity WHERE messageId = :messageId")
  suspend fun getByMessageId(messageId: String): MessageEntity?

  @Query("SELECT * FROM MessageEntity WHERE requestId = :requestId")
  suspend fun getByRequestId(requestId: String): MessageEntity?

  @Query("SELECT * FROM MessageEntity ORDER BY id")
  suspend fun getAll(): List<MessageEntity>

  @Query(
    """
    SELECT * FROM MessageEntity
    WHERE 
        ((fromUserId = :userId1 AND toUserId = :userId2) OR (fromUserId = :userId2 AND toUserId = :userId1))
        AND verified = true
    ORDER BY id DESC
"""
  )
  fun observeConversation(
    userId1: String,
    userId2: String
  ): Flow<List<MessageEntity>>

  @Query(
    """
    SELECT * FROM MessageEntity
    WHERE 
        verified = false
        AND requestId IS NULL
    ORDER BY id DESC
"""
  )
  fun observeUnverifiedMessages(): Flow<List<MessageEntity>>
}