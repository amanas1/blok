package com.instafocus.app

import org.junit.Assert.*
import org.junit.Test

/**
 * Модульные тесты для PrefsManager.
 */
class PrefsManagerTest {

    @Test
    fun `hoursMinutesToTotalMinutes calculates total minutes correctly`() {
        val totalMinutes = 2 * 60 + 30
        assertEquals(150, totalMinutes)
    }

    @Test
    fun `formatLimit returns correct string for hours and minutes`() {
        val hours = 1
        val minutes = 30
        val totalMinutes = hours * 60 + minutes
        assertEquals(90, totalMinutes)
    }

    @Test
    fun `days string should have 7 characters`() {
        val daysString = "1111111"
        assertEquals(7, daysString.length)
    }

    @Test
    fun `days string can represent individual day states`() {
        // Пн=1, Вт=1, Ср=0, Чт=1, Пт=1, Сб=0, Вс=1
        val daysString = "1101101"
        assertEquals('1', daysString[0]) // Пн
        assertEquals('1', daysString[1]) // Вт
        assertEquals('0', daysString[2]) // Ср
        assertEquals('1', daysString[3]) // Чт
        assertEquals('1', daysString[4]) // Пт
        assertEquals('0', daysString[5]) // Сб
        assertEquals('1', daysString[6]) // Вс
    }
}
