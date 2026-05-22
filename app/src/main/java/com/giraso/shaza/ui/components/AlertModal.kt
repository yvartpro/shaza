package com.giraso.shaza.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

@Composable
fun AlertModal(
  title: String? = null,
  confirmText: String = "OK",
  info: String? = null,
  cancelText: String? = null,
  onConfirm: () -> Unit,
  loading: Boolean = false,
  onCancel: () -> Unit = {},
  onDismiss: () -> Unit,
  content: @Composable () -> Unit
) {
  val colors = MaterialTheme.colorScheme

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      title?.let {
        Column {
          Text(text = it, fontWeight = FontWeight.Bold, fontSize = 16.sp)
          Text(text = info ?: "", fontSize = 14.sp, color = colors.error, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        }
      }
    },
    text = { content() },
    confirmButton = { GirasoPrimaryButton(text = confirmText, loading = loading) { onConfirm() } },
    dismissButton = {
      cancelText?.let { TextButton(onClick = onCancel) { Text(it) }
      }
    }
  )
}