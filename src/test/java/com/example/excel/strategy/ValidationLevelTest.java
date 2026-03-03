package com.example.excel.strategy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * ValidationLevel 测试
 */
class ValidationLevelTest {

    @Test
    void testEnumValues() {
        ValidationLevel[] levels = ValidationLevel.values();

        assertEquals(3, levels.length);
        assertEquals(ValidationLevel.BASIC, levels[0]);
        assertEquals(ValidationLevel.STRICT, levels[1]);
        assertEquals(ValidationLevel.CUSTOM, levels[2]);
    }

    @Test
    void testEnumValueOf() {
        assertEquals(ValidationLevel.BASIC, ValidationLevel.valueOf("BASIC"));
        assertEquals(ValidationLevel.STRICT, ValidationLevel.valueOf("STRICT"));
        assertEquals(ValidationLevel.CUSTOM, ValidationLevel.valueOf("CUSTOM"));
    }

    @Test
    void testEnumValueOfCaseSensitive() {
        assertThrows(IllegalArgumentException.class, () -> ValidationLevel.valueOf("basic"));
        assertThrows(IllegalArgumentException.class, () -> ValidationLevel.valueOf("Basic"));
        assertThrows(IllegalArgumentException.class, () -> ValidationLevel.valueOf("INVALID"));
    }

    @Test
    void testEnumToString() {
        assertEquals("BASIC", ValidationLevel.BASIC.toString());
        assertEquals("STRICT", ValidationLevel.STRICT.toString());
        assertEquals("CUSTOM", ValidationLevel.CUSTOM.toString());
    }

    @Test
    void testEnumName() {
        assertEquals("BASIC", ValidationLevel.BASIC.name());
        assertEquals("STRICT", ValidationLevel.STRICT.name());
        assertEquals("CUSTOM", ValidationLevel.CUSTOM.name());
    }

    @Test
    void testEnumOrdinal() {
        assertEquals(0, ValidationLevel.BASIC.ordinal());
        assertEquals(1, ValidationLevel.STRICT.ordinal());
        assertEquals(2, ValidationLevel.CUSTOM.ordinal());
    }
}