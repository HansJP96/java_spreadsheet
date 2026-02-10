package org.excel.exceptions.utils;

import org.excel.exceptions.ExcelException;

//@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ExcelInstanceException extends ExcelException{

    public ExcelInstanceException(String key) {
        super(key);
    }

    public ExcelInstanceException(Throwable cause, String mappingClass) {
        super(cause, "error.instancia.crear", mappingClass);
    }

    public ExcelInstanceException(Throwable cause) {
        super(cause, "error.instancia.indefinido");
    }

    public static class ReadHeaderValueException extends ExcelException {

        public ReadHeaderValueException(Throwable cause, String fieldName) {
            super(cause, "error.mapeo.campo.leer", fieldName);
        }
    }

    public static class WriteHeaderValueException extends ExcelException {

        public WriteHeaderValueException(Throwable cause, String fieldValue, String fieldName) {
            super(cause, "error.mapeo.campo.asignacion", fieldValue, fieldName);
        }
    }
}
