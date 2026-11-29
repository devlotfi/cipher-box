package com.github.devlotfi.cipherbox.client.screens.messages

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.devlotfi.cipherbox.client.composables.ContactAvatar
import com.github.devlotfi.cipherbox.client.composables.ContactColorItem
import com.github.devlotfi.cipherbox.client.data.contact.ContactColors
import com.github.devlotfi.cipherbox.client.data.contact.ContactEntity
import com.github.devlotfi.cipherbox.client.data.user.UserEntity
import com.github.devlotfi.cipherbox.client.navigation.LocalAuthenticatedNavigation
import com.github.devlotfi.cipherbox.client.providers.LocalSqlCipherDb
import com.github.devlotfi.cipherbox.client.services.ClientForegroundService
import com.github.devlotfi.cipherbox.shared.composables.TopBarWithStatus
import com.github.devlotfi.cipherbox.shared.composables.ValidatedOutlinedTextField
import com.github.devlotfi.cipherbox.shared.global.AppQueryCache
import com.github.devlotfi.cipherbox.shared.global.JsonInstances
import com.github.devlotfi.cipherbox.shared.global.KanyonFormDefinition
import com.github.devlotfi.cipherbox.shared.icons.outlined.arrow_back
import com.github.devlotfi.cipherbox.shared.provider.LocalSnackbar
import com.github.devlotfi.composequery.QueryClient
import com.github.devlotfi.composequery.rememberMutation
import com.github.devlotfi.composevstore.DataStore
import com.github.devlotfi.kanyon.schema.FieldSchema
import com.github.devlotfi.kanyon.validateHandler
import kotlinx.coroutines.launch
import org.example.contact.SequencedEncryptionKeyPair
import org.example.contact.SequencedEncryptionPublicKey
import org.example.utils.MLKEMUtils

class AddContactScreenViewModel : ViewModel() {
  val dataStore = DataStore()
  val queryClient = QueryClient(viewModelScope, AppQueryCache.queryCache)
}

class AddContactForm() : KanyonFormDefinition() {
  init {
    validateOnChange = false
    validateOnBlur = true
  }

  val color by formField(ContactColors.BLUE)
  val username by textField("") {
    FieldSchema().string().notBlank().build()
  }
  val publicCredentials by textField("") {
    FieldSchema().string().notBlank().validateHandler({
      try {
        JsonInstances.jsonInstance.decodeFromString<UserEntity.PublicCredentials>(it)
        return@validateHandler true
      } catch (e: Exception) {
        return@validateHandler false
      }
    }, "Invalid Credentials").build()
  }
}

@Composable
fun AddContactScreen(
  modifier: Modifier = Modifier,
  viewModel: AddContactScreenViewModel = viewModel()
) {
  val scrollState = rememberScrollState()
  val colorsScrollState = rememberScrollState()
  val localAuthenticatedNavigation = LocalAuthenticatedNavigation.current
  val localSnackbar = LocalSnackbar.current
  val localSqlCipherDb = LocalSqlCipherDb.current
  val sqlCipherDb = requireNotNull(localSqlCipherDb.sqlCipherDbManager.db)

  var form by viewModel.dataStore.rememberValueInDataStore("ADD_CONTACT_FORM") {
    AddContactForm()
  }

  val addContactMutation = viewModel.queryClient.rememberMutation {
    mutateKey = listOf("ADD_CONTACT")
    mutateFn { params: Unit ->
      val publicCredentials =
        JsonInstances.jsonInstance.decodeFromString<UserEntity.PublicCredentials>(form.publicCredentials.value)
      val nextKeyPair = MLKEMUtils.generateKeyPair()
      val contactEntity = ContactEntity(
        id = publicCredentials.id,
        username = form.username.value,
        color = form.color.value,
        onionAddress = publicCredentials.onionAddress,
        mqttTopic = publicCredentials.mqttTopic,
        inboundSignaturePublicKey = publicCredentials.signaturePublicKey,
        outboundEncryptionPublicKey = publicCredentials.encryptionPublicKey,
        outboundSequencedEncryptionPublicKey = SequencedEncryptionPublicKey(
          sequence = 0,
          key = publicCredentials.encryptionPublicKey
        ),
        currentInboundSequencedEncryptionKeyPair = SequencedEncryptionKeyPair(
          sequence = 0,
          publicKey = localAuthenticatedNavigation.userEntity.encryptionPublicKey,
          privateKey = localAuthenticatedNavigation.userEntity.encryptionPrivateKey
        ),
        nextInboundSequencedEncryptionKeyPair = SequencedEncryptionKeyPair(
          sequence = 1,
          publicKey = nextKeyPair.publicKey,
          privateKey = nextKeyPair.privateKey
        ),
      )
      sqlCipherDb.contactDao().insert(contactEntity)
    }
    onSuccess {
      println("Success")
      localAuthenticatedNavigation.backStack.removeLastOrNull()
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
            "Add contact",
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
      Row(
        modifier = Modifier
          .padding(vertical = 50.dp)
          .fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
      ) {
        ContactAvatar(
          username = form.username.value,
          size = 100.dp,
          fontSize = 50.sp,
          backgroundColor = form.color.value.color
        )
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(colorsScrollState)
          .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        ContactColors.entries.forEach {
          ContactColorItem(
            color = it,
            selected = form.color.value == it,
            onClick = { form.color.value = it }
          )
        }
      }

      Column(
        modifier = Modifier.padding(10.dp)
      ) {
        ValidatedOutlinedTextField(
          textFormFieldData = form.username,
          shape = RoundedCornerShape(15.dp),
          modifier = Modifier
            .fillMaxWidth(),
          lineLimits = TextFieldLineLimits.SingleLine,
          label = { Text("Username") },
        )

        ValidatedOutlinedTextField(
          textFormFieldData = form.publicCredentials,
          shape = RoundedCornerShape(15.dp),
          modifier = Modifier
            .fillMaxWidth(),
          lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 5, maxHeightInLines = 5),
          label = { Text("Public Credentials") },
        )

        Button(
          shape = RoundedCornerShape(15.dp),
          enabled = true,
          modifier = Modifier.fillMaxWidth(),
          onClick = { if (form.validate()) addContactMutation.mutate(Unit) },
        ) {
          Text("Add", modifier = Modifier.padding(7.dp))
        }
      }
    }
  }
}