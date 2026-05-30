package com.brevku.simulador.app.cli;

/**
 * Nivel de detalle de la salida por consola.
 */
public enum NivelSalida {
    /** Solo resumen y errores. */
    QUIET,
    /** Cabecera, programa y resumen (por defecto). */
    NORMAL,
    /** Traza FETCH/DECODE/EXECUTE, buses y HIT/MISS. */
    VERBOSE
}
