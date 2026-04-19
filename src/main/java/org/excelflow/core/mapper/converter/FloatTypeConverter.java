package org.excelflow.core.mapper.converter;

import org.excelflow.core.mapper.ConversionContext;
import org.excelflow.core.mapper.TypeConverter;
import org.excelflow.exceptions.core.TypeConversionException;

/**
 * {@link TypeConverter} for {@link Float} fields.
 *
 * <p>Parses the raw cell value using {@link Float#valueOf(String)}.
 * Returns {@code null} for {@code null} or blank values.
 *
 * @author Hansee Jimenez Perez
 */
public class FloatTypeConverter implements TypeConverter<Float> {

    @Override
    public Float fromString(ConversionContext context) {
        if (context.rawValue() == null || context.rawValue().isBlank()) {
            return null;
        }
        try {
            return Float.valueOf(context.rawValue().trim());
        } catch (NumberFormatException e) {
            throw new TypeConversionException(e, "error.conversion.value",
                    context.rawValue(), Float.class.getSimpleName(), context.fieldName());
        }
    }

    @Override
    public String toString(Float value) {
        return value == null ? null : value.toString();
    }
}

