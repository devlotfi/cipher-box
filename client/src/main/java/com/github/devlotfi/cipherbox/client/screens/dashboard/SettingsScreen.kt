package com.github.devlotfi.cipherbox.client.screens.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.devlotfi.cipherbox.client.R
import com.github.devlotfi.cipherbox.client.providers.LocalSqlCipherDb
import com.github.devlotfi.cipherbox.shared.composables.CamouflageSelector
import com.github.devlotfi.cipherbox.shared.composables.LoadingView
import com.github.devlotfi.cipherbox.shared.composables.SectionTitle
import com.github.devlotfi.cipherbox.shared.composables.ValidatedOutlinedSecureTextField
import com.github.devlotfi.cipherbox.shared.composables.ValidatedOutlinedTextField
import com.github.devlotfi.cipherbox.shared.global.AppQueryCache
import com.github.devlotfi.cipherbox.shared.global.JsonInstances
import com.github.devlotfi.cipherbox.shared.global.KanyonFormDefinition
import com.github.devlotfi.cipherbox.shared.provider.LocalSnackbar
import com.github.devlotfi.cipherbox.shared.utils.RoomFlowData
import com.github.devlotfi.composequery.QueryClient
import com.github.devlotfi.composequery.rememberMutation
import com.github.devlotfi.composevstore.DataStore
import com.github.devlotfi.kanyon.schema.FieldSchema
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class SettingsScreenViewModel : ViewModel() {
  val dataStore = DataStore()
  val queryClient = QueryClient(viewModelScope, AppQueryCache.queryCache)
}

class GatewayAddressesForm(
  onionAddress: String?,
  mqttTopic: String?,
) : KanyonFormDefinition() {
  init {
    validateOnChange = false
    validateOnBlur = true
  }

  val onionAddress by textField(onionAddress ?: "") {
    FieldSchema().string().url().notBlank().build()
  }

  val mqttTopic by textField(mqttTopic ?: "") {
    FieldSchema().string().notBlank().build()
  }
}

class ShareCredentialsForm(rawCredentialsJson: String) : KanyonFormDefinition() {
  init {
    validateOnChange = false
    validateOnBlur = true
  }

  val rawCredentialsJson by textField(rawCredentialsJson)
}

@Composable
fun SettingsScreen(
  modifier: Modifier = Modifier,
  viewModel: SettingsScreenViewModel = viewModel()
) {
  val scrollState = rememberScrollState()
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val localSqlCipherDb = LocalSqlCipherDb.current
  val sqlCipherDB = requireNotNull(localSqlCipherDb.sqlCipherDbManager.db)
  val localSnackbar = LocalSnackbar.current

  val userFlow = remember {
    sqlCipherDB.userDao().observe()
      .map { RoomFlowData(loading = false, data = it) }
  }
  val userFlowData by userFlow.collectAsStateWithLifecycle(
    initialValue = RoomFlowData(
      loading = true
    )
  )

  var addressesForm by viewModel.dataStore.rememberValueInDataStore("SETTINGS_FORM") {
    GatewayAddressesForm(
      mqttTopic = userFlowData.data?.mqttTopic,
      onionAddress = userFlowData.data?.onionAddress
    )
  }

  var shareCredentialsForm by viewModel.dataStore.rememberValueInDataStore("SHARE_CREDENTIALS_FORM") {
    ShareCredentialsForm(
      rawCredentialsJson = userFlowData.data?.let {
        JsonInstances.jsonInstance.encodeToString(it.toPublicCredentials())
      } ?: ""
    )
  }

  val saveSettingsMutation = viewModel.queryClient.rememberMutation {
    mutateKey = listOf("SAVE_SETTINGS")
    mutateFn { params: Unit ->
      val data = userFlowData.data ?: return@mutateFn
      val userEntity = data.copy(
        mqttTopic = addressesForm.mqttTopic.value,
        onionAddress = addressesForm.onionAddress.value
      )
      println(userEntity)
      sqlCipherDB.userDao().save(userEntity)
    }
    onSuccess {
      println("Success")
      scope.launch { localSnackbar.snackbarHostState.showSnackbar("Action success") }
    }
    onError {
      it.printStackTrace()
      scope.launch { localSnackbar.snackbarHostState.showSnackbar("An error occured") }
    }
  }

  LaunchedEffect(userFlowData.data) {
    userFlowData.data?.let {
      addressesForm.onionAddress.value = it.onionAddress ?: ""
      addressesForm.mqttTopic.value = it.mqttTopic ?: ""
    }
  }

  LaunchedEffect(userFlowData.data) {
    userFlowData.data?.let {
      shareCredentialsForm.rawCredentialsJson.value = userFlowData.data?.let {
        JsonInstances.jsonInstance.encodeToString(it.toPublicCredentials())
      } ?: ""
    }
  }

  if (userFlowData.loading) {
    LoadingView()
    return
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(scrollState)
      .padding(top = 20.dp, bottom = 50.dp)
  ) {
    Column(
      modifier = modifier
        .padding(horizontal = 10.dp)
        .padding(bottom = 20.dp)
    ) {
      SectionTitle(
        text = "Gateway Addresses",
        imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.public
      )

      ValidatedOutlinedSecureTextField(
        textFormFieldData = addressesForm.mqttTopic,
        enableCopyButton = true,
        shape = RoundedCornerShape(15.dp),
        modifier = Modifier
          .fillMaxWidth(),
        label = { Text("MQTT Topic") },
      )

      ValidatedOutlinedSecureTextField(
        textFormFieldData = addressesForm.onionAddress,
        enableCopyButton = true,
        shape = RoundedCornerShape(15.dp),
        modifier = Modifier
          .fillMaxWidth(),
        label = { Text("Onion Address") },
      )

      Button(
        shape = RoundedCornerShape(15.dp),
        enabled = !saveSettingsMutation.loading,
        modifier = Modifier.fillMaxWidth(),
        onClick = { if (addressesForm.validate()) saveSettingsMutation.mutate(Unit) },
      ) {
        Text("Save", modifier = Modifier.padding(7.dp))
      }

      Spacer(modifier = Modifier.height(20.dp))

      SectionTitle(
        text = "Share Credentials",
        imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.share
      )

      if (userFlowData.data?.isMissingGatewayAddresses() ?: true) Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.error
        )
      ) {
        Row(
          modifier = Modifier.padding(15.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.info,
            contentDescription = null,
            modifier = Modifier.size(30.dp)
          )
          Text("Some settings are missing")
        }
      } else {
        ValidatedOutlinedTextField(
          textFormFieldData = shareCredentialsForm.rawCredentialsJson,
          enableCopyButton = true,
          readOnly = true,
          shape = RoundedCornerShape(15.dp),
          modifier = Modifier
            .fillMaxWidth(),
          lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 5, maxHeightInLines = 5),
          label = { Text("Public Credentials") },
        )
      }
    }

    Column() {
      SectionTitle(
        text = "Camouflage Settings",
        imageVector = com.github.devlotfi.cipherbox.shared.icons.outlined.widgets,
        modifier = Modifier
          .padding(horizontal = 10.dp)
          .padding(top = 20.dp)
      )

      CamouflageSelector(
        modifier = Modifier
          .padding(horizontal = 10.dp)
          .padding(top = 20.dp),
        defaultIcon = R.drawable.cipher_box_logo,
        defaultSplashTheme = R.style.Theme_CipherBox_Splash_Default,
        dataStore = viewModel.dataStore,
        queryClient = viewModel.queryClient,
        coroutineScope = viewModel.viewModelScope
      )
    }
  }
}