package org.excelflow.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Utility class for resolving user-facing messages from
 * the {@code messages.properties} resource bundle.
 *
 * @author Hansee Jimenez Perez
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class MessageUtils {

    private static final ResourceBundle messages = ResourceBundle.getBundle("messages", Locale.getDefault());

    /**
     * Retrieves a message for the given key.
     *
     * @param key the message key
     * @return the resolved message string
     * @throws java.util.MissingResourceException if the key is not found
     */
    public static String getMessage(String key) {
        return messages.getString(key);
    }

    /**
     * Retrieves a parameterized message for the given key.
     *
     * @param key    the message key
     * @param params the parameters to substitute into the message pattern
     * @return the formatted message string
     * @throws java.util.MissingResourceException if the key is not found
     */
    public static String getMessage(String key, Object... params) {
        return MessageFormat.format(messages.getString(key), params);
    }
}

