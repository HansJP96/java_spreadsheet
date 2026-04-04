package org.excelflow.core.mapper;

import org.excelflow.core.ExcelProcessorFactory;
import org.excelflow.exceptions.core.TypeConversionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link TypeConverterRegistry}.
 */
class TypeConverterRegistryTest {

    private TypeConverterRegistry registry;

    @BeforeEach
    void setUp() {
        registry = ExcelProcessorFactory.createDefaultRegistry();
    }

    @Test
    void testResolveStringConverter() {
        assertNotNull(registry.resolve(String.class));
    }

    @Test
    void testResolveIntegerConverter() {
        assertNotNull(registry.resolve(Integer.class));
    }

    @Test
    void testResolveLongConverter() {
        assertNotNull(registry.resolve(Long.class));
    }

    @Test
    void testResolveDoubleConverter() {
        assertNotNull(registry.resolve(Double.class));
    }

    @Test
    void testResolveFloatConverter() {
        assertNotNull(registry.resolve(Float.class));
    }

    @Test
    void testResolveBooleanConverter() {
        assertNotNull(registry.resolve(Boolean.class));
    }

    @Test
    void testResolveBigDecimalConverter() {
        assertNotNull(registry.resolve(BigDecimal.class));
    }

    @Test
    void testResolveLocalDateConverter() {
        assertNotNull(registry.resolve(LocalDate.class));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testResolveListConverter() {
        assertNotNull(registry.resolve((Class) List.class));
    }

    @Test
    void testResolveUnsupportedTypeThrowsException() {
        TypeConversionException exception = assertThrows(
                TypeConversionException.class,
                () -> registry.resolve(byte[].class)
        );
        assertTrue(exception.getMessage().contains("byte[]") || exception.getMessage().contains("[B"));
    }

    @Test
    void testRegisteredTypesContainsAllBuiltIns() {
        var types = registry.registeredTypes();
        assertTrue(types.contains(String.class));
        assertTrue(types.contains(Integer.class));
        assertTrue(types.contains(Long.class));
        assertTrue(types.contains(Double.class));
        assertTrue(types.contains(Float.class));
        assertTrue(types.contains(Boolean.class));
        assertTrue(types.contains(BigDecimal.class));
        assertTrue(types.contains(LocalDate.class));
        assertTrue(types.contains(List.class));
        assertEquals(9, types.size());
    }

    @Test
    void testCustomConverterRegistration() {
        TypeConverterRegistry customRegistry = new TypeConverterRegistry();
        customRegistry.register(String.class, new TypeConverter<>() {
            @Override
            public String fromString(ConversionContext context) {
                return "custom:" + context.rawValue();
            }

            @Override
            public String toString(String value) {
                return value;
            }
        });

        ConversionContext ctx = new ConversionContext("test", String.class, String.class, "field", "", ",");
        assertEquals("custom:test", customRegistry.resolve(String.class).fromString(ctx));
    }
}

