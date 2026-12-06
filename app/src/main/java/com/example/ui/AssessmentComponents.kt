package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import com.example.R
import com.example.model.AntithromboticDrug
import com.example.model.DrugEntryState
import com.example.model.RiskAssessmentState
import com.example.model.RiskLevel
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalClinicalRiskColors

@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    badgeLevel: RiskLevel? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (badgeText != null && badgeLevel != null) {
                Spacer(modifier = Modifier.height(8.dp))
                RiskBadge(text = badgeText, level = badgeLevel)
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun RadioOptionRow(
    selected: Boolean,
    code: String,
    description: String,
    testTag: String,
    onSelect: () -> Unit
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    } else {
        Color.Transparent
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.small)
            .background(containerColor)
            .clickable(onClick = onSelect)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onSelect
        )
        Spacer(modifier = Modifier.width(6.dp))
        Surface(
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = code,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                fontWeight = FontWeight.Bold,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun CheckboxFactorRow(
    checked: Boolean,
    title: String,
    pointsText: String,
    testTag: String,
    onToggle: () -> Unit
) {
    val containerColor = if (checked) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    } else {
        Color.Transparent
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.small)
            .background(containerColor)
            .clickable(onClick = onToggle)
            .padding(horizontal = 6.dp, vertical = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { onToggle() }
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            color = if (checked) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = pointsText,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                fontWeight = FontWeight.Bold,
                color = if (checked) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DrugItemBlock(
    drug: AntithromboticDrug,
    entry: DrugEntryState,
    onToggleSelect: () -> Unit,
    onUpdate: ((DrugEntryState) -> DrugEntryState) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val initialMillis = remember(entry.lastIntake) {
            parseDateToUtcMillis(entry.lastIntake) ?: todayUtcMillis()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val formatted = formatUtcMillisToDate(millis)
                            onUpdate { it.copy(lastIntake = formatted) }
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("date_picker_confirm_${drug.name.lowercase()}")
                ) {
                    Text(stringResource(R.string.dialog_date_confirm))
                }
            },
            dismissButton = {
                Row {
                    if (entry.lastIntake.isNotBlank()) {
                        TextButton(
                            onClick = {
                                onUpdate { it.copy(lastIntake = "") }
                                showDatePicker = false
                            },
                            modifier = Modifier.testTag("date_picker_clear_${drug.name.lowercase()}")
                        ) {
                            Text(stringResource(R.string.dialog_date_clear))
                        }
                    }
                    TextButton(
                        onClick = { showDatePicker = false },
                        modifier = Modifier.testTag("date_picker_cancel_${drug.name.lowercase()}")
                    ) {
                        Text(stringResource(R.string.dialog_date_cancel))
                    }
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(MaterialTheme.shapes.small)
                .clickable(onClick = onToggleSelect)
                .padding(horizontal = 4.dp, vertical = 4.dp)
                .testTag("drug_toggle_${drug.name.lowercase()}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = entry.isSelected,
                onCheckedChange = { onToggleSelect() }
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = drug.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (entry.isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (entry.isSelected && entry.selectedTactic.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = entry.selectedTactic,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = entry.isSelected,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        var doseExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = doseExpanded,
                            onExpandedChange = { doseExpanded = it },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = entry.dose,
                                onValueChange = { v -> onUpdate { it.copy(dose = v) } },
                                label = { Text(stringResource(R.string.field_dose)) },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = doseExpanded)
                                },
                                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                singleLine = true,
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryEditable, enabled = true)
                                    .fillMaxWidth()
                                    .testTag("drug_dose_${drug.name.lowercase()}")
                            )
                            ExposedDropdownMenu(
                                expanded = doseExpanded,
                                onDismissRequest = { doseExpanded = false },
                                matchTextFieldWidth = false
                            ) {
                                drug.standardDoses.forEach { doseOption ->
                                    DropdownMenuItem(
                                        text = { Text(doseOption) },
                                        onClick = {
                                            onUpdate { it.copy(dose = doseOption) }
                                            doseExpanded = false
                                        },
                                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                                        modifier = Modifier.testTag(
                                            "drug_dose_option_${drug.name.lowercase()}_$doseOption"
                                        )
                                    )
                                }
                            }
                        }
                        val dateInteractionSource = remember { MutableInteractionSource() }
                        LaunchedEffect(dateInteractionSource) {
                            dateInteractionSource.interactions.collect { interaction ->
                                if (interaction is PressInteraction.Release) {
                                    showDatePicker = true
                                }
                            }
                        }
                        OutlinedTextField(
                            value = entry.lastIntake,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.field_last_intake)) },
                            placeholder = { Text("дд.мм.гггг") },
                            trailingIcon = {
                                IconButton(
                                    onClick = { showDatePicker = true },
                                    modifier = Modifier.testTag("drug_last_intake_calendar_${drug.name.lowercase()}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = stringResource(R.string.cd_select_date)
                                    )
                                }
                            },
                            interactionSource = dateInteractionSource,
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("drug_last_intake_${drug.name.lowercase()}")
                        )
                    }

                    if (drug.requiresInr) {
                        OutlinedTextField(
                            value = entry.inr,
                            onValueChange = { v -> onUpdate { it.copy(inr = v) } },
                            label = { Text(stringResource(R.string.field_inr)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth(0.5f)
                                .testTag("drug_inr_${drug.name.lowercase()}")
                        )
                    }

                    var indicationExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = indicationExpanded,
                        onExpandedChange = { indicationExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = entry.indication,
                            onValueChange = { v -> onUpdate { it.copy(indication = v) } },
                            label = { Text(stringResource(R.string.field_indication)) },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = indicationExpanded)
                            },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            singleLine = true,
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryEditable, enabled = true)
                                .fillMaxWidth()
                                .testTag("drug_indication_${drug.name.lowercase()}")
                        )
                        ExposedDropdownMenu(
                            expanded = indicationExpanded,
                            onDismissRequest = { indicationExpanded = false }
                        ) {
                            drug.standardIndications.forEach { indicationOption ->
                                DropdownMenuItem(
                                    text = { Text(indicationOption) },
                                    onClick = {
                                        onUpdate { it.copy(indication = indicationOption) }
                                        indicationExpanded = false
                                    },
                                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                                    modifier = Modifier.testTag(
                                        "drug_indication_option_${drug.name.lowercase()}_$indicationOption"
                                    )
                                )
                            }
                        }
                    }

                    Text(
                        text = stringResource(R.string.label_planned_tactic),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        drug.tacticsOptions.forEach { tactic ->
                            val isChosen = entry.selectedTactic == tactic
                            FilterChip(
                                selected = isChosen,
                                onClick = {
                                    onUpdate {
                                        it.copy(selectedTactic = if (isChosen) "" else tactic)
                                    }
                                },
                                label = { Text(tactic) },
                                modifier = Modifier.testTag("drug_tactic_${drug.name.lowercase()}_$tactic")
                            )
                        }
                    }

                    if (!drug.clinicalNote.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier
                                        .padding(top = 1.dp)
                                        .size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = drug.clinicalNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AntithromboticGuidanceBox(
    drugsWithNotes: List<AntithromboticDrug>,
    modifier: Modifier = Modifier
) {
    if (drugsWithNotes.isEmpty()) return
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.42f),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.label_antithrombotic_guidance),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            drugsWithNotes.forEach { drug ->
                val note = drug.clinicalNote ?: return@forEach
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = drug.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun RiskBadge(text: String, level: RiskLevel, modifier: Modifier = Modifier) {
    val (bgColor, textColor) = riskLevelColors(level)
    Surface(
        color = bgColor,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Text(
            text = text,
            color = textColor,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun riskLevelColors(level: RiskLevel): Pair<Color, Color> {
    val riskColors = LocalClinicalRiskColors.current
    return when (level) {
        RiskLevel.LOW -> riskColors.lowContainer to riskColors.onLowContainer
        RiskLevel.MODERATE -> riskColors.moderateContainer to riskColors.onModerateContainer
        RiskLevel.HIGH -> riskColors.highContainer to riskColors.onHighContainer
        RiskLevel.VERY_HIGH -> riskColors.veryHighContainer to riskColors.onVeryHighContainer
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SummaryBottomBar(
    state: RiskAssessmentState,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val asa = state.selectedAsa?.code ?: "—"
    val mallampati = state.selectedMallampati?.code ?: "—"

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                NeutralMetricPill(label = "ASA $asa")
                RiskLevelMetricPill(
                    label = "Lee ${state.leeScore} (${state.leeInterpretation.label})",
                    level = state.leeInterpretation.level
                )
                RiskLevelMetricPill(
                    label = "Caprini ${state.capriniScore} (${state.capriniInterpretation.label})",
                    level = state.capriniInterpretation.level
                )
                NeutralMetricPill(label = "Mallampati $mallampati")
                if (state.selectedDrugsCount > 0) {
                    NeutralMetricPill(label = "АТТ: ${state.selectedDrugsCount}")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onCopy,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("copy_summary_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_copy_summary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                FilledTonalButton(
                    onClick = onShare,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("share_summary_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = stringResource(R.string.action_share_summary),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_share_summary))
                }
            }
        }
    }
}

@Composable
private fun NeutralMetricPill(label: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun RiskLevelMetricPill(label: String, level: RiskLevel) {
    val (bg, fg) = riskLevelColors(level)
    Surface(
        color = bg,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

private fun formatUtcMillisToDate(millis: Long): String {
    val formatter = SimpleDateFormat("dd.MM.yyyy", Locale("ru")).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(millis))
}

private fun parseDateToUtcMillis(dateStr: String): Long? {
    if (dateStr.isBlank()) return null
    return try {
        val formatter = SimpleDateFormat("dd.MM.yyyy", Locale("ru")).apply {
            timeZone = TimeZone.getTimeZone("UTC")
            isLenient = false
        }
        formatter.parse(dateStr.trim())?.time
    } catch (_: Exception) {
        null
    }
}

private fun todayUtcMillis(): Long {
    val localCal = java.util.Calendar.getInstance()
    val utcCal = java.util.Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(
            localCal.get(java.util.Calendar.YEAR),
            localCal.get(java.util.Calendar.MONTH),
            localCal.get(java.util.Calendar.DAY_OF_MONTH)
        )
    }
    return utcCal.timeInMillis
}

