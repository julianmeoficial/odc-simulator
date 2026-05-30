package com.brevku.simulador.cpu;

/**
 * Registro individual del banco (nombre simbólico y valor entero).
 */
public final class Registro {

    private final String nombre;
    private int valor;

    public Registro(String nombre) {
        this.nombre = nombre;
        this.valor = 0;
    }

    public String getNombre() {
        return nombre;
    }

    public int getValor() {
        return valor;
    }

    public void setValor(int valor) {
        this.valor = valor;
    }

    @Override
    public String toString() {
        return nombre + "=" + valor;
    }
}
