package org.excelflow.core.mapper;

/**
 * Strategy interface for converting between raw {@link String} cell values
 * and a specific Java type {@code T}.
 *
 * <p>Each implementation handles exactly one target type (or a small family,
 * such as {@code List<?>}). Implementations are registered in
 * {@link TypeConverterRegistry} and resolved at runtime based on the
 * declared field type.
 *
 * <p>Implementations must be <strong>stateless and thread-safe</strong>.
 *
 * @param <T> the Java type this converter produces
 * @see TypeConverterRegistry
 * @see ConversionContext
 * @see DefaultRowMapper
 * @author Hansee Jimenez Perez
 */
public interface TypeConverter<T> {

    /**
     * Converts a raw string cell value to the target Java type.
     *
     * @param context the conversion context containing the raw value, target type,
     *                format, separator, and field metadata
     * @return the converted value, or {@code null} if the raw value is {@code null} or blank
     * @throws org.excelflow.exceptions.core.TypeConversionException if the conversion fails
     */
    T fromString(ConversionContext context);

    /**
     * Converts a Java field value to its string representation for writing to a cell.
     *
     * @param value the field value to convert
     * @return the string representation, or {@code null} if the input is {@code null}
     */
    String toString(T value);
}

