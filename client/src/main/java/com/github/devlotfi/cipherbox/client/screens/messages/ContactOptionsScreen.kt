package com.github.devlotfi.cipherbox.client.screens.messages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.devlotfi.cipherbox.client.composables.ContactAvatar
import com.github.devlotfi.cipherbox.client.data.contact.ContactEntity
import com.github.devlotfi.cipherbox.client.navigation.AuthenticatedNavigationKeys
import com.github.devlotfi.cipherbox.client.navigation.LocalAuthenticatedNavigation
import com.github.devlotfi.cipherbox.client.providers.LocalSqlCipherDb
import com.github.devlotfi.cipherbox.client.services.ClientForegroundService
import com.github.devlotfi.cipherbox.shared.composables.TopBarWithStatus
import com.github.devlotfi.cipherbox.shared.global.AppQueryCache
import com.github.devlotfi.cipherbox.shared.icons.outlined.arrow_back
import com.github.devlotfi.cipherbox.shared.provider.LocalSnackbar
import com.github.devlotfi.cipherbox.shared.utils.itemShape
import com.github.devlotfi.composequery.QueryClient
import com.github.devlotfi.composequery.rememberMutation
import com.github.devlotfi.composevstore.DataStore
import kotlinx.coroutines.launch

class ContactOptionsScreenViewModel : ViewModel() {
  val dataStore = DataStore()
  val queryClient = QueryClient(viewModelScope, AppQueryCache.queryCache)
}

@Composable
fun ContactOptionsScreen(
  modifier: Modifier = Modifier,
  viewModel: ContactOptionsScreenViewModel = viewModel(),
  contactEntity: ContactEntity
) {
  val scrollState = rememberScrollState()
  val localAuthenticatedNavigation = LocalAuthenticatedNavigation.current
  val localSnackbar = LocalSnackbar.current
  val localSqlCipherDb = LocalSqlCipherDb.current
  val sqlCipherDb = requireNotNull(localSqlCipherDb.sqlCipherDbManager.db)

  val deleteContactMutation = viewModel.queryClient.rememberMutation {
    mutateKey = listOf("DELETE_CONTACT")
    mutateFn { params: Unit ->
      sqlCipherDb.contactDao().delete(contactEntity)
    }
    onSuccess {
      println("Success")
      localAuthenticatedNavigation.backStack.clear()
      localAuthenticatedNavigation.backStack.add(AuthenticatedNavigationKeys.Dashboard)
      localAuthenticatedNavigation.backStack.add(AuthenticatedNavigationKeys.MessagesApp)
    }
    onError {
      it.printStackTrace()
      viewModel.viewModelScope.launch { localSnackbar.snackbarHostState.showSnackbar("An error occured") }
    }
  }

  Scaffold(
    modifier = modifier,
    topBar = {
      TopBarWithStatus(
        healthyStatus = ClientForegroundService.isForegroundServiceActive && ClientForegroundService.isUsbConnected,
        navigationIcon = {
          IconButton(
            onClick = {
              localAuthenticatedNavigation.backStack.removeLastOrNull()
            }
          ) {
            Icon(
              imageVector = arrow_back,
              contentDescription = null,
            )
          }
        },
        title = {
          Text(
            "Contact Options",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
          )
        },
      )
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .padding(innerPadding)
        .verticalScroll(scrollState)
        .padding(bottom = 50.dp)
    ) {
      Column(
        modifier = Modifier
          .padding(vertical = 60.dp)
          .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        ContactAvatar(
          username = contactEntity.username,
          size = 100.dp,
          fontSize = 50.sp,
          backgroundColor = contactEntity.color.color
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
          contactEntity.username,
          fontSize = 30.sp,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center
        )
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
      ) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainer,
          shape = itemShape(0, 2),
          onClick = {
            localAuthenticatedNavigation.backStack.add(
              AuthenticatedNavigationKeys.EditContact(contactEntity)
            )
          }
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Icon(
              imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.edit,
              contentDescription = null
            )
            Text("Edit")
          }
        }

        Surface(
          color = MaterialTheme.colorScheme.surfaceContainer,
          shape = itemShape(1, 2),
          enabled = !deleteContactMutation.loading,
          onClick = { deleteContactMutation.mutate(Unit) }
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Icon(
              imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.delete,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error
            )
            Text("Delete", color = MaterialTheme.colorScheme.error)
          }
        }
      }
    }
  }
}