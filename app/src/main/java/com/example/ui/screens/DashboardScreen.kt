package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AppThemeMode
import com.example.ui.DashboardUiState
import com.example.ui.FlipStatistics
import com.example.ui.components.CoinColorDot
import com.example.ui.theme.CrimsonCoronaColor
import com.example.ui.theme.DarkMoonColor
import com.example.ui.theme.JadeLotusColor
import com.example.ui.theme.KoiGoldColor
import com.example.ui.theme.LightMoonColor
import com.example.ui.theme.OrangeSunColor
import com.example.ui.theme.ShadowedMoonColor
import com.example.ui.theme.YellowSunColor
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
  uiState: DashboardUiState,
  themeMode: AppThemeMode,
  onClearAllStats: () -> Unit,
  onNavigateToFlip: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showClearConfirm by remember { mutableStateOf(false) }

  if (showClearConfirm) {
    AlertDialog(
      onDismissRequest = { showClearConfirm = false },
      title = { Text(stringResource(R.string.clear_history_dialog_title)) },
      text = { Text(stringResource(R.string.clear_history_dialog_body)) },
      confirmButton = {
        TextButton(
          onClick = {
            showClearConfirm = false
            onClearAllStats()
          },
          modifier = Modifier.testTag("confirm_clear_history_btn"),
        ) {
          Text(
            text = stringResource(R.string.confirm_clear),
            color = MaterialTheme.colorScheme.error,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearConfirm = false }) {
          Text(stringResource(R.string.cancel))
        }
      },
    )
  }

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier =
      modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .statusBarsPadding(),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 840.dp)
          .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
      Text(
        text = stringResource(R.string.dashboard_title),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
      if (uiState.totalRecordCount > 0) {
        TextButton(
          onClick = { showClearConfirm = true },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_history_btn"),
        ) {
          Icon(
            painter = painterResource(R.drawable.ic_delete_sweep),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.clear_history),
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    }

    if (uiState.totalRecordCount == 0) {
      EmptyDashboardView(
        onNavigateToFlip = onNavigateToFlip,
        modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 520.dp),
      )
    } else {
      Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier =
          Modifier.fillMaxSize()
            .widthIn(max = 840.dp)
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
      ) {
        SideTotalsSummarySection(stats = uiState.stats, themeMode = themeMode)
        OutcomeSplitCard(stats = uiState.stats, themeMode = themeMode)
        BestStreaksCard(stats = uiState.stats, themeMode = themeMode)
      }
    }
  }
}

@Composable
private fun EmptyDashboardView(
  onNavigateToFlip: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    modifier = modifier.padding(32.dp),
  ) {
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.primaryContainer,
      modifier = Modifier.size(88.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          painter = painterResource(R.drawable.ic_insights),
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.size(42.dp),
        )
      }
    }
    Spacer(modifier = Modifier.height(20.dp))
    Text(
      text = stringResource(R.string.empty_stats_title),
      style = MaterialTheme.typography.titleLarge,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = stringResource(R.string.empty_stats_subtitle),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(24.dp))
    Button(
      onClick = onNavigateToFlip,
      modifier = Modifier.minimumInteractiveComponentSize().testTag("empty_go_to_flip_btn"),
    ) {
      Icon(painter = painterResource(R.drawable.ic_toll), contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(8.dp))
      Text(stringResource(R.string.go_to_flip))
    }
  }
}

