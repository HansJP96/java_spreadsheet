package org.excel.exceptions.core;

import org.excel.exceptions.ExcelException;

public class SheetException extends ExcelException {

    public SheetException() {
        super("error.hoja.encabezados");
    }

    public SheetException(String headerName) {
        super("error.hoja.encabezados.nombre", headerName);
    }

    public SheetException(String[] headersName) {
        super("error.hoja.encabezados.nombre_array", String.join(", ",headersName));
    }

    public static class ColumnException extends ExcelException {

        public ColumnException(int updateDataRows, int totalRows) {
            super("error.hoja.columnas.validacion.actualizar_columna", updateDataRows, totalRows);
        }
    }

    public static class RowException extends ExcelException {

        public RowException(int updateDataRows) {
            super("error.hoja.filas.vacio", updateDataRows);
        }

        public RowException(int updateDataRows, int totalRows) {
            super("error.hoja.filas.validacion.actualizar_fila", updateDataRows, totalRows);
        }
    }
}
