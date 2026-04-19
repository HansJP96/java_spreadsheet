package org.excelflow.core.mapper.converter;

import org.excelflow.core.mapper.ConversionContext;
import org.excelflow.core.mapper.TypeConverter;

/**
 * {@link TypeConverter} for {@link String} fields.
 *
 * <p>Pass-through implementation: returns the raw cell value as-is.
 *
 * @author Hansee Jimenez Perez
 */
public class StringTypeConverter implements TypeConverter<String> {

    @Override
    public String fromString(ConversionContext context) {
        return context.rawValue();
    }

    @Override
    public String toString(String value) {
        return value;
    }
}

