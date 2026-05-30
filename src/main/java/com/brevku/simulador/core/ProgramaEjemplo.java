package com.brevku.simulador.core;

import com.brevku.simulador.isa.Instruccion;

import java.util.List;

/**
 * Programa de demostración: ADD + LOAD + STORE con hits y misses, y acceso GPU.
 */
public final class ProgramaEjemplo {

    private ProgramaEjemplo() {}

    public static final List<String> LINEAS_DEMO = List.of(
            "# Demo: suma en registros, accesos a caché y espacio GPU",
            "ADD R1, R0, R0",
            "ADD R2, R1, R1",
            "STORE 0, R2",
            "LOAD R3, 0",
            "LOAD R4, 16",
            "LOAD R5, 0",
            "STORE 64, R2",
            "LOAD R6, 64",
            "NOP",
            "HALT"
    );

    public static List<Instruccion> cargar(CargadorPrograma cargador) {
        return cargador.desdeLineas(LINEAS_DEMO);
    }
}
