package org.excel;

import java.io.IOException;


public class Main {

    public static void main(String[] args) throws IOException {

        String actualPath = System.getProperty("user.dir");
//        String pathNormal = actualPath + "\\src\\main\\archivo\\Book1.xlsx";
//        String pathFinal = actualPath + "\\src\\main\\archivofinal\\Book1Final.xlsx";
//        ExcelReader excelReader = ExcelProcessorFactory.createReader(pathNormal, 0);
//
//        System.out.println("LECTURA OBTENCION COMO LISTA MAPA");
//        List<LinkedHashMap<String, String>> ss = excelReader.getSheetData();
//        System.out.println(ss);
//        System.out.println("---------------------");
//
//        System.out.println("LECTURA CONVERSION A CLASE");
//        List<Modelo> pep = excelReader.getSheetData(Modelo.class);
//        System.out.println(pep);
//        System.out.println("---------------------");
//
//
//        String[] col = {NOMBRE, TELEFONO};
//        String[][] vals = {{"PEPE", "PABLO", "MARA"}, {"", "", "522"}};
//        String colstr = NOMBRE;
//        String[] val = {"A", "B", "C"};
//
//        //USANDO ARRAYS PARA COLUMNAS
//        ExcelWritter excelWritter = ExcelProcessorFactory.createWriter(pathNormal, 0, pathFinal);
//
//        //USSANDO CLASES PARA COLUMNAS
//        Modelo lex = new Modelo();
//        Modelo lex2 = new Modelo();
//        Modelo lex3 = new Modelo();
//        lex.setTelefono("999");
//        lex2.setTelefono("888");
//        lex3.setTelefono("777");
//        List<Modelo> asw = new ArrayList<>();
//        asw.add(lex);
//        asw.add(lex2);
//        asw.add(lex3);
////        modificarExcel.actualizarColumnasPorEncabezado(asw, TELEFONO);
//
//        System.out.println("OBTENER MAPA A PARTIR DE LA ANOTACION DE LA CLASE");
//        Modelo per = new Modelo();
//        per.setNombre("PRUEBA");
//        per.setContrasena("123456789");
//        per.setUsuario("palboxxxx");
//        per.setEdad("123");
//        Map<String, String> mmm = per.getMapHeaders();
//        System.out.println(mmm);
//        System.out.println("---------------------");
//
//        //MODIFICAR UNA FILA
//        Map<String, String> low = new HashMap<>();
//        low.put(USUARIO, "YOOOO");
//        low.put(CONTRASENA, "wwwwwwwww");
//        low.put(NOMBRE, "hansee");
//        low.put(TELEFONO, "32226698087");
//        excelWritter.modifyRowData(6, low);
    }
}