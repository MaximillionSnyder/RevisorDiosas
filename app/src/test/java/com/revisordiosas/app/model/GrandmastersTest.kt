package com.revisordiosas.app.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GrandmastersTest {

    @Test
    fun `el escenario dura 78 turnos con tres anos de 24`() {
        assertEquals(78, Grandmasters.TOTAL_TURNS)
        assertEquals(24, CareerYear.JUNIOR.range.count())
        assertEquals(24, CareerYear.CLASSIC.range.count())
        assertEquals(24, CareerYear.SENIOR.range.count())
        assertEquals(6, CareerYear.FINAL.range.count())
        assertEquals(CareerYear.JUNIOR, Grandmasters.yearFor(1))
        assertEquals(CareerYear.JUNIOR, Grandmasters.yearFor(24))
        assertEquals(CareerYear.CLASSIC, Grandmasters.yearFor(25))
        assertEquals(CareerYear.SENIOR, Grandmasters.yearFor(49))
        assertEquals(CareerYear.SENIOR, Grandmasters.yearFor(72))
        assertEquals(CareerYear.FINAL, Grandmasters.yearFor(73))
        assertEquals(CareerYear.FINAL, Grandmasters.yearFor(78))
    }

    @Test
    fun `el calendario empieza en enero y Make Debut cae en junio segunda mitad`() {
        assertEquals("Enero · 1.ª mitad", Grandmasters.calendarLabel(1))
        assertEquals("Enero · 2.ª mitad", Grandmasters.calendarLabel(2))
        assertEquals("Junio · 2.ª mitad", Grandmasters.calendarLabel(12))
        assertEquals("Diciembre · 1.ª mitad", Grandmasters.calendarLabel(23))
        assertEquals("Diciembre · 2.ª mitad", Grandmasters.calendarLabel(24))
        assertEquals("Marzo · 2.ª mitad", Grandmasters.calendarLabel(30))
        assertEquals("Junio · 2.ª mitad", Grandmasters.calendarLabel(36))
        assertEquals("Marzo · 2.ª mitad", Grandmasters.calendarLabel(54))
        assertEquals("Diciembre · 2.ª mitad", Grandmasters.calendarLabel(72))
        assertNull(Grandmasters.calendarLabel(73))
        assertNull(Grandmasters.calendarLabel(78))
        assertEquals("Hoy · Make Debut", Grandmasters.focusText(12))
        assertEquals("Recta final · turno extra 3 de 5", Grandmasters.dateLine(75))
        assertEquals("Final de Grandmasters", Grandmasters.dateLine(78))
    }

    @Test
    fun `hitos y carreras especiales coinciden con la investigacion`() {
        assertEquals("Make Debut", Grandmasters.todayTitle(12))
        assertEquals("GUR", Grandmasters.todayTitle(24))
        assertEquals("WBC", Grandmasters.todayTitle(48))
        assertEquals("SWBC", Grandmasters.todayTitle(72))
        assertEquals("Elección de diosa", Grandmasters.todayTitle(77))
        assertEquals("Final de Grandmasters", Grandmasters.todayTitle(78))
        assertTrue(Grandmasters.isSummerCamp(37))
        assertTrue(Grandmasters.isSummerCamp(40))
        assertTrue(Grandmasters.isSummerCamp(61))
        assertTrue(Grandmasters.isSummerCamp(64))
        assertFalse(Grandmasters.isSummerCamp(36))
        assertFalse(Grandmasters.isSummerCamp(65))
        assertEquals("Campamento de verano", Grandmasters.todayTitle(38))
        assertNull(Grandmasters.todayTitle(13))

        assertEquals(24, Grandmasters.nextMilestone(13)?.turn)
        assertEquals(37, Grandmasters.nextMilestone(24)?.turn)
        assertEquals(78, Grandmasters.nextMilestone(77)?.turn)
        assertNull(Grandmasters.nextMilestone(78))
        assertEquals("GUR (Grow Up Race)", Grandmasters.specialRace(24))
        assertEquals("WBC (World Breeders' Cup)", Grandmasters.specialRace(48))
        assertEquals("SWBC (Super World Breeders' Cup)", Grandmasters.specialRace(72))
        assertEquals("Final de Grandmasters", Grandmasters.specialRace(78))
        assertNull(Grandmasters.specialRace(30))
    }

    @Test
    fun `los turnos extra y la final no tienen mes`() {
        assertEquals("Recta final · turno extra 1 de 5", Grandmasters.dateLine(73))
        assertEquals("Recta final · turno extra 5 de 5", Grandmasters.dateLine(77))
        assertEquals("Final de Grandmasters", Grandmasters.dateLine(78))
    }
}
