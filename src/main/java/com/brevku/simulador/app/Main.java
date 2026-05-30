package com.brevku.simulador.app;

/**
 * Punto de entrada del simulador (delega en {@link SimuladorApplication}).
 */
public final class Main {

    private Main() {}

    public static void main(String[] args) {
        int codigo = new SimuladorApplication().ejecutar(args);
        System.exit(codigo);
    }
}
