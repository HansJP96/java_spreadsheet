package org.excelflow.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.excelflow.exceptions.utils.ExcelInstanceException;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;

/**
 * Utility class for reflection-based operations on model instances.
 *
 * <p>Uses {@link MethodHandles} for efficient field access,
 * supporting both reading and writing of private fields.
 *
 * @author Hansee Jimenez Perez
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ReflectionUtils {

    /**
     * Reads the value of a field from the given instance as a raw {@link Object}.
     *
     * <p>This is the type-agnostic variant used by {@link org.excelflow.core.mapper.DefaultRowMapper}
     * to support future typed fields (int, LocalDate, etc.).
     *
     * @param instance   the object to read from
     * @param classField the field to access
     * @return the raw field value, or {@code null} if the field is null
     * @throws ExcelInstanceException.ReadHeaderValueException if the field cannot be accessed
     * @throws ExcelInstanceException                         for unexpected errors
     */
    public static Object getInstanceRawValue(Object instance, Field classField) {
        try {
            MethodHandles.Lookup lookupReference = MethodHandles.privateLookupIn(instance.getClass(), MethodHandles.lookup());
            MethodHandle getter = lookupReference.findGetter(instance.getClass(), classField.getName(), classField.getType());
            return getter.invoke(instance);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchFieldException e) {
            throw new ExcelInstanceException.ReadHeaderValueException(e, classField.getName());
        } catch (Throwable e) {
            throw new ExcelInstanceException(e);
        }
    }

    /**
     * Reads the value of a field from the given instance as a {@link String}.
     *
     * @param instance   the object to read from
     * @param classField the field to access
     * @return the field value cast to String, or {@code null} if the field is null
     * @throws ExcelInstanceException.ReadHeaderValueException if the field cannot be accessed
     * @throws ExcelInstanceException                         for unexpected errors
     */
    public static String getInstanceValue(Object instance, Field classField) {
        return (String) getInstanceRawValue(instance, classField);
    }

    /**
     * Sets the value of a field on the given instance.
     *
     * <p>Accepts any {@link Object} value to support future typed fields.
     * For backward compatibility, the String overload delegates to this method.
     *
     * @param instance   the object to write to
     * @param classField the field to set
     * @param value      the value to assign
     * @throws ExcelInstanceException.WriteHeaderValueException if the field cannot be set
     * @throws ExcelInstanceException                          for unexpected errors
     */
    public static void setInstanceValue(Object instance, Field classField, Object value) {
        try {
            MethodHandles.Lookup lookupReference = MethodHandles.privateLookupIn(instance.getClass(), MethodHandles.lookup());
            MethodHandle setter = lookupReference.findSetter(instance.getClass(), classField.getName(), classField.getType());
            setter.invoke(instance, value);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchFieldException e) {
            throw new ExcelInstanceException.WriteHeaderValueException(e, String.valueOf(value), classField.getName());
        } catch (Throwable e) {
            throw new ExcelInstanceException(e);
        }
    }

    /**
     * Creates a new instance of the given class using its no-arg constructor.
     *
     * @param clazz the class to instantiate
     * @param <T>   the type of the instance
     * @return a new instance of the class
     * @throws ExcelInstanceException if the class cannot be instantiated
     */
    public static <T> T createClassInstance(Class<T> clazz) {
        try {
            return clazz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new ExcelInstanceException(e, clazz.getName());
        }
    }
}

