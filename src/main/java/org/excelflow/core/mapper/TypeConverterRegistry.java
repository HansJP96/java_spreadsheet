package org.excelflow.core.mapper;

import org.excelflow.exceptions.core.TypeConversionException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Registry that maps Java types to their corresponding {@link TypeConverter}
 * implementations.
 *
 * <p>The registry is populated during construction (built-in converters) and
 * can be extended with custom converters via {@link #register(Class, TypeConverter)}.
 *
 * <p>If {@link #resolve(Class)} is called with an unregistered type, a
 * {@link TypeConversionException} is thrown — no silent fallback occurs.
 *
 * @see TypeConverter
 * @see DefaultRowMapper
 * @author Hansee Jimenez Perez
 */
public class TypeConverterRegistry {

    private final Map<Class<?>, TypeConverter<?>> converters = new LinkedHashMap<>();

    /**
     * Registers a converter for the given type.
     *
     * @param type      the Java type this converter handles
     * @param converter the converter instance
     * @param <T>       the target type
     */
    public <T> void register(Class<T> type, TypeConverter<T> converter) {
        converters.put(type, converter);
    }

    /**
     * Registers a converter for a raw/wildcard type such as {@code List.class}.
     *
     * <p>This overload bypasses generic type checking and is intended for
     * parameterized types whose converters handle the generic resolution
     * internally (e.g., {@link org.excelflow.core.mapper.converter.ListTypeConverter}).
     *
     * @param type      the raw Java type this converter handles
     * @param converter the converter instance
     */
    @SuppressWarnings("unchecked")
    public void registerRaw(Class<?> type, TypeConverter<?> converter) {
        converters.put(type, converter);
    }

    /**
     * Resolves the converter for the given type.
     *
     * @param type the Java type to convert to
     * @return the registered converter
     * @throws TypeConversionException if no converter is registered for the type
     */
    @SuppressWarnings("unchecked")
    public <T> TypeConverter<T> resolve(Class<T> type) {
        TypeConverter<T> converter = (TypeConverter<T>) converters.get(type);
        if (converter == null) {
            throw new TypeConversionException("error.conversion.type.unsupported", type.getName());
        }
        return converter;
    }

    /**
     * Returns an unmodifiable view of the registered types.
     *
     * @return the set of registered types
     */
    public Set<Class<?>> registeredTypes() {
        return Collections.unmodifiableSet(converters.keySet());
    }
}


