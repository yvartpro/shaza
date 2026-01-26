package com.giraso.shaza.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.giraso.shaza.ui.screens.dashboard.DashboardState
import com.giraso.shaza.R

@Composable
fun ModernDashboard(state: DashboardState) {
  val colors = MaterialTheme.colorScheme

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // TOP ROW: Primary Business Metrics
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      BentoStatCard(
        title = stringResource(R.string.clothes),
        value = state.totalGarments.toString(),
        icon = Icons.Default.ShoppingCart,
        mainColor = colors.primary,
        modifier = Modifier.weight(1.2f)
      )

      BentoStatCard(
        title = stringResource(R.string.locations),
        value = state.activeRentals.toString(),
        icon = Icons.Default.DateRange,
        mainColor = colors.secondary,
        modifier = Modifier.weight(1f)
      )
    }

    // BOTTOM ROW: Operational Metrics
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      BentoStatCard(
        title = stringResource(R.string.clients),
        value = state.clientsCount.toString(),
        icon = Icons.Default.Person,
        mainColor = colors.tertiary,
        modifier = Modifier.weight(1f)
      )

      val warningColor = if (state.overDueRentals > 0) colors.error else colors.outline
      BentoStatCard(
        title = stringResource(R.string.overdue),
        value = state.overDueRentals.toString(),
        icon = Icons.Default.Warning,
        mainColor = warningColor,
        modifier = Modifier.weight(1.1f)
      )
    }
  }
}

@Composable
fun BentoStatCard(
  title: String,
  value: String,
  icon: ImageVector,
  mainColor: Color,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
//      .height(150.dp)
      .clip(RoundedCornerShape(16.dp))
      .background(
        Brush.radialGradient(
          colors = listOf(mainColor.copy(alpha = 0.15f), Color.Transparent),
          center = Offset.Unspecified,
          radius = 300f
        )
      )
      .background(mainColor.copy(alpha = 0.05f))
      .border(
        width = 1.dp,
        brush = Brush.linearGradient(
          listOf(Color.White.copy(alpha = 0.2f), Color.Transparent)
        ),
        shape = RoundedCornerShape(32.dp)
      )
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(20.dp),
      verticalArrangement = Arrangement.Center
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Icon Circle with Soft Glow
        Box(
          modifier = Modifier
            .size(44.dp)
            .background(mainColor.copy(alpha = 0.12f), CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = mainColor,
            modifier = Modifier.size(22.dp)
          )
        }

        Text(
          text = value,
          style = MaterialTheme.typography.displaySmall.copy(
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-1.5).sp,
            fontSize = 28.sp
          ),
          color = MaterialTheme.colorScheme.onSurface
        )
      }
      Text(
        text = title.uppercase(), // All caps for a structural label feel
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 0.5.sp
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
      )
    }
  }
}

