package org.excelflow.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.excelflow.annotations.ExcelMapper;

import static org.excelflow.models.StaticNames.CONTRASENA;
import static org.excelflow.models.StaticNames.USUARIO;

/**
 * Test model with only some fields annotated with {@link ExcelMapper},
 * used to verify partial mapping behavior.
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
public class TestModelIncomplete {

    @ExcelMapper(header = USUARIO)
    private String usuario;

    @ExcelMapper(header = CONTRASENA)
    private String contrasena;

    private String nombre;

    private String edad;

    private String telefono;
}