@Composable
private fun SideTotalsSummarySection(
  stats: FlipStatistics,
  themeMode: AppThemeMode,
) {
  val sideALabel =
    when (themeMode) {
      AppThemeMode.DAY -> stringResource(R.string.yellow_sun_label)
      AppThemeMode.KOI_POND -> stringResource(R.string.jade_lotus_label)
      AppThemeMode.BLOOD_ECLIPSE -> stringResource(R.string.crimson_corona_label)
      AppThemeMode.NIGHT -> stringResource(R.string.light_side_label)
    }
  val sideBLabel =
    when (themeMode) {
      AppThemeMode.DAY -> stringResource(R.string.orange_sun_label)
      AppThemeMode.KOI_POND -> stringResource(R.string.koi_gold_label)
      AppThemeMode.BLOOD_ECLIPSE -> stringResource(R.string.shadowed_moon_label)
      AppThemeMode.NIGHT -> stringResource(R.string.dark_side_label)
    }
  val sideAColor =
    when (themeMode) {
      AppThemeMode.DAY -> YellowSunColor
      AppThemeMode.KOI_POND -> JadeLotusColor
      AppThemeMode.BLOOD_ECLIPSE -> CrimsonCoronaColor
      AppThemeMode.NIGHT -> LightMoonColor
    }
  val sideBColor =
    when (themeMode) {
      AppThemeMode.DAY -> OrangeSunColor
      AppThemeMode.KOI_POND -> KoiGoldColor
      AppThemeMode.BLOOD_ECLIPSE -> ShadowedMoonColor
      AppThemeMode.NIGHT -> DarkMoonColor
    }
  val panelBorder = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)

  Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
      border = panelBorder,
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
      ) {
        Column {
          Text(
            text = stringResource(R.string.total_coins_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "${stats.totalSessions} recorded tosses",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Text(
          text = stats.totalCoinsFlipped.toString(),
          style = MaterialTheme.typography.displaySmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
      SideTotalCard(
        sideLabel = sideALabel,
        count = stats.totalSideA,
        percent = stats.sideAPercent,
        circleColor = sideAColor,
        modifier = Modifier.weight(1f).testTag("stats_light_side_card"),
      )
      SideTotalCard(
        sideLabel = sideBLabel,
        count = stats.totalSideB,
        percent = stats.sideBPercent,
        circleColor = sideBColor,
        modifier = Modifier.weight(1f).testTag("stats_dark_side_card"),
      )
    }
  }
}

@Composable
private fun SideTotalCard(
  sideLabel: String,
  count: Int,
  percent: Float,
  circleColor: Color,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CoinColorDot(
          color = circleColor,
          borderColor = MaterialTheme.colorScheme.outlineVariant,
          size = 14.dp,
        )
        Text(
          text = sideLabel,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = count.toString(),
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "${percent.roundToInt()}% of flips",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun OutcomeSplitCard(
  stats: FlipStatistics,
  themeMode: AppThemeMode,
) {
  val sideAChartColor =
    when (themeMode) {
      AppThemeMode.DAY -> YellowSunColor
      AppThemeMode.KOI_POND -> JadeLotusColor
      AppThemeMode.BLOOD_ECLIPSE -> CrimsonCoronaColor
      AppThemeMode.NIGHT -> Color(0xFF94A3B8)
    }
  val sideBChartColor =
    when (themeMode) {
      AppThemeMode.DAY -> OrangeSunColor
      AppThemeMode.KOI_POND -> KoiGoldColor
      AppThemeMode.BLOOD_ECLIPSE -> ShadowedMoonColor
      AppThemeMode.NIGHT -> DarkMoonColor
    }
  val sideADotColor =
    when (themeMode) {
      AppThemeMode.DAY -> YellowSunColor
      AppThemeMode.KOI_POND -> JadeLotusColor
      AppThemeMode.BLOOD_ECLIPSE -> CrimsonCoronaColor
      AppThemeMode.NIGHT -> LightMoonColor
    }
  val sideBDotColor =
    when (themeMode) {
      AppThemeMode.DAY -> OrangeSunColor
      AppThemeMode.KOI_POND -> KoiGoldColor
      AppThemeMode.BLOOD_ECLIPSE -> ShadowedMoonColor
      AppThemeMode.NIGHT -> DarkMoonColor
    }
  val sideALabel =
    when (themeMode) {
      AppThemeMode.DAY -> stringResource(R.string.yellow_sun_label)
      AppThemeMode.KOI_POND -> stringResource(R.string.jade_lotus_label)
      AppThemeMode.BLOOD_ECLIPSE -> stringResource(R.string.crimson_corona_label)
      AppThemeMode.NIGHT -> stringResource(R.string.light_side_label)
    }
  val sideBLabel =
    when (themeMode) {
      AppThemeMode.DAY -> stringResource(R.string.orange_sun_label)
      AppThemeMode.KOI_POND -> stringResource(R.string.koi_gold_label)
      AppThemeMode.BLOOD_ECLIPSE -> stringResource(R.string.shadowed_moon_label)
      AppThemeMode.NIGHT -> stringResource(R.string.dark_side_label)
    }

  val animatedSideAShare by
    animateFloatAsState(
      targetValue = (stats.sideAPercent / 100f).coerceIn(0f, 1f),
      animationSpec = tween(durationMillis = 650),
      label = "donut_share",
    )

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Text(
        text = stringResource(R.string.outcome_split_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(16.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(132.dp)) {
          Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
            val strokeWidth = 16.dp.toPx()
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

            drawArc(
              color = sideBChartColor,
              startAngle = 0f,
              sweepAngle = 360f,
              useCenter = false,
              topLeft = topLeft,
              size = arcSize,
              style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
            )
            drawArc(
              color = sideAChartColor,
              startAngle = -90f,
              sweepAngle = 360f * animatedSideAShare,
              useCenter = false,
              topLeft = topLeft,
              size = arcSize,
              style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
            )
          }
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 20.dp),
          ) {
            Text(
              text = "${stats.sideAPercent.roundToInt()}%",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
            )
            Text(
              text = sideALabel,
              style =
                MaterialTheme.typography.labelSmall.copy(
                  fontSize = 9.5.sp,
                  lineHeight = 11.sp,
                ),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
          SplitLegendRow(
            title = sideALabel,
            count = stats.totalSideA,
            percent = stats.sideAPercent,
            dotColor = sideADotColor,
          )
          SplitLegendRow(
            title = sideBLabel,
            count = stats.totalSideB,
            percent = stats.sideBPercent,
            dotColor = sideBDotColor,
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier =
          Modifier.fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(sideBChartColor),
      ) {
        if (animatedSideAShare > 0f) {
          Box(
            modifier =
              Modifier.fillMaxWidth(animatedSideAShare)
                .height(12.dp)
                .background(sideAChartColor),
          )
        }
      }
    }
  }
}

@Composable
private fun SplitLegendRow(
  title: String,
  count: Int,
  percent: Float,
  dotColor: Color,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
      CoinColorDot(
        color = dotColor,
        borderColor = MaterialTheme.colorScheme.outlineVariant,
        size = 12.dp,
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Text(
      text = "$count (${percent.roundToInt()}%)",
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun BestStreaksCard(
  stats: FlipStatistics,
  themeMode: AppThemeMode,
) {
  val sideALabel =
    when (themeMode) {
      AppThemeMode.DAY -> stringResource(R.string.yellow_sun_label)
      AppThemeMode.KOI_POND -> stringResource(R.string.jade_lotus_label)
      AppThemeMode.BLOOD_ECLIPSE -> stringResource(R.string.crimson_corona_label)
      AppThemeMode.NIGHT -> stringResource(R.string.light_side_label)
    }
  val sideBLabel =
    when (themeMode) {
      AppThemeMode.DAY -> stringResource(R.string.orange_sun_label)
      AppThemeMode.KOI_POND -> stringResource(R.string.koi_gold_label)
      AppThemeMode.BLOOD_ECLIPSE -> stringResource(R.string.shadowed_moon_label)
      AppThemeMode.NIGHT -> stringResource(R.string.dark_side_label)
    }
  val sideAColor =
    when (themeMode) {
      AppThemeMode.DAY -> YellowSunColor
      AppThemeMode.KOI_POND -> JadeLotusColor
      AppThemeMode.BLOOD_ECLIPSE -> CrimsonCoronaColor
      AppThemeMode.NIGHT -> LightMoonColor
    }
  val sideBColor =
    when (themeMode) {
      AppThemeMode.DAY -> OrangeSunColor
      AppThemeMode.KOI_POND -> KoiGoldColor
      AppThemeMode.BLOOD_ECLIPSE -> ShadowedMoonColor
      AppThemeMode.NIGHT -> DarkMoonColor
    }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier.fillMaxWidth().testTag("best_streaks_card"),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          painter = painterResource(R.drawable.ic_local_fire_department),
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
        Text(
          text = stringResource(R.string.best_streaks_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        BestStreakTile(
          sideLabel = sideALabel,
          bestStreak = stats.bestSideAStreak,
          dotColor = sideAColor,
          modifier = Modifier.weight(1f).testTag("best_streak_side_a_tile"),
        )
        BestStreakTile(
          sideLabel = sideBLabel,
          bestStreak = stats.bestSideBStreak,
          dotColor = sideBColor,
          modifier = Modifier.weight(1f).testTag("best_streak_side_b_tile"),
        )
      }
    }
  }
}

@Composable
private fun BestStreakTile(
  sideLabel: String,
  bestStreak: Int,
  dotColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CoinColorDot(
          color = dotColor,
          borderColor = MaterialTheme.colorScheme.outlineVariant,
          size = 13.dp,
        )
        Text(
          text = sideLabel,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = bestStreak.toString(),
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text =
          if (bestStreak == 0) stringResource(R.string.best_streak_none)
          else stringResource(R.string.best_streak_in_a_row),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
