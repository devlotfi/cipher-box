package com.github.devlotfi.cipherbox.shared.utils

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun Long.toFormattedDateTime(): String {
  val formatter = DateTimeFormatter.ofPattern(
    "dd/MM/yyyy HH:mm",
    Locale.getDefault()
  )

  return Instant.ofEpochMilli(this)
    .atZone(ZoneId.systemDefault())
    .format(formatter)
}