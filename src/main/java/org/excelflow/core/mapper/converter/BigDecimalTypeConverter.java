package org.excelflow.core.mapper.converter;

import org.excelflow.core.mapper.ConversionContext;
import org.excelflow.core.mapper.TypeConverter;
import org.excelflow.exceptions.core.TypeConversionException;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.ParseException;

/**
 * {@link TypeConverter} for {@link BigDecimal} fields.
 *
 * <p>If a {@code format} is specified in {@code @ExcelMapper(format = "...")},
 * the value is parsed using a {@link DecimalFormat} with
 * {@link DecimalFormat#setParseBigDecimal(boolean)} enabled.
 * Otherwise, the value is parsed directly via {@link BigDecimal#BigDecimal(String)}.
 *
 * <p>Returns {@code null} for {@code null} or blank values.
 *
 * @author Hansee Jimenez Perez
 */
public class BigDecimalTypeConverter implements TypeConverter<BigDecimal> {

    @Override
    public BigDecimal fromString(ConversionContext context) {
        if (context.rawValue() == null || context.rawValue().isBlank()) {
            return null;
        }
        String trimmed = context.rawValue().trim();
        try {
            if (context.format() != null && !context.format().isBlank()) {
                return parseWithFormat(trimmed, context.format());
            }
            return new BigDecimal(trimmed);
        } catch (NumberFormatException | ParseException e) {
            throw new TypeConversionException(e, "error.conversion.value",
                    context.rawValue(), BigDecimal.class.getSimpleName(), context.fieldName());
        }
    }

    @Override
    public String toString(BigDecimal value) {
        return value == null ? null : value.toPlainString();
    }

    private BigDecimal parseWithFormat(String value, String format) throws ParseException {
        DecimalFormat decimalFormat = new DecimalFormat(format);
        decimalFormat.setParseBigDecimal(true);
        return (BigDecimal) decimalFormat.parse(value);
    }
}

