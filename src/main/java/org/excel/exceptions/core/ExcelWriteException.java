package org.excel.exceptions.core;

import org.excel.exceptions.ExcelException;

public class ExcelWriteException extends ExcelException {

    public ExcelWriteException(Throwable cause, String filePath) {
        super(cause, "error.escritura.guardar", filePath);
    }
}
