package com.giraso.shaza.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.giraso.shaza.ui.components.ModernDashboard
import com.giraso.shaza.ui.components.TopBar
import org.koin.androidx.compose.koinViewModel
import com.giraso.shaza.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
  navController: NavController,
  viewModel: DashboardViewModel = koinViewModel()
) {
  val state by viewModel.state.collectAsState()
  val colors = MaterialTheme.colorScheme

  Scaffold(
    topBar = { TopBar(subTitle = stringResource(R.string.location_manage)) }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {

      // Welcome Section
      Text(
        stringResource(R.string.dashboard),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 20.dp)
      )

      // Stats Cards Grid
      ModernDashboard(state)

      Spacer(modifier = Modifier.height(32.dp))

      // Quick Actions Section
      Text(
        stringResource(R.string.quick_act),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 16.dp)
      )

      QuickActionItem(
        title = stringResource(R.string.new_cloth),
        description = stringResource(R.string.add_piece_catalogue),
        icon = Icons.Default.Add,
        backgroundColor = colors.primaryContainer.copy(alpha = 0.4f),
        iconColor = colors.primary,
        onClick = { navController.navigate("garments/add") }
      )

      Spacer(modifier = Modifier.height(12.dp))

      QuickActionItem(
        title = stringResource(R.string.new_loc),
        description = stringResource(R.string.add_loc),
        icon = Icons.Default.ShoppingCart,
        backgroundColor = colors.secondaryContainer.copy(alpha = 0.4f),
        iconColor = colors.secondary,
        onClick = { navController.navigate("rentals/add") }
      )

      Spacer(modifier = Modifier.height(12.dp))

      QuickActionItem(
        title = stringResource(R.string.new_client),
        description = stringResource(R.string.add_client),
        icon = Icons.Default.Person,
        backgroundColor = colors.tertiaryContainer.copy(alpha = 0.4f),
        iconColor = colors.tertiary,
        onClick = { navController.navigate("clients/add") }
      )

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
fun QuickActionItem(
  title: String,
  description: String,
  icon: ImageVector,
  backgroundColor: Color,
  iconColor: Color,
  onClick: () -> Unit
) {
  Surface(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.05f))
  ) {
    Row(
      modifier = Modifier
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(56.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(backgroundColor),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconColor,
          modifier = Modifier.size(24.dp)
        )
      }

      Spacer(modifier = Modifier.width(16.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold
        )
        Text(
          text = description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
      }

      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
      )
    }
  }
}
