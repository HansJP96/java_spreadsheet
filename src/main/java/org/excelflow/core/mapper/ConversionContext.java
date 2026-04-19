package org.excelflow.core.mapper;

import java.lang.reflect.Type;

/**
 * Immutable context record carrying all metadata required for a single
 * field-level type conversion.
 *
 * <p>Instances are built per-field by {@link DefaultRowMapper} and passed
 * to {@link TypeConverter#fromString(ConversionContext)}.
 *
 * @param rawValue    the raw string value read from the cell (may be {@code null} or empty)
 * @param targetType  the declared field type (e.g., {@code Integer.class}, {@code List.class})
 * @param genericType the generic type from {@code Field.getGenericType()}, used to resolve
 *                    parameterized types such as {@code List<Integer>}
 * @param fieldName   the name of the Java field being populated (used in error messages)
 * @param format      the optional format pattern from {@code @ExcelMapper(format = "...")}
 * @param separator   the separator from {@code @ExcelMapper(separator = "...")}, defaults to ","
 * @author Hansee Jimenez Perez
 */
public record ConversionContext(
        String rawValue,
        Class<?> targetType,
        Type genericType,
        String fieldName,
        String format,
        String separator
) {
}

