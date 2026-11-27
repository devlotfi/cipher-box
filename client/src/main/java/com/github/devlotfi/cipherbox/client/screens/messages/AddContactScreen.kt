package com.github.devlotfi.cipherbox.client.screens.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.devlotfi.cipherbox.client.LocalNavigation
import com.github.devlotfi.cipherbox.client.data.contact.ContactColors
import com.github.devlotfi.cipherbox.client.data.contact.ContactEntity
import com.github.devlotfi.cipherbox.client.data.user.UserEntity
import com.github.devlotfi.cipherbox.client.providers.LocalSqlCipherDb
import com.github.devlotfi.cipherbox.shared.composables.ValidatedOutlinedTextField
import com.github.devlotfi.cipherbox.shared.global.AppQueryCache
import com.github.devlotfi.cipherbox.shared.global.JsonInstances
import com.github.devlotfi.cipherbox.shared.global.KanyonFormDefinition
import com.github.devlotfi.cipherbox.shared.provider.LocalSnackbar
import com.github.devlotfi.composequery.QueryClient
import com.github.devlotfi.composequery.rememberMutation
import com.github.devlotfi.composevstore.DataStore
import com.github.devlotfi.kanyon.schema.FieldSchema
import com.github.devlotfi.kanyon.validateHandler
import kotlinx.coroutines.launch

@Composable
fun ContactColorItem(
  modifier: Modifier = Modifier,
  color: ContactColors,
  selected: Boolean = false,
  onClick: () -> Unit = {}
) {
  Box(
    modifier = modifier
      .size(50.dp)
      .clip(RoundedCornerShape(20.dp))
      .background(color.color)
      .clickable(
        onClick = {
          onClick()
        }
      ),
    contentAlignment = Alignment.Center
  ) {
    if (selected) {
      Icon(
        imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.check_circle,
        contentDescription = null,
        tint = Color(0xE6FFFFFF)
      )
    }
  }
}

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
  val localNavigation = LocalNavigation.current
  val localSnackbar = LocalSnackbar.current
  val localSqlCipherDb = LocalSqlCipherDb.current

  var form by viewModel.dataStore.rememberValueInDataStore("ADD_CONTACT_FORM") {
    AddContactForm()
  }

  val addContactMutation = viewModel.queryClient.rememberMutation {
    mutateKey = listOf("ADD_CONTACT")
    mutateFn { params: Unit ->
      val publicCredentials =
        JsonInstances.jsonInstance.decodeFromString<UserEntity.PublicCredentials>(form.publicCredentials.value)
      val contactEntity = ContactEntity(
        username = form.username.value,
        color = form.color.value,
        onionAddress = publicCredentials.onionAddress,
        mqttTopic = publicCredentials.mqttTopic,
        inboundSignaturePublicKey = publicCredentials.signaturePublicKey,
        outboundEncryptionPublicKey = publicCredentials.encryptionPublicKey,
        outboundSequencedEncryptionPublicKey = TODO(),
        currentInboundSequencedEncryptionKeyPair = TODO(),
        nextInboundSequencedEncryptionKeyPair = TODO()
      )
    }
    onSuccess {
      println("Success")
      viewModel.viewModelScope.launch { localSnackbar.snackbarHostState.showSnackbar("Action success") }
    }
    onError {
      it.printStackTrace()
      viewModel.viewModelScope.launch { localSnackbar.snackbarHostState.showSnackbar("An error occured") }
    }
  }

  Scaffold(
    modifier = modifier,
    topBar = {
      TopAppBar(
        modifier = Modifier.clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)),
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surfaceContainer,
          titleContentColor = MaterialTheme.colorScheme.onBackground,
        ),
        title = {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            IconButton(
              modifier = Modifier.size(50.dp),
              onClick = {
                localNavigation.backStack.removeLastOrNull()
              }
            ) {
              Icon(
                imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.arrow_back,
                contentDescription = null,
                modifier = Modifier.size(35.dp),
              )
            }

            Text(
              "Add contact",
              fontSize = 25.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      )
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .padding(innerPadding)
        .padding(bottom = 5.dp)
        .verticalScroll(scrollState)
    ) {
      Row(
        modifier = Modifier
          .padding(vertical = 50.dp)
          .fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
      ) {
        Box(
          modifier = Modifier
            .size(100.dp)
            .clip(CircleShape)
            .background(form.color.value.color),
          contentAlignment = Alignment.Center
        ) {
          Text(
            form.username.value.firstOrNull().let {
              it?.toString() ?: "?"
            }.uppercase(LocalLocale.current.platformLocale),
            fontSize = 50.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xB3FFFFFF)
          )
        }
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