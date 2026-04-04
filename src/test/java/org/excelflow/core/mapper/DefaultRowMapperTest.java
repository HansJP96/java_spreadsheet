package org.excelflow.core.mapper;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.excelflow.annotations.ExcelMapper;
import org.excelflow.core.ExcelProcessorFactory;
import org.excelflow.exceptions.core.FieldConversionException;
import org.excelflow.exceptions.core.RowMappingException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link DefaultRowMapper} with type-aware conversion
 * and error aggregation.
 */
class DefaultRowMapperTest {

    private static DefaultRowMapper mapper;

    @Getter
    @Setter
    @NoArgsConstructor
    public static class TypedModel {

        @ExcelMapper(header = "name")
        private String name;

        @ExcelMapper(header = "age")
        private Integer age;

        @ExcelMapper(header = "salary")
        private Double salary;

        @ExcelMapper(header = "active")
        private Boolean active;

        @ExcelMapper(header = "score")
        private Long score;

        @ExcelMapper(header = "rate")
        private Float rate;

        @ExcelMapper(header = "balance", format = "#,##0.00")
        private BigDecimal balance;

        @ExcelMapper(header = "birthdate", format = "dd/MM/yyyy")
        private LocalDate birthdate;

        @ExcelMapper(header = "tags", separator = ";")
        private List<String> tags;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class InvalidModel {

        @ExcelMapper(header = "age")
        private Integer age;

        @ExcelMapper(header = "salary")
        private Double salary;

        @ExcelMapper(header = "birthdate")
        private LocalDate birthdate;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class StringOnlyModel {

        @ExcelMapper(header = "name")
        private String name;

        @ExcelMapper(header = "value")
        private String value;
    }

    @BeforeAll
    static void setUp() {
        mapper = new DefaultRowMapper(ExcelProcessorFactory.createDefaultRegistry());
    }

    // ── toInstance: successful conversion ────────────────────────────────

    @Nested
    class SuccessfulConversionTest {

        @Test
        void testToInstanceAllTypedFields() {
            Map<String, String> rowData = new LinkedHashMap<>();
            rowData.put("name", "John");
            rowData.put("age", "30");
            rowData.put("salary", "50000.75");
            rowData.put("active", "true");
            rowData.put("score", "999999");
            rowData.put("rate", "4.5");
            rowData.put("balance", "1,234.56");
            rowData.put("birthdate", "15/03/2026");
            rowData.put("tags", "java;spring;excel");

            TypedModel result = mapper.toInstance(TypedModel.class, rowData);

            assertAll("All typed fields should be converted",
                    () -> assertEquals("John", result.getName()),
                    () -> assertEquals(30, result.getAge()),
                    () -> assertEquals(50000.75, result.getSalary()),
                    () -> assertTrue(result.getActive()),
                    () -> assertEquals(999999L, result.getScore()),
                    () -> assertEquals(4.5f, result.getRate()),
                    () -> assertEquals(0, new BigDecimal("1234.56").compareTo(result.getBalance())),
                    () -> assertEquals(LocalDate.of(2026, 3, 15), result.getBirthdate()),
                    () -> assertEquals(List.of("java", "spring", "excel"), result.getTags())
            );
        }

        @Test
        void testToInstanceWithNullValues() {
            Map<String, String> rowData = new LinkedHashMap<>();
            rowData.put("name", null);
            rowData.put("age", null);
            rowData.put("salary", "");
            rowData.put("active", "  ");
            rowData.put("score", null);
            rowData.put("rate", null);
            rowData.put("balance", null);
            rowData.put("birthdate", null);
            rowData.put("tags", null);

            TypedModel result = mapper.toInstance(TypedModel.class, rowData);

            assertAll("Null/blank values should result in null",
                    () -> assertNull(result.getName()),
                    () -> assertNull(result.getAge()),
                    () -> assertNull(result.getSalary()),
                    () -> assertNull(result.getActive()),
                    () -> assertNull(result.getScore()),
                    () -> assertNull(result.getRate()),
                    () -> assertNull(result.getBalance()),
                    () -> assertNull(result.getBirthdate()),
                    () -> assertTrue(result.getTags().isEmpty())
            );
        }

        @Test
        void testToInstanceStringOnlyModel() {
            Map<String, String> rowData = new LinkedHashMap<>();
            rowData.put("name", "test");
            rowData.put("value", "hello");

            StringOnlyModel result = mapper.toInstance(StringOnlyModel.class, rowData);

            assertEquals("test", result.getName());
            assertEquals("hello", result.getValue());
        }

        @Test
        void testToInstanceMissingColumnsIgnored() {
            Map<String, String> rowData = new LinkedHashMap<>();
            rowData.put("name", "John");
            // age, salary, etc. not present in row data

            TypedModel result = mapper.toInstance(TypedModel.class, rowData);

            assertEquals("John", result.getName());
            assertNull(result.getAge());
        }
    }

    // ── toInstance: error aggregation ────────────────────────────────────

    @Nested
    class ErrorAggregationTest {

        @Test
        void testMultipleFieldErrorsAreAggregated() {
            Map<String, String> rowData = new LinkedHashMap<>();
            rowData.put("age", "not_a_number");
            rowData.put("salary", "also_not_a_number");
            rowData.put("birthdate", "2026-03-15"); // missing format in InvalidModel

            RowMappingException exception = assertThrows(
                    RowMappingException.class,
                    () -> mapper.toInstance(InvalidModel.class, rowData)
            );

            List<FieldConversionException> fieldErrors = exception.getFieldErrors();
            assertEquals(3, fieldErrors.size(), "All 3 field errors should be collected");

            List<String> failedFields = fieldErrors.stream()
                    .map(FieldConversionException::getFieldName)
                    .toList();
            assertTrue(failedFields.contains("age"));
            assertTrue(failedFields.contains("salary"));
            assertTrue(failedFields.contains("birthdate"));
        }

        @Test
        void testSingleFieldErrorIsAlsoAggregated() {
            Map<String, String> rowData = new LinkedHashMap<>();
            rowData.put("age", "valid_not");

            RowMappingException exception = assertThrows(
                    RowMappingException.class,
                    () -> mapper.toInstance(InvalidModel.class, rowData)
            );

            assertEquals(1, exception.getFieldErrors().size());
            assertEquals("age", exception.getFieldErrors().get(0).getFieldName());
        }

        @Test
        void testRowMappingExceptionMessageContainsAllFields() {
            Map<String, String> rowData = new LinkedHashMap<>();
            rowData.put("age", "abc");
            rowData.put("salary", "xyz");
            rowData.put("birthdate", "bad_date");

            RowMappingException exception = assertThrows(
                    RowMappingException.class,
                    () -> mapper.toInstance(InvalidModel.class, rowData)
            );

            String message = exception.getMessage();
            assertTrue(message.contains("age"), "Message should mention 'age' field");
            assertTrue(message.contains("salary"), "Message should mention 'salary' field");
            assertTrue(message.contains("birthdate"), "Message should mention 'birthdate' field");
        }
    }

    // ── toRowMap ────────────────────────────────────────────────────────

    @Nested
    class ToRowMapTest {

        @Test
        void testToRowMapAllTypes() {
            TypedModel model = new TypedModel();
            model.setName("John");
            model.setAge(30);
            model.setSalary(50000.75);
            model.setActive(true);
            model.setScore(999999L);
            model.setRate(4.5f);
            model.setBalance(new BigDecimal("1234.56"));
            model.setBirthdate(LocalDate.of(2026, 3, 15));
            model.setTags(List.of("java", "spring"));

            Map<String, String> result = mapper.toRowMap(model);

            assertEquals("John", result.get("name"));
            assertEquals("30", result.get("age"));
            assertEquals("50000.75", result.get("salary"));
            assertEquals("true", result.get("active"));
            assertEquals("999999", result.get("score"));
            assertEquals("4.5", result.get("rate"));
            assertEquals("1234.56", result.get("balance"));
            assertEquals("2026-03-15", result.get("birthdate"));
            assertEquals("java,spring", result.get("tags"));
        }

        @Test
        void testToRowMapNullFields() {
            TypedModel model = new TypedModel();

            Map<String, String> result = mapper.toRowMap(model);

            assertNull(result.get("name"));
            assertNull(result.get("age"));
            assertNull(result.get("active"));
        }

        @Test
        void testToRowMapStringOnlyModel() {
            StringOnlyModel model = new StringOnlyModel();
            model.setName("test");
            model.setValue("hello");

            Map<String, String> result = mapper.toRowMap(model);

            assertEquals("test", result.get("name"));
            assertEquals("hello", result.get("value"));
        }
    }
}




