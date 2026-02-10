package org.excel.exceptions;

import org.excel.utils.MessageUtils;

public class ExcelException extends RuntimeException {

    public ExcelException(String key) {
        super(MessageUtils.getMessage(key));
    }

    public ExcelException(Throwable cause, String key) {
        super(MessageUtils.getMessage(key), cause);
    }

    public ExcelException(String key, Object... params) {
        super(MessageUtils.getMessage(key, params));
    }

    public ExcelException(Throwable cause, String key, Object... params) {
        super(MessageUtils.getMessage(key, params), cause);
    }
}
