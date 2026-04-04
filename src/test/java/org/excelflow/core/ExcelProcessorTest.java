package org.excelflow.core;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.excelflow.core.mapper.DefaultRowMapper;
import org.excelflow.core.mapper.TypeConverterRegistry;
import org.excelflow.exceptions.core.ExcelReadException;
import org.excelflow.exceptions.core.SheetException;
import org.excelflow.models.TestModel;
import org.excelflow.models.TestModelIncomplete;
import org.excelflow.utils.ReflectionUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.apache.commons.lang3.StringUtils.EMPTY;
import static org.excelflow.models.StaticNames.*;
import static org.excelflow.models.TestConstants.*;
import static org.excelflow.utils.MessageUtils.getMessage;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ExcelProcessorTest {

    private ExcelProcessorSubClassTesting testProcessor;

    private static final TypeConverterRegistry TEST_REGISTRY = ExcelProcessorFactory.createDefaultRegistry();

    private static class ExcelProcessorSubClassTesting extends ExcelProcessor {

        public ExcelProcessorSubClassTesting(String workbookPath, int sheetNumber) {
            super(workbookPath, sheetNumber, new DefaultRowMapper(TEST_REGISTRY));
        }

        public ExcelProcessorSubClassTesting(String workbookPath, String sheetName) {
            super(workbookPath, sheetName, new DefaultRowMapper(TEST_REGISTRY));
        }
    }

    @Nested
    class InitializeWorkbookTest {

        @Test
        void testSuccessfulWorkbookLoad() {
            testProcessor = new ExcelProcessorSubClassTesting(ORIGINAL_FILE_PATH, CORRECT_SHEET_NUMBER);

            Workbook workbook = testProcessor.loadWorkbook();

            assertNotNull(workbook);
            assertEquals(4, workbook.getNumberOfSheets());
        }

        @Test
        void testTryToLoadNotExistingWorkbookFile() {
            testProcessor = new ExcelProcessorSubClassTesting(FALSE_PATH, CORRECT_SHEET_NUMBER);

            ExcelReadException exception = assertThrows(
                    ExcelReadException.class,
                    () -> testProcessor.activeWorkbook = testProcessor.loadWorkbook()
            );

            assertEquals(getMessage("error.read.file", FALSE_PATH), exception.getMessage());
        }

        @Test
        void testSuccessfulWorkbookInitWithSheetNumber() {
            ExcelProcessor processor = Mockito.spy(new ExcelProcessorSubClassTesting(ORIGINAL_FILE_PATH, CORRECT_SHEET_NUMBER));

            Workbook mockWorkbook = mock(Workbook.class);
            Sheet mockSheet = mock(Sheet.class);

            processor.activeWorkbook = mockWorkbook;
            doReturn(mockSheet).when(processor).getSheetByNumber(CORRECT_SHEET_NUMBER);
            doReturn(new LinkedHashMap<>(CURRENT_HEADERS)).when(processor).getWorkbookHeaders();

            processor.initExcelProcessor();
            verify(processor, times(1)).getSheetByNumber(CORRECT_SHEET_NUMBER);
            verify(processor, never()).getSheetByName(anyString());

            assertEquals(mockSheet, processor.targetSheet);
            assertEquals(CURRENT_HEADERS, processor.headerStructure);
        }

        @Test
        void testSuccessfulWorkbookInitWithSheetName() {
            ExcelProcessor processor = Mockito.spy(new ExcelProcessorSubClassTesting(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME));

            Workbook mockWorkbook = mock(Workbook.class);
            Sheet mockSheet = mock(Sheet.class);

            processor.activeWorkbook = mockWorkbook;
            doReturn(mockSheet).when(processor).getSheetByName(CORRECT_SHEET_NAME);
            doReturn(new LinkedHashMap<>(CURRENT_HEADERS)).when(processor).getWorkbookHeaders();

            processor.initExcelProcessor();
            verify(processor, times(1)).getSheetByName(CORRECT_SHEET_NAME);
            verify(processor, never()).getSheetByNumber(anyInt());

            assertEquals(mockSheet, processor.targetSheet);
            assertEquals(CURRENT_HEADERS, processor.headerStructure);
        }
    }

    @Nested
    class AfterInitializeWorkbookTest {

        @BeforeEach
        void setUp() {
            testProcessor = new ExcelProcessorSubClassTesting(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME);
            testProcessor.activeWorkbook = testProcessor.loadWorkbook();
        }

        @AfterEach
        void tearDown() {
            testProcessor.closeWorkbook();
        }

        @Test
        void testGetSheetBySheetName() {
            Sheet sheet = testProcessor.getSheetByName(CORRECT_SHEET_NAME);

            assertNotNull(sheet);
            assertEquals(CORRECT_SHEET_NAME, sheet.getSheetName());
        }

        @Test
        void testShouldThrowExceptionWhenSheetNameNotExist() {
            String notFoundSheet = "Sheet404";

            ExcelReadException exception = assertThrows(
                    ExcelReadException.class,
                    () -> testProcessor.getSheetByName(notFoundSheet)
            );

            assertEquals(getMessage("error.read.sheet", notFoundSheet), exception.getMessage());
        }

        @Test
        void testGetCorrectSheetBySheetPosition() {
            Sheet sheet = testProcessor.getSheetByNumber(CORRECT_SHEET_NUMBER);

            assertNotNull(sheet);
            assertEquals(CORRECT_SHEET_NAME, sheet.getSheetName());
        }

        @Test
        void testShouldThrowExceptionWhenSheetPositionNotExist() {
            int notFoundSheet = 404;

            ExcelReadException exception = assertThrows(
                    ExcelReadException.class,
                    () -> testProcessor.getSheetByNumber(notFoundSheet)
            );

            assertEquals(getMessage("error.read.sheet", notFoundSheet), exception.getMessage());
        }

        @Test
        void testGetSheetHeadersPositionAndName() {
            testProcessor.targetSheet = testProcessor.getSheetByName(CORRECT_SHEET_NAME);

            Map<Integer, String> result = testProcessor.getWorkbookHeaders();

            assertEquals(CURRENT_HEADERS, result);
        }

        @Test
        void testShouldThrowExceptionWhenHeaderAtZeroRowNotExist() {
            testProcessor.targetSheet = testProcessor.getSheetByName(ALL_BLANK_SHEET);

            SheetException exception = assertThrows(
                    SheetException.class,
                    () -> testProcessor.getWorkbookHeaders()
            );

            assertEquals(getMessage("error.sheet.headers"), exception.getMessage());
        }

        @Test
        void testGetHeaderPositionNumber() {
            testProcessor.headerStructure = new LinkedHashMap<>(CURRENT_HEADERS);

            int initPosition = testProcessor.getHeaderPosition(USUARIO);
            int lastPosition = testProcessor.getHeaderPosition(TELEFONO);

            assertEquals(0, initPosition);
            assertEquals(4, lastPosition);
        }

        @Test
        void testShouldThrowExceptionWhenHeaderNameNotExistInSheet() {
            String headerName = "NoExiste";
            testProcessor.headerStructure = new LinkedHashMap<>(CURRENT_HEADERS);

            SheetException exception = assertThrows(
                    SheetException.class,
                    () -> testProcessor.getHeaderPosition(headerName)
            );

            assertEquals(getMessage("error.sheet.header.name", headerName), exception.getMessage());
        }

        @Test
        void testGetHeaderPositionListNumber() {
            testProcessor.headerStructure = new LinkedHashMap<>(CURRENT_HEADERS);
            String[] headersName = {CONTRASENA, EDAD};
            List<Integer> expected = List.of(1, 3);

            List<Integer> integerList = testProcessor.getHeadersPositionList(headersName);

            assertArrayEquals(expected.toArray(), integerList.toArray());
        }

        @Test
        void testGetEmptyHeaderPositionList() {
            testProcessor.headerStructure = new LinkedHashMap<>(CURRENT_HEADERS);
            String[] headersName = {"prueba", "otraPrueba"};

            List<Integer> integerList = testProcessor.getHeadersPositionList(headersName);

            assertTrue(integerList.isEmpty());
        }

        @Test
        void testGetAllRowValuesForSpecificColumnHeader() {
            testProcessor.targetSheet = testProcessor.getSheetByName(CORRECT_SHEET_NAME);
            testProcessor.headerStructure = new LinkedHashMap<>(CURRENT_HEADERS);
            List<String> expectedList = List.of("usuario1", "usuario2", "usuario3", "usuario4");

            List<String> valueList = testProcessor.getColumnValues(USUARIO);

            assertArrayEquals(expectedList.toArray(), valueList.toArray());
        }

        @Test
        void testGetAllRowValuesForSpecificColumnHeaderWithEmptyCells() {
            testProcessor.targetSheet = testProcessor.getSheetByName(EMPTY_CELLS_SHEET);
            testProcessor.headerStructure = new LinkedHashMap<>(CURRENT_HEADERS);
            List<String> expectedList1 = List.of(EMPTY, "hansee", "pablo", "juana");
            List<String> expectedList2 = List.of("24", "55", "12", EMPTY);

            List<String> valueList1 = testProcessor.getColumnValues(NOMBRE);
            List<String> valueList2 = testProcessor.getColumnValues(EDAD);

            assertArrayEquals(expectedList1.toArray(), valueList1.toArray());
            assertArrayEquals(expectedList2.toArray(), valueList2.toArray());
        }

        @Test
        void testGetAllRowValuesForSpecificColumnHeaderWithNullRows() {
            testProcessor.targetSheet = testProcessor.getSheetByName(NULL_ROWS_SHEET);
            testProcessor.headerStructure = new LinkedHashMap<>(CURRENT_HEADERS);
            List<String> expectedList = List.of("usuario1", "usuario2", EMPTY, "usuario3", EMPTY, "usuario4");

            List<String> valueList = testProcessor.getColumnValues(USUARIO);

            assertArrayEquals(expectedList.toArray(), valueList.toArray());
        }

        @Test
        void testGetAllColumnValuesForSpecificRowNumber() {
            testProcessor.targetSheet = testProcessor.getSheetByName(CORRECT_SHEET_NAME);
            testProcessor.headerStructure = new LinkedHashMap<>(CURRENT_HEADERS);
            List<String> expectedList = List.of("usuario1", "pyplotlib123", "pedro", "24", "3112334455");

            List<String> valueList = testProcessor.getRowValues(CORRECT_ROW_VALUES);

            assertArrayEquals(expectedList.toArray(), valueList.toArray());
        }

        @Test
        void testGetEmptyListWhenAllRowValuesNull() {
            testProcessor.targetSheet = testProcessor.getSheetByName(NULL_ROWS_SHEET);
            testProcessor.headerStructure = new LinkedHashMap<>(CURRENT_HEADERS);

            List<String> result = testProcessor.getRowValues(NULL_ROW_VALUES);

            assertTrue(result.isEmpty());
        }

        @Test
        void testShouldThrowExceptionWhenDefinedRowHeaderIsNull() {
            testProcessor.targetSheet = testProcessor.getSheetByName(ALL_BLANK_SHEET);

            SheetException exception = assertThrows(
                    SheetException.class,
                    () -> testProcessor.getRowValues(CORRECT_ROW_VALUES)
            );

            assertEquals(getMessage("error.sheet.headers"), exception.getMessage());
        }

        @Test
        void testGetAllColumnValuesByHeadersMapAndRow() {
            testProcessor.targetSheet = testProcessor.getSheetByName(CORRECT_SHEET_NAME);

            LinkedHashMap<String, String> columnValues = testProcessor.getRowValues(CURRENT_HEADERS, CORRECT_ROW_VALUES);

            assertEquals("usuario1", columnValues.get(USUARIO));
            assertEquals("pyplotlib123", columnValues.get(CONTRASENA));
            assertEquals("pedro", columnValues.get(NOMBRE));
            assertEquals("24", columnValues.get(EDAD));
            assertEquals("3112334455", columnValues.get(TELEFONO));
        }

        @Test
        void testGetAllColumnValuesByHeadersMapAndRowWithDifferentHeaderParameter() {
            testProcessor.targetSheet = testProcessor.getSheetByName(CORRECT_SHEET_NAME);
            Map<Integer, String> diffHeader =
                    Map.ofEntries(
                            Map.entry(0, USUARIO),
                            Map.entry(1, CONTRASENA),
                            Map.entry(4, TELEFONO)
                    );

            LinkedHashMap<String, String> columnValues = testProcessor.getRowValues(diffHeader, CORRECT_ROW_VALUES);

            assertEquals("usuario1", columnValues.get(USUARIO));
            assertEquals("pyplotlib123", columnValues.get(CONTRASENA));
            assertEquals("3112334455", columnValues.get(TELEFONO));
        }

        @Test
        void testGetAllColumnValuesByHeadersMapAndRowWithDifferentHeaderAndIncorrectHeaderPosition() {
            testProcessor.targetSheet = testProcessor.getSheetByName(CORRECT_SHEET_NAME);
            Map<Integer, String> diffHeader =
                    Map.ofEntries(
                            Map.entry(100, USUARIO),
                            Map.entry(150, CONTRASENA),
                            Map.entry(200, TELEFONO)
                    );

            LinkedHashMap<String, String> columnValues = testProcessor.getRowValues(diffHeader, CORRECT_ROW_VALUES);

            assertEquals(EMPTY, columnValues.get(USUARIO));
            assertEquals(EMPTY, columnValues.get(CONTRASENA));
            assertEquals(EMPTY, columnValues.get(TELEFONO));
        }

        @Test
        void testGetEmptyListByHeadersMapAndRowWhenRowNull() {
            testProcessor.targetSheet = testProcessor.getSheetByName(NULL_ROWS_SHEET);

            LinkedHashMap<String, String> result = testProcessor.getRowValues(CURRENT_HEADERS, NULL_ROW_VALUES);

            assertTrue(result.isEmpty());
        }
    }

    @Nested
    class NoLoadWorkBookRequired {

        @Test
        void testAssignHeaderDataToInstance() {
            LinkedHashMap<String, String> rowsValues = new LinkedHashMap<>();
            rowsValues.put(USUARIO, "tester1");
            rowsValues.put(CONTRASENA, "12345689");
            rowsValues.put(NOMBRE, "test instancia");
            rowsValues.put("numero", "10");
            rowsValues.put("celular", "12345");

            try (MockedStatic<ReflectionUtils> mockStatic = mockStatic(ReflectionUtils.class)) {
                when(ReflectionUtils.createClassInstance(TestModel.class)).thenCallRealMethod();
                ExcelProcessor processor = new ExcelProcessorSubClassTesting(ORIGINAL_FILE_PATH, CORRECT_SHEET_NUMBER);

                processor.getRowAsInstance(TestModel.class, rowsValues);

                mockStatic.verify(() ->
                                ReflectionUtils.setInstanceValue(
                                        any(Object.class),
                                        any(Field.class),
                                        any()),
                        times(3)
                );
            }
        }

        @Test
        void testGetRowDataAsInstance() {
            LinkedHashMap<String, String> rowsValues = new LinkedHashMap<>();
            rowsValues.put(USUARIO, "tester1");
            rowsValues.put(CONTRASENA, "12345689");
            rowsValues.put(NOMBRE, "test instancia");
            rowsValues.put(EDAD, "10");
            rowsValues.put(TELEFONO, "12345");
            ExcelProcessor processor = new ExcelProcessorSubClassTesting(ORIGINAL_FILE_PATH, CORRECT_SHEET_NUMBER);

            TestModel testObject = processor.getRowAsInstance(TestModel.class, rowsValues);

            assertAll("Verify all fields",
                    () -> assertEquals("tester1", testObject.getUsuario()),
                    () -> assertEquals("12345689", testObject.getContrasena()),
                    () -> assertEquals("test instancia", testObject.getNombre()),
                    () -> assertEquals("10", testObject.getEdad()),
                    () -> assertEquals("12345", testObject.getTelefono())
            );
        }

        @Test
        void testGetRowDataAsInstanceOnlyAnnotatedField() {
            LinkedHashMap<String, String> rowsValues = new LinkedHashMap<>();
            rowsValues.put(USUARIO, "tester1");
            rowsValues.put(CONTRASENA, "12345689");
            rowsValues.put(NOMBRE, "test instancia");
            rowsValues.put(EDAD, "10");
            rowsValues.put(TELEFONO, "12345");
            ExcelProcessor processor = new ExcelProcessorSubClassTesting(ORIGINAL_FILE_PATH, CORRECT_SHEET_NUMBER);

            TestModelIncomplete testObject = processor.getRowAsInstance(TestModelIncomplete.class, rowsValues);

            assertAll("Verify all fields",
                    () -> assertEquals("tester1", testObject.getUsuario()),
                    () -> assertEquals("12345689", testObject.getContrasena()),
                    () -> assertNull(testObject.getNombre()),
                    () -> assertNull(testObject.getEdad()),
                    () -> assertNull(testObject.getTelefono())
            );
        }

        @Test
        void testGetInstanceAsRowMap() {
            ExcelProcessor processor = new ExcelProcessorSubClassTesting(ORIGINAL_FILE_PATH, CORRECT_SHEET_NUMBER);
            TestModel model = new TestModel();
            model.setUsuario("user1");
            model.setContrasena("pass1");
            model.setNombre("name1");
            model.setEdad("25");
            model.setTelefono("12345");

            Map<String, String> result = processor.getInstanceAsRowMap(model);

            assertEquals("user1", result.get(USUARIO));
            assertEquals("pass1", result.get(CONTRASENA));
            assertEquals("name1", result.get(NOMBRE));
            assertEquals("25", result.get(EDAD));
            assertEquals("12345", result.get(TELEFONO));
        }

        @Test
        void testGetInstanceAsRowMapOnlyAnnotatedFields() {
            ExcelProcessor processor = new ExcelProcessorSubClassTesting(ORIGINAL_FILE_PATH, CORRECT_SHEET_NUMBER);
            TestModelIncomplete model = new TestModelIncomplete();
            model.setUsuario("user1");
            model.setContrasena("pass1");
            model.setNombre("ignored");

            Map<String, String> result = processor.getInstanceAsRowMap(model);

            assertEquals(2, result.size());
            assertEquals("user1", result.get(USUARIO));
            assertEquals("pass1", result.get(CONTRASENA));
            assertNull(result.get(NOMBRE));
        }
    }
}

