package com.github.devlotfi.cipherbox.client.providers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.devlotfi.cipherbox.client.data.user.UserEntity
import com.github.devlotfi.cipherbox.shared.utils.RoomFlowData
import kotlinx.coroutines.flow.map

data class GlobalDataProviderData(
  val userEntity: UserEntity?
)

val LocalGlobalData = compositionLocalOf<GlobalDataProviderData>() {
  error("Not init")
}

@Composable
fun GlobalDataProvider(
  content: @Composable () -> Unit,
) {
  val localSqlCipherDb = LocalSqlCipherDb.current
  val sqlCipherDB = requireNotNull(localSqlCipherDb.sqlCipherDbManager.db)

  val userFlow = remember(sqlCipherDB) {
    sqlCipherDB.userDao().observe()
      .map { RoomFlowData(loading = false, data = it) }
  }
  val userFlowData by userFlow.collectAsStateWithLifecycle(
    initialValue = RoomFlowData(
      loading = true
    )
  )

  val userEntity = userFlowData.data
  return CompositionLocalProvider(
    LocalGlobalData provides GlobalDataProviderData(
      userEntity = userEntity
    )
  ) {
    content()
  }
}