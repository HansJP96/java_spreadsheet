package org.example;

import org.example.modelos.Modelo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.example.modelos.NombreEstatico.NOMBRE;
import static org.example.modelos.NombreEstatico.TELEFONO;


public class Main {

    public static void main(String[] args) throws IOException {

        String actualPath = System.getProperty("user.dir");
        String pathNormal = actualPath + "\\src\\main\\archivo\\Book1.xlsx";
        String pathFinal = actualPath + "\\src\\main\\archivofinal\\Book1Final.xlsx";
        LecturaExcel lecturaExcel = new LecturaExcel(pathNormal, 0, Modelo.class);
        Map<Integer, String> hola = lecturaExcel.obtenerEncabezadosArchivo();
        System.out.println(hola.toString());
        List<LinkedHashMap<String, String>> ss = lecturaExcel.obtenerDatosHoja();
//        System.out.println(ss);
        System.out.println("---------------------");

//        apiExcel.mapeador(Modelo.class, "EDAD", "12345");
        List<Modelo> pep = lecturaExcel.obtenerDatosHoja(Modelo.class);
        Modelo modelo = new Modelo();
        System.out.println(pep);


        String[] col = {NOMBRE, TELEFONO};
        String[][] vals = {{"PEPE", "PABLO", "MARA"}, {"", "", "522"}};
        String colstr = NOMBRE;
        String[] val = {"A", "B", "C"};

        //USANDO ARRAYS PARA COLUMNAS
//        ModificarExcel modificarExcel = new ModificarExcel(pathNormal, 0, Modelo.class, pathFinal);
//        modificarExcel.actualizarColumnasPorEncabezado(col, vals);
//        modificarExcel.actualizarColumnasPorEncabezado(colstr, val);

        //USSANDO CLASES PARA COLUMNAS
        Modelo lex = new Modelo();
        Modelo lex2 = new Modelo();
        Modelo lex3 = new Modelo();
        lex.setTelefono("999");
        lex2.setTelefono("888");
        lex3.setTelefono("777");
        List<Modelo> asw = new ArrayList<>();
        asw.add(lex);
        asw.add(lex2);
        asw.add(lex3);
//        modificarExcel.actualizarColumnasPorEncabezado(asw, TELEFONO);

        //obtener mapa a partir de clase
        lex.setNombre("PRUEBA");
        lex.setContrasena("123456789");
        lex.setUsuario("palboxxxx");
        lex.setEdad("123");

        Map<String, String> mmm = lex.obtenerMapaEncabezados();
        System.out.println(mmm);
        //

//        List<Map<String, String>> hola = apiExcel.obtenerDatos(0);
//        apiExcel.editarExcel("A", "9999");
//        apiExcel.leerHoja();
//        System.out.println(hola);
//        Modelo modelo = new Modelo();
//        apiExcel.otro(modelo);
    }
}