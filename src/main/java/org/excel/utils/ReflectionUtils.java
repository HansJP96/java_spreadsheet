package org.excel.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.excel.exceptions.utils.ExcelInstanceException;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ReflectionUtils {

    public static String getInstanceValue(Object instance, Field classField) {
        try {
            MethodHandles.Lookup referenciaClase = MethodHandles.privateLookupIn(instance.getClass(), MethodHandles.lookup());
            MethodHandle getter = referenciaClase.findGetter(instance.getClass(), classField.getName(), classField.getType());
            Object value = getter.invoke(instance);
            return (String) value;
        } catch (IllegalAccessException | InvocationTargetException | NoSuchFieldException e) {
            throw new ExcelInstanceException.ReadHeaderValueException(e, classField.getName());
        } catch (Throwable e) {
            throw new ExcelInstanceException(e);
        }
    }

    public static void setInstanceValue(Object instance, Field classField, String value) {
        try {
            MethodHandles.Lookup referenciaClase = MethodHandles.privateLookupIn(instance.getClass(), MethodHandles.lookup());
            MethodHandle setter = referenciaClase.findSetter(instance.getClass(), classField.getName(), classField.getType());
            setter.invoke(instance, value);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchFieldException e) {
            throw new ExcelInstanceException.WriteHeaderValueException(e, value, classField.getName());
        } catch (Throwable e) {
            throw new ExcelInstanceException(e);
        }
    }

    public static <T> T createClassInstance(Class<T> clazz) {
        try {
            return clazz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new ExcelInstanceException(e, clazz.getName());
        }
    }
}
