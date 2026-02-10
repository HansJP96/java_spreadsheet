package org.excel.interfaces;

import org.apache.commons.lang3.reflect.FieldUtils;
import org.excel.annotations.ExcelMapper;
import org.excel.utils.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public interface ExcelInstance {

    default Map<String, String> getHeaderValue() {
        Map<String, String> mapHeaders = new HashMap<>();
        Field[] classFields = FieldUtils.getFieldsWithAnnotation(this.getClass(), ExcelMapper.class);
        Arrays.stream(classFields).forEach(field -> {
            String header = field.getAnnotation(ExcelMapper.class).header();
            mapHeaders.put(header, ReflectionUtils.getInstanceValue(this, field));
        });
        return mapHeaders;
    }
}
