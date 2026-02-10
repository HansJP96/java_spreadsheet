package org.excel.core;

import org.excel.models.TestModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.apache.commons.lang3.StringUtils.EMPTY;
import static org.excel.core.ExcelProcessorTest.*;
import static org.excel.models.StaticNames.*;
import static org.junit.jupiter.api.Assertions.*;

class ExcelReaderTest {

    private ExcelReader reader;

    private final String TEST_USER_1 = "usuario1";
    private final String TEST_PASSWORD_1 = "pyplotlib123";
    private final String TEST_NAME_1 = "pedro";
    private final String TEST_AGE_1 = "24";
    private final String TEST_PHONE_1 = "3112334455";

    private final String TEST_USER_2 = "usuario2";
    private final String TEST_PASSWORD_2 = "qwertyuiop";
    private final String TEST_NAME_2 = "hansee";
    private final String TEST_AGE_2 = "55";
    private final String TEST_PHONE_2 = "3508887621";

    private final String TEST_USER_3 = "usuario3";
    private final String TEST_PASSWORD_3 = "contrasena";
    private final String TEST_NAME_3 = "pablo";
    private final String TEST_AGE_3 = "12";
    private final String TEST_PHONE_3 = "3001239900";

    private final String TEST_USER_4 = "usuario4";
    private final String TEST_PASSWORD_4 = "098765";
    private final String TEST_NAME_4 = "juana";
    private final String TEST_AGE_4 = "33";
    private final String TEST_PHONE_4 = "3905551122";

    @Test
    void testReadAsMapBySheetName() {
        reader = ExcelProcessorFactory.createReader(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME);

        List<LinkedHashMap<String, String>> data = reader.getSheetData();

        assertNotNull(data);
        Map<String, String> firstRow = data.get(0);
        assertEquals(TEST_USER_1, firstRow.get(USUARIO));
        assertEquals(TEST_PASSWORD_1, firstRow.get(CONTRASENA));
        assertEquals(TEST_NAME_1, firstRow.get(NOMBRE));
        assertEquals(TEST_AGE_1, firstRow.get(EDAD));
        assertEquals(TEST_PHONE_1, firstRow.get(TELEFONO));
    }

    @Test
    void testReadAsMapBySheetPosition() {
        reader = ExcelProcessorFactory.createReader(ORIGINAL_FILE_PATH, CORRECT_SHEET_NUMBER);

        List<LinkedHashMap<String, String>> data = reader.getSheetData();

        assertNotNull(data);
        Map<String, String> firstRow = data.get(0);
        assertEquals(TEST_USER_1, firstRow.get(USUARIO));
        assertEquals(TEST_PASSWORD_1, firstRow.get(CONTRASENA));
        assertEquals(TEST_NAME_1, firstRow.get(NOMBRE));
        assertEquals(TEST_AGE_1, firstRow.get(EDAD));
        assertEquals(TEST_PHONE_1, firstRow.get(TELEFONO));
    }

    @Nested
    class CorrectExcelTest {

        @BeforeEach
        void setUp() {
            reader = ExcelProcessorFactory.createReader(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME);
        }

        @Test
        void testReadAsMap() {
            int totalRows = 4;
            List<LinkedHashMap<String, String>> data = reader.getSheetData();

            assertNotNull(data);
            assertEquals(totalRows, data.size());

            Map<String, String> firstRow = data.get(0);
            assertEquals(TEST_USER_1, firstRow.get(USUARIO));
            assertEquals(TEST_PASSWORD_1, firstRow.get(CONTRASENA));
            assertEquals(TEST_NAME_1, firstRow.get(NOMBRE));
            assertEquals(TEST_AGE_1, firstRow.get(EDAD));
            assertEquals(TEST_PHONE_1, firstRow.get(TELEFONO));

            Map<String, String> lastRow = data.get(totalRows - 1);
            assertEquals(TEST_USER_4, lastRow.get(USUARIO));
            assertEquals(TEST_PASSWORD_4, lastRow.get(CONTRASENA));
            assertEquals(TEST_NAME_4, lastRow.get(NOMBRE));
            assertEquals(TEST_AGE_4, lastRow.get(EDAD));
            assertEquals(TEST_PHONE_4, lastRow.get(TELEFONO));
        }

