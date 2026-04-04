package org.excelflow.core.mapper.converter;

import org.excelflow.core.mapper.ConversionContext;
import org.excelflow.core.mapper.TypeConverterRegistry;
import org.excelflow.core.ExcelProcessorFactory;
import org.excelflow.exceptions.core.TypeConversionException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ListTypeConverter}.
 */
class ListTypeConverterTest {

    private static TypeConverterRegistry registry;
    private static ListTypeConverter converter;

    @SuppressWarnings("unused")
    static class ListModel {
        private List<String> tags;
        private List<Integer> numbers;
        @SuppressWarnings("rawtypes")
        private List rawList;
    }

    @BeforeAll
    static void setUp() {
        registry = ExcelProcessorFactory.createDefaultRegistry();
        converter = new ListTypeConverter(registry);
    }

    @Test
    void testFromStringListOfStrings() throws Exception {
        Type genericType = getFieldGenericType("tags");
        ConversionContext ctx = new ConversionContext(
                "a,b,c", List.class, genericType, "tags", "", ",");
        List<?> result = converter.fromString(ctx);

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("a", result.get(0));
        assertEquals("b", result.get(1));
        assertEquals("c", result.get(2));
    }

    @Test
    void testFromStringListOfIntegers() throws Exception {
        Type genericType = getFieldGenericType("numbers");
        ConversionContext ctx = new ConversionContext(
                "1,2,3", List.class, genericType, "numbers", "", ",");
        List<?> result = converter.fromString(ctx);

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(1, result.get(0));
        assertEquals(2, result.get(1));
        assertEquals(3, result.get(2));
    }

    @Test
    void testFromStringWithCustomSeparator() throws Exception {
        Type genericType = getFieldGenericType("tags");
        ConversionContext ctx = new ConversionContext(
                "a;b;c", List.class, genericType, "tags", "", ";");
        List<?> result = converter.fromString(ctx);

        assertNotNull(result);
        assertEquals(3, result.size());
    }

    @Test
    void testFromStringWithNullValue() throws Exception {
        Type genericType = getFieldGenericType("tags");
        ConversionContext ctx = new ConversionContext(
                null, List.class, genericType, "tags", "", ",");
        assertTrue(converter.fromString(ctx).isEmpty());
    }

    @Test
    void testFromStringWithBlankValue() throws Exception {
        Type genericType = getFieldGenericType("tags");
        ConversionContext ctx = new ConversionContext(
                "  ", List.class, genericType, "tags", "", ",");
        assertTrue(converter.fromString(ctx).isEmpty());
    }

    @Test
    void testFromStringRawTypeThrowsException() throws Exception {
        Type genericType = getFieldGenericType("rawList");
        ConversionContext ctx = new ConversionContext(
                "a,b,c", List.class, genericType, "rawList", "", ",");

        TypeConversionException exception = assertThrows(
                TypeConversionException.class, () -> converter.fromString(ctx));
        assertTrue(exception.getMessage().contains("rawList"));
    }

    @Test
    void testFromStringWithErrorAtSpecificIndex() throws Exception {
        Type genericType = getFieldGenericType("numbers");
        ConversionContext ctx = new ConversionContext(
                "1,abc,3,xyz", List.class, genericType, "numbers", "", ",");

        TypeConversionException exception = assertThrows(
                TypeConversionException.class, () -> converter.fromString(ctx));
        String message = exception.getMessage();
        assertTrue(message.contains("[index 1]"), "Should report error at index 1");
        assertTrue(message.contains("[index 3]"), "Should report error at index 3");
    }

    @Test
    void testToString() {
        List<String> list = List.of("a", "b", "c");
        assertEquals("a,b,c", converter.toString(list));
    }

    @Test
    void testToStringNull() {
        assertNull(converter.toString(null));
    }

    private static Type getFieldGenericType(String fieldName) throws NoSuchFieldException {
        Field field = ListModel.class.getDeclaredField(fieldName);
        return field.getGenericType();
    }
}

