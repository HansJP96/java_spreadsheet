package org.excelflow.core;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellUtil;
import org.excelflow.core.mapper.RowMapper;
import org.excelflow.exceptions.ExcelException;
import org.excelflow.exceptions.core.ExcelReadException;
import org.excelflow.exceptions.core.SheetException;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static org.apache.commons.lang3.StringUtils.EMPTY;

/**
 * Abstract base class that handles low-level Apache POI operations for
 * loading workbooks, resolving sheets, parsing headers, and reading cell values.
 *
 * <p>POJO mapping is delegated to an injected {@link RowMapper} strategy,
 * following the Composition over Inheritance principle. This decouples
 * the mapping algorithm from the I/O engine, making it easy to swap
 * mapping strategies or support new data formats.
 *
 * <p>Subclasses ({@link ExcelReader}, {@link ExcelWriter}) must set
 * {@link #activeWorkbook} before calling {@link #initExcelProcessor()}.
 *
 * @see ExcelReader
 * @see ExcelWriter
 * @see ExcelProcessorFactory
 * @see RowMapper
 * @author Hansee Jimenez Perez
 */
public abstract class ExcelProcessor {

    /**
     * Type-safe representation of a sheet reference, either by index or by name.
     */
    protected sealed interface SheetReference {
        /** References a sheet by its zero-based index. */
        record ByIndex(int index) implements SheetReference {}
        /** References a sheet by its name. */
        record ByName(String name) implements SheetReference {}
    }

    protected final String workbookPath;
    protected final SheetReference sheetReference;
    protected final RowMapper rowMapper;
    protected Workbook activeWorkbook;
    protected Sheet targetSheet;
    protected LinkedHashMap<Integer, String> headerStructure;
    protected static final int ROW_HEADER_POSITION = 0;
    protected final DataFormatter cellFormatter = new DataFormatter();

    protected ExcelProcessor(String workbookPath, int sheetNumber, RowMapper rowMapper) {
        this.workbookPath = workbookPath;
        this.sheetReference = new SheetReference.ByIndex(sheetNumber);
        this.rowMapper = rowMapper;
    }

    protected ExcelProcessor(String workbookPath, String sheetName, RowMapper rowMapper) {
        this.workbookPath = workbookPath;
        this.sheetReference = new SheetReference.ByName(sheetName);
        this.rowMapper = rowMapper;
    }

    /**
     * Resolves the target sheet from {@link #activeWorkbook} based on
     * the {@link #sheetReference} and parses the header row.
     *
     * <p>Subclasses must set {@link #activeWorkbook} before calling this method.
     */
    protected void initExcelProcessor() {
        if (sheetReference instanceof SheetReference.ByIndex ref) {
            this.targetSheet = getSheetByNumber(ref.index());
        } else if (sheetReference instanceof SheetReference.ByName ref) {
            this.targetSheet = getSheetByName(ref.name());
        }
        this.headerStructure = getWorkbookHeaders();
    }

    /**
     * Loads a workbook from the file at {@link #workbookPath}.
     *
     * @return the loaded {@link Workbook}
     * @throws ExcelReadException if the file cannot be read
     */
    protected Workbook loadWorkbook() {
        try {
            return WorkbookFactory.create(new File(this.workbookPath));
        } catch (IOException e) {
            throw new ExcelReadException(e, this.workbookPath);
        }
    }

    /**
     * Returns the first data row index (immediately after the header row).
     *
     * @return the index of the first data row
     */
    protected int getInitialDataRow() {
        return ROW_HEADER_POSITION + 1;
    }

    /**
     * Retrieves a sheet by its name.
     *
     * @param sheetName the name of the sheet
     * @return the matching {@link Sheet}
     * @throws ExcelReadException if no sheet with the given name exists
     */
    protected Sheet getSheetByName(String sheetName) {
        Sheet sheet = this.activeWorkbook.getSheet(sheetName);
        if (sheet == null) throw new ExcelReadException(sheetName);
        return sheet;
    }

    /**
     * Retrieves a sheet by its zero-based index.
     *
     * @param sheetNumber the zero-based index of the sheet
     * @return the matching {@link Sheet}
     * @throws ExcelReadException if the index is out of range
     */
    protected Sheet getSheetByNumber(int sheetNumber) {
        try {
            return this.activeWorkbook.getSheetAt(sheetNumber);
        } catch (IllegalArgumentException e) {
            throw new ExcelReadException(sheetNumber);
        }
    }

    /**
     * Parses the header row and returns a map of column index to header name.
     *
     * @return an ordered map of column positions to header names
     * @throws SheetException if the header row is null or empty
     */
    protected LinkedHashMap<Integer, String> getWorkbookHeaders() {
        List<String> data = getRowValues(ROW_HEADER_POSITION);
        LinkedHashMap<Integer, String> headers = new LinkedHashMap<>();
        for (int i = 0; i < data.size(); i++) {
            headers.put(i, data.get(i));
        }
        return headers;
    }

    private Stream<Map.Entry<Integer, String>> filterMapHeaders(Predicate<Map.Entry<Integer, String>> filterPredicate) {
        return this.headerStructure
                .entrySet()
                .stream()
                .filter(filterPredicate);
    }

    /**
     * Finds the column index for a given header name.
     *
     * @param headerName the header name to search for
     * @return the zero-based column index
     * @throws SheetException if the header name is not found
     */
    protected Integer getHeaderPosition(String headerName) {
        return filterMapHeaders(header -> headerName.equals(header.getValue()))
                .map(Map.Entry::getKey)
                .findFirst().orElseThrow(() -> new SheetException(headerName));
    }

    /**
     * Finds the column indices for multiple header names.
     *
     * @param headersName an array of header names to search for
     * @return a sorted list of matching column indices (maybe empty)
     */
    protected List<Integer> getHeadersPositionList(String[] headersName) {
        List<String> headersNameList = Arrays.asList(headersName);
        return filterMapHeaders(header -> headersNameList.contains(header.getValue()))
                .map(Map.Entry::getKey)
                .sorted()
                .toList();
    }

    /**
     * Reads all cell values from a specific column across all data rows.
     *
     * @param headerName the header name identifying the column
     * @return a list of string values, one per data row (empty string for blank/null cells)
     * @throws SheetException if the header name is not found
     */
    protected List<String> getColumnValues(String headerName) {
        Integer columnPosition = getHeaderPosition(headerName);
        List<String> valuesList = new ArrayList<>();
        for (int rowNumber = 1; rowNumber <= this.targetSheet.getLastRowNum(); rowNumber++) {
            if (this.targetSheet.getRow(rowNumber) == null) {
                valuesList.add(EMPTY);
                continue;
            }
            Cell cell = CellUtil.getCell(this.targetSheet.getRow(rowNumber), columnPosition);
            valuesList.add(cellFormatter.formatCellValue(cell));
        }
        return valuesList;
    }

    /**
     * Reads all cell values from a specific row as a list of strings.
     *
     * @param rowPosition the zero-based row index
     * @return a list of cell values (empty list if the row is null)
     * @throws SheetException if the header row is null
     */
    protected List<String> getRowValues(int rowPosition) {
        Row headerRow = this.targetSheet.getRow(ROW_HEADER_POSITION);
        if (headerRow == null) throw new SheetException();
        int totalHeaders = headerRow.getLastCellNum();

        Row targetSheetRow = this.targetSheet.getRow(rowPosition);
        List<String> cellsList = new ArrayList<>();
        if (targetSheetRow != null) {
            for (int columnNumber = 0; columnNumber < totalHeaders; columnNumber++) {
                Cell cell = CellUtil.getCell(targetSheetRow, columnNumber);
                cellsList.add(cellFormatter.formatCellValue(cell));
            }
        }
        return cellsList;
    }

    /**
     * Reads cell values from a specific row, mapping each value to its header name.
     *
     * @param headersData a map of column indices to header names
     * @param rowPosition the zero-based row index
     * @return an ordered map of header names to cell values (empty map if the row is null)
     */
    protected LinkedHashMap<String, String> getRowValues(Map<Integer, String> headersData, int rowPosition) {
        LinkedHashMap<String, String> rowValues = new LinkedHashMap<>();
        Row targetSheetRow = this.targetSheet.getRow(rowPosition);
        if (targetSheetRow != null) {
            headersData.forEach((position, header) -> {
                Cell cell = CellUtil.getCell(targetSheetRow, position);
                rowValues.put(header, cellFormatter.formatCellValue(cell));
            });
        }
        return rowValues;
    }

    /**
     * Maps a row of data (as a header-value map) to a new instance of the given class.
     *
     * <p>Delegates to the injected {@link RowMapper} strategy. Only fields
     * recognized by the mapper (e.g., annotated with {@link org.excelflow.annotations.ExcelMapper}) are populated.
     *
     * @param modelClass    the target class (must have a no-arg constructor)
     * @param rowsDataValues a map of header names to cell values
     * @param <T>           the model type
     * @return a new instance with recognized fields populated
     */
    protected <T> T getRowAsInstance(Class<T> modelClass, Map<String, String> rowsDataValues) {
        return rowMapper.toInstance(modelClass, rowsDataValues);
    }

    /**
     * Extracts field values from a model instance into a header-value map.
     *
     * <p>Delegates to the injected {@link RowMapper} strategy. This is the
     * inverse of {@link #getRowAsInstance}: it reads recognized fields and
     * produces a map suitable for writing to Excel.
     *
     * @param instance the model instance to read from
     * @param <T>      the model type
     * @return a map of header names to field values
     */
    protected <T> Map<String, String> getInstanceAsRowMap(T instance) {
        return rowMapper.toRowMap(instance);
    }

    /**
     * Closes the active workbook and releases resources.
     *
     * @throws ExcelException if the workbook cannot be closed
     */
    protected void closeWorkbook() {
        try {
            this.activeWorkbook.close();
        } catch (IOException e) {
            throw new ExcelException(e, "error.excel.close", this.workbookPath);
        }
    }
}

