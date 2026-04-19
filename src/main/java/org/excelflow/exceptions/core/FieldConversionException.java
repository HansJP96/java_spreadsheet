package org.excelflow.exceptions.core;

import org.excelflow.exceptions.ExcelException;

/**
 * Thrown when the conversion of a single field fails during POJO mapping.
 *
 * <p>Contains the field name and the original conversion error message.
 * Multiple instances of this exception are aggregated by
 * {@link RowMappingException} to provide a consolidated error report.
 *
 * @see RowMappingException
 * @see TypeConversionException
 * @author Hansee Jimenez Perez
 */
public class FieldConversionException extends ExcelException {

    private final String fieldName;

    /**
     * Creates an exception for a field conversion failure.
     *
     * @param fieldName the name of the field that failed to convert
     * @param cause     the underlying {@link TypeConversionException}
     */
    public FieldConversionException(String fieldName, Throwable cause) {
        super(cause, "error.conversion.field", fieldName, cause.getMessage());
        this.fieldName = fieldName;
    }

    /**
     * Returns the name of the field that failed to convert.
     *
     * @return the field name
     */
    public String getFieldName() {
        return fieldName;
    }
}

