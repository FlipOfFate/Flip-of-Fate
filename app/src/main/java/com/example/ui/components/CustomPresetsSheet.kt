package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AppThemeMode
import com.example.data.local.CustomPresetSlot
import com.example.data.local.MAX_CUSTOM_PRESET_SLOTS
import com.example.ui.theme.CrimsonCoronaColor
import com.example.ui.theme.DarkMoonColor
import com.example.ui.theme.JadeLotusColor
import com.example.ui.theme.KoiGoldColor
import com.example.ui.theme.LightMoonColor
import com.example.ui.theme.OrangeSunColor
import com.example.ui.theme.ShadowedMoonColor
import com.example.ui.theme.YellowSunColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomPresetsBottomSheet(
  slots: List<CustomPresetSlot>,
  currentSideA: String,
  currentSideB: String,
  themeMode: AppThemeMode = AppThemeMode.NIGHT,
  onApplyPreset: (String, String) -> Unit,
  onSaveSlot: (slotIndex: Int, sideA: String, sideB: String) -> Unit,
  onClearSlot: (slotIndex: Int) -> Unit,
  onDismiss: () -> Unit,
) {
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
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var editingSlot by remember { mutableStateOf<CustomPresetSlot?>(null) }

  editingSlot?.let { slot ->
    CustomPresetEditDialog(
      slot = slot,
      sideAColor = sideAColor,
      sideBColor = sideBColor,
      onSave = { sideA, sideB ->
        onSaveSlot(slot.slotIndex, sideA, sideB)
        editingSlot = null
      },
      onDismiss = { editingSlot = null },
    )
  }

  val filledCount = slots.count { !it.isEmpty }
  val resolvedCurrentA = currentSideA.trim().ifBlank { stringResource(R.string.default_side_a) }
  val resolvedCurrentB = currentSideB.trim().ifBlank { stringResource(R.string.default_side_b) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.custom_presets_sheet_title),
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = stringResource(R.string.custom_presets_sheet_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = "$filledCount/$MAX_CUSTOM_PRESET_SLOTS",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
      ) {
        slots.forEach { slot ->
          val isActive =
            !slot.isEmpty &&
              resolvedCurrentA.equals(slot.sideALabel, ignoreCase = true) &&
              resolvedCurrentB.equals(slot.sideBLabel, ignoreCase = true)

          CustomPresetSlotRow(
            slot = slot,
            isActive = isActive,
            sideAColor = sideAColor,
            sideBColor = sideBColor,
            onApply = {
              onApplyPreset(slot.sideALabel, slot.sideBLabel)
              onDismiss()
            },
            onSaveCurrent = {
              onSaveSlot(slot.slotIndex, resolvedCurrentA, resolvedCurrentB)
            },
            onEdit = { editingSlot = slot },
            onDelete = { onClearSlot(slot.slotIndex) },
          )
        }
      }
    }
  }
}

@Composable
private fun CustomPresetSlotRow(
  slot: CustomPresetSlot,
  isActive: Boolean,
  sideAColor: androidx.compose.ui.graphics.Color,
  sideBColor: androidx.compose.ui.graphics.Color,
  onApply: () -> Unit,
  onSaveCurrent: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val borderColor =
    if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
  val containerColor =
    if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = containerColor,
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .border(if (isActive) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
        .clickable(onClick = if (slot.isEmpty) onEdit else onApply)
        .testTag("custom_preset_slot_${slot.slotIndex}"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
    ) {
      if (slot.isEmpty) {
        Column(modifier = Modifier.weight(1f).padding(vertical = 4.dp)) {
          Text(
            text = stringResource(R.string.custom_preset_slot_title, slot.slotIndex + 1),
            style = MaterialTheme.typography.titleSmall,
          )
          Text(
            text = stringResource(R.string.custom_preset_empty),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          TextButton(
            onClick = onSaveCurrent,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .testTag("save_current_slot_${slot.slotIndex}"),
          ) {
            Text(stringResource(R.string.custom_preset_save_current))
          }
          IconButton(
            onClick = onEdit,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .testTag("create_custom_slot_${slot.slotIndex}"),
          ) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = stringResource(R.string.custom_preset_create),
            )
          }
        }
      } else {
        Column(
          verticalArrangement = Arrangement.spacedBy(3.dp),
          modifier = Modifier.weight(1f).padding(vertical = 2.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = stringResource(R.string.custom_preset_slot_title, slot.slotIndex + 1),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (isActive) {
              Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Active preset",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp),
              )
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            CoinColorDot(
              color = sideAColor,
              borderColor = MaterialTheme.colorScheme.outlineVariant,
              size = 10.dp,
            )
            Text(
              text = slot.sideALabel,
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            Text(
              text = "/",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            CoinColorDot(
              color = sideBColor,
              borderColor = MaterialTheme.colorScheme.outlineVariant,
              size = 10.dp,
            )
            Text(
              text = slot.sideBLabel,
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onEdit,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .testTag("edit_custom_slot_${slot.slotIndex}"),
          ) {
            Icon(
              imageVector = Icons.Default.Edit,
              contentDescription = stringResource(R.string.custom_preset_edit_cd),
            )
          }
          IconButton(
            onClick = onDelete,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .testTag("delete_custom_slot_${slot.slotIndex}"),
          ) {
            Icon(
              painter = painterResource(R.drawable.ic_delete_outline),
              contentDescription = stringResource(R.string.custom_preset_delete_cd),
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CustomPresetEditDialog(
  slot: CustomPresetSlot,
  sideAColor: androidx.compose.ui.graphics.Color,
  sideBColor: androidx.compose.ui.graphics.Color,
  onSave: (String, String) -> Unit,
  onDismiss: () -> Unit,
) {
  var sideAField by remember(slot.slotIndex) {
    mutableStateOf(TextFieldValue(slot.sideALabel, TextRange(slot.sideALabel.length)))
  }
  var sideBField by remember(slot.slotIndex) {
    mutableStateOf(TextFieldValue(slot.sideBLabel, TextRange(slot.sideBLabel.length)))
  }

  val canSave = sideAField.text.isNotBlank() && sideBField.text.isNotBlank()

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.custom_preset_dialog_title, slot.slotIndex + 1)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = sideAField,
          onValueChange = { updated ->
            sideAField =
              if (updated.text.length <= 40) updated
              else updated.copy(text = updated.text.take(40))
          },
          label = { Text(stringResource(R.string.side_a_label_hint)) },
          singleLine = true,
          leadingIcon = {
            CoinColorDot(
              color = sideAColor,
              borderColor = MaterialTheme.colorScheme.outlineVariant,
              size = 14.dp,
            )
          },
          modifier = Modifier.fillMaxWidth().testTag("custom_slot_dialog_a_input"),
        )
        OutlinedTextField(
          value = sideBField,
          onValueChange = { updated ->
            sideBField =
              if (updated.text.length <= 40) updated
              else updated.copy(text = updated.text.take(40))
          },
          label = { Text(stringResource(R.string.side_b_label_hint)) },
          singleLine = true,
          leadingIcon = {
            CoinColorDot(
              color = sideBColor,
              borderColor = MaterialTheme.colorScheme.outlineVariant,
              size = 14.dp,
            )
          },
          modifier = Modifier.fillMaxWidth().testTag("custom_slot_dialog_b_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(sideAField.text.trim(), sideBField.text.trim()) },
        enabled = canSave,
        modifier = Modifier.testTag("save_preset_dialog_btn"),
      ) {
        Text(stringResource(R.string.save_preset))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.cancel))
      }
    },
  )
}
