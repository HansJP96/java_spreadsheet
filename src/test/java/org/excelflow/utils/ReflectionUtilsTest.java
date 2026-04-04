package org.excelflow.utils;

import org.excelflow.annotations.ExcelMapper;
import org.excelflow.exceptions.utils.ExcelInstanceException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class ReflectionUtilsTest {

    @SuppressWarnings("unused")
    static class ValidModel {

        @ExcelMapper(header = "name")
        private String name;

        public ValidModel() {}
    }

    static class NoDefaultConstructorModel {
        private final String value;

        public NoDefaultConstructorModel(String value) {
            this.value = value;
        }
    }

    @Nested
    class CreateClassInstanceTest {

        @Test
        void testCreateInstanceWithValidClass() {
            ValidModel instance = ReflectionUtils.createClassInstance(ValidModel.class);

            assertNotNull(instance);
        }

        @Test
        void testShouldThrowExceptionForClassWithoutDefaultConstructor() {
            ExcelInstanceException exception = assertThrows(
                    ExcelInstanceException.class,
                    () -> ReflectionUtils.createClassInstance(NoDefaultConstructorModel.class)
            );

            assertNotNull(exception.getMessage());
            assertNotNull(exception.getCause());
        }
    }

    @Nested
    class GetInstanceValueTest {

        @Test
        void testGetFieldValueSuccessfully() throws Exception {
            ValidModel model = new ValidModel();
            Field nameField = ValidModel.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(model, "testValue");

            String result = ReflectionUtils.getInstanceValue(model, nameField);

            assertEquals("testValue", result);
        }

        @Test
        void testGetNullFieldValue() throws Exception {
            ValidModel model = new ValidModel();
            Field nameField = ValidModel.class.getDeclaredField("name");

            String result = ReflectionUtils.getInstanceValue(model, nameField);

            assertNull(result);
        }
    }

    @Nested
    class SetInstanceValueTest {

        @Test
        void testSetFieldValueSuccessfully() throws Exception {
            ValidModel model = new ValidModel();
            Field nameField = ValidModel.class.getDeclaredField("name");

            ReflectionUtils.setInstanceValue(model, nameField, "newValue");

            nameField.setAccessible(true);
            assertEquals("newValue", nameField.get(model));
        }

        @Test
        void testSetFieldValueOnFinalFieldShouldThrowException() throws Exception {
            NoDefaultConstructorModel model = new NoDefaultConstructorModel("original");
            Field valueField = NoDefaultConstructorModel.class.getDeclaredField("value");

            assertThrows(
                    ExcelInstanceException.WriteHeaderValueException.class,
                    () -> ReflectionUtils.setInstanceValue(model, valueField, "modified")
            );
        }
    }
}


