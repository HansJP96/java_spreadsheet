package org.excelflow.core;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.excelflow.exceptions.ExcelException;
import org.excelflow.exceptions.core.ExcelReadException;
import org.excelflow.exceptions.core.SheetException;
import org.excelflow.exceptions.utils.ExcelInstanceException;
import org.excelflow.models.TestModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;

import static org.apache.commons.lang3.StringUtils.EMPTY;
import static org.excelflow.models.StaticNames.*;
import static org.excelflow.models.TestConstants.*;
import static org.excelflow.models.TestData.*;
import static org.excelflow.utils.MessageUtils.getMessage;
import static org.junit.jupiter.api.Assertions.*;

public class ExcelWriterTest {

    private ExcelWriter writer;
    private ExcelReader readerResult;

    private static final String FAKE_HEADER_NAME = "name";
    private static final String FAKE_HEADER_AGE = "age";

    @Nested
    class NoWorkBookLoadRequired {

        @Test
        void testShouldThrowExceptionWhenAHeaderNotExist() {
            writer = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
            String incorrectHeader = FAKE_HEADER_AGE;
            String[] rowValuesEdad = {null, TEST_AGE_1, null, null};

            SheetException exception = assertThrows(
                    SheetException.class,
                    () -> writer.modifyColumnData(incorrectHeader, rowValuesEdad)
            );

            assertEquals(getMessage("error.sheet.header.name", incorrectHeader), exception.getMessage());
        }

        @Test
        void testShouldThrowExceptionWhenAllHeaderHasNotCoincidence() {
            writer = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
            String[] headersData = {FAKE_HEADER_NAME, FAKE_HEADER_AGE};
            String[] rowValuesNombre = {EMPTY, null, TEST_NAME_1, EMPTY};
            String[] rowValuesEdad = {null, TEST_AGE_2, null, null};

            SheetException exception = assertThrows(
                    SheetException.class,
                    () -> writer.modifyMultipleColumnsData(headersData, rowValuesNombre, rowValuesEdad)
            );

            assertEquals(
                    getMessage(
                            "error.sheet.header.names",
                            String.format("%s, %s", FAKE_HEADER_NAME, FAKE_HEADER_AGE)
                    ),
                    exception.getMessage()
            );
        }

        @Test
        void testModifyDataWithEmptyListShouldThrowException() {
            writer = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);

            ExcelInstanceException exception = assertThrows(
                    ExcelInstanceException.class,
                    () -> writer.modifyData(List.of())
            );

            assertEquals(getMessage("error.instance.list.empty"), exception.getMessage());
        }

        @Test
        void testShouldThrowExceptionWhenCreateWorkbookCopyFilePathNotExist() {
            String fakePath = ORIGINAL_FILE_PATH.concat("404");

            ExcelReadException exception = assertThrows(
                    ExcelReadException.class,
                    () -> ExcelProcessorFactory.createWriter(fakePath, CORRECT_SHEET_NUMBER, DESTINY_PATH)
            );

            assertEquals(getMessage("error.read.file", fakePath), exception.getMessage());
        }

        @Test
        void testCreateWorkbookCopyByInputStream() throws IOException {
            Workbook original = new XSSFWorkbook();
            Sheet sheet = original.createSheet("Sheet1");
            Row row = sheet.createRow(0);
            row.createCell(0).setCellValue("Hello World");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            original.write(out);
            ByteArrayInputStream input = new ByteArrayInputStream(out.toByteArray());

            writer = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
            Workbook copyWorkbook = writer.createWorkbookCopy(input);

            assertNotSame(original, copyWorkbook);
            assertEquals("Hello World", copyWorkbook.getSheetAt(0).getRow(0).getCell(0).getStringCellValue());
        }

        @Test
        void testShouldThrowExceptionWhenCreateWorkbookCopyInputDataIsInvalid() {
            byte[] invalidContent = "Invalid Excel".getBytes();
            ByteArrayInputStream input = new ByteArrayInputStream(invalidContent);
            writer = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);

            ExcelException exception = assertThrows(
                    ExcelException.class,
                    () -> writer.createWorkbookCopy(input)
            );

