package org.excelflow.core.mapper.converter;

import org.excelflow.core.mapper.ConversionContext;
import org.excelflow.exceptions.core.TypeConversionException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for all built-in {@link org.excelflow.core.mapper.TypeConverter} implementations.
 */
class TypeConverterTest {

    // ── StringTypeConverter ─────────────────────────────────────────────

    @Nested
    class StringTypeConverterTest {

        private final StringTypeConverter converter = new StringTypeConverter();

        @Test
        void testFromStringWithValue() {
            ConversionContext ctx = createContext("hello", String.class, "field");
            assertEquals("hello", converter.fromString(ctx));
        }

        @Test
        void testFromStringWithNull() {
            ConversionContext ctx = createContext(null, String.class, "field");
            assertNull(converter.fromString(ctx));
        }

        @Test
        void testFromStringWithEmpty() {
            ConversionContext ctx = createContext("", String.class, "field");
            assertEquals("", converter.fromString(ctx));
        }

        @Test
        void testToString() {
            assertEquals("hello", converter.toString("hello"));
        }

        @Test
        void testToStringNull() {
            assertNull(converter.toString(null));
        }
    }

    // ── IntegerTypeConverter ────────────────────────────────────────────

    @Nested
    class IntegerTypeConverterTest {

        private final IntegerTypeConverter converter = new IntegerTypeConverter();

        @Test
        void testFromStringValidValue() {
            ConversionContext ctx = createContext("42", Integer.class, "age");
            assertEquals(42, converter.fromString(ctx));
        }

        @Test
        void testFromStringWithNull() {
            ConversionContext ctx = createContext(null, Integer.class, "age");
            assertNull(converter.fromString(ctx));
        }

        @Test
        void testFromStringWithBlank() {
            ConversionContext ctx = createContext("  ", Integer.class, "age");
            assertNull(converter.fromString(ctx));
        }

        @Test
        void testFromStringInvalidValue() {
            ConversionContext ctx = createContext("abc", Integer.class, "age");
            assertThrows(TypeConversionException.class, () -> converter.fromString(ctx));
        }

        @Test
        void testFromStringWithWhitespace() {
            ConversionContext ctx = createContext(" 42 ", Integer.class, "age");
            assertEquals(42, converter.fromString(ctx));
        }

        @Test
        void testToString() {
            assertEquals("42", converter.toString(42));
        }

        @Test
        void testToStringNull() {
            assertNull(converter.toString(null));
        }
    }

    // ── LongTypeConverter ───────────────────────────────────────────────

    @Nested
    class LongTypeConverterTest {

        private final LongTypeConverter converter = new LongTypeConverter();

        @Test
        void testFromStringValidValue() {
            ConversionContext ctx = createContext("9999999999", Long.class, "id");
            assertEquals(9999999999L, converter.fromString(ctx));
        }

        @Test
        void testFromStringWithNull() {
            ConversionContext ctx = createContext(null, Long.class, "id");
            assertNull(converter.fromString(ctx));
        }

        @Test
        void testFromStringInvalidValue() {
            ConversionContext ctx = createContext("not_a_long", Long.class, "id");
            assertThrows(TypeConversionException.class, () -> converter.fromString(ctx));
        }

        @Test
        void testToString() {
            assertEquals("9999999999", converter.toString(9999999999L));
        }

        @Test
        void testToStringNull() {
            assertNull(converter.toString(null));
        }
    }

    // ── DoubleTypeConverter ─────────────────────────────────────────────

    @Nested
    class DoubleTypeConverterTest {

        private final DoubleTypeConverter converter = new DoubleTypeConverter();

        @Test
        void testFromStringValidValue() {
            ConversionContext ctx = createContext("3.14", Double.class, "price");
            assertEquals(3.14, converter.fromString(ctx));
        }

        @Test
        void testFromStringWithNull() {
            ConversionContext ctx = createContext(null, Double.class, "price");
            assertNull(converter.fromString(ctx));
        }

        @Test
        void testFromStringInvalidValue() {
            ConversionContext ctx = createContext("abc", Double.class, "price");
            assertThrows(TypeConversionException.class, () -> converter.fromString(ctx));
        }

        @Test
        void testToString() {
            assertEquals("3.14", converter.toString(3.14));
        }

        @Test
        void testToStringNull() {
            assertNull(converter.toString(null));
        }
    }

    // ── FloatTypeConverter ──────────────────────────────────────────────

    @Nested
    class FloatTypeConverterTest {

        private final FloatTypeConverter converter = new FloatTypeConverter();

        @Test
        void testFromStringValidValue() {
            ConversionContext ctx = createContext("1.5", Float.class, "rate");
            assertEquals(1.5f, converter.fromString(ctx));
        }

        @Test
        void testFromStringWithNull() {
            ConversionContext ctx = createContext(null, Float.class, "rate");
            assertNull(converter.fromString(ctx));
        }

        @Test
        void testFromStringInvalidValue() {
            ConversionContext ctx = createContext("xyz", Float.class, "rate");
            assertThrows(TypeConversionException.class, () -> converter.fromString(ctx));
        }

