package org.excelflow.core.mapper.converter;

import org.excelflow.core.mapper.ConversionContext;
import org.excelflow.core.mapper.TypeConverter;
import org.excelflow.exceptions.core.TypeConversionException;

/**
 * {@link TypeConverter} for {@link Long} fields.
 *
 * <p>Parses the raw cell value using {@link Long#valueOf(String)}.
 * Returns {@code null} for {@code null} or blank values.
 *
 * @author Hansee Jimenez Perez
 */
public class LongTypeConverter implements TypeConverter<Long> {

    @Override
    public Long fromString(ConversionContext context) {
        if (context.rawValue() == null || context.rawValue().isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(context.rawValue().trim());
        } catch (NumberFormatException e) {
            throw new TypeConversionException(e, "error.conversion.value",
                    context.rawValue(), Long.class.getSimpleName(), context.fieldName());
        }
    }

    @Override
    public String toString(Long value) {
        return value == null ? null : value.toString();
    }
}

