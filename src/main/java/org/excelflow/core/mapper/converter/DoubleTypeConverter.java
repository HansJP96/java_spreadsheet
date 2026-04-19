package org.excelflow.core.mapper.converter;

import org.excelflow.core.mapper.ConversionContext;
import org.excelflow.core.mapper.TypeConverter;
import org.excelflow.exceptions.core.TypeConversionException;

/**
 * {@link TypeConverter} for {@link Double} fields.
 *
 * <p>Parses the raw cell value using {@link Double#valueOf(String)}.
 * Returns {@code null} for {@code null} or blank values.
 *
 * @author Hansee Jimenez Perez
 */
public class DoubleTypeConverter implements TypeConverter<Double> {

    @Override
    public Double fromString(ConversionContext context) {
        if (context.rawValue() == null || context.rawValue().isBlank()) {
            return null;
        }
        try {
            return Double.valueOf(context.rawValue().trim());
        } catch (NumberFormatException e) {
            throw new TypeConversionException(e, "error.conversion.value",
                    context.rawValue(), Double.class.getSimpleName(), context.fieldName());
        }
    }

    @Override
    public String toString(Double value) {
        return value == null ? null : value.toString();
    }
}

