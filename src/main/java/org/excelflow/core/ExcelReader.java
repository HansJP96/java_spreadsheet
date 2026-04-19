package org.excelflow.core;

import org.excelflow.core.mapper.RowMapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Reads data from an Excel sheet, returning rows either as
 * {@link LinkedHashMap} instances or mapped to POJOs via the injected
 * {@link RowMapper} strategy.
 *
 * <p>Instances are created through {@link ExcelProcessorFactory}.
 * The workbook is automatically closed after calling {@code getSheetData}.
 *
 * <p>Example:
 * <pre>{@code
 * ExcelReader reader = ExcelProcessorFactory.createReader("data.xlsx", "Sheet1");
 * List<MyModel> data = reader.getSheetData(MyModel.class);
 * }</pre>
 *
 * @see ExcelProcessorFactory
 * @see RowMapper
 * @author Hansee Jimenez Perez
 */
public class ExcelReader extends ExcelProcessor {

    protected ExcelReader(String workbookPath, int sheetNumber, RowMapper rowMapper) {
        super(workbookPath, sheetNumber, rowMapper);
        this.activeWorkbook = loadWorkbook();
        initExcelProcessor();
    }

    protected ExcelReader(String workbookPath, String sheetName, RowMapper rowMapper) {
        super(workbookPath, sheetName, rowMapper);
        this.activeWorkbook = loadWorkbook();
        initExcelProcessor();
    }

    /**
     * Reads all data rows from the target sheet as a list of ordered maps.
     *
     * <p>Each map represents one row, with keys being header names
     * and values being cell contents formatted as strings.
     * The workbook is closed after this method returns.
     *
     * @return a list of header-to-value maps, one per data row
     */
    public List<LinkedHashMap<String, String>> getSheetData() {
        List<LinkedHashMap<String, String>> dataList = new ArrayList<>();
        for (int rowNumber = 1; rowNumber <= this.targetSheet.getLastRowNum(); rowNumber++) {
            LinkedHashMap<String, String> rowValues = getRowValues(this.headerStructure, rowNumber);
            dataList.add(rowValues);
        }
        closeWorkbook();
        return dataList;
    }

    /**
     * Reads all data rows from the target sheet, mapping each row to an instance
     * of the specified model class using {@link org.excelflow.annotations.ExcelMapper} annotations.
     *
     * <p>The model class must have a public no-arg constructor. Only fields
     * annotated with {@code @ExcelMapper} are populated.
     * The workbook is closed after this method returns.
     *
     * @param modelClass the target class to map rows to
     * @param <T>        the model type
     * @return a list of mapped instances, one per data row
     */
    public <T> List<T> getSheetData(Class<T> modelClass) {
        List<T> instancesList = new ArrayList<>();
        for (int rowNumber = 1; rowNumber <= this.targetSheet.getLastRowNum(); rowNumber++) {
            LinkedHashMap<String, String> rowValues =
                    getRowValues(this.headerStructure, rowNumber);
            instancesList.add(getRowAsInstance(modelClass, rowValues));
        }
        closeWorkbook();
        return instancesList;
    }
}

