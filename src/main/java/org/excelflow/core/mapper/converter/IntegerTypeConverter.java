package org.excelflow.core.mapper.converter;

import org.excelflow.core.mapper.ConversionContext;
import org.excelflow.core.mapper.TypeConverter;
import org.excelflow.exceptions.core.TypeConversionException;

/**
 * {@link TypeConverter} for {@link Integer} fields.
 *
 * <p>Parses the raw cell value using {@link Integer#valueOf(String)}.
 * Returns {@code null} for {@code null} or blank values.
 *
 * @author Hansee Jimenez Perez
 */
public class IntegerTypeConverter implements TypeConverter<Integer> {

    @Override
    public Integer fromString(ConversionContext context) {
        if (context.rawValue() == null || context.rawValue().isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(context.rawValue().trim());
        } catch (NumberFormatException e) {
            throw new TypeConversionException(e, "error.conversion.value",
                    context.rawValue(), Integer.class.getSimpleName(), context.fieldName());
        }
    }

    @Override
    public String toString(Integer value) {
        return value == null ? null : value.toString();
    }
}

