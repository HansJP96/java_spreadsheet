package org.example.interfaces;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;

public interface Accesible {

    default String obtenerValorInstancia(Field campoClase) {
        try {
            MethodHandles.Lookup referenciaClase = MethodHandles.privateLookupIn(this.getClass(), MethodHandles.lookup());
            MethodHandle getter = referenciaClase.findGetter(this.getClass(), campoClase.getName(), campoClase.getType());
            Object valor = getter.invoke(this);
            return (String) valor;
        } catch (IllegalAccessException | InvocationTargetException | NoSuchFieldException e) {
            throw new RuntimeException("hola", e);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    default void asignarValorInstancia(Field campoClase, String valor) {
        try {
            MethodHandles.Lookup referenciaClase = MethodHandles.privateLookupIn(this.getClass(), MethodHandles.lookup());
            MethodHandle setter = referenciaClase.findSetter(this.getClass(), campoClase.getName(), campoClase.getType());
            setter.invoke(this, valor);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchFieldException e) {
            throw new RuntimeException("hola", e);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
}
