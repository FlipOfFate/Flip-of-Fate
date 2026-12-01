package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.billing.SupporterBillingUiState
import com.example.billing.SupporterProductIds
import com.example.data.local.CoinPreferences

private data class TipTierSpec(
  val productId: String,
  val titleRes: Int,
  val descRes: Int,
  val fallbackPriceRes: Int,
  val testTag: String,
)

private val TipTiers =
  listOf(
    TipTierSpec(
      productId = SupporterProductIds.KEEPER_OF_FATE,
      titleRes = R.string.tip_tier_keeper_title,
      descRes = R.string.tip_tier_keeper_desc,
      fallbackPriceRes = R.string.tip_tier_keeper_price,
      testTag = "tip_tier_keeper",
    ),
    TipTierSpec(
      productId = SupporterProductIds.MASTER_OF_FATE,
      titleRes = R.string.tip_tier_master_title,
      descRes = R.string.tip_tier_master_desc,
      fallbackPriceRes = R.string.tip_tier_master_price,
      testTag = "tip_tier_master",
    ),
  )

@Composable
fun SupporterTipJarCard(
  preferences: CoinPreferences,
  billingUiState: SupporterBillingUiState,
  onSelectTipTier: (String) -> Unit,
  onRestorePurchases: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isSupporter = preferences.hasAnySupporterTier

  val statusMessage =
    when {
      !isSupporter -> stringResource(R.string.support_card_body)
      SupporterProductIds.MASTER_OF_FATE in preferences.purchasedTipIds ->
        stringResource(R.string.support_unlocked_master)
      SupporterProductIds.KEEPER_OF_FATE in preferences.purchasedTipIds ->
        stringResource(R.string.support_unlocked_keeper)
      else -> stringResource(R.string.support_unlocked_thanks)
    }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier.fillMaxWidth().testTag("supporter_tip_jar_card"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
          ) {
            Icon(
              painter = painterResource(R.drawable.ic_card_giftcard),
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(19.dp),
            )
          }
          Text(
            text = stringResource(R.string.support_card_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        if (isSupporter) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = stringResource(R.string.support_unlocked_badge),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = statusMessage,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(14.dp))

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TipTiers.forEach { tier ->
          val isOwned = tier.productId in preferences.purchasedTipIds
          val priceLabel =
            billingUiState.formattedPrices[tier.productId]
              ?: stringResource(tier.fallbackPriceRes)
          TipTierRow(
            title = stringResource(tier.titleRes),
            description = stringResource(tier.descRes),
            priceText = priceLabel,
            isOwned = isOwned,
            enabled = !billingUiState.isPurchasing && !isOwned,
            onClick = { onSelectTipTier(tier.productId) },
            modifier = Modifier.testTag(tier.testTag),
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      Row(
        horizontalArrangement = Arrangement.End,
        modifier = Modifier.fillMaxWidth(),
      ) {
        TextButton(
          onClick = onRestorePurchases,
          enabled = !billingUiState.isPurchasing,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("restore_purchases_btn"),
        ) {
          Text(
            text = stringResource(R.string.restore_purchases),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun TipTierRow(
  title: String,
  description: String,
  priceText: String,
  isOwned: Boolean,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val borderColor =
    if (isOwned) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.outlineVariant
  val containerColor =
    if (isOwned) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    else MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)

  Surface(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(14.dp),
    color = containerColor,
    modifier =
      modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .border(1.dp, borderColor, RoundedCornerShape(14.dp)),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Surface(
        shape = RoundedCornerShape(10.dp),
        color =
          if (isOwned) MaterialTheme.colorScheme.primaryContainer
          else MaterialTheme.colorScheme.primary,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        ) {
          if (isOwned) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
              text = stringResource(R.string.tip_purchased_badge),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          } else {
            Text(
              text = priceText,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimary,
            )
          }
        }
      }
    }
  }
}