        @Test
        void testReadAsClassInstance() {
            int totalRows = 4;
            List<TestModel> data = reader.getSheetData(TestModel.class);

            assertNotNull(data);
            assertEquals(totalRows, data.size());

            TestModel secondRow = data.get(totalRows - 3);
            assertEquals(TEST_USER_2, secondRow.getUsuario());
            assertEquals(TEST_PASSWORD_2, secondRow.getContrasena());
            assertEquals(TEST_NAME_2, secondRow.getNombre());
            assertEquals(TEST_AGE_2, secondRow.getEdad());
            assertEquals(TEST_PHONE_2, secondRow.getTelefono());

            TestModel thirdRow = data.get(totalRows - 2);
            assertEquals(TEST_USER_3, thirdRow.getUsuario());
            assertEquals(TEST_PASSWORD_3, thirdRow.getContrasena());
            assertEquals(TEST_NAME_3, thirdRow.getNombre());
            assertEquals(TEST_AGE_3, thirdRow.getEdad());
            assertEquals(TEST_PHONE_3, thirdRow.getTelefono());
        }
    }

    @Nested
    class EmptyCellsTest {

        @BeforeEach
        void setUp() {
            reader = ExcelProcessorFactory.createReader(ORIGINAL_FILE_PATH, EMPTY_CELLS_SHEET);
        }

        @Test
        void testReadAsMapEmptyCells() {
            List<LinkedHashMap<String, String>> data = reader.getSheetData();

            assertNotNull(data);

            Map<String, String> firstRow = data.get(0);
            Map<String, String> secondRow = data.get(1);

            assertEquals(EMPTY, firstRow.get(NOMBRE));
            assertEquals(EMPTY, secondRow.get(CONTRASENA));
        }

        @Test
        void testReadAsInstanceEmptyCells() {
            List<TestModel> data = reader.getSheetData(TestModel.class);

            assertNotNull(data);

            TestModel thirdRow = data.get(2);
            TestModel fourthRow = data.get(3);

            assertEquals(EMPTY, thirdRow.getUsuario());
            assertEquals(EMPTY, fourthRow.getEdad());
            assertEquals(EMPTY, fourthRow.getTelefono());
        }
    }

    @Nested
    class SkipRowsTest {

        @BeforeEach
        void setUp() {
            reader = ExcelProcessorFactory.createReader(ORIGINAL_FILE_PATH, NULL_ROWS_SHEET);
        }

        @Test
        void testReadAsMapSomeEmptyRows() {
            int totalRows = 6;
            List<LinkedHashMap<String, String>> data = reader.getSheetData();

            assertNotNull(data);
            assertEquals(totalRows, data.size());

            Map<String, String> lastRow = data.get(totalRows - 1);
            assertEquals(TEST_USER_4, lastRow.get(USUARIO));
            assertEquals(TEST_PASSWORD_4, lastRow.get(CONTRASENA));
            assertEquals(TEST_NAME_4, lastRow.get(NOMBRE));
            assertEquals(TEST_AGE_4, lastRow.get(EDAD));
            assertEquals(TEST_PHONE_4, lastRow.get(TELEFONO));
        }

        @Test
        void testReadAsInstanceSomeEmptyRows() {
            List<TestModel> data = reader.getSheetData(TestModel.class);

            assertNotNull(data);

            TestModel fourthRow = data.get(3);
            assertEquals(TEST_USER_3, fourthRow.getUsuario());
            assertEquals(TEST_PASSWORD_3, fourthRow.getContrasena());
            assertEquals(TEST_NAME_3, fourthRow.getNombre());
            assertEquals(TEST_AGE_3, fourthRow.getEdad());
            assertEquals(TEST_PHONE_3, fourthRow.getTelefono());
        }

        @Test
        void testReadAsMapEmptyRowValues() {
            List<LinkedHashMap<String, String>> data = reader.getSheetData();

            assertNotNull(data);

            Map<String, String> thirdRow = data.get(2);
            Map<String, String> fifthRow = data.get(4);
            assertTrue(thirdRow.isEmpty());
            assertTrue(fifthRow.isEmpty());
        }
    }
}