        @Test
        void testToString() {
            assertEquals("1.5", converter.toString(1.5f));
        }

        @Test
        void testToStringNull() {
            assertNull(converter.toString(null));
        }
    }

    // ── BooleanTypeConverter ────────────────────────────────────────────

    @Nested
    class BooleanTypeConverterTest {

        private final BooleanTypeConverter converter = new BooleanTypeConverter();

        @Test
        void testFromStringTrue() {
            ConversionContext ctx = createContext("true", Boolean.class, "active");
            assertEquals(Boolean.TRUE, converter.fromString(ctx));
        }

        @Test
        void testFromStringFalse() {
            ConversionContext ctx = createContext("false", Boolean.class, "active");
            assertEquals(Boolean.FALSE, converter.fromString(ctx));
        }

        @Test
        void testFromStringCaseInsensitive() {
            ConversionContext ctx = createContext("TRUE", Boolean.class, "active");
            assertEquals(Boolean.TRUE, converter.fromString(ctx));
        }

        @Test
        void testFromStringWithNull() {
            ConversionContext ctx = createContext(null, Boolean.class, "active");
            assertNull(converter.fromString(ctx));
        }

        @Test
        void testFromStringInvalidValue() {
            ConversionContext ctx = createContext("yes", Boolean.class, "active");
            assertThrows(TypeConversionException.class, () -> converter.fromString(ctx));
        }

        @Test
        void testToString() {
            assertEquals("true", converter.toString(true));
        }

        @Test
        void testToStringNull() {
            assertNull(converter.toString(null));
        }
    }

    // ── BigDecimalTypeConverter ─────────────────────────────────────────

    @Nested
    class BigDecimalTypeConverterTest {

        private final BigDecimalTypeConverter converter = new BigDecimalTypeConverter();

        @Test
        void testFromStringWithoutFormat() {
            ConversionContext ctx = createContext("123.45", java.math.BigDecimal.class, "amount");
            assertEquals(new java.math.BigDecimal("123.45"), converter.fromString(ctx));
        }

        @Test
        void testFromStringWithFormat() {
            ConversionContext ctx = new ConversionContext(
                    "1,234.56", java.math.BigDecimal.class, java.math.BigDecimal.class,
                    "amount", "#,##0.00", ",");
            assertEquals(0, new java.math.BigDecimal("1234.56").compareTo(converter.fromString(ctx)));
        }

        @Test
        void testFromStringWithNull() {
            ConversionContext ctx = createContext(null, java.math.BigDecimal.class, "amount");
            assertNull(converter.fromString(ctx));
        }

        @Test
        void testFromStringInvalidValue() {
            ConversionContext ctx = createContext("not_a_number", java.math.BigDecimal.class, "amount");
            assertThrows(TypeConversionException.class, () -> converter.fromString(ctx));
        }

        @Test
        void testToString() {
            assertEquals("123.45", converter.toString(new java.math.BigDecimal("123.45")));
        }

        @Test
        void testToStringNull() {
            assertNull(converter.toString(null));
        }
    }

    // ── LocalDateTypeConverter ──────────────────────────────────────────

    @Nested
    class LocalDateTypeConverterTest {

        private final LocalDateTypeConverter converter = new LocalDateTypeConverter();

        @Test
        void testFromStringWithFormat() {
            ConversionContext ctx = new ConversionContext(
                    "15/03/2026", java.time.LocalDate.class, java.time.LocalDate.class,
                    "birthdate", "dd/MM/yyyy", ",");
            assertEquals(java.time.LocalDate.of(2026, 3, 15), converter.fromString(ctx));
        }

        @Test
        void testFromStringWithNull() {
            ConversionContext ctx = new ConversionContext(
                    null, java.time.LocalDate.class, java.time.LocalDate.class,
                    "birthdate", "dd/MM/yyyy", ",");
            assertNull(converter.fromString(ctx));
        }

        @Test
        void testFromStringWithoutFormatThrowsException() {
            ConversionContext ctx = createContext("2026-03-15", java.time.LocalDate.class, "birthdate");
            TypeConversionException exception = assertThrows(
                    TypeConversionException.class, () -> converter.fromString(ctx));
            assertTrue(exception.getMessage().contains("birthdate"));
        }

        @Test
        void testFromStringInvalidValue() {
            ConversionContext ctx = new ConversionContext(
                    "not_a_date", java.time.LocalDate.class, java.time.LocalDate.class,
                    "birthdate", "dd/MM/yyyy", ",");
            assertThrows(TypeConversionException.class, () -> converter.fromString(ctx));
        }

        @Test
        void testToString() {
            assertEquals("2026-03-15", converter.toString(java.time.LocalDate.of(2026, 3, 15)));
        }

        @Test
        void testToStringNull() {
            assertNull(converter.toString(null));
        }
    }

    // ── Helper ──────────────────────────────────────────────────────────

    private static ConversionContext createContext(String rawValue, Class<?> targetType, String fieldName) {
        return new ConversionContext(rawValue, targetType, targetType, fieldName, "", ",");
    }
}

