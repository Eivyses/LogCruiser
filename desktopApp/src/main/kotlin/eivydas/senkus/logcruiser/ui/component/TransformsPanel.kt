package eivydas.senkus.logcruiser.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eivydas.senkus.logcruiser.model.TransformDef

@Composable
fun TransformsPanel(
    transforms: List<TransformDef>,
    onAddTransform: (String, String) -> Unit,
    onToggleTransform: (String) -> Unit,
    onDeleteTransform: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
  var from by rememberSaveable { mutableStateOf("") }
  var to by rememberSaveable { mutableStateOf("") }

  fun addTransform() {
    val trimmedFrom = from.trim()
    if (trimmedFrom.isNotEmpty()) {
      onAddTransform(trimmedFrom, to)
      from = ""
      to = ""
    }
  }

  Column(
      modifier = modifier.fillMaxSize().padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      OutlinedTextField(
          value = from,
          onValueChange = { from = it },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true,
          label = { Text("Replace") },
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
      )
      OutlinedTextField(
          value = to,
          onValueChange = { to = it },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true,
          label = { Text("With") },
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
          keyboardActions = KeyboardActions(onDone = { addTransform() }),
      )
      Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = ::addTransform, enabled = from.isNotBlank()) {
          Icon(Icons.Filled.Add, contentDescription = "Add transform")
        }
      }
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth().weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      items(items = transforms, key = { it.id }) { transform ->
        TransformRow(
            transform = transform,
            onToggle = { onToggleTransform(transform.id) },
            onDelete = { onDeleteTransform(transform.id) },
        )
      }
    }
  }
}

@Composable
private fun TransformRow(
    transform: TransformDef,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
) {
  Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
        text = "\"${transform.from}\" -> \"${transform.to}\"",
        modifier = Modifier.weight(1f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
    IconButton(onClick = onToggle) {
      Icon(
          imageVector =
              if (transform.enabled) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
          contentDescription = if (transform.enabled) "Disable transform" else "Enable transform",
          tint =
              if (transform.enabled) {
                MaterialTheme.colorScheme.onSurface
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
      )
    }
    IconButton(onClick = onDelete) {
      Icon(Icons.Filled.Close, contentDescription = "Delete transform")
    }
  }
}
