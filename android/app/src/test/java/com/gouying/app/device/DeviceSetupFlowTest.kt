package com.gouying.app.device

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 首启分支、三问向导状态机与记录转换（tasks 3.6 的纯逻辑部分；DataStore 读写与两条首启路径
 * 由真机仪器测试 DeviceSetupTest 覆盖）。
 */
class DeviceSetupFlowTest {

    @Test
    fun onePlusIdentitiesTakeCuratedBranchOthersTakeWizard() {
        val catalog = DeviceTestFixtures.onePlusCatalog
        listOf(
            DeviceIdentity("OnePlus", "OnePlus", "PHB110", "OP591BL1"),
            DeviceIdentity("OnePlus", "OnePlus", "CPH2447", "unknown"),
            DeviceIdentity("OnePlus", "OnePlus", "CPH2449", "unknown"),
            DeviceIdentity("OnePlus", "OnePlus", "CPH2451", "unknown"),
            DeviceIdentity("OnePlus", "OnePlus", "UnknownModel", "OP591BL1"),
        ).forEach { identity ->
            val branch = catalog.branchFor(identity)
            assertTrue("应命中精编档案：$identity", branch is DeviceSetupBranch.Curated)
            assertEquals("oneplus11", (branch as DeviceSetupBranch.Curated).profile.id)
        }

        val wizard = catalog.branchFor(DeviceIdentity("Xiaomi", "Xiaomi", "23127PN0CC", "fuxi"))
        assertEquals(DeviceSetupBranch.Wizard, wizard)
    }

    @Test
    fun wizardDraftAsksThreeQuestionsInOrderAndBuildsAnswers() {
        var draft = DeviceSetupDraft()
        assertEquals(DeviceSetupQuestion.BRAND, draft.currentQuestion)
        assertEquals(0, draft.answeredCount)
        assertFalse(draft.isComplete)
        assertNull(draft.toAnswers())

        draft = draft.answerBrand("小米")
        assertEquals(DeviceSetupQuestion.PRO_MODE, draft.currentQuestion)
        assertEquals(1, draft.answeredCount)
        assertNull(draft.toAnswers())

        draft = draft.answerProMode(true)
        assertEquals(DeviceSetupQuestion.TELEPHOTO_2X, draft.currentQuestion)
        assertEquals(2, draft.answeredCount)
        assertNull(draft.toAnswers())

        draft = draft.answerTelephoto2x(false)
        assertNull(draft.currentQuestion)
        assertTrue(draft.isComplete)
        assertEquals(3, draft.answeredCount)
        assertEquals(GenericDeviceAnswers("小米", hasProMode = true, hasTelephoto2x = false), draft.toAnswers())
    }

    @Test
    fun backClearsLastAnswerInReverseOrder() {
        val complete = DeviceSetupDraft(brand = "华为", hasProMode = false, hasTelephoto2x = true)
        val back1 = complete.back()
        assertNull(back1.hasTelephoto2x)
        assertEquals(DeviceSetupQuestion.TELEPHOTO_2X, back1.currentQuestion)
        val back2 = back1.back()
        assertNull(back2.hasProMode)
        assertEquals(DeviceSetupQuestion.PRO_MODE, back2.currentQuestion)
        val back3 = back2.back()
        assertNull(back3.brand)
        assertEquals(DeviceSetupQuestion.BRAND, back3.currentQuestion)
        assertEquals(back3, back3.back())
    }

    @Test
    fun draftPrefillsFromPreviousGenericRecordOnly() {
        val wizardRecord = DeviceSetupRecord.fromWizard(DeviceSetupAnswersFixture.answers, nowMs = 42L)
        val prefilled = DeviceSetupDraft.fromRecord(wizardRecord)
        assertEquals("一加", prefilled.brand)
        assertEquals(true, prefilled.hasProMode)
        assertEquals(false, prefilled.hasTelephoto2x)
        assertTrue(prefilled.isComplete)

        val curatedRecord = DeviceSetupRecord.curatedOnePlus11(nowMs = 7L)
        assertEquals(DeviceSetupDraft(), DeviceSetupDraft.fromRecord(curatedRecord))
        assertEquals(DeviceSetupDraft(), DeviceSetupDraft.fromRecord(null))

        // 记录 → 通用答案 ↔ 草稿往返一致
        assertEquals(DeviceSetupAnswersFixture.answers, wizardRecord.toGenericAnswers())
        assertNull("精编档案记录不是通用答案", curatedRecord.toGenericAnswers())
    }

    @Test
    fun recordsCarryProfileIdSourceAndTimestamp() {
        val curated = DeviceSetupRecord.curatedOnePlus11(nowMs = 1000L)
        assertEquals("oneplus11", curated.profileId)
        assertEquals("一加", curated.brand)
        assertEquals(true, curated.hasProMode)
        assertEquals(true, curated.hasTelephoto2x)
        assertEquals(DeviceSetupSource.AUTO_DETECTED, curated.source)
        assertEquals(1000L, curated.completedAtEpochMs)

        val wizard = DeviceSetupRecord.fromWizard(GenericDeviceAnswers("其他品牌", false, true), nowMs = 2000L)
        assertEquals("generic", wizard.profileId)
        assertEquals("其他品牌", wizard.brand)
        assertEquals(false, wizard.hasProMode)
        assertEquals(true, wizard.hasTelephoto2x)
        assertEquals(DeviceSetupSource.WIZARD, wizard.source)
        assertEquals(2000L, wizard.completedAtEpochMs)
    }

    @Test
    fun brandOptionsCoverLocalBrandsIncludingFallback() {
        assertEquals(listOf("一加", "小米", "华为", "其他品牌"), GENERIC_BRAND_OPTIONS)
        GENERIC_BRAND_OPTIONS.forEach { option ->
            assertNotNull(DeviceSetupDraft().answerBrand(option).brand)
        }
    }
}

/** 向导答案夹具。 */
private object DeviceSetupAnswersFixture {
    val answers: GenericDeviceAnswers = GenericDeviceAnswers("一加", hasProMode = true, hasTelephoto2x = false)
}
