package org.example;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.example.interfaces.Accesible;
import org.example.interfaces.ExcelMapper;

import java.io.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

public class ModificarExcel extends LecturaExcel {

    private final String pathFinal;
    private final Workbook archivoGenerado;

    public ModificarExcel(String rutaLibroExcel, int numeroHoja, Class<?> claseMapear, String pathFinal) throws IOException {
        super(rutaLibroExcel, numeroHoja, claseMapear);
        this.pathFinal = pathFinal;
        this.archivoGenerado = crearArchivoCopia();
    }

    public ModificarExcel(String rutaLibroExcel, String nombreHoja, Class<?> claseMapear, String pathFinal) throws IOException {
        super(rutaLibroExcel, nombreHoja, claseMapear);
        this.pathFinal = pathFinal;
        this.archivoGenerado = crearArchivoCopia();
    }

    protected Workbook crearArchivoCopia() {
        Workbook archivoCopia = null;
        try (FileInputStream inputStream = new FileInputStream(this.rutaLibroExcel)) {
            // Leer el Workbook original
            try (Workbook archivoOriginal = WorkbookFactory.create(inputStream)) {
                // Crear una copia en memoria
                ByteArrayOutputStream datosSalidaArchivoOriginal = new ByteArrayOutputStream();
                archivoOriginal.write(datosSalidaArchivoOriginal);
                ByteArrayInputStream datosArchivoCopia = new ByteArrayInputStream(datosSalidaArchivoOriginal.toByteArray());
                archivoCopia = WorkbookFactory.create(datosArchivoCopia);
            }
        } catch (IOException e) {
            System.out.println("err");
        }
        return archivoCopia;
    }

//    public <T> void mapeador(Class<T> clase, String encabezado, String valor) {
//        T instancia = obtenerClase(clase);
//        Field[] campos = FieldUtils.getFieldsWithAnnotation(clase, ExcelMapper.class);
//        Arrays.stream(campos).forEach(field -> {
//            if (field.getDeclaredAnnotation(ExcelMapper.class).encabezado().equals(encabezado)) {
//                try {
//                    MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(instancia.getClass(), MethodHandles.lookup());
//                    MethodHandle setter = lookup.findSetter(instancia.getClass(), field.getName(), field.getType());
//                    setter.invoke(instancia, valor);
//                } catch (IllegalAccessException | InvocationTargetException | NoSuchFieldException e) {
//                    throw new RuntimeException("hola", e);
//                } catch (Throwable e) {
//                    throw new RuntimeException(e);
//                }
//            }
//        });
//        System.out.println(instancia);
//    }

    protected void modificarValoresColumna(Sheet hoja, int posicionColumna, String[] valores) {
        int lastRow = this.hojaActual.getLastRowNum();
        if (valores.length != lastRow) throw new IllegalArgumentException("Deben tener cantidad igual");
        for (int i = 1; i <= lastRow; i++) {
            modificarCelda(hoja, i, posicionColumna, valores[i - 1]);
        }
    }

    protected void modificarValoresColumna(Sheet hoja, List<Integer> listaPosicionEncabezado, String[]... columnasValores) {
        for (int i = 0; i < listaPosicionEncabezado.size(); i++) {
            modificarValoresColumna(hoja, listaPosicionEncabezado.get(i), columnasValores[i]);
//            for (int k = 0; k <= this.hojaActual.getLastRowNum(); k++) {
//                modificarCelda(hoja, k, listaPosicionColumna.get(i), columnasValores[i][k]);
//            }
        }
    }

    protected void modificarCelda(Sheet hoja, int row, int col, String value) {
        if (hoja.getRow(row).getCell(col) == null) {
            hoja.getRow(row).createCell(col);
        }
        if (!StringUtils.isEmpty(value)) hoja.getRow(row).getCell(col).setCellValue(value);
    }

    public void actualizarColumnasPorEncabezado(String encabezado, String... valor) {
        Integer posicionEncabezado = obtenerPosicionColumnaEncabezado(encabezado);
        Sheet hojaModificar = this.archivoGenerado.getSheet(this.hojaActual.getSheetName());
        modificarValoresColumna(hojaModificar, posicionEncabezado, valor);
        System.out.println("se completo");
        try {
            actualizarExcel(this.archivoGenerado, this.pathFinal);
        } catch (IOException e) {
            System.out.println("111");
            throw new RuntimeException(e);
        }
    }


    //copia
    public void actualizarColumnasPorEncabezado(String[] encabezados, String[]... valores) {
        List<Integer> posicionEncabezado = obtenerListaPosicionColumnaEncabezado(encabezados);
        Sheet hojaModificar = this.archivoGenerado.getSheet(this.hojaActual.getSheetName());
        modificarValoresColumna(hojaModificar, posicionEncabezado, valores);
        System.out.println("se completo");
        try {
            actualizarExcel(this.archivoGenerado, this.pathFinal);
        } catch (IOException e) {
            System.out.println("222");
            throw new RuntimeException(e);
        }
    }

    public <T extends Accesible> void actualizarColumnasPorEncabezado(List<T> listaInstanciaClase, String encabezado) {
        if (listaInstanciaClase.isEmpty())
            throw new IllegalArgumentException("El listado de instancias no puede estar vacio");
        List<String> valoresColumna = new ArrayList<>();
        Class<?> clazz = listaInstanciaClase.get(0).getClass();
        Field[] campos = FieldUtils.getFieldsWithAnnotation(clazz, ExcelMapper.class);
        Field campoObjetivo = null;
        for (Field campoClase : campos) {
            String encabezadoColumna = campoClase.getDeclaredAnnotation(ExcelMapper.class).encabezado();
            if (encabezado.equals(encabezadoColumna)) {
                campoObjetivo = campoClase;
                break;
            }
        }
        for (T instancia : listaInstanciaClase) {
            valoresColumna.add(instancia.obtenerValorInstancia(campoObjetivo));
        }
        actualizarColumnasPorEncabezado(encabezado, valoresColumna.toArray(String[]::new));
    }

//    protected <T> String obtenerValorInstancia(T instancia, Field campoClase) {
//        try {
//            MethodHandles.Lookup referenciaClase = MethodHandles.privateLookupIn(instancia.getClass(), MethodHandles.lookup());
//            MethodHandle getter = referenciaClase.findGetter(instancia.getClass(), campoClase.getName(), campoClase.getType());
//            Object valor = getter.invoke(instancia);
//            return (String) valor;
//        } catch (IllegalAccessException | InvocationTargetException | NoSuchFieldException e) {
//            throw new RuntimeException("hola", e);
//        } catch (Throwable e) {
//            throw new RuntimeException(e);
//        }
//    }

    protected void actualizarExcel(Workbook workbook, String rutaArchivoFinal) throws IOException {
        FileOutputStream archivoExcel = new FileOutputStream(rutaArchivoFinal);
        workbook.write(archivoExcel);
        archivoExcel.close();
    }
}