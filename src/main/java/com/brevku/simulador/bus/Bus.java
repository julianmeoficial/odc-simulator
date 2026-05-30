package com.brevku.simulador.bus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * Modela buses de dirección y datos entre CPU, caché y memoria principal.
 */
public final class Bus {

    public enum TipoBus {
        DIRECCION,
        DATOS
    }

    public record Transferencia(TipoBus tipo, int valor, String descripcion) {}

    private final List<Transferencia> historial = new ArrayList<>();
    private Consumer<Transferencia> observador;

    public void setObservador(Consumer<Transferencia> observador) {
        this.observador = observador;
    }

    public void reiniciarHistorial() {
        historial.clear();
    }

    /**
     * Transfiere una dirección hacia memoria/caché.
     */
    public int transferirDireccion(int direccion, String contexto) {
        registrar(TipoBus.DIRECCION, direccion, contexto);
        return direccion;
    }

    /**
     * Transfiere un dato entre componentes.
     */
    public int transferirDato(int dato, String contexto) {
        registrar(TipoBus.DATOS, dato, contexto);
        return dato;
    }

    private void registrar(TipoBus tipo, int valor, String descripcion) {
        Transferencia t = new Transferencia(tipo, valor, descripcion);
        historial.add(t);
        if (observador != null) {
            observador.accept(t);
        }
    }

    public List<Transferencia> getHistorial() {
        return Collections.unmodifiableList(historial);
    }
}
