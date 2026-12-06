package com.example

import com.example.model.AntithromboticDrug
import com.example.model.AsaClass
import com.example.model.CapriniAgeGroup
import com.example.model.CapriniFactor
import com.example.model.LeeFactor
import com.example.model.MallampatiClass
import com.example.model.RiskLevel
import com.example.model.pluralizePoints
import com.example.ui.RiskAssessmentViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RiskAssessmentViewModelTest {

    @Test
    fun leeScoreAndInterpretation_updatesCorrectly() {
        val vm = RiskAssessmentViewModel()
        assertEquals(0, vm.state.value.leeScore)
        assertEquals(RiskLevel.LOW, vm.state.value.leeInterpretation.level)

        vm.toggleLeeFactor(LeeFactor.HIGH_RISK_SURGERY)
        assertEquals(1, vm.state.value.leeScore)
        assertEquals("Низкий риск", vm.state.value.leeInterpretation.label)

        vm.toggleLeeFactor(LeeFactor.ISCHEMIC_HEART_DISEASE)
        assertEquals(2, vm.state.value.leeScore)
        assertEquals(RiskLevel.MODERATE, vm.state.value.leeInterpretation.level)

        vm.toggleLeeFactor(LeeFactor.INSULIN_DIABETES)
        assertEquals(3, vm.state.value.leeScore)
        assertEquals(RiskLevel.HIGH, vm.state.value.leeInterpretation.level)

        vm.toggleLeeFactor(LeeFactor.HIGH_RISK_SURGERY)
        assertEquals(2, vm.state.value.leeScore)
    }

    @Test
    fun capriniAgeGroup_isMutuallyExclusiveAndToggleable() {
        val vm = RiskAssessmentViewModel()

        vm.toggleCapriniAge(CapriniAgeGroup.AGE_41_60)
        assertEquals(CapriniAgeGroup.AGE_41_60, vm.state.value.selectedCapriniAge)
        assertEquals(1, vm.state.value.capriniScore)

        vm.toggleCapriniAge(CapriniAgeGroup.AGE_75_PLUS)
        assertEquals(CapriniAgeGroup.AGE_75_PLUS, vm.state.value.selectedCapriniAge)
        assertEquals(3, vm.state.value.capriniScore)

        vm.toggleCapriniAge(CapriniAgeGroup.AGE_75_PLUS)
        assertNull(vm.state.value.selectedCapriniAge)
        assertEquals(0, vm.state.value.capriniScore)
    }

    @Test
    fun capriniCombinedScore_andInterpretation() {
        val vm = RiskAssessmentViewModel()
        vm.toggleCapriniAge(CapriniAgeGroup.AGE_61_74) // +2
        vm.toggleCapriniFactor(CapriniFactor.MALIGNANCY) // +2
        assertEquals(4, vm.state.value.capriniScore)
        assertEquals(RiskLevel.MODERATE, vm.state.value.capriniInterpretation.level)

        vm.toggleCapriniFactor(CapriniFactor.HISTORY_VTE) // +3 -> 7
        assertEquals(7, vm.state.value.capriniScore)
        assertEquals(RiskLevel.VERY_HIGH, vm.state.value.capriniInterpretation.level)
    }

    @Test
    fun antithromboticDrug_autoTacticAndSummaryGeneration() {
        val vm = RiskAssessmentViewModel()
        vm.selectAsa(AsaClass.III)
        vm.selectMallampati(MallampatiClass.II)
        vm.toggleDrugSelected(AntithromboticDrug.WARFARIN)
        vm.updateDrugEntry(AntithromboticDrug.WARFARIN) {
            it.copy(dose = "5 мг", lastIntake = "вчера 20:00", inr = "2.1", indication = "ФП")
        }

        val entry = vm.state.value.drugEntries[AntithromboticDrug.WARFARIN]!!
        assertTrue(entry.isSelected)
        assertEquals("Отмена за 5 сут + мост", entry.selectedTactic)

        val summary = vm.buildSummaryText()
        assertTrue(summary.contains("ASA III"))
        assertTrue(summary.contains("Mallampati II"))
        assertTrue(summary.contains("Варфарин (Варфарин Никомед)"))
        assertTrue(summary.contains("МНО: 2.1"))
        assertTrue(summary.contains("тактика: Отмена за 5 сут + мост"))

        vm.resetAll()
        assertNull(vm.state.value.selectedAsa)
        assertFalse(vm.state.value.drugEntries[AntithromboticDrug.WARFARIN]!!.isSelected)
    }

    @Test
    fun pluralizePoints_russianGrammar() {
        assertEquals("0 баллов", pluralizePoints(0))
        assertEquals("1 балл", pluralizePoints(1))
        assertEquals("2 балла", pluralizePoints(2))
        assertEquals("4 балла", pluralizePoints(4))
        assertEquals("5 баллов", pluralizePoints(5))
        assertEquals("11 баллов", pluralizePoints(11))
        assertEquals("21 балл", pluralizePoints(21))
    }
}
