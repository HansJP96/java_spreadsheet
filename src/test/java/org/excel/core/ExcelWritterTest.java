package org.excel.core;

import org.apache.poi.ss.usermodel.Workbook;
import org.excel.exceptions.core.SheetException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.apache.commons.lang3.StringUtils.EMPTY;
import static org.excel.core.ExcelProcessorTest.*;
import static org.excel.models.StaticNames.*;
import static org.excel.utils.MessageUtils.getMessage;
import static org.junit.jupiter.api.Assertions.*;

public class ExcelWritterTest {

    private ExcelWritter writter;
    private ExcelReader readerResult;
    private static final String DESTINY_PATH = "src/test/resources/final/test_correct.xlsx";

    private final String FAKE_HEADER_NAME = "name";
    private final String FAKE_HEADER_AGE = "age";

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

    private final String TEST_USER_5 = "usuario5";
    private final String TEST_USER_6 = "usuario6";
    private final String TEST_CHANGED_AGE = "100";
    private final String TEST_CHANGED_NAME = "nombreModificado";

    @Nested
    class NoWorkBookLoadRequired {

        private Workbook testWorkbook;

        @Test
        void testShouldThrowExceptionWhenAHeaderNotExist() {
            writter = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
            String incorrectHeader = FAKE_HEADER_AGE;
            String[] rowValuesEdad = {null, TEST_AGE_1, null, null};

            SheetException exception = assertThrows(
                    SheetException.class,
                    () -> writter.modifyColumnData(incorrectHeader, rowValuesEdad)
            );

            assertEquals(getMessage("error.hoja.encabezados.nombre", incorrectHeader), exception.getMessage());
        }

        @Test
        void testShouldThrowExceptionWhenAllHeaderHasNotCoincidence() {
            writter = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
            String[] headersData = {FAKE_HEADER_NAME, FAKE_HEADER_AGE};
            String[] rowValuesNombre = {EMPTY, null, TEST_NAME_1, EMPTY};
            String[] rowValuesEdad = {null, TEST_AGE_2, null, null};

            SheetException exception = assertThrows(
                    SheetException.class,
                    () -> writter.modifyMultipleColumnsData(headersData, rowValuesNombre, rowValuesEdad)
            );

            assertEquals(
                    getMessage(
                            "error.hoja.encabezados.nombre_array",
                            String.format("%s, %s", FAKE_HEADER_NAME, FAKE_HEADER_AGE)
                    ),
                    exception.getMessage()
            );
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
                    writter = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    String[] rowValuesUsuario = {TEST_USER_1, TEST_USER_2, TEST_USER_3, TEST_USER_4};
                    String[] rowValuesTelefono = {TEST_PHONE_1, TEST_PHONE_2, TEST_PHONE_3, TEST_PHONE_4};

                    writter.modifyColumnData(USUARIO, rowValuesUsuario);
                    writter.modifyColumnData(TELEFONO, rowValuesTelefono);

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
                    writter = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    String[] rowValuesUsuario = {null, null, TEST_USER_1, TEST_USER_2};

                    writter.modifyColumnData(USUARIO, rowValuesUsuario);

                    readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
                    List<LinkedHashMap<String, String>> resultSheetData = readerResult.getSheetData();
                    assertEquals(TEST_USER_1, resultSheetData.get(0).get(USUARIO));
                    assertEquals(TEST_USER_2, resultSheetData.get(1).get(USUARIO));
                    assertEquals(TEST_USER_1, resultSheetData.get(2).get(USUARIO));
                    assertEquals(TEST_USER_2, resultSheetData.get(3).get(USUARIO));
                }

                @Test
                void testModifyColumnDataWithEmptyValues() {
                    writter = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    String[] rowValuesUsuario = {EMPTY, EMPTY, TEST_USER_4, TEST_USER_3};

                    writter.modifyColumnData(USUARIO, rowValuesUsuario);

                    readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
                    List<LinkedHashMap<String, String>> resultSheetData = readerResult.getSheetData();
                    assertEquals(EMPTY, resultSheetData.get(0).get(USUARIO));
                    assertEquals(EMPTY, resultSheetData.get(1).get(USUARIO));
                    assertEquals(TEST_USER_4, resultSheetData.get(2).get(USUARIO));
                    assertEquals(TEST_USER_3, resultSheetData.get(3).get(USUARIO));
                }

                @Test
                void testModifyOneColumnUpdatingValues() {
                    writter = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    String[] rowValuesUsuario = {TEST_USER_4, TEST_USER_3, TEST_USER_2, TEST_USER_1};

                    writter.modifyColumnData(USUARIO, rowValuesUsuario);

                    readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
                    List<LinkedHashMap<String, String>> resultSheetData = readerResult.getSheetData();
                    assertEquals(TEST_USER_4, resultSheetData.get(0).get(USUARIO));
                    assertEquals(TEST_USER_3, resultSheetData.get(1).get(USUARIO));
                    assertEquals(TEST_USER_2, resultSheetData.get(2).get(USUARIO));
                    assertEquals(TEST_USER_1, resultSheetData.get(3).get(USUARIO));
                }

