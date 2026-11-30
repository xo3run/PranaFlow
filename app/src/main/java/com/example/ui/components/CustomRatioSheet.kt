package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomRatioSheet(
    initialInhale: Int,
    initialHoldInternal: Int,
    initialExhale: Int,
    initialHoldExternal: Int,
    initialRounds: Int,
    onDismiss: () -> Unit,
    onSave: (name: String, inhale: Int, holdIn: Int, exhale: Int, holdOut: Int, rounds: Int) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var inhale by remember { mutableIntStateOf(initialInhale.coerceIn(2, 20)) }
    var holdIn by remember { mutableIntStateOf(initialHoldInternal.coerceIn(0, 40)) }
    var exhale by remember { mutableIntStateOf(initialExhale.coerceIn(2, 30)) }
    var holdOut by remember { mutableIntStateOf(initialHoldExternal.coerceIn(0, 20)) }
    var rounds by remember { mutableIntStateOf(initialRounds.coerceIn(1, 60)) }

    val totalSec = 2 * (inhale + holdIn + exhale + holdOut) * rounds
    val estMinutes = ((totalSec + 30) / 60).coerceAtLeast(1)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
        ) {
            Text(
                text = stringResource(R.string.custom_sheet_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$inhale-$holdIn-$exhale${if (holdOut > 0) "-$holdOut" else ""} · $rounds rounds · ~$estMinutes min",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 28) name = it },
                label = { Text(stringResource(R.string.custom_name_label)) },
                placeholder = { Text(stringResource(R.string.custom_name_placeholder)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_ratio_name_input"),
            )

            Spacer(modifier = Modifier.height(16.dp))

            DurationStepperRow(
                label = stringResource(R.string.custom_inhale_label),
                value = inhale,
                valueText = stringResource(R.string.seconds_suffix, inhale),
                min = 2,
                max = 20,
                testTagPrefix = "inhale",
                onValueChange = { inhale = it },
            )
            DurationStepperRow(
                label = stringResource(R.string.custom_hold_in_label),
                value = holdIn,
                valueText = stringResource(R.string.seconds_suffix, holdIn),
                min = 0,
                max = 40,
                testTagPrefix = "hold_in",
                onValueChange = { holdIn = it },
            )
            DurationStepperRow(
                label = stringResource(R.string.custom_exhale_label),
                value = exhale,
                valueText = stringResource(R.string.seconds_suffix, exhale),
                min = 2,
                max = 30,
                testTagPrefix = "exhale",
                onValueChange = { exhale = it },
            )
            DurationStepperRow(
                label = stringResource(R.string.custom_hold_out_label),
                value = holdOut,
                valueText = stringResource(R.string.seconds_suffix, holdOut),
                min = 0,
                max = 20,
                testTagPrefix = "hold_out",
                onValueChange = { holdOut = it },
            )
            DurationStepperRow(
                label = stringResource(R.string.custom_rounds_label),
                value = rounds,
                valueText = "$rounds",
                min = 1,
                max = 60,
                testTagPrefix = "rounds",
                onValueChange = { rounds = it },
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("cancel_custom_ratio_button"),
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = { onSave(name, inhale, holdIn, exhale, holdOut, rounds) },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("save_custom_ratio_button"),
                ) {
                    Text(stringResource(R.string.action_save_ratio))
                }
            }
        }
    }
}

@Composable
private fun DurationStepperRow(
    label: String,
    value: Int,
    valueText: String,
    min: Int,
    max: Int,
    testTagPrefix: String,
    onValueChange: (Int) -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilledTonalIconButton(
                    onClick = { if (value > min) onValueChange(value - 1) },
                    enabled = value > min,
                    modifier = Modifier.testTag("${testTagPrefix}_minus_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Decrease $label",
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalIconButton(
                    onClick = { if (value < max) onValueChange(value + 1) },
                    enabled = value < max,
                    modifier = Modifier.testTag("${testTagPrefix}_plus_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Increase $label",
                    )
                }
            }
        }
    }
}
