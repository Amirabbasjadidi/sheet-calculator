package com.daryapolymer.sc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalcTest {
    @Test fun hdpeSheet() {
        // 100 cm × 50 cm × 0.05 mm HDPE (0.95) = 23.75 g
        val r = calculate(0.95, 0.05, ThicknessUnit.MM, 100.0, 50.0, SizeUnit.CM, quantity = 1000.0)!!
        assertEquals(23.75, r.sheetGrams, 1e-9)
        assertEquals(1000 / 23.75, r.sheetsPerKg, 1e-9)
        assertEquals(47.5, r.gsm, 1e-9)
        assertEquals(23.75, r.totalKg!!, 1e-9)
    }

    @Test fun unitsAgree() {
        val a = calculate(1.15, 50.0, ThicknessUnit.UM, 1.0, 0.5, SizeUnit.M)!!
        val b = calculate(1.15, 0.05, ThicknessUnit.MM, 1000.0, 500.0, SizeUnit.MM)!!
        assertEquals(a.sheetGrams, b.sheetGrams, 1e-9)
        assertNull(a.totalKg)
    }

    @Test fun rejectsNonPositive() {
        assertNull(calculate(0.95, 0.0, ThicknessUnit.MM, 1.0, 1.0, SizeUnit.CM))
        assertNull(calculate(-1.0, 1.0, ThicknessUnit.MM, 1.0, 1.0, SizeUnit.CM))
    }

    @Test fun parsing() {
        assertEquals(12.5, parseNumber("۱۲٫۵")!!, 0.0)
        assertEquals(12.5, parseNumber(" 12,5 ")!!, 0.0)
        assertEquals(0.5, parseNumber(".5")!!, 0.0)
        assertNull(parseNumber(""))
        assertNull(parseNumber("NaN"))
        assertNull(parseNumber("1e9"))
        assertNull(parseNumber("1.2.3"))
    }

    @Test fun formatting() {
        assertEquals("1,234.5", fmt(1234.5))
        assertEquals("42", fmt(42.0))
    }
}