            assertEquals(getMessage("error.excel.copy.create", ORIGINAL_FILE_PATH), exception.getMessage());
        }
    }

    @Nested
    class WorkBookLoadRequired {

        @AfterEach
        void tearDown() {
            readerResult.closeWorkbook();
        }

        @Nested
        class RawDataModification {

            @Nested
            class RawDataModificationByColumn {

                @Test
                void testModifyTwoColumnExistingDataWithNewValues() {
                    writer = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    String[] rowValuesUsuario = {TEST_USER_1, TEST_USER_2, TEST_USER_3, TEST_USER_4};
                    String[] rowValuesTelefono = {TEST_PHONE_1, TEST_PHONE_2, TEST_PHONE_3, TEST_PHONE_4};

                    writer.modifyColumnData(USUARIO, rowValuesUsuario);
                    writer.modifyColumnData(TELEFONO, rowValuesTelefono);

                    readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
                    List<LinkedHashMap<String, String>> resultSheetData = readerResult.getSheetData();
                    assertEquals(TEST_USER_1, resultSheetData.get(0).get(USUARIO));
                    assertEquals(TEST_USER_2, resultSheetData.get(1).get(USUARIO));
                    assertEquals(TEST_USER_3, resultSheetData.get(2).get(USUARIO));
                    assertEquals(TEST_USER_4, resultSheetData.get(3).get(USUARIO));
                    assertEquals(TEST_PHONE_1, resultSheetData.get(0).get(TELEFONO));
                    assertEquals(TEST_PHONE_2, resultSheetData.get(1).get(TELEFONO));
                    assertEquals(TEST_PHONE_3, resultSheetData.get(2).get(TELEFONO));
                    assertEquals(TEST_PHONE_4, resultSheetData.get(3).get(TELEFONO));
                }

                @Test
                void testModifyColumnDataWithNullValues() {
                    writer = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    String[] rowValuesUsuario = {null, null, TEST_USER_1, TEST_USER_2};

                    writer.modifyColumnData(USUARIO, rowValuesUsuario);

                    readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
                    List<LinkedHashMap<String, String>> resultSheetData = readerResult.getSheetData();
                    assertEquals(TEST_USER_1, resultSheetData.get(0).get(USUARIO));
                    assertEquals(TEST_USER_2, resultSheetData.get(1).get(USUARIO));
                    assertEquals(TEST_USER_1, resultSheetData.get(2).get(USUARIO));
                    assertEquals(TEST_USER_2, resultSheetData.get(3).get(USUARIO));
                }

                @Test
                void testModifyColumnDataWithEmptyValues() {
                    writer = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    String[] rowValuesUsuario = {EMPTY, EMPTY, TEST_USER_4, TEST_USER_3};

                    writer.modifyColumnData(USUARIO, rowValuesUsuario);

                    readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
                    List<LinkedHashMap<String, String>> resultSheetData = readerResult.getSheetData();
                    assertEquals(EMPTY, resultSheetData.get(0).get(USUARIO));
                    assertEquals(EMPTY, resultSheetData.get(1).get(USUARIO));
                    assertEquals(TEST_USER_4, resultSheetData.get(2).get(USUARIO));
                    assertEquals(TEST_USER_3, resultSheetData.get(3).get(USUARIO));
                }

                @Test
                void testModifyOneColumnUpdatingValues() {
                    writer = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    String[] rowValuesUsuario = {TEST_USER_4, TEST_USER_3, TEST_USER_2, TEST_USER_1};

                    writer.modifyColumnData(USUARIO, rowValuesUsuario);

                    readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
                    List<LinkedHashMap<String, String>> resultSheetData = readerResult.getSheetData();
                    assertEquals(TEST_USER_4, resultSheetData.get(0).get(USUARIO));
                    assertEquals(TEST_USER_3, resultSheetData.get(1).get(USUARIO));
                    assertEquals(TEST_USER_2, resultSheetData.get(2).get(USUARIO));
                    assertEquals(TEST_USER_1, resultSheetData.get(3).get(USUARIO));
                }

                @Test
                void testModifyOneColumnAddingNewValues() {
                    writer = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    String[] rowValuesUsuario = {null, null, null, null, TEST_USER_5, TEST_USER_6};

                    writer.modifyColumnData(USUARIO, rowValuesUsuario);

                    readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
                    List<LinkedHashMap<String, String>> resultSheetData = readerResult.getSheetData();
                    assertEquals(TEST_USER_1, resultSheetData.get(0).get(USUARIO));
                    assertEquals(TEST_USER_2, resultSheetData.get(1).get(USUARIO));
                    assertEquals(TEST_USER_3, resultSheetData.get(2).get(USUARIO));
                    assertEquals(TEST_USER_4, resultSheetData.get(3).get(USUARIO));
                    assertEquals(TEST_USER_5, resultSheetData.get(4).get(USUARIO));
                    assertEquals(TEST_USER_6, resultSheetData.get(5).get(USUARIO));
                }

                @Test
                void testModifyMultipleColumnsDataWithValues() {
                    writer = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    String[] headersData = {NOMBRE, EDAD};
                    String[] rowValuesNombre = {EMPTY, null, TEST_CHANGED_NAME, EMPTY};
                    String[] rowValuesEdad = {null, TEST_CHANGED_AGE, null, null};

                    writer.modifyMultipleColumnsData(headersData, rowValuesNombre, rowValuesEdad);

                    readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
                    List<LinkedHashMap<String, String>> resultSheetData = readerResult.getSheetData();
                    assertEquals(EMPTY, resultSheetData.get(0).get(NOMBRE));
                    assertEquals(TEST_NAME_2, resultSheetData.get(1).get(NOMBRE));
                    assertEquals(TEST_CHANGED_NAME, resultSheetData.get(2).get(NOMBRE));
                    assertEquals(EMPTY, resultSheetData.get(3).get(NOMBRE));

                    assertEquals(TEST_AGE_1, resultSheetData.get(0).get(EDAD));
                    assertEquals(TEST_CHANGED_AGE, resultSheetData.get(1).get(EDAD));
                    assertEquals(TEST_AGE_3, resultSheetData.get(2).get(EDAD));
                    assertEquals(TEST_AGE_4, resultSheetData.get(3).get(EDAD));
                }

                @Test
                void testModifyMultipleColumnsDataWithOneIncorrectNamedHeader() {
                    writer = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    String[] headersData = {NOMBRE, FAKE_HEADER_AGE};
                    String[] rowValuesNombre = {TEST_NAME_3, TEST_NAME_1, TEST_NAME_4, EMPTY};
                    String[] rowValuesEdad = {EMPTY, TEST_AGE_3, TEST_AGE_2, TEST_AGE_1};

                    writer.modifyMultipleColumnsData(headersData, rowValuesNombre, rowValuesEdad);

                    readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
                    List<LinkedHashMap<String, String>> resultSheetData = readerResult.getSheetData();
                    assertEquals(TEST_NAME_3, resultSheetData.get(0).get(NOMBRE));
                    assertEquals(TEST_NAME_1, resultSheetData.get(1).get(NOMBRE));
                    assertEquals(TEST_NAME_4, resultSheetData.get(2).get(NOMBRE));
                    assertEquals(EMPTY, resultSheetData.get(3).get(NOMBRE));

                    assertNull(resultSheetData.get(0).get(FAKE_HEADER_AGE));
                    assertNull(resultSheetData.get(1).get(FAKE_HEADER_AGE));
                }
            }

            @Nested
            class RawDataModificationByRow {

                @Test
                void testModifyRowDataWithOneHeader() {
                    writer = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    int rowToModify = 2;
                    int objectRowPosition = rowToModify - 1;
                    Map<String, String> headersValueToModify = new LinkedHashMap<>();
                    headersValueToModify.put(USUARIO, "usuarioActualizado");

                    writer.modifyRowData(rowToModify, headersValueToModify);

                    readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
                    List<LinkedHashMap<String, String>> resultSheetData = readerResult.getSheetData();
                    assertEquals("usuarioActualizado", resultSheetData.get(objectRowPosition).get(USUARIO));
                    assertEquals("hansee", resultSheetData.get(objectRowPosition).get(NOMBRE));
                }

                @Test
                void testModifyRowDataWithMultipleValidHeaders() {
                    writer = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    int rowToModify = 2;
                    int objectRowPosition = rowToModify - 1;
                    Map<String, String> headersValueToModify = new LinkedHashMap<>();
                    headersValueToModify.put(USUARIO, "usuarioModificado");
                    headersValueToModify.put(NOMBRE, "NuevoNombre");
                    headersValueToModify.put(EDAD, "99");

                    writer.modifyRowData(rowToModify, headersValueToModify);

                    readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
                    List<LinkedHashMap<String, String>> resultSheetData = readerResult.getSheetData();
                    assertEquals("usuarioModificado", resultSheetData.get(objectRowPosition).get(USUARIO));
                    assertEquals("NuevoNombre", resultSheetData.get(objectRowPosition).get(NOMBRE));
                    assertEquals("99", resultSheetData.get(objectRowPosition).get(EDAD));
                }

                @Test
                void testModifyMultipleRowsData() {
                    writer = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    Map<String, String> headersValueToModify1 = new LinkedHashMap<>();
                    headersValueToModify1.put(USUARIO, TEST_USER_4);
                    headersValueToModify1.put(CONTRASENA, TEST_PASSWORD_4);
                    headersValueToModify1.put(NOMBRE, TEST_NAME_4);
                    headersValueToModify1.put(TELEFONO, TEST_PHONE_4);
                    Map<String, String> headersValueToModify2 = new LinkedHashMap<>();
                    headersValueToModify2.put(USUARIO, TEST_USER_1);
                    headersValueToModify2.put(CONTRASENA, TEST_PASSWORD_1);
                    headersValueToModify2.put(NOMBRE, TEST_NAME_1);
                    headersValueToModify2.put(TELEFONO, TEST_PHONE_1);
                    List<Map<String, String>> data = new ArrayList<>();
                    data.add(headersValueToModify1);
                    data.add(headersValueToModify2);

                    writer.modifyMultipleRowsData(data);

                    readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
                    List<LinkedHashMap<String, String>> resultSheetData = readerResult.getSheetData();
                    assertEquals(TEST_USER_4, resultSheetData.get(0).get(USUARIO));
                    assertEquals(TEST_PASSWORD_4, resultSheetData.get(0).get(CONTRASENA));
                    assertEquals(TEST_NAME_4, resultSheetData.get(0).get(NOMBRE));
                    assertEquals(TEST_AGE_1, resultSheetData.get(0).get(EDAD));
                    assertEquals(TEST_PHONE_4, resultSheetData.get(0).get(TELEFONO));
                    assertEquals(TEST_USER_1, resultSheetData.get(1).get(USUARIO));
                    assertEquals(TEST_PASSWORD_1, resultSheetData.get(1).get(CONTRASENA));
                    assertEquals(TEST_NAME_1, resultSheetData.get(1).get(NOMBRE));
                    assertEquals(TEST_AGE_2, resultSheetData.get(1).get(EDAD));
                    assertEquals(TEST_PHONE_1, resultSheetData.get(1).get(TELEFONO));
                }
            }
        }

        @Nested
        class ObjectDataModification {

            @Test
            void testModifyDataWithAnnotatedObjects() {
                writer = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                TestModel model1 = new TestModel();
                model1.setUsuario(TEST_USER_4);
                model1.setContrasena(TEST_PASSWORD_4);
                model1.setNombre(TEST_NAME_4);
                model1.setEdad(TEST_AGE_4);
                model1.setTelefono(TEST_PHONE_4);

                TestModel model2 = new TestModel();
                model2.setUsuario(TEST_USER_1);
                model2.setContrasena(TEST_PASSWORD_1);
                model2.setNombre(TEST_NAME_1);
                model2.setEdad(TEST_AGE_1);
                model2.setTelefono(TEST_PHONE_1);

                writer.modifyData(List.of(model1, model2));

                readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
                List<LinkedHashMap<String, String>> resultSheetData = readerResult.getSheetData();
                assertEquals(TEST_USER_4, resultSheetData.get(0).get(USUARIO));
                assertEquals(TEST_PASSWORD_4, resultSheetData.get(0).get(CONTRASENA));
                assertEquals(TEST_NAME_4, resultSheetData.get(0).get(NOMBRE));
                assertEquals(TEST_AGE_4, resultSheetData.get(0).get(EDAD));
                assertEquals(TEST_PHONE_4, resultSheetData.get(0).get(TELEFONO));
                assertEquals(TEST_USER_1, resultSheetData.get(1).get(USUARIO));
                assertEquals(TEST_PASSWORD_1, resultSheetData.get(1).get(CONTRASENA));
                assertEquals(TEST_NAME_1, resultSheetData.get(1).get(NOMBRE));
                assertEquals(TEST_AGE_1, resultSheetData.get(1).get(EDAD));
                assertEquals(TEST_PHONE_1, resultSheetData.get(1).get(TELEFONO));
            }

            @Test
            void testModifyDataWithPartiallyAnnotatedModel() {
                writer = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                org.excelflow.models.TestModelIncomplete model = new org.excelflow.models.TestModelIncomplete();
                model.setUsuario(TEST_USER_3);
                model.setContrasena(TEST_PASSWORD_3);

                writer.modifyData(List.of(model));

                readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
                List<LinkedHashMap<String, String>> resultSheetData = readerResult.getSheetData();
                assertEquals(TEST_USER_3, resultSheetData.get(0).get(USUARIO));
                assertEquals(TEST_PASSWORD_3, resultSheetData.get(0).get(CONTRASENA));
                // Original values preserved for non-annotated fields
                assertEquals(TEST_NAME_1, resultSheetData.get(0).get(NOMBRE));
                assertEquals(TEST_AGE_1, resultSheetData.get(0).get(EDAD));
                assertEquals(TEST_PHONE_1, resultSheetData.get(0).get(TELEFONO));
            }
        }
    }
}

