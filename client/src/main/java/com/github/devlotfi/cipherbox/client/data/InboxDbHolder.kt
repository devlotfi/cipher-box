package com.github.devlotfi.cipherbox.client.data

import com.github.devlotfi.cipherbox.shared.utils.DbManager

object InboxDbHolder {
  val inboxDbManager = DbManager(
    databaseClass = InboxDb::class,
    databaseName = "inbox-app.db"
  )
}