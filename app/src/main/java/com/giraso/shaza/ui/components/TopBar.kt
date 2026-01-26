package com.giraso.shaza.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.giraso.shaza.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
  subTitle: String = "",
  actions: @Composable () ->Unit = {}
) {
  val colors = MaterialTheme.colorScheme
  TopAppBar(
    title = {
      Column {
        Text(
          stringResource(R.string.app_name),
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
          color = colors.primary
        )
        Text(
          text = subTitle,
          style = MaterialTheme.typography.labelMedium,
          color = colors.onSurface.copy(alpha = 0.6f)
        )
      }
    },
    actions = { actions() },
    colors = TopAppBarDefaults.largeTopAppBarColors(
      containerColor = colors.background,
      scrolledContainerColor = colors.surfaceColorAtElevation(3.dp)
    )
  )
}