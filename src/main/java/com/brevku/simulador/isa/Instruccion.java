package com.brevku.simulador.isa;

import java.util.List;

/**
 * Instrucción decodificada: opcode y operandos simbólicos o inmediatos.
 */
public record Instruccion(Opcode opcode, List<String> operandos, String textoOriginal) {

    public String operando(int indice) {
        return operandos.get(indice);
    }

    public int operandoInmediato(int indice) {
        String op = operandos.get(indice).trim();
        op = op.replace("[", "").replace("]", "");
        return Integer.parseInt(op);
    }
}
