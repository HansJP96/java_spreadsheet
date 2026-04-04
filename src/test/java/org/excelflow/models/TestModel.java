package org.excelflow.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.excelflow.annotations.ExcelMapper;

import static org.excelflow.models.StaticNames.*;

/**
 * Full test model with all fields annotated with {@link ExcelMapper}.
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
public class TestModel {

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

