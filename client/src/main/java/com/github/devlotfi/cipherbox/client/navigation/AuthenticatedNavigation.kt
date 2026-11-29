package com.github.devlotfi.cipherbox.client.navigation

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
import com.github.devlotfi.cipherbox.client.data.contact.ContactEntity
import com.github.devlotfi.cipherbox.client.data.user.UserEntity
import com.github.devlotfi.cipherbox.client.providers.LocalSqlCipherDb
import com.github.devlotfi.cipherbox.client.screens.dashboard.DashboardScreen
import com.github.devlotfi.cipherbox.client.screens.messages.AddContactScreen
import com.github.devlotfi.cipherbox.client.screens.messages.ContactChatScreen
import com.github.devlotfi.cipherbox.client.screens.messages.ContactOptionsScreen
import com.github.devlotfi.cipherbox.client.screens.messages.EditContactScreen
import com.github.devlotfi.cipherbox.client.screens.messages.MessagesAppScreen
import com.github.devlotfi.cipherbox.client.services.InboxProcessor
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

  @Serializable
  data object MessagesApp : NavKey

  @Serializable
  data object AddContact : NavKey

  @Serializable
  data class EditContact(val contactEntity: ContactEntity) : NavKey

  @Serializable
  data class ContactOptions(val contactEntity: ContactEntity) : NavKey

  @Serializable
  data class ContactChat(val contactEntity: ContactEntity) : NavKey
}

data class LocalAuthenticatedNavigationData(
  val backStack: NavBackStack<NavKey>,
  val userEntity: UserEntity,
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

  val userFlow by viewModel.dataStore.rememberValueInDataStore("USER_FLOW") {
    sqlCipherDB.userDao().observe()
      .map { RoomFlowData(loading = false, data = it) }
  }
  val userFlowData by userFlow.collectAsStateWithLifecycle(
    initialValue = RoomFlowData(
      loading = true
    )
  )
  val userEntity = userFlowData.data

  if (userEntity == null) {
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
      userEntity = userEntity
    )
  ) {
    InboxProcessor()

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

        entry<AuthenticatedNavigationKeys.MessagesApp> {
          MessagesAppScreen()
        }

        entry<AuthenticatedNavigationKeys.AddContact> {
          AddContactScreen()
        }

        entry<AuthenticatedNavigationKeys.EditContact> {
          EditContactScreen(
            contactEntity = it.contactEntity
          )
        }

        entry<AuthenticatedNavigationKeys.ContactOptions> {
          ContactOptionsScreen(
            contactEntity = it.contactEntity
          )
        }

        entry<AuthenticatedNavigationKeys.ContactChat> {
          ContactChatScreen(
            contactEntity = it.contactEntity
          )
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