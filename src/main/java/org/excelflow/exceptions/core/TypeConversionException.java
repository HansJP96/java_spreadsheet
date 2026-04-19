package org.excelflow.exceptions.core;

import org.excelflow.exceptions.ExcelException;

/**
 * Thrown when a raw cell value cannot be converted to the target Java type.
 *
 * <p>This is an internal exception thrown by individual
 * {@link org.excelflow.core.mapper.TypeConverter} implementations.
 * It is typically caught by {@link org.excelflow.core.mapper.DefaultRowMapper}
 * and wrapped in a {@link FieldConversionException}.
 *
 * @author Hansee Jimenez Perez
 */
public class TypeConversionException extends ExcelException {

    /**
     * Creates an exception with a message resolved from the given key and parameters.
     *
     * @param key    the message key in {@code messages.properties}
     * @param params the parameters to substitute into the message
     */
    public TypeConversionException(String key, Object... params) {
        super(key, params);
    }

    /**
     * Creates an exception with a cause and a parameterized message.
     *
     * @param cause  the underlying cause
     * @param key    the message key in {@code messages.properties}
     * @param params the parameters to substitute into the message
     */
    public TypeConversionException(Throwable cause, String key, Object... params) {
        super(cause, key, params);
    }
}
