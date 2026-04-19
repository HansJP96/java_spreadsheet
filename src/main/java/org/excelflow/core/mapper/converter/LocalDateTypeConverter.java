package org.excelflow.core.mapper.converter;

import org.excelflow.core.mapper.ConversionContext;
import org.excelflow.core.mapper.TypeConverter;
import org.excelflow.exceptions.core.TypeConversionException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * {@link TypeConverter} for {@link LocalDate} fields.
 *
 * <p>A {@code format} pattern <strong>must</strong> be specified via
 * {@code @ExcelMapper(format = "dd/MM/yyyy")}. If the format is missing,
 * a {@link TypeConversionException} is thrown at conversion time.
 *
 * <p>Returns {@code null} for {@code null} or blank values.
 *
 * @author Hansee Jimenez Perez
 */
public class LocalDateTypeConverter implements TypeConverter<LocalDate> {

    @Override
    public LocalDate fromString(ConversionContext context) {
        if (context.rawValue() == null || context.rawValue().isBlank()) {
            return null;
        }
        if (context.format() == null || context.format().isBlank()) {
            throw new TypeConversionException("error.conversion.localdate.format.required",
                    context.fieldName());
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(context.format());
            return LocalDate.parse(context.rawValue().trim(), formatter);
        } catch (DateTimeParseException e) {
            throw new TypeConversionException(e, "error.conversion.value",
                    context.rawValue(), LocalDate.class.getSimpleName(), context.fieldName());
        }
    }

    @Override
    public String toString(LocalDate value) {
        return value == null ? null : value.toString();
    }
}

