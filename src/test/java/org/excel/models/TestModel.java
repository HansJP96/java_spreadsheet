package org.excel.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.excel.annotations.ExcelMapper;
import org.excel.interfaces.ExcelInstance;

import static org.excel.models.StaticNames.*;


@Getter
@Setter
@ToString
@NoArgsConstructor
public class TestModel implements ExcelInstance {

    @ExcelMapper(header = USUARIO)
    private String usuario;

    @ExcelMapper(header = CONTRASENA)
    private String contrasena;

    @ExcelMapper(header = NOMBRE)
    private String nombre;

    @ExcelMapper(header = EDAD)
    private String edad;

    @ExcelMapper(header = TELEFONO)
    private String telefono;
}
