package org.excel.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class MessageUtils {

    private static final ResourceBundle messages = ResourceBundle.getBundle("messages", Locale.getDefault());

    public static String getMessage(String key) {
        return messages.getString(key);
    }

    public static String getMessage(String key, Object... params) {
        return MessageFormat.format(messages.getString(key), params);
    }
}