package org.excel.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class ExcelReader extends ExcelProcessor {

    protected ExcelReader(String workbookPath, int sheetNumber) {
        super(workbookPath, sheetNumber);
        initExcelProcessor();
    }

    protected ExcelReader(String workbookPath, String sheetName) {
        super(workbookPath, sheetName);
        initExcelProcessor();
    }

    public List<LinkedHashMap<String, String>> getSheetData() {
        List<LinkedHashMap<String, String>> dataList = new ArrayList<>();
        for (int rowNumber = 1; rowNumber <= this.targetSheet.getLastRowNum(); rowNumber++) {
            LinkedHashMap<String, String> rowValues = getRowValues(this.headersEstructure, rowNumber);
            dataList.add(rowValues);
        }
        closeWorkbook();
        return dataList;
    }

    public <T> List<T> getSheetData(Class<T> modelClass) {
        List<T> instancesList = new ArrayList<>();
        for (int rowNumber = 1; rowNumber <= this.targetSheet.getLastRowNum(); rowNumber++) {
            LinkedHashMap<String, String> rowValues =
                    getRowValues(this.headersEstructure, rowNumber);
            instancesList.add(getRowAsInstance(modelClass, rowValues));
        }
        closeWorkbook();
        return instancesList;
    }
}