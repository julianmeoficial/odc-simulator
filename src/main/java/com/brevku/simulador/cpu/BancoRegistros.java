package com.brevku.simulador.cpu;

import com.brevku.simulador.core.ExcepcionSimulador;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Banco de registros generales R0..Rn más PC e IR.
 */
public final class BancoRegistros {

    public static final String PC = "PC";
    public static final String IR = "IR";

    private final Map<String, Registro> registros = new LinkedHashMap<>();

    public BancoRegistros(int cantidadRegistros) {
        for (int i = 0; i < cantidadRegistros; i++) {
            registros.put("R" + i, new Registro("R" + i));
        }
        registros.put(PC, new Registro(PC));
        registros.put(IR, new Registro(IR));
    }

    public void reiniciar() {
        registros.values().forEach(r -> r.setValor(0));
    }

    public Registro obtener(String nombre) {
        Registro registro = registros.get(normalizar(nombre));
        if (registro == null) {
            throw new ExcepcionSimulador("Registro inexistente: " + nombre);
        }
        return registro;
    }

    public int leer(String nombre) {
        return obtener(nombre).getValor();
    }

    public void escribir(String nombre, int valor) {
        obtener(nombre).setValor(valor);
    }

    public boolean existe(String nombre) {
        return registros.containsKey(normalizar(nombre));
    }

    private static String normalizar(String nombre) {
        return nombre.trim().toUpperCase();
    }

    public String resumen() {
        return registros.values().stream()
                .map(Registro::toString)
                .collect(Collectors.joining(", "));
    }
}