                @Test
                void testModifyOneColumnAddingNewValues() {
                    writter = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    String[] rowValuesUsuario = {null, null, null, null, TEST_USER_5, TEST_USER_6};

                    writter.modifyColumnData(USUARIO, rowValuesUsuario);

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
                    writter = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    String[] headersData = {NOMBRE, EDAD};
                    String[] rowValuesNombre = {EMPTY, null, TEST_CHANGED_NAME, EMPTY};
                    String[] rowValuesEdad = {null, TEST_CHANGED_AGE, null, null};

                    writter.modifyMultipleColumnsData(headersData, rowValuesNombre, rowValuesEdad);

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
                    writter = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    String[] headersData = {NOMBRE, FAKE_HEADER_AGE};
                    String[] rowValuesNombre = {TEST_NAME_3, TEST_NAME_1, TEST_NAME_4, EMPTY};
                    String[] rowValuesEdad = {EMPTY, TEST_AGE_3, TEST_AGE_2, TEST_AGE_1};

                    writter.modifyMultipleColumnsData(headersData, rowValuesNombre, rowValuesEdad);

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

//            @Nested
//            class ObjectDataModificationByColumn {
//
//                @Test
//                void testModifyTwoColumnExistingDataWithNewValues() {
//                    writter = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
//                    TestModel firstTestModel = new TestModel();
//                    firstTestModel.setNombre(TEST_NAME_4);
//                    firstTestModel.setTelefono(TEST_PHONE_4);
//                    TestModel secondTestModel = new TestModel();
//                    secondTestModel.setNombre(TEST_NAME_3);
//                    secondTestModel.setTelefono(TEST_PHONE_3);
//
//                    //TODO: FALTA MIRAR QUE ESTE BIEN CONSRUIDA LA DATA Y PROBARLO
//                    //TODO: TAMBIEN LO SEPARE POR TIPO DE OBJECTO DE RECUPERACION EN NESTED CLASS, REVISAR SI SE NECESITAN MAS METODOS OBTENER DATOS ROW
//                    writter.modifyColumnData(NOMBRE, List.of(firstTestModel, secondTestModel));
//                    writter.modifyColumnData(TELEFONO, List.of(firstTestModel, secondTestModel));
//
//                    readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
//                    List<TestModel> resultSheetData = readerResult.getSheetData(TestModel.class);
//                    assertEquals(TEST_NAME_4, resultSheetData.get(0).getNombre());
//                    assertEquals(TEST_NAME_3, resultSheetData.get(1).getNombre());
//                    assertEquals(TEST_PHONE_4, resultSheetData.get(0).getTelefono());
//                    assertEquals(TEST_PHONE_3, resultSheetData.get(1).getTelefono());
//                }
//
//                @Test
//                void testModifyColumnDataWithNullValues() {
//                    writter = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, EMPTY_CELLS_SHEET, DESTINY_PATH);
//                    TestModel firstTestModel = new TestModel();
//                    firstTestModel.setUsuario(null);
//                    firstTestModel.setContrasena(TEST_PASSWORD_2);
//                    firstTestModel.setNombre(null);
//                    firstTestModel.setEdad(null);
//                    firstTestModel.setTelefono(null);
//
//                    writter.modifyColumnData(TEST_PASSWORD_2, List.of(firstTestModel));
//
//                    readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, EMPTY_CELLS_SHEET);
//                    List<TestModel> resultSheetData = readerResult.getSheetData(TestModel.class);
//                    assertEquals(TEST_USER_1, resultSheetData.get(0).getUsuario());
//                    assertEquals(TEST_PASSWORD_2, resultSheetData.get(0).getContrasena());
//                    assertEquals(TEST_NAME_1, resultSheetData.get(0).getNombre());
//                    assertEquals(TEST_AGE_1, resultSheetData.get(0).getEdad());
//                    assertEquals(TEST_PHONE_1, resultSheetData.get(0).getTelefono());
//                }
//            }

            @Nested
            class RawDataModificationByRow {

                @Test
                void testModifyRowDataWithOneHeader() {
                    writter = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    int rowToModify = 2;
                    int objectRowPosition = rowToModify - 1;
                    Map<String, String> headersValueToModify = new LinkedHashMap<>();
                    headersValueToModify.put(USUARIO, "usuarioActualizado");

                    writter.modifyRowData(rowToModify, headersValueToModify);

                    readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
                    List<LinkedHashMap<String, String>> resultSheetData = readerResult.getSheetData();
                    assertEquals("usuarioActualizado", resultSheetData.get(objectRowPosition).get(USUARIO));
                    assertEquals("hansee", resultSheetData.get(objectRowPosition).get(NOMBRE));
                }

                @Test
                void testModifyRowDataWithMultipleValidHeaders() {
                    writter = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
                    int rowToModify = 2;
                    int objectRowPosition = rowToModify - 1;
                    Map<String, String> headersValueToModify = new LinkedHashMap<>();
                    headersValueToModify.put(USUARIO, "usuarioModificado");
                    headersValueToModify.put(NOMBRE, "NuevoNombre");
                    headersValueToModify.put(EDAD, "99");

                    writter.modifyRowData(1, headersValueToModify);

                    readerResult = ExcelProcessorFactory.createReader(DESTINY_PATH, CORRECT_SHEET_NAME);
                    List<LinkedHashMap<String, String>> resultSheetData = readerResult.getSheetData();
                    assertEquals("usuarioModificado", resultSheetData.get(objectRowPosition).get(USUARIO));
                    assertEquals("NuevoNombre", resultSheetData.get(objectRowPosition).get(NOMBRE));
                    assertEquals("99", resultSheetData.get(objectRowPosition).get(EDAD));
                }

                @Test
                void testModifyMultipleRowsData() {
                    writter = ExcelProcessorFactory.createWriter(ORIGINAL_FILE_PATH, CORRECT_SHEET_NAME, DESTINY_PATH);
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

                    writter.modifyMultipleRowsData(data);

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

            @Nested
            class ObjectDataModification {

            }
        }
    }
}
