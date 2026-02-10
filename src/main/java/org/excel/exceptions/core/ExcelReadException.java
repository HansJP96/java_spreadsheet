package org.excel.exceptions.core;

import org.excel.exceptions.ExcelException;

public class ExcelReadException extends ExcelException {

    public ExcelReadException(Object sheet) {
        super("error.lectura.archivo.hoja", sheet);
    }

    public ExcelReadException(Throwable cause, String filePath) {
        super(cause, "error.lectura.archivo", filePath);
    }
}
