package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.model.AntithromboticDrug
import com.example.model.AsaClass
import com.example.model.CapriniAgeGroup
import com.example.model.CapriniFactor
import com.example.model.DrugEntryState
import com.example.model.LeeFactor
import com.example.model.MallampatiClass
import com.example.model.RiskAssessmentState
import com.example.model.pluralizePoints
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RiskAssessmentViewModel : ViewModel() {

    private val _state = MutableStateFlow(RiskAssessmentState())
    val state: StateFlow<RiskAssessmentState> = _state.asStateFlow()

    fun selectAsa(asaClass: AsaClass) {
        _state.update { it.copy(selectedAsa = asaClass) }
    }

    fun toggleLeeFactor(factor: LeeFactor) {
        _state.update { current ->
            val updated = current.selectedLeeFactors.toMutableSet()
            if (!updated.add(factor)) updated.remove(factor)
            current.copy(selectedLeeFactors = updated)
        }
    }

    fun toggleCapriniAge(ageGroup: CapriniAgeGroup) {
        _state.update { current ->
            val nextAge = if (current.selectedCapriniAge == ageGroup) null else ageGroup
            current.copy(selectedCapriniAge = nextAge)
        }
    }

    fun toggleCapriniFactor(factor: CapriniFactor) {
        _state.update { current ->
            val updated = current.selectedCapriniFactors.toMutableSet()
            if (!updated.add(factor)) updated.remove(factor)
            current.copy(selectedCapriniFactors = updated)
        }
    }

    fun selectMallampati(mallampatiClass: MallampatiClass) {
        _state.update { it.copy(selectedMallampati = mallampatiClass) }
    }

    fun toggleDrugSelected(drug: AntithromboticDrug) {
        _state.update { current ->
            val map = current.drugEntries.toMutableMap()
            val entry = map[drug] ?: DrugEntryState()
            val newSelected = !entry.isSelected
            val defaultTactic =
                if (newSelected && entry.selectedTactic.isEmpty() && drug.tacticsOptions.size == 1) {
                    drug.tacticsOptions.first()
                } else {
                    entry.selectedTactic
                }
            map[drug] = entry.copy(isSelected = newSelected, selectedTactic = defaultTactic)
            current.copy(drugEntries = map)
        }
    }

    fun updateDrugEntry(drug: AntithromboticDrug, transform: (DrugEntryState) -> DrugEntryState) {
        _state.update { current ->
            val map = current.drugEntries.toMutableMap()
            val entry = map[drug] ?: DrugEntryState()
            map[drug] = transform(entry)
            current.copy(drugEntries = map)
        }
    }

    fun resetAll() {
        _state.value = RiskAssessmentState()
    }

    fun buildSummaryText(): String {
        val s = _state.value
        val asaStr = s.selectedAsa?.code ?: "не указано"
        val mallampatiStr = s.selectedMallampati?.code ?: "не указано"

        val activeDrugs = AntithromboticDrug.entries.mapNotNull { drug ->
            val entry = s.drugEntries[drug]
            if (entry != null && entry.isSelected) {
                val details = buildList {
                    if (entry.dose.isNotBlank()) add("доза: ${entry.dose.trim()}")
                    if (entry.lastIntake.isNotBlank()) add("посл. приём: ${entry.lastIntake.trim()}")
                    if (drug.requiresInr && entry.inr.isNotBlank()) add("МНО: ${entry.inr.trim()}")
                    if (entry.indication.isNotBlank()) add("показание: ${entry.indication.trim()}")
                    if (entry.selectedTactic.isNotBlank()) add("тактика: ${entry.selectedTactic}")
                }
                if (details.isEmpty()) drug.title else "${drug.title} (${details.joinToString(", ")})"
            } else {
                null
            }
        }

        val therapyStr = if (activeDrugs.isEmpty()) {
            "не получает"
        } else {
            activeDrugs.joinToString("; ")
        }

        return buildString {
            appendLine("ПРЕДОПЕРАЦИОННАЯ СТРАТИФИКАЦИЯ РИСКА")
            appendLine(
                "ASA $asaStr | Lee ${pluralizePoints(s.leeScore)} (${s.leeInterpretation.label}) | " +
                    "Caprini ${pluralizePoints(s.capriniScore)} (${s.capriniInterpretation.label}) | " +
                    "Mallampati $mallampatiStr"
            )
            appendLine("Антитромботическая терапия: $therapyStr")

            if (s.selectedLeeFactors.isNotEmpty()) {
                appendLine()
                appendLine("Факторы Lee:")
                s.selectedLeeFactors.forEach { appendLine("• ${it.title}") }
            }

            if (s.selectedCapriniAge != null || s.selectedCapriniFactors.isNotEmpty()) {
                appendLine()
                appendLine("Факторы Caprini:")
                s.selectedCapriniAge?.let { appendLine("• ${it.label} (${it.points} б.)") }
                s.selectedCapriniFactors.forEach { appendLine("• ${it.title} (${it.points} б.)") }
            }
        }.trim()
    }
}
