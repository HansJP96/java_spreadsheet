package org.excel.core;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ExcelProcessorFactory {

    public static ExcelReader createReader(String filePath, int sheetNumber) {
        return new ExcelReader(filePath, sheetNumber);
    }

    public static ExcelReader createReader(String filePath, String sheetName) {
        return new ExcelReader(filePath, sheetName);
    }

    public static ExcelWritter createWriter(String filePath, int sheetNumber, String finalFilePath) {
        return new ExcelWritter(filePath, sheetNumber, finalFilePath);
    }

    public static ExcelWritter createWriter(String filePath, String sheetName, String finalFilePath) {
        return new ExcelWritter(filePath, sheetName, finalFilePath);
    }
}
