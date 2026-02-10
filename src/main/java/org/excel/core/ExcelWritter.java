package org.excel.core;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.excel.exceptions.core.ExcelWriteException;
import org.excel.exceptions.core.SheetException;
import org.excel.exceptions.utils.ExcelInstanceException;
import org.excel.interfaces.ExcelInstance;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ExcelWritter extends ExcelProcessor {

    private final String destinyPath;

    protected ExcelWritter(String workbookPath, int sheetNumber, String destinyPath) {
        super(workbookPath, sheetNumber);
        this.destinyPath = destinyPath;
        this.activeWorkbook = createWorkbookCopy();
        initExcelProcessor();
    }

    protected ExcelWritter(String workbookPath, String sheetName, String destinyPath) {
        super(workbookPath, sheetName);
        this.destinyPath = destinyPath;
        this.activeWorkbook = createWorkbookCopy();
        initExcelProcessor();
    }

    @Override
    protected void initExcelProcessor() {
        if (this.sheetReference instanceof Integer) this.targetSheet = getSheetByNumber((Integer) this.sheetReference);
        else if (this.sheetReference instanceof String) this.targetSheet = getSheetByName((String) this.sheetReference);
        this.headersEstructure = getWorkbookHeaders();
    }

    private void updateColumnValues(Sheet sheet, int headerPosition, String[] rowsValue) {
        int lastRow = this.targetSheet.getLastRowNum();
        //TODO: PARECE NO NECESARIO
//        if (rowsValue.length != lastRow) throw new SheetException.ColumnException(rowsValue.length, lastRow);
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
        this.headersEstructure.forEach((headerPosition, headerName) -> {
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

    public void modifyColumnData(String header, String... orderedValues) {
        Integer headerPosition = getHeaderPosition(header);
        Sheet sheetModify = this.activeWorkbook.getSheet(this.targetSheet.getSheetName());
        updateColumnValues(sheetModify, headerPosition, orderedValues);
        insertColumnValues(sheetModify, headerPosition, orderedValues);
        saveWorkbookChanges(this.activeWorkbook, this.destinyPath);
    }

    public void modifyMultipleColumnsData(String[] headers, String[]... orderedValues) {
        List<Integer> headersPosition = getHeadersPositionList(headers);
        if (headersPosition.isEmpty()) throw new SheetException(headers);
        Sheet sheetToModify = this.activeWorkbook.getSheet(this.targetSheet.getSheetName());
        updateMultipleColumnsValues(sheetToModify, headersPosition, orderedValues);
        saveWorkbookChanges(this.activeWorkbook, this.destinyPath);
    }

    //TODO: PARECE NO NECESARIO, SI USA UNA CLASE SIMPLEMENTE SE ESPECIFICA DESDE EL OBJETO
//    public <T> void modifyColumnData(String header, List<T> dataInstancesList) {
//        if (dataInstancesList.isEmpty())
//            throw new ExcelInstanceException("error.instancia.lista");
//        List<String> headerValues = new ArrayList<>();
//        Class<?> clazz = dataInstancesList.get(0).getClass();
//        Field[] fields = FieldUtils.getFieldsWithAnnotation(clazz, ExcelMapper.class);
//        Field targetField = null;
//        for (Field classField : fields) {
//            String columnHeader = classField.getDeclaredAnnotation(ExcelMapper.class).header();
//            if (header.equals(columnHeader)) {
//                targetField = classField;
//                break;
//            }
//        }
//        for (T instance : dataInstancesList) {
//            headerValues.add(ReflectionUtils.getInstanceValue(instance, targetField));
//        }
//        modifyColumnData(header, headerValues.toArray(String[]::new));
//    }

    public void modifyRowData(int rowPosition, Map<String, String> headersValueToModify) {
        Sheet sheetToModify = this.activeWorkbook.getSheet(this.targetSheet.getSheetName());
        updateRowValues(sheetToModify, rowPosition, headersValueToModify);
        saveWorkbookChanges(this.activeWorkbook, this.destinyPath);
    }

    public void modifyMultipleRowsData(List<Map<String, String>> headersValueToModifyList) {
        Sheet sheetToModify = this.activeWorkbook.getSheet(this.targetSheet.getSheetName());
        updateMultipleRowsValues(sheetToModify, headersValueToModifyList);
        saveWorkbookChanges(this.activeWorkbook, this.destinyPath);
    }

    //TODO: QUEDA PENDIENTE PROBARLO Y VER SI FUNCIONA EL CAST, COLOCAR UNA EXCEPCION SI NO SE PUEDE HACER EL CAST
    //TODO: QUEDA PENDIENTE ORGANIZZAR LOS TEST POR ROWS DE EXCELWRITTER Y VER QUE FALTA
    //TODO: QUEDA PENDIENTTE TAMBIEN ACTUALIZAR LOS DATOS QUEMADOS EN LOS TEST

    public <T> void modifyData(List<T> dataInstancesList) {
        if (dataInstancesList.isEmpty())
            throw new ExcelInstanceException("error.instancia.lista");
        List<Map<String, String>> headValues = new ArrayList<>();
        for (T instance : dataInstancesList) {
            ExcelInstance excelInstance = (ExcelInstance) instance;
            headValues.add(excelInstance.getHeaderValue());
        }
        modifyMultipleRowsData(headValues);
    }

    private void saveWorkbookChanges(Workbook workbookData, String destinyFilePath) {
        try (FileOutputStream excelWorkbookFile = new FileOutputStream(destinyFilePath)) {
            workbookData.write(excelWorkbookFile);
        } catch (IOException exception) {
            throw new ExcelWriteException(exception, destinyFilePath);
        }
    }
}