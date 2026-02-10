package org.excel.core;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.excel.exceptions.ExcelException;
import org.excel.exceptions.core.ExcelReadException;
import org.excel.exceptions.core.SheetException;
import org.excel.models.TestModel;
import org.excel.models.TestModelIncomplete;
import org.excel.utils.ReflectionUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.apache.commons.lang3.StringUtils.EMPTY;
import static org.excel.models.StaticNames.*;
import static org.excel.utils.MessageUtils.getMessage;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ExcelProcessorTest {

    protected static final String ORIGINAL_FILE_PATH = "src/test/resources/base/test_correct.xlsx";
    protected static final String FALSE_PATH = "src/test/resources/false/test_correct.xlsx";
    protected static final String CORRECT_SHEET_NAME = "Sheet1";
    protected static final int CORRECT_SHEET_NUMBER = 1;
    protected static final String EMPTY_CELLS_SHEET = "Sheet2";
    protected static final String NULL_ROWS_SHEET = "Sheet3";
    protected static final String ALL_BLANK_SHEET = "Sheet0";
    protected static final Map<Integer, String> CURRENT_HEADERS =
            Map.ofEntries(
                    Map.entry(0, USUARIO),
                    Map.entry(1, CONTRASENA),
                    Map.entry(2, NOMBRE),
                    Map.entry(3, EDAD),
                    Map.entry(4, TELEFONO));
    protected static final int CORRECT_ROW_VALUES = 1;
    protected static final int NULL_ROW_VALUES = 3;
    private ExcelProcessorSubClassTesting testProcessor;

    private static class ExcelProcessorSubClassTesting extends ExcelProcessor {

        public ExcelProcessorSubClassTesting(String workbookPath, int sheetNumber) {
            super(workbookPath, sheetNumber);
        }

        public ExcelProcessorSubClassTesting(String workbookPath, String sheetName) {
            super(workbookPath, sheetName);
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

            assertEquals(getMessage("error.lectura.archivo", FALSE_PATH), exception.getMessage());
        }

        @Test
        void testSuccessulWorkbookInitWithSheetNumber() {
            ExcelProcessor processor = Mockito.spy(new ExcelProcessorSubClassTesting(ORIGINAL_FILE_PATH, CORRECT_SHEET_NUMBER));

            Workbook mockWorkbook = mock(Workbook.class);
            Sheet mockSheet = mock(Sheet.class);

            doReturn(mockWorkbook).when(processor).loadWorkbook();
            doReturn(mockSheet).when(processor).getSheetByNumber(CORRECT_SHEET_NUMBER);
            doReturn(new LinkedHashMap<>(CURRENT_HEADERS)).when(processor).getWorkbookHeaders();

            processor.initExcelProcessor();
            verify(processor, times(1)).getSheetByNumber(CORRECT_SHEET_NUMBER);

            assertEquals(mockWorkbook, processor.activeWorkbook);
            assertEquals(CURRENT_HEADERS, processor.headersEstructure);
        }

        @Test
        void testSuccessulWorkbookInitWithSheetName() {
            ExcelProcessor processor = Mockito.spy(new ExcelProcessorSubClassTesting(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME));

            Workbook mockWorkbook = mock(Workbook.class);
            Sheet mockSheet = mock(Sheet.class);

            doReturn(mockWorkbook).when(processor).loadWorkbook();
            doReturn(mockSheet).when(processor).getSheetByName(CORRECT_SHEET_NAME);
            doReturn(new LinkedHashMap<>(CURRENT_HEADERS)).when(processor).getWorkbookHeaders();

            processor.initExcelProcessor();
            verify(processor, times(1)).getSheetByName(CORRECT_SHEET_NAME);

            assertEquals(mockWorkbook, processor.activeWorkbook);
            assertEquals(CURRENT_HEADERS, processor.headersEstructure);
        }
    }

    @Nested
    class AfterInitializeWokbookTest {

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

            assertEquals(getMessage("error.lectura.archivo.hoja", notFoundSheet), exception.getMessage());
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

            assertEquals(getMessage("error.lectura.archivo.hoja", notFoundSheet), exception.getMessage());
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

            assertEquals(getMessage("error.hoja.encabezados"), exception.getMessage());
        }

        @Test
        void testGetHeaderPositionNumber() {
            testProcessor.headersEstructure = new LinkedHashMap<>(CURRENT_HEADERS);

            int initPosition = testProcessor.getHeaderPosition(USUARIO);
            int lastPosition = testProcessor.getHeaderPosition(TELEFONO);

            assertEquals(0, initPosition);
            assertEquals(4, lastPosition);
        }

        @Test
        void testShouldThrowExceptionWhenHeaderNameNotExistInSheet() {
            String headerName = "NoExiste";
            testProcessor.headersEstructure = new LinkedHashMap<>(CURRENT_HEADERS);

            SheetException exception = assertThrows(
                    SheetException.class,
                    () -> testProcessor.getHeaderPosition(headerName)
            );

            assertEquals(getMessage("error.hoja.encabezados.nombre", headerName), exception.getMessage());
        }

        @Test
        void testGetHeaderPositionListNumber() {
            testProcessor.headersEstructure = new LinkedHashMap<>(CURRENT_HEADERS);
            String[] headersName = {CONTRASENA, EDAD};
            List<Integer> expected = List.of(1, 3);

            List<Integer> integerList = testProcessor.getHeadersPositionList(headersName);

            assertArrayEquals(expected.toArray(), integerList.toArray());
        }

        @Test
        void testGetEmptyHeaderPositionList() {
            testProcessor.headersEstructure = new LinkedHashMap<>(CURRENT_HEADERS);
            String[] headersName = {"prueba", "otraPrueba"};

            List<Integer> integerList = testProcessor.getHeadersPositionList(headersName);

            assertTrue(integerList.isEmpty());
        }

        @Test
        void testGetAllRowValuesForSpecificColumnHeader() {
            testProcessor.targetSheet = testProcessor.getSheetByName(CORRECT_SHEET_NAME);
            testProcessor.headersEstructure = new LinkedHashMap<>(CURRENT_HEADERS);
            List<String> expectedList = List.of("usuario1", "usuario2", "usuario3", "usuario4");

            List<String> valueList = testProcessor.getColumnsValues(USUARIO);

            assertArrayEquals(expectedList.toArray(), valueList.toArray());
        }

        @Test
        void testGetAllRowValuesForSpecificColumnHeaderWithEmptyCells() {
            testProcessor.targetSheet = testProcessor.getSheetByName(EMPTY_CELLS_SHEET);
            testProcessor.headersEstructure = new LinkedHashMap<>(CURRENT_HEADERS);
            List<String> expectedList1 = List.of(EMPTY, "hansee", "pablo", "juana");
            List<String> expectedList2 = List.of("24", "55", "12", EMPTY);

            List<String> valueList1 = testProcessor.getColumnsValues(NOMBRE);
            List<String> valueList2 = testProcessor.getColumnsValues(EDAD);

            assertArrayEquals(expectedList1.toArray(), valueList1.toArray());
            assertArrayEquals(expectedList2.toArray(), valueList2.toArray());
        }

        @Test
        void testGetAllRowValuesForSpecificColumnHeaderWithNullRows() {
            testProcessor.targetSheet = testProcessor.getSheetByName(NULL_ROWS_SHEET);
            testProcessor.headersEstructure = new LinkedHashMap<>(CURRENT_HEADERS);
            List<String> expectedList = List.of("usuario1", "usuario2", EMPTY, "usuario3", EMPTY, "usuario4");

            List<String> valueList = testProcessor.getColumnsValues(USUARIO);

            assertArrayEquals(expectedList.toArray(), valueList.toArray());
        }

        @Test
        void testGetAllColumnValuesForSpecificRowNumber() {
            testProcessor.targetSheet = testProcessor.getSheetByName(CORRECT_SHEET_NAME);
            testProcessor.headersEstructure = new LinkedHashMap<>(CURRENT_HEADERS);
            List<String> expectedList = List.of("usuario1", "pyplotlib123", "pedro", "24", "3112334455");

            List<String> valueList = testProcessor.getRowValues(CORRECT_ROW_VALUES);

            assertArrayEquals(expectedList.toArray(), valueList.toArray());
        }

        @Test
        void testGetEmptyListWhenAllRowValuesNull() {
            testProcessor.targetSheet = testProcessor.getSheetByName(NULL_ROWS_SHEET);
            testProcessor.headersEstructure = new LinkedHashMap<>(CURRENT_HEADERS);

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

            assertEquals(getMessage("error.hoja.encabezados"), exception.getMessage());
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

            LinkedHashMap<String ,String> result = testProcessor.getRowValues(CURRENT_HEADERS, NULL_ROW_VALUES);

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
                                        anyString()),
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
        void testShouldThrowExceptionWhenCreateWorkbookCopyFilePathNotExist() {
            String fakePath = ORIGINAL_FILE_PATH.concat("404");
            ExcelProcessor processor = new ExcelProcessorSubClassTesting(fakePath, CORRECT_SHEET_NUMBER);

            ExcelReadException exception = assertThrows(
                    ExcelReadException.class,
                    processor::createWorkbookCopy
            );

            assertEquals(getMessage("error.lectura.archivo", fakePath), exception.getMessage());
        }

        @Test
        void testCreateWorkbookCopyByInputStream() throws IOException {
            // Crear un workbook en memoria
            Workbook original = new XSSFWorkbook();
            Sheet sheet = original.createSheet("Hoja1");
            Row row = sheet.createRow(0);
            row.createCell(0).setCellValue("Hola mundo");
            // Escribirlo a un ByteArrayInputStream
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            original.write(out);
            ByteArrayInputStream input = new ByteArrayInputStream(out.toByteArray());
            // Instanciar la clase bajo prueba (puedes mockear el path si lo necesitas)
            ExcelProcessor processor = new ExcelProcessorSubClassTesting(ORIGINAL_FILE_PATH, CORRECT_SHEET_NUMBER);

            Workbook copyWorkbook = processor.createWorkbookCopy(input);

            // Verificar que la copia no es el mismo objeto
            assertNotSame(original, copyWorkbook);
            assertEquals("Hola mundo", copyWorkbook.getSheetAt(0).getRow(0).getCell(0).getStringCellValue());
        }

        @Test
        void testShouldThrowExceptionWhenCreateWorkbookCopyInputDataIsInvalid() {
            byte[] invalidContent = "Invalid Excel".getBytes();
            ByteArrayInputStream input = new ByteArrayInputStream(invalidContent);
            ExcelProcessor processor = new ExcelProcessorSubClassTesting(ORIGINAL_FILE_PATH, CORRECT_SHEET_NUMBER);

            ExcelException exception = assertThrows(
                    ExcelException.class,
                    () -> processor.createWorkbookCopy(input)
            );

            assertEquals(getMessage("error.excel.crear.copia", ORIGINAL_FILE_PATH), exception.getMessage());
        }
    }
}
