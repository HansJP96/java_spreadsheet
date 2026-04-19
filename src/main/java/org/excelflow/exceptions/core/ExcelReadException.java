package org.excelflow.exceptions.core;

import org.excelflow.exceptions.ExcelException;

/**
 * Thrown when an error occurs while reading an Excel file or accessing a sheet.
 *
 * @author Hansee Jimenez Perez
 */
public class ExcelReadException extends ExcelException {

    /**
     * Creates an exception indicating that the specified sheet could not be found.
     *
     * @param sheet the sheet identifier (name or index) that was not found
     */
    public ExcelReadException(Object sheet) {
        super("error.read.sheet", sheet);
    }

    /**
     * Creates an exception indicating that the Excel file could not be read.
     *
     * @param cause    the underlying I/O cause
     * @param filePath the path to the file that failed to load
     */
    public ExcelReadException(Throwable cause, String filePath) {
        super(cause, "error.read.file", filePath);
    }
}

