package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.AntithromboticDrug
import com.example.model.AntithromboticGroup
import com.example.model.AsaClass
import com.example.model.CapriniAgeGroup
import com.example.model.CapriniFactor
import com.example.model.DrugEntryState
import com.example.model.LeeFactor
import com.example.model.MallampatiClass
import com.example.model.pluralizePoints
import kotlinx.coroutines.launch

private data class QuickSectionTab(
    val id: String,
    val label: String,
    val itemIndex: Int,
    val isComplete: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiskAssessmentScreen(
    viewModel: RiskAssessmentViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var showResetDialog by remember { mutableStateOf(false) }

    val quickTabs = remember(state) {
        listOf(
            QuickSectionTab("asa", "1. ASA", 0, state.selectedAsa != null),
            QuickSectionTab("lee", "2. Lee (${state.leeScore})", 1, state.selectedLeeFactors.isNotEmpty()),
            QuickSectionTab("caprini", "3. Caprini (${state.capriniScore})", 2, state.selectedCapriniAge != null || state.selectedCapriniFactors.isNotEmpty()),
            QuickSectionTab("mallampati", "4. Mallampati", 3, state.selectedMallampati != null),
            QuickSectionTab("att", "5. АТТ (${state.selectedDrugsCount})", 4, state.selectedDrugsCount > 0)
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(stringResource(R.string.dialog_reset_title)) },
            text = { Text(stringResource(R.string.dialog_reset_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetAll()
                        showResetDialog = false
                    },
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text(stringResource(R.string.dialog_reset_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    modifier = Modifier.testTag("cancel_reset_button")
                ) {
                    Text(stringResource(R.string.dialog_reset_cancel))
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    title = {
                        Column {
                            Text(
                                text = stringResource(R.string.top_bar_title),
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(R.string.top_bar_subtitle),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showResetDialog = true },
                            modifier = Modifier.testTag("reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = stringResource(R.string.action_reset)
                            )
                        }
                    }
                )
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickTabs.forEach { tab ->
                            FilterChip(
                                selected = tab.isComplete,
                                onClick = {
                                    coroutineScope.launch {
                                        listState.animateScrollToItem(tab.itemIndex)
                                    }
                                },
                                leadingIcon = if (tab.isComplete) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null
                                        )
                                    }
                                } else {
                                    null
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("section_chip_${tab.id}")
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        },
        bottomBar = {
            SummaryBottomBar(
                state = state,
                onCopy = {
                    val summary = viewModel.buildSummaryText()
                    copyToClipboard(context, summary)
                    Toast.makeText(
                        context,
                        context.getString(R.string.toast_copied),
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onShare = {
                    val summary = viewModel.buildSummaryText()
                    shareText(
                        context = context,
                        subject = context.getString(R.string.share_subject),
                        chooserTitle = context.getString(R.string.share_chooser_title),
                        text = summary
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. ASA
                item(key = "section_asa") {
                    SectionCard(title = stringResource(R.string.section_asa_title)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            AsaClass.entries.forEach { asa ->
                                RadioOptionRow(
                                    selected = state.selectedAsa == asa,
                                    code = asa.code,
                                    description = asa.description,
                                    testTag = "asa_option_${asa.code}",
                                    onSelect = { viewModel.selectAsa(asa) }
                                )
                            }
                        }
                    }
                }

                // 2. Индекс Lee (RCRI)
                item(key = "section_lee") {
                    SectionCard(
                        title = stringResource(R.string.section_lee_title),
                        badgeText = "${pluralizePoints(state.leeScore)} • ${state.leeInterpretation.label}",
                        badgeLevel = state.leeInterpretation.level
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LeeFactor.entries.forEach { factor ->
                                CheckboxFactorRow(
                                    checked = factor in state.selectedLeeFactors,
                                    title = factor.title,
                                    pointsText = "+${factor.points}",
                                    testTag = "lee_factor_${factor.name.lowercase()}",
                                    onToggle = { viewModel.toggleLeeFactor(factor) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.section_lee_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 3. Шкала Caprini
                item(key = "section_caprini") {
                    SectionCard(
                        title = stringResource(R.string.section_caprini_title),
                        badgeText = "${pluralizePoints(state.capriniScore)} • ${state.capriniInterpretation.label}",
                        badgeLevel = state.capriniInterpretation.level
                    ) {
                        Text(
                            text = stringResource(R.string.section_caprini_age_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            CapriniAgeGroup.entries.forEach { age ->
                                CheckboxFactorRow(
                                    checked = state.selectedCapriniAge == age,
                                    title = age.label,
                                    pointsText = "+${age.points}",
                                    testTag = "caprini_age_${age.name.lowercase()}",
                                    onToggle = { viewModel.toggleCapriniAge(age) }
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            CapriniFactor.entries.forEach { factor ->
                                CheckboxFactorRow(
                                    checked = factor in state.selectedCapriniFactors,
                                    title = factor.title,
                                    pointsText = "+${factor.points}",
                                    testTag = "caprini_factor_${factor.name.lowercase()}",
                                    onToggle = { viewModel.toggleCapriniFactor(factor) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.section_caprini_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 4. Mallampati
                item(key = "section_mallampati") {
                    SectionCard(title = stringResource(R.string.section_mallampati_title)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            MallampatiClass.entries.forEach { mClass ->
                                RadioOptionRow(
                                    selected = state.selectedMallampati == mClass,
                                    code = mClass.code,
                                    description = mClass.description,
                                    testTag = "mallampati_option_${mClass.code}",
                                    onSelect = { viewModel.selectMallampati(mClass) }
                                )
                            }
                        }
                    }
                }

                // 5. Антитромботическая терапия
                item(key = "section_antithrombotic") {
                    SectionCard(title = stringResource(R.string.section_antithrombotic_title)) {
                        AntithromboticGroup.entries.forEachIndexed { groupIndex, group ->
                            if (groupIndex > 0) {
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                            Text(
                                text = group.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                            val drugs = AntithromboticDrug.entries.filter { it.group == group }
                            drugs.forEachIndexed { index, drug ->
                                val entry = state.drugEntries[drug] ?: DrugEntryState()
                                DrugItemBlock(
                                    drug = drug,
                                    entry = entry,
                                    onToggleSelect = { viewModel.toggleDrugSelected(drug) },
                                    onUpdate = { transform -> viewModel.updateDrugEntry(drug, transform) }
                                )
                                if (index < drugs.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 2.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        val drugsWithNotes = remember {
                            AntithromboticDrug.entries.filter { !it.clinicalNote.isNullOrBlank() }
                        }
                        AntithromboticGuidanceBox(drugsWithNotes = drugsWithNotes)

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.section_antithrombotic_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Clinical disclaimer footer
                item(key = "footer_disclaimer") {
                    Text(
                        text = stringResource(R.string.disclaimer_clinical),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Preop Risk", text)
    clipboard.setPrimaryClip(clip)
}

private fun shareText(
    context: Context,
    subject: String,
    chooserTitle: String,
    text: String
) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, chooserTitle))
}
