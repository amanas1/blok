package com.instafocus.app

import com.instafocus.app.utils.TimeUtils
import org.junit.Assert.*
import org.junit.Test

/**
 * Модульные тесты для утилит времени.
 */
class TimeUtilsTest {

    @Test
    fun `formatMillis returns correct format for hours and minutes`() {
        val millis = (2 * 60 * 60 * 1000 + 30 * 60 * 1000).toLong() // 2 часа 30 минут
        val result = TimeUtils.formatMillis(millis)
        assertEquals("2 ч. 30 мин.", result)
    }

    @Test
    fun `formatMillis returns correct format for minutes only`() {
        val millis = (30 * 60 * 1000).toLong() // 30 минут
        val result = TimeUtils.formatMillis(millis)
        assertEquals("30 мин.", result)
    }

    @Test
    fun `formatMillis returns correct format for seconds only`() {
        val millis = (45 * 1000).toLong() // 45 секунд
        val result = TimeUtils.formatMillis(millis)
        assertEquals("45 сек.", result)
    }

    @Test
    fun `formatMillis returns zero for zero millis`() {
        val millis = 0L
        val result = TimeUtils.formatMillis(millis)
        assertEquals("0 мин.", result)
    }

    @Test
    fun `formatMillisToTime returns correct time format`() {
        val millis = (1 * 60 * 60 * 1000 + 30 * 60 * 1000 + 45 * 1000).toLong() // 01:30:45
        val result = TimeUtils.formatMillisToTime(millis)
        assertEquals("01:30:45", result)
    }

    @Test
    fun `formatMillisToTime pads with zeros correctly`() {
        val millis = (5 * 60 * 1000 + 3 * 1000).toLong() // 00:05:03
        val result = TimeUtils.formatMillisToTime(millis)
        assertEquals("00:05:03", result)
    }

    @Test
    fun `formatMinutes returns correct format for hours and minutes`() {
        val result = TimeUtils.formatMinutes(90) // 1 час 30 минут
        assertEquals("1 ч. 30 мин.", result)
    }

    @Test
    fun `formatMinutes returns correct format for hours only`() {
        val result = TimeUtils.formatMinutes(120) // 2 часа
        assertEquals("2 ч.", result)
    }

    @Test
    fun `formatMinutes returns correct format for minutes only`() {
        val result = TimeUtils.formatMinutes(45)
        assertEquals("45 мин.", result)
    }

    @Test
    fun `hoursMinutesToTotalMinutes converts correctly`() {
        val result = TimeUtils.hoursMinutesToTotalMinutes(2, 30)
        assertEquals(150, result) // 2 * 60 + 30 = 150 минут
    }

    @Test
    fun `hoursMinutesToTotalMinutes handles zero values`() {
        val result = TimeUtils.hoursMinutesToTotalMinutes(0, 0)
        assertEquals(0, result)
    }
}
