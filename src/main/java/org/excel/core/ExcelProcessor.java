package org.excel.core;

import org.apache.commons.lang3.reflect.FieldUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellUtil;
import org.excel.annotations.ExcelMapper;
import org.excel.exceptions.ExcelException;
import org.excel.exceptions.core.ExcelReadException;
import org.excel.exceptions.core.SheetException;
import org.excel.utils.ReflectionUtils;

import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.apache.commons.lang3.StringUtils.EMPTY;

public abstract class ExcelProcessor {

    protected final String workbookPath;
    protected final Object sheetReference;
    protected Workbook activeWorkbook;
    protected Sheet targetSheet;
    protected LinkedHashMap<Integer, String> headersEstructure;
    protected static final int ROW_HEADER_POSITION = 0;

    protected ExcelProcessor(String workbookPath, int sheetNumber) {
        this.workbookPath = workbookPath;
        this.sheetReference = sheetNumber;
    }

    protected ExcelProcessor(String workbookPath, String sheetName) {
        this.workbookPath = workbookPath;
        this.sheetReference = sheetName;
    }

    protected void initExcelProcessor() {
//        if (!(this instanceof ExcelWritter)) this.activeWorkbook = loadWorkbook();
        this.activeWorkbook = loadWorkbook();
        if (this.sheetReference instanceof Integer) this.targetSheet = getSheetByNumber((Integer) this.sheetReference);
        else if (this.sheetReference instanceof String) this.targetSheet = getSheetByName((String) this.sheetReference);
        this.headersEstructure = getWorkbookHeaders();
    }

    protected Workbook loadWorkbook() {
        try {
            return WorkbookFactory.create(new File(this.workbookPath));
        } catch (IOException e) {
            throw new ExcelReadException(e, this.workbookPath);
        }
    }

    protected int getInitialDataRow() {
        return ROW_HEADER_POSITION + 1;
    }

    protected Sheet getSheetByName(String sheetName) {
        Sheet sheet = this.activeWorkbook.getSheet(sheetName);
        if (sheet == null) throw new ExcelReadException(sheetName);
        return sheet;
    }

    protected Sheet getSheetByNumber(int sheetNumber) {
        Sheet sheet;
        try {
            sheet = this.activeWorkbook.getSheetAt(sheetNumber);
        } catch (IllegalArgumentException e) {
            throw new ExcelReadException(sheetNumber);
        }
        return sheet;
    }

    private int getTotalHeadersNumber() {
        if (this.targetSheet.getRow(ROW_HEADER_POSITION) == null) throw new SheetException();
        return this.targetSheet.getRow(ROW_HEADER_POSITION).getLastCellNum();
    }

    protected LinkedHashMap<Integer, String> getWorkbookHeaders() {
        List<String> data = getRowValues(ROW_HEADER_POSITION);
        return IntStream.range(0, data.size()).boxed()
                .collect(Collectors.toMap(
                        i -> i,
                        data::get,
                        (oldKey, newKey) -> newKey,
                        LinkedHashMap::new)
                );
    }

    private Stream<Map.Entry<Integer, String>> filterMapHeaders(Predicate<Map.Entry<Integer, String>> filterPredicate) {
        return this.headersEstructure
                .entrySet()
                .stream()
                .filter(filterPredicate);
    }

    protected Integer getHeaderPosition(String headerName) {
        return filterMapHeaders(header -> headerName.equals(header.getValue()))
                .map(Map.Entry::getKey)
                .findFirst().orElseThrow(() -> new SheetException(headerName));
    }

    protected List<Integer> getHeadersPositionList(String[] headersName) {
        List<String> headersNameList = Arrays.asList(headersName);
        return filterMapHeaders(header -> headersNameList.contains(header.getValue()))
                .map(Map.Entry::getKey)
                .sorted()
                .collect(Collectors.toUnmodifiableList());
    }

    protected List<String> getColumnsValues(String headerName) {
        Integer columnPosition = getHeaderPosition(headerName);
        DataFormatter cellFormat = new DataFormatter();
        List<String> valuesList = new ArrayList<>();
        for (int rowNumber = 1; rowNumber <= this.targetSheet.getLastRowNum(); rowNumber++) {
            if (this.targetSheet.getRow(rowNumber) == null) {
                valuesList.add(EMPTY);
                continue;
            }
            Cell cell = CellUtil.getCell(this.targetSheet.getRow(rowNumber), columnPosition);
            valuesList.add(cellFormat.formatCellValue(cell));
        }
        return valuesList;
    }

    protected List<String> getRowValues(int rowPosition) {
        DataFormatter cellFormat = new DataFormatter();
        int totalHeaders = getTotalHeadersNumber();
        Row targetSheetRow = this.targetSheet.getRow(rowPosition);
        List<String> cellsList = new ArrayList<>();
        if (targetSheetRow != null) {
            for (int columnNumber = 0; columnNumber < totalHeaders; columnNumber++) {
                Cell cell = CellUtil.getCell(targetSheetRow, columnNumber);
                cellsList.add(cellFormat.formatCellValue(cell));
            }
        }
        return cellsList;
    }

    protected LinkedHashMap<String, String> getRowValues(Map<Integer, String> headersData, int rowPosition) {
        DataFormatter cellFormat = new DataFormatter();
        LinkedHashMap<String, String> rowValues = new LinkedHashMap<>();
        Row targetSheetRow = this.targetSheet.getRow(rowPosition);
        if (targetSheetRow != null) {
            headersData.forEach((position, header) -> {
                Cell cell = CellUtil.getCell(targetSheetRow, position);
                rowValues.put(header, cellFormat.formatCellValue(cell));
            });
        }
        return rowValues;
    }

    protected <T> T getRowAsInstance(Class<T> modelClass, Map<String, String> rowsDataValues) {
        T instance = ReflectionUtils.createClassInstance(modelClass);
        Field[] fields = FieldUtils.getFieldsWithAnnotation(modelClass, ExcelMapper.class);
        Arrays.stream(fields).forEach(classField -> {
            String columnHeader = Objects.requireNonNull(classField.getDeclaredAnnotation(ExcelMapper.class)).header();
            if (rowsDataValues.containsKey(columnHeader)) {
                ReflectionUtils.setInstanceValue(instance, classField, rowsDataValues.get(columnHeader));
            }
        });
        return instance;
    }

    protected Workbook createWorkbookCopy() {
        try (FileInputStream inputStream = new FileInputStream(this.workbookPath)) {
            // Leer el Workbook original
            return createWorkbookCopy(inputStream);
        } catch (IOException e) {
            throw new ExcelReadException(e, this.workbookPath);
        }
    }

    protected Workbook createWorkbookCopy(InputStream workbookStreamData) {
        try (Workbook originalWorkbook = WorkbookFactory.create(workbookStreamData)) {
            // Crear una copia en memoria
            ByteArrayOutputStream originalDataOutput = new ByteArrayOutputStream();
            originalWorkbook.write(originalDataOutput);
            ByteArrayInputStream copyDataFile = new ByteArrayInputStream(originalDataOutput.toByteArray());
            return WorkbookFactory.create(copyDataFile);
        } catch (IOException e) {
            throw new ExcelException(e, "error.excel.crear.copia", this.workbookPath);
        }
    }

    protected void closeWorkbook() {
        try {
            this.activeWorkbook.close();
        } catch (IOException e) {
            throw new ExcelException(e, "error.excel.cerrar", this.workbookPath);
        }
    }
}