package org.example.modelos;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.example.interfaces.Accesible;
import org.example.interfaces.ExcelMapper;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.example.modelos.NombreEstatico.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
public class Modelo implements Accesible {

    @ExcelMapper(encabezado = USUARIO)
    private String usuario;

    @ExcelMapper(encabezado = CONTRASENA)
    private String contrasena;

    @ExcelMapper(encabezado = NOMBRE)
    private String nombre;

    @ExcelMapper(encabezado = EDAD)
    private String edad;

    @ExcelMapper(encabezado = TELEFONO)
    private String telefono;

    public Map<String, String> obtenerMapaEncabezados() {
        Map<String, String> stringStringMap = new HashMap<>();
        Field[] fields = FieldUtils.getFieldsWithAnnotation(this.getClass(), ExcelMapper.class);
        Arrays.stream(fields).forEach(field -> {
            String encabezado = field.getAnnotation(ExcelMapper.class).encabezado();
            stringStringMap.put(encabezado, this.obtenerValorInstancia(field));
        });
        return stringStringMap;
    }
}
