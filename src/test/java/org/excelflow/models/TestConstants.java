package org.excelflow.models;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Map;

import static org.excelflow.models.StaticNames.*;

/**
 * Centralized test infrastructure constants such as file paths,
 * sheet identifiers, and expected header structures.
 * Shared across all test classes to avoid coupling between test files.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TestConstants {

    public static final String ORIGINAL_FILE_PATH = "src/test/resources/base/test_correct.xlsx";
    public static final String FALSE_PATH = "src/test/resources/false/test_correct.xlsx";
    public static final String DESTINY_PATH = "src/test/resources/final/test_correct.xlsx";

    public static final String CORRECT_SHEET_NAME = "Sheet1";
    public static final int CORRECT_SHEET_NUMBER = 1;

    public static final String EMPTY_CELLS_SHEET = "Sheet2";
    public static final String NULL_ROWS_SHEET = "Sheet3";
    public static final String ALL_BLANK_SHEET = "Sheet0";

    public static final Map<Integer, String> CURRENT_HEADERS =
            Map.ofEntries(
                    Map.entry(0, USUARIO),
                    Map.entry(1, CONTRASENA),
                    Map.entry(2, NOMBRE),
                    Map.entry(3, EDAD),
                    Map.entry(4, TELEFONO));

    public static final int CORRECT_ROW_VALUES = 1;
    public static final int NULL_ROW_VALUES = 3;
}

