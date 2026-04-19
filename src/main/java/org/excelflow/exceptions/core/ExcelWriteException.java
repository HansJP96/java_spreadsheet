package org.excelflow.exceptions.core;

import org.excelflow.exceptions.ExcelException;

/**
 * Thrown when an error occurs while saving changes to an Excel file.
 *
 * @author Hansee Jimenez Perez
 */
public class ExcelWriteException extends ExcelException {

    /**
     * Creates an exception indicating that the workbook could not be saved.
     *
     * @param cause    the underlying I/O cause
     * @param filePath the destination file path that failed
     */
    public ExcelWriteException(Throwable cause, String filePath) {
        super(cause, "error.write.save", filePath);
    }
}

