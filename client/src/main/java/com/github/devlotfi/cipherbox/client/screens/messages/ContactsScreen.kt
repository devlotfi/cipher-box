package com.github.devlotfi.cipherbox.client.screens.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.devlotfi.cipherbox.client.data.contact.ContactEntity
import com.github.devlotfi.cipherbox.client.providers.LocalSqlCipherDb
import com.github.devlotfi.cipherbox.shared.composables.EmptyView
import com.github.devlotfi.cipherbox.shared.composables.LoadingView
import com.github.devlotfi.cipherbox.shared.utils.RoomFlowData
import com.github.devlotfi.cipherbox.shared.utils.toFormattedDateTime
import kotlinx.coroutines.flow.map

@Composable
fun ContactItem(
  modifier: Modifier = Modifier,
  contactEntity: ContactEntity,
  onClick: (ContactEntity) -> Unit = {}
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp)),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.background
    ),
    onClick = { onClick(contactEntity) }
  ) {
    Row(
      modifier = Modifier
        .padding(horizontal = 15.dp, vertical = 15.dp),
      horizontalArrangement = Arrangement.spacedBy(20.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(50.dp)
          .clip(CircleShape)
          .background(Color(0xFF4DBFDC)),
        contentAlignment = Alignment.Center
      ) {
        Text(
          contactEntity.username.firstOrNull().let {
            it?.toString() ?: "?"
          },
          fontSize = 30.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xB3FFFFFF)
        )
      }

      Column() {
        Text(contactEntity.username, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        contactEntity.latestMessageTimestamp.let {
          if (it != null) {
            Text(
              "Last message: ${it.toFormattedDateTime()}",
              fontSize = 15.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
          }
        }
      }
    }
  }
}

@Composable
fun ContactsScreen(
  modifier: Modifier = Modifier
) {
  val localSqlCipherDb = LocalSqlCipherDb.current
  val sqlCipherDB = requireNotNull(localSqlCipherDb.sqlCipherDbManager.db)

  val contactsFlow = remember {
    sqlCipherDB.contactDao().observeAll()
      .map { RoomFlowData(loading = false, data = it) }
  }
  val contactsFlowData by contactsFlow.collectAsStateWithLifecycle(
    initialValue = RoomFlowData(
      loading = true
    )
  )

  if (contactsFlowData.loading) {
    LoadingView()
    return
  }

  if (contactsFlowData.data?.isEmpty() ?: false) {
    EmptyView()
    return
  }

  val contacts = requireNotNull(contactsFlowData.data)
  LazyColumn(
    modifier = modifier
      .fillMaxSize()
  ) {
    items(
      items = contacts,
      key = { contact -> contact.id }
    ) { contact ->
      ContactItem(
        contactEntity = contact
      )
    }
  }
}