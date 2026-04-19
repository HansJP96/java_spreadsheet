package org.excelflow.exceptions.core;

import org.excelflow.exceptions.ExcelException;

/**
 * Thrown when an error occurs related to sheet structure, such as
 * missing headers, empty rows, or column validation failures.
 *
 * @author Hansee Jimenez Perez
 */
public class SheetException extends ExcelException {

    /**
     * Creates an exception indicating that the header row is missing or empty.
     */
    public SheetException() {
        super("error.sheet.headers");
    }

    /**
     * Creates an exception indicating that a specific header name was not found.
     *
     * @param headerName the header name that could not be matched
     */
    public SheetException(String headerName) {
        super("error.sheet.header.name", headerName);
    }

    /**
     * Creates an exception indicating that none of the specified headers were found.
     *
     * @param headersName the array of header names that could not be matched
     */
    public SheetException(String[] headersName) {
        super("error.sheet.header.names", String.join(", ", headersName));
    }

    /**
     * Thrown when a column-level validation fails during a write operation.
     */
    public static class ColumnException extends ExcelException {

        /**
         * Creates an exception for a column size mismatch.
         *
         * @param updateDataRows the number of data rows provided
         * @param totalRows      the total number of existing rows
         */
        public ColumnException(int updateDataRows, int totalRows) {
            super("error.sheet.column.validation", updateDataRows, totalRows);
        }
    }

    /**
     * Thrown when a row-level validation fails during a write operation.
     */
    public static class RowException extends ExcelException {

        /**
         * Creates an exception indicating that a specific row is empty.
         *
         * @param updateDataRows the row number that contains no data
         */
        public RowException(int updateDataRows) {
            super("error.sheet.row.empty", updateDataRows);
        }

        /**
         * Creates an exception for a row size mismatch.
         *
         * @param updateDataRows the number of data rows provided
         * @param totalRows      the total number of existing rows
         */
        public RowException(int updateDataRows, int totalRows) {
            super("error.sheet.row.validation", updateDataRows, totalRows);
        }
    }
}

