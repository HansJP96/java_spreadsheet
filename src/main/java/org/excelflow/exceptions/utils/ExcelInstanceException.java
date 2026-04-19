package org.excelflow.exceptions.utils;

import org.excelflow.exceptions.ExcelException;

/**
 * Thrown when an error occurs during reflection-based operations
 * on model instances, such as creating, reading, or writing field values.
 *
 * @author Hansee Jimenez Perez
 */
public class ExcelInstanceException extends ExcelException {

    /**
     * Creates an exception with a message resolved from the given key.
     *
     * @param key the message key in {@code messages.properties}
     */
    public ExcelInstanceException(String key) {
        super(key);
    }

    /**
     * Creates an exception indicating that a model class could not be instantiated.
     *
     * @param cause        the underlying reflection cause
     * @param mappingClass the fully qualified class name that failed to instantiate
     */
    public ExcelInstanceException(Throwable cause, String mappingClass) {
        super(cause, "error.instance.create", mappingClass);
    }

    /**
     * Creates an exception for an unexpected error during instance processing.
     *
     * @param cause the underlying cause
     */
    public ExcelInstanceException(Throwable cause) {
        super(cause, "error.instance.unexpected");
    }

    /**
     * Thrown when a field value cannot be read from a model instance.
     */
    public static class ReadHeaderValueException extends ExcelException {

        /**
         * @param cause     the underlying reflection cause
         * @param fieldName the name of the field that could not be read
         */
        public ReadHeaderValueException(Throwable cause, String fieldName) {
            super(cause, "error.mapping.field.read", fieldName);
        }
    }

    /**
     * Thrown when a value cannot be assigned to a field on a model instance.
     */
    public static class WriteHeaderValueException extends ExcelException {

        /**
         * @param cause      the underlying reflection cause
         * @param fieldValue the value that could not be assigned
         * @param fieldName  the name of the target field
         */
        public WriteHeaderValueException(Throwable cause, String fieldValue, String fieldName) {
            super(cause, "error.mapping.field.assign", fieldValue, fieldName);
        }
    }
}

