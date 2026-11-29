package com.github.devlotfi.cipherbox.client.data

import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.github.devlotfi.cipherbox.client.data.receivedpacket.ReceivedPacketDao
import com.github.devlotfi.cipherbox.client.data.receivedpacket.ReceivedPacketEntity

@Database(
  version = 1,
  exportSchema = false,
  entities = [
    ReceivedPacketEntity::class,
  ],
)
@ColumnTypeConverters(InboxDbConverters::class)
abstract class InboxDb : RoomDatabase() {
  abstract fun receivedPacketDao(): ReceivedPacketDao
}