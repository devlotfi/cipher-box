package com.github.devlotfi.cipherbox.gateway.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.github.devlotfi.cipherbox.gateway.data.settings.SettingsEntity
import com.github.devlotfi.cipherbox.gateway.providers.LocalSqlCipherDb
import com.github.devlotfi.cipherbox.gateway.screens.dashboard.DashboardScreen
import com.github.devlotfi.cipherbox.shared.composables.LoadingView
import com.github.devlotfi.cipherbox.shared.global.AppQueryCache
import com.github.devlotfi.cipherbox.shared.utils.RoomFlowData
import com.github.devlotfi.composequery.QueryClient
import com.github.devlotfi.composevstore.DataStore
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

sealed interface AuthenticatedNavigationKeys {
  @Serializable
  data object Dashboard : NavKey
}

data class LocalAuthenticatedNavigationData(
  val backStack: NavBackStack<NavKey>,
  val settingsEntity: SettingsEntity
)

val LocalAuthenticatedNavigation =
  compositionLocalOf<LocalAuthenticatedNavigationData> { error("Not init") }

class AuthenticatedNavigationViewModel : ViewModel() {
  val dataStore = DataStore()
  val queryClient = QueryClient(viewModelScope, AppQueryCache.queryCache)
}

@Composable
fun AuthenticatedNavigation(
  modifier: Modifier = Modifier,
  viewModel: AuthenticatedNavigationViewModel = viewModel()
) {
  val localSqlCipherDb = LocalSqlCipherDb.current
  val sqlCipherDB = requireNotNull(localSqlCipherDb.sqlCipherDbManager.db)
  val backStack = rememberNavBackStack(AuthenticatedNavigationKeys.Dashboard)

  val settingsFlow by viewModel.dataStore.rememberValueInDataStore("SETTINGS_FLOW") {
    sqlCipherDB.settingsDao().observe()
      .map { RoomFlowData(loading = false, data = it) }
  }
  val settingsFlowData by settingsFlow.collectAsStateWithLifecycle(
    initialValue = RoomFlowData(
      loading = true
    )
  )
  val settingsEntity = settingsFlowData.data

  if (settingsEntity == null) {
    LoadingView(
      modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
    )
    return
  }

  CompositionLocalProvider(
    LocalAuthenticatedNavigation provides LocalAuthenticatedNavigationData(
      backStack = backStack,
      settingsEntity = settingsEntity
    )
  ) {
    NavDisplay(
      backStack = backStack,
      onBack = {
        backStack.removeLastOrNull()
      },
      entryDecorators = listOf(
        rememberSaveableStateHolderNavEntryDecorator(),
        rememberViewModelStoreNavEntryDecorator()
      ),
      entryProvider = entryProvider {
        entry<AuthenticatedNavigationKeys.Dashboard> {
          DashboardScreen()
        }
      },
      transitionSpec = {
        slideInHorizontally(
          initialOffsetX = { it }
        ) togetherWith slideOutHorizontally(
          targetOffsetX = { -it }
        )
      },
      popTransitionSpec = {
        slideInHorizontally(
          initialOffsetX = { -it }
        ) togetherWith slideOutHorizontally(
          targetOffsetX = { it }
        )
      },
      predictivePopTransitionSpec = {
        slideInHorizontally(
          initialOffsetX = { -it }
        ) togetherWith slideOutHorizontally(
          targetOffsetX = { it }
        )
      }
    )
  }
}