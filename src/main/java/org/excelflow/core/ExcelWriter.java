package org.excelflow.core;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.excelflow.core.mapper.RowMapper;
import org.excelflow.exceptions.ExcelException;
import org.excelflow.exceptions.core.ExcelReadException;
import org.excelflow.exceptions.core.ExcelWriteException;
import org.excelflow.exceptions.core.SheetException;
import org.excelflow.exceptions.utils.ExcelInstanceException;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Writes and updates data in an Excel workbook.
 *
 * <p>Creates an in-memory copy of the source workbook and applies modifications
 * to the copy, which is then saved to the specified destination path.
 * The original source file is never modified.
 *
 * <p>POJO-to-map conversion is delegated to the injected {@link RowMapper}
 * strategy, keeping this class focused on I/O orchestration.
 *
 * <p>Instances are created through {@link ExcelProcessorFactory}.
 *
 * <p>Example:
 * <pre>{@code
 * ExcelWriter writer = ExcelProcessorFactory.createWriter("source.xlsx", 0, "output.xlsx");
 * writer.modifyColumnData("username", "user1", "user2", "user3");
 * }</pre>
 *
 * @see ExcelProcessorFactory
 * @see RowMapper
 * @author Hansee Jimenez Perez
 */
public class ExcelWriter extends ExcelProcessor {

    private final String destinationPath;

    protected ExcelWriter(String workbookPath, int sheetNumber, String destinationPath, RowMapper rowMapper) {
        super(workbookPath, sheetNumber, rowMapper);
        this.destinationPath = destinationPath;
        this.activeWorkbook = createWorkbookCopy();
        initExcelProcessor();
    }

    protected ExcelWriter(String workbookPath, String sheetName, String destinationPath, RowMapper rowMapper) {
        super(workbookPath, sheetName, rowMapper);
        this.destinationPath = destinationPath;
        this.activeWorkbook = createWorkbookCopy();
        initExcelProcessor();
    }

    /**
     * Creates an in-memory copy of the source workbook from the file system.
     *
     * @return a new {@link Workbook} instance that is a copy of the source
     * @throws ExcelReadException if the source file cannot be read
     */
    Workbook createWorkbookCopy() {
        try (FileInputStream inputStream = new FileInputStream(this.workbookPath)) {
            return createWorkbookCopy(inputStream);
        } catch (IOException e) {
            throw new ExcelReadException(e, this.workbookPath);
        }
    }

    /**
     * Creates an in-memory copy of a workbook from an input stream.
     *
     * @param workbookStreamData the input stream containing workbook data
     * @return a new {@link Workbook} instance that is a copy
     * @throws ExcelException if the workbook cannot be copied
     */
    Workbook createWorkbookCopy(InputStream workbookStreamData) {
        try (Workbook originalWorkbook = WorkbookFactory.create(workbookStreamData)) {
            ByteArrayOutputStream originalDataOutput = new ByteArrayOutputStream();
            originalWorkbook.write(originalDataOutput);
            ByteArrayInputStream copyDataFile = new ByteArrayInputStream(originalDataOutput.toByteArray());
            return WorkbookFactory.create(copyDataFile);
        } catch (IOException e) {
            throw new ExcelException(e, "error.excel.copy.create", this.workbookPath);
        }
    }

    private void updateColumnValues(Sheet sheet, int headerPosition, String[] rowsValue) {
        int lastRow = this.targetSheet.getLastRowNum();
        for (int rowPosition = this.getInitialDataRow(); rowPosition <= lastRow && rowPosition - 1 < rowsValue.length; rowPosition++) {
            updateCell(sheet, rowPosition, headerPosition, rowsValue[rowPosition - 1]);
        }
    }

    private void insertColumnValues(Sheet sheet, int headerPosition, String[] rowsValue) {
        int lastRow = this.targetSheet.getLastRowNum();
        if (rowsValue.length > lastRow) {
            for (int rowPosition = lastRow + 1; rowPosition <= rowsValue.length; rowPosition++) {
                updateCell(sheet, rowPosition, headerPosition, rowsValue[rowPosition - 1]);
            }
        }
    }

    private void updateMultipleColumnsValues(Sheet sheet, List<Integer> headersPositionList, String[]... rowsValues) {
        for (int columnNumber = 0; columnNumber < headersPositionList.size(); columnNumber++) {
            updateColumnValues(sheet, headersPositionList.get(columnNumber), rowsValues[columnNumber]);
        }
    }

    private void updateRowValues(Sheet sheet, int rowPosition, Map<String, String> headersValue) {
        this.headerStructure.forEach((headerPosition, headerName) -> {
            if (headersValue.get(headerName) != null)
                updateCell(sheet, rowPosition, headerPosition, headersValue.get(headerName));
        });
    }

    private void updateMultipleRowsValues(Sheet sheet, List<Map<String, String>> headersValueList) {
        for (int rowNumber = this.getInitialDataRow(); rowNumber - 1 < headersValueList.size(); rowNumber++) {
            int dataListPosition = rowNumber - 1;
            if (headersValueList.get(dataListPosition) != null)
                updateRowValues(sheet, rowNumber, headersValueList.get(dataListPosition));
        }
    }

    private void updateCell(Sheet sheet, int rowNumber, int columnNumber, String value) {
        if (sheet.getRow(rowNumber) == null) {
            sheet.createRow(rowNumber);
        }
        if (sheet.getRow(rowNumber).getCell(columnNumber) == null) {
            sheet.getRow(rowNumber).createCell(columnNumber);
        }
        if (value != null) sheet.getRow(rowNumber).getCell(columnNumber).setCellValue(value);
    }

    /**
     * Updates or inserts values in a single column identified by header name.
     *
     * <p>Existing rows are updated with the provided values. If more values
     * are provided than existing rows, new rows are appended.
     * {@code null} values in the array are skipped (original cell value is preserved).
     *
     * @param header        the column header name
     * @param orderedValues the values to set, ordered by row position
     * @throws SheetException if the header is not found
     */
    public void modifyColumnData(String header, String... orderedValues) {
        Integer headerPosition = getHeaderPosition(header);
        Sheet sheetModify = this.activeWorkbook.getSheet(this.targetSheet.getSheetName());
        updateColumnValues(sheetModify, headerPosition, orderedValues);
        insertColumnValues(sheetModify, headerPosition, orderedValues);
        saveWorkbookChanges(this.activeWorkbook, this.destinationPath);
    }

    /**
     * Updates values in multiple columns simultaneously.
     *
     * <p>Each entry in {@code orderedValues} corresponds to a column
     * in {@code headers} at the same index.
     *
     * @param headers       array of column header names
     * @param orderedValues arrays of values, one per header
     * @throws SheetException if none of the headers are found
     */
    public void modifyMultipleColumnsData(String[] headers, String[]... orderedValues) {
        List<Integer> headersPosition = getHeadersPositionList(headers);
        if (headersPosition.isEmpty()) throw new SheetException(headers);
        Sheet sheetToModify = this.activeWorkbook.getSheet(this.targetSheet.getSheetName());
        updateMultipleColumnsValues(sheetToModify, headersPosition, orderedValues);
        saveWorkbookChanges(this.activeWorkbook, this.destinationPath);
    }

    /**
     * Updates specific cell values in a single row.
     *
     * <p>Only headers present in the map are updated; other cells in
     * the row are left unchanged. {@code null} values in the map are skipped.
     *
     * @param rowPosition        the Excel row number (1-based for first data row)
     * @param headersValueToModify a map of header names to new values
     */
    public void modifyRowData(int rowPosition, Map<String, String> headersValueToModify) {
        Sheet sheetToModify = this.activeWorkbook.getSheet(this.targetSheet.getSheetName());
        updateRowValues(sheetToModify, rowPosition, headersValueToModify);
        saveWorkbookChanges(this.activeWorkbook, this.destinationPath);
    }

    /**
     * Updates multiple rows at once with the provided data.
     *
     * <p>The first map in the list corresponds to the first data row (row 1),
     * the second map to the second data row, and so on.
     *
     * @param headersValueToModifyList a list of header-to-value maps, one per row
     */
    public void modifyMultipleRowsData(List<Map<String, String>> headersValueToModifyList) {
        Sheet sheetToModify = this.activeWorkbook.getSheet(this.targetSheet.getSheetName());
        updateMultipleRowsValues(sheetToModify, headersValueToModifyList);
        saveWorkbookChanges(this.activeWorkbook, this.destinationPath);
    }

    /**
     * Updates Excel rows using data extracted from annotated model instances.
     *
     * <p>Fields annotated with {@link org.excelflow.annotations.ExcelMapper} are
     * read via reflection to build header-value maps. This is symmetric with
     * {@link ExcelReader#getSheetData(Class)}: models used for reading can also
     * be used for writing without implementing any interface.
     *
     * @param dataInstancesList a non-empty list of model instances
     * @param <T>               the model type (must have fields annotated with {@code @ExcelMapper})
     * @throws ExcelInstanceException if the list is empty
     */
    public <T> void modifyData(List<T> dataInstancesList) {
        if (dataInstancesList.isEmpty()) {
            throw new ExcelInstanceException("error.instance.list.empty");
        }
        List<Map<String, String>> headerValues = new ArrayList<>();
        for (T instance : dataInstancesList) {
            headerValues.add(getInstanceAsRowMap(instance));
        }
        modifyMultipleRowsData(headerValues);
    }

    private void saveWorkbookChanges(Workbook workbookData, String destinationFilePath) {
        try (FileOutputStream excelWorkbookFile = new FileOutputStream(destinationFilePath)) {
            workbookData.write(excelWorkbookFile);
        } catch (IOException exception) {
            throw new ExcelWriteException(exception, destinationFilePath);
        }
    }
}

