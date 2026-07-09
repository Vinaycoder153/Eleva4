package com.studentgrowthos.app.domain

import com.studentgrowthos.app.data.local.entity.SubjectEntity
import com.studentgrowthos.app.domain.repository.SubjectAttendanceSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class SubjectAttendanceSummaryTest {

    private fun subject(required: Int = 75) =
        SubjectEntity(id = "s1", userId = "u1", name = "Maths", requiredAttendancePercent = required)

    @Test
    fun `zero classes recorded defaults to 100 percent, no divide by zero`() {
        val summary = SubjectAttendanceSummary(subject(), presentCount = 0, totalCount = 0)
        assertEquals(100.0, summary.percentage, 0.001)
        assertEquals(0, summary.classesNeededToReachTarget())
    }

    @Test
    fun `already above target needs zero more classes`() {
        val summary = SubjectAttendanceSummary(subject(75), presentCount = 9, totalCount = 10)
        assertEquals(0, summary.classesNeededToReachTarget())
    }

    @Test
    fun `below target computes classes needed to catch up`() {
        // 5/10 = 50%, target 75% -> need consecutive presents until ratio clears 75%
        val summary = SubjectAttendanceSummary(subject(75), presentCount = 5, totalCount = 10)
        val needed = summary.classesNeededToReachTarget()
        val finalPct = (5 + needed).toDouble() / (10 + needed) * 100
        assert(finalPct >= 75.0)
    }
}
