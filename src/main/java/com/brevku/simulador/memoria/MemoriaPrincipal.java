package com.brevku.simulador.memoria;

import com.brevku.simulador.core.ExcepcionSimulador;
import com.brevku.simulador.core.SimulacionConfig;

/**
 * Memoria principal Mem[0..N] con latencia alta configurable.
 */
public final class MemoriaPrincipal {

    private final int[] celdas;
    private final int latenciaAcceso;

    public MemoriaPrincipal(SimulacionConfig config) {
        this.celdas = new int[config.getTamanoMemoria()];
        this.latenciaAcceso = config.getLatenciaMemoria();
    }

    public void reiniciar() {
        for (int i = 0; i < celdas.length; i++) {
            celdas[i] = 0;
        }
    }

    public void validarDireccion(int direccion) {
        if (direccion < 0 || direccion >= celdas.length) {
            throw new ExcepcionSimulador(
                    "Dirección fuera de rango: " + direccion + " (válido 0.." + (celdas.length - 1) + ")");
        }
    }

    public int leer(int direccion) {
        validarDireccion(direccion);
        return celdas[direccion];
    }

    public void escribir(int direccion, int valor) {
        validarDireccion(direccion);
        celdas[direccion] = valor;
    }

    public int getLatenciaAcceso() {
        return latenciaAcceso;
    }

    /**
     * Lee un bloque completo para rellenar una línea de caché.
     */
    public int[] leerBloque(int direccionBase, int tamanoBloque) {
        int[] bloque = new int[tamanoBloque];
        for (int i = 0; i < tamanoBloque; i++) {
            bloque[i] = leer(direccionBase + i);
        }
        return bloque;
    }

    public int getTamano() {
        return celdas.length;
    }
}
