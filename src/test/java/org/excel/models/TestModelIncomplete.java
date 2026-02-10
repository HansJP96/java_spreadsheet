package org.excel.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.excel.annotations.ExcelMapper;
import org.excel.interfaces.ExcelInstance;

import static org.excel.models.StaticNames.CONTRASENA;
import static org.excel.models.StaticNames.USUARIO;


@Getter
@Setter
@ToString
@NoArgsConstructor
public class TestModelIncomplete implements ExcelInstance {

    @ExcelMapper(header = USUARIO)
    private String usuario;

    @ExcelMapper(header = CONTRASENA)
    private String contrasena;

    private String nombre;

    private String edad;

    private String telefono;
}
