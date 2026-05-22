package com.giraso.shaza.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp


@Composable
fun ItemRow(
  label: String,
  value: String,
  icon: ImageVector? = null,
  clickable: Boolean = false,
  onClick: ()-> Unit? = {}
) {
  Row(
    modifier = Modifier
      .fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Row(
      modifier = Modifier
        .clickable { onClick() },
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.Top
    ) {
      icon?.let { Icon(
        imageVector = it,
        contentDescription = label,
        modifier = Modifier.size(24.dp),
        tint = MaterialTheme.colorScheme.primary
      )}
      Spacer(Modifier.width(4.dp))
      Column(
        verticalArrangement = Arrangement.Center
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.primary
        )
        Text(
          text = value,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onBackground
        )
      }
    }
    when {
      clickable -> {
        IconButton(onClick = { onClick() }) {
          Icon(
            imageVector = Icons.Rounded.Edit,
            contentDescription = "edit",
            tint = MaterialTheme.colorScheme.primary
          )
        }
      }
    }
  }
}