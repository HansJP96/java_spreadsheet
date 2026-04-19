package org.excelflow.core.mapper.converter;

import org.excelflow.core.mapper.ConversionContext;
import org.excelflow.core.mapper.TypeConverter;
import org.excelflow.exceptions.core.TypeConversionException;

/**
 * {@link TypeConverter} for {@link Boolean} fields.
 *
 * <p>Accepts case-insensitive {@code "true"} / {@code "false"} values.
 * Returns {@code null} for {@code null} or blank values.
 * Throws {@link TypeConversionException} for any other value.
 *
 * @author Hansee Jimenez Perez
 */
public class BooleanTypeConverter implements TypeConverter<Boolean> {

    @Override
    public Boolean fromString(ConversionContext context) {
        if (context.rawValue() == null || context.rawValue().isBlank()) {
            return null;
        }
        String trimmed = context.rawValue().trim().toLowerCase();
        if ("true".equalsIgnoreCase(trimmed)) {
            return Boolean.TRUE;
        }
        if ("false".equalsIgnoreCase(trimmed)) {
            return Boolean.FALSE;
        }
        throw new TypeConversionException("error.conversion.value",
                context.rawValue(), Boolean.class.getSimpleName(), context.fieldName());
    }

    @Override
    public String toString(Boolean value) {
        return value == null ? null : value.toString();
    }
}

