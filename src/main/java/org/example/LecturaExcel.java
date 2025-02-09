package org.example;

import org.apache.commons.lang3.reflect.FieldUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellUtil;
import org.example.interfaces.Accesible;
import org.example.interfaces.ExcelMapper;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class LecturaExcel {

    protected final String rutaLibroExcel;
    protected final int numeroColumnasTotales;
    protected final Sheet hojaActual;
    protected final Map<Integer, String> estructuraEncabezados;


    public LecturaExcel(String rutaLibroExcel, int numeroHoja, Class<?> claseMapear) throws IOException {
        this.rutaLibroExcel = rutaLibroExcel;
        this.hojaActual = obtenerHojaPorPosicion(numeroHoja);
        this.numeroColumnasTotales = obtenerColumnasTotales();
        this.estructuraEncabezados = obtenerEncabezadosArchivo();
    }

    public LecturaExcel(String rutaLibroExcel, String nombreHoja, Class<?> claseMapear) throws IOException {
        this.rutaLibroExcel = rutaLibroExcel;
        this.hojaActual = obtenerHojaPorNombre(nombreHoja);
        this.numeroColumnasTotales = obtenerColumnasTotales();
        this.estructuraEncabezados = obtenerEncabezadosArchivo();
    }

    protected Sheet obtenerHojaPorNombre(String sheetName)
            throws IOException {
        try (Workbook libro = WorkbookFactory.create(new File(this.rutaLibroExcel))) {
            return libro.getSheet(sheetName);
        }
    }

    protected Sheet obtenerHojaPorPosicion(int sheetNumber) throws IOException {
        try (Workbook libro = WorkbookFactory.create(new File(this.rutaLibroExcel))) {
            return libro.getSheetAt(sheetNumber);
        }
    }

    protected int obtenerColumnasTotales() {
        return this.hojaActual.getRow(0).getLastCellNum();
    }

    public Map<Integer, String> obtenerEncabezadosArchivo() {
        List<String> datos = obtenerEncabezados();
        return IntStream.range(0, datos.size()).boxed().collect(Collectors.toMap(i -> i, datos::get));
    }

    protected List<String> obtenerEncabezados() {
        return obtenerValoresFila(0);
    }

    protected Integer obtenerPosicionColumnaEncabezado(String nombreColumna) {
        return this.estructuraEncabezados
                .entrySet()
                .stream()
                .filter(entry -> nombreColumna.equals(entry.getValue()))
                .map(Map.Entry::getKey)
                .findFirst().orElseThrow();
    }

    protected List<Integer> obtenerListaPosicionColumnaEncabezado(String[] nombreColumna) {
        return this.estructuraEncabezados
                .entrySet()
                .stream()
                .filter(entry -> Arrays.asList(nombreColumna).contains(entry.getValue()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    public <T extends Accesible> T crearInstanciaDatos(Class<T> claseJava, Map<String, String> encabezadosArchivo) {
        T instancia = obtenerInstanciaClaseMapper(claseJava);
        Field[] campos = FieldUtils.getFieldsWithAnnotation(claseJava, ExcelMapper.class);
        Arrays.stream(campos).forEach(campoClase -> {
            String encabezadoColumna = campoClase.getDeclaredAnnotation(ExcelMapper.class).encabezado();
            if (encabezadosArchivo.containsKey(encabezadoColumna)) {
                instancia.asignarValorInstancia(campoClase, encabezadosArchivo.get(encabezadoColumna));
            }
        });
        System.out.println(instancia);
        return instancia;
    }

//    protected <T> void asignarValorInstancia(T instancia, Field campoClase, String valorEncabezado) {
//        try {
//            MethodHandles.Lookup referenciaClase = MethodHandles.privateLookupIn(instancia.getClass(), MethodHandles.lookup());
//            MethodHandle setter = referenciaClase.findSetter(instancia.getClass(), campoClase.getName(), campoClase.getType());
//            setter.invoke(instancia, valorEncabezado);
//        } catch (IllegalAccessException | InvocationTargetException | NoSuchFieldException e) {
//            throw new RuntimeException("hola", e);
//        } catch (Throwable e) {
//            throw new RuntimeException(e);
//        }
//    }

    protected <T> T obtenerInstanciaClaseMapper(Class<T> claseJava) {
        try {
            return claseJava.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Error while creating an instance.");
        }
    }

    protected List<String> obtenerValoresColumna(String nombreColumna) {
        Integer posicionColumna = obtenerPosicionColumnaEncabezado(nombreColumna);
        DataFormatter formatoCelda = new DataFormatter();
        List<String> listaValores = new ArrayList<>();
        for (int i = 1; i <= this.hojaActual.getLastRowNum(); i++) {
            Cell celda = CellUtil.getCell(this.hojaActual.getRow(i), posicionColumna);
            listaValores.add(formatoCelda.formatCellValue(celda));
        }
        return listaValores;
    }

    protected List<String> obtenerValoresFila(int numeroFila) {
        DataFormatter formatoCelda = new DataFormatter();
        Row fila = this.hojaActual.getRow(numeroFila);
        List<String> lista = new ArrayList<>();
        for (int i = 0; i < numeroColumnasTotales; i++) {
            Cell celda = CellUtil.getCell(fila, i);
            lista.add(formatoCelda.formatCellValue(celda));
        }
        return lista;
    }

    protected LinkedHashMap<String, String> obtenerValoresFila(Map<Integer, String> encabezados, Row fila) {
        DataFormatter formatoCelda = new DataFormatter();
        LinkedHashMap<String, String> valoresFila = new LinkedHashMap<>();
        for (int i = 0; i < encabezados.size(); i++) {
            Cell celda = CellUtil.getCell(fila, i);
            valoresFila.put(encabezados.get(i), formatoCelda.formatCellValue(celda));
        }
        return valoresFila;
    }

    public List<LinkedHashMap<String, String>> obtenerDatosHoja() {
        List<LinkedHashMap<String, String>> lista = new ArrayList<>();
        for (int i = 1; i <= this.hojaActual.getLastRowNum(); i++) {
            LinkedHashMap<String, String> valoresFila =
                    obtenerValoresFila(this.estructuraEncabezados, this.hojaActual.getRow(i));
            lista.add(valoresFila);
        }
        return lista;
    }

    public <T extends Accesible> List<T> obtenerDatosHoja(Class<T> clase) {
        List<T> listaInstancias = new ArrayList<>();
        for (int i = 1; i <= this.hojaActual.getLastRowNum(); i++) {
            LinkedHashMap<String, String> valoresFila =
                    obtenerValoresFila(this.estructuraEncabezados, this.hojaActual.getRow(i));
            listaInstancias.add(crearInstanciaDatos(clase, valoresFila));
        }
        return listaInstancias;
    }
}