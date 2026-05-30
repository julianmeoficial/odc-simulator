package com.brevku.simulador.core;

/**
 * Error de simulación (programa, dirección, opcode, etc.).
 */
public class ExcepcionSimulador extends RuntimeException {

    public ExcepcionSimulador(String mensaje) {
        super(mensaje);
    }

    public ExcepcionSimulador(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
