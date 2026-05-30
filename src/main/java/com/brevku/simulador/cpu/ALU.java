package com.brevku.simulador.cpu;

/**
 * Unidad aritmético-lógica: ADD y SUB entre operandos enteros.
 */
public final class ALU {

    /**
     * Suma dos operandos.
     *
     * @return resultado de op1 + op2
     */
    public int sumar(int op1, int op2) {
        return op1 + op2;
    }

    /**
     * Resta dos operandos.
     *
     * @return resultado de op1 - op2
     */
    public int restar(int op1, int op2) {
        return op1 - op2;
    }
}
