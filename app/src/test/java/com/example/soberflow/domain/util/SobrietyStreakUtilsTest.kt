package com.example.soberflow.domain.util

import com.example.soberflow.domain.model.DailyRecord
import com.example.soberflow.domain.model.DailyRecordStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class SobrietyStreakUtilsTest {

    @Test
    fun calculatesCurrentAndBestFromContiguousPersistedDays() {
        val records = listOf(
            record(10, DailyRecordStatus.IS_SOBER),
            record(11, DailyRecordStatus.IS_SOBER),
            record(12, DailyRecordStatus.HAS_RELAPSE),
            record(13, DailyRecordStatus.IS_SOBER),
            record(14, DailyRecordStatus.IS_SOBER)
        )

        assertEquals(2L to 2L, SobrietyStreakUtils.calculateStreaks(records, 15, false))
        assertEquals(0L to 2L, SobrietyStreakUtils.calculateStreaks(records, 15, true))
    }

    @Test
    fun gapsBreakHistoricalStreaks() {
        val records = listOf(
            record(10, DailyRecordStatus.IS_SOBER),
            record(12, DailyRecordStatus.IS_SOBER)
        )

        assertEquals(1L to 1L, SobrietyStreakUtils.calculateStreaks(records, 13, false))
    }

    private fun record(day: Long, status: DailyRecordStatus) = DailyRecord(
        counterId = 1,
        dateEpochDay = day,
        status = status
    )
}
