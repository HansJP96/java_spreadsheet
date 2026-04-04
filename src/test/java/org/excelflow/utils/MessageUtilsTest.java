package org.excelflow.utils;

import org.junit.jupiter.api.Test;

import java.util.MissingResourceException;

import static org.junit.jupiter.api.Assertions.*;

class MessageUtilsTest {

    @Test
    void testGetMessageWithValidKey() {
        String message = MessageUtils.getMessage("error.sheet.headers");

        assertNotNull(message);
        assertFalse(message.isEmpty());
        assertEquals("Error retrieving headers from the first row of the sheet", message);
    }

    @Test
    void testGetMessageWithParams() {
        String filePath = "test/file.xlsx";

        String message = MessageUtils.getMessage("error.read.file", filePath);

        assertNotNull(message);
        assertTrue(message.contains(filePath));
        assertEquals("Error reading the Excel file: test/file.xlsx", message);
    }

    @Test
    void testGetMessageWithMultipleParams() {
        String message = MessageUtils.getMessage("error.mapping.field.assign", "value1", "field1");

        assertNotNull(message);
        assertTrue(message.contains("value1"));
        assertTrue(message.contains("field1"));
    }

    @Test
    void testShouldThrowExceptionForInvalidKey() {
        assertThrows(
                MissingResourceException.class,
                () -> MessageUtils.getMessage("nonexistent.key")
        );
    }
}

