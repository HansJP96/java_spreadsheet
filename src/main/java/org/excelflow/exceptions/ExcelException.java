package org.excelflow.exceptions;

import org.excelflow.utils.MessageUtils;

/**
 * Base unchecked exception for all Excel processing errors.
 *
 * <p>All messages are resolved through {@link MessageUtils} using keys
 * defined in {@code messages.properties}.
 *
 * @author Hansee Jimenez Perez
 */
public class ExcelException extends RuntimeException {

    /**
     * Creates an exception with a message resolved from the given key.
     *
     * @param key the message key in {@code messages.properties}
     */
    public ExcelException(String key) {
        super(MessageUtils.getMessage(key));
    }

    /**
     * Creates an exception with a cause and a message resolved from the given key.
     *
     * @param cause the underlying cause
     * @param key   the message key in {@code messages.properties}
     */
    public ExcelException(Throwable cause, String key) {
        super(MessageUtils.getMessage(key), cause);
    }

    /**
     * Creates an exception with a parameterized message resolved from the given key.
     *
     * @param key    the message key in {@code messages.properties}
     * @param params the parameters to substitute into the message
     */
    public ExcelException(String key, Object... params) {
        super(MessageUtils.getMessage(key, params));
    }

    /**
     * Creates an exception with a cause and a parameterized message.
     *
     * @param cause  the underlying cause
     * @param key    the message key in {@code messages.properties}
     * @param params the parameters to substitute into the message
     */
    public ExcelException(Throwable cause, String key, Object... params) {
        super(MessageUtils.getMessage(key, params), cause);
    }
}

