package com.brevku.simulador.core;

/**
 * Contadores globales de ejecución y caché.
 */
public final class Estadisticas {

    private int instruccionesEjecutadas;
    private long ciclosTotales;
    private int hits;
    private int misses;
    private int penalizacionesPcie;

    public void reiniciar() {
        instruccionesEjecutadas = 0;
        ciclosTotales = 0;
        hits = 0;
        misses = 0;
        penalizacionesPcie = 0;
    }

    public void sumarCiclos(long ciclos) {
        ciclosTotales += ciclos;
    }

    public void incrementarInstrucciones() {
        instruccionesEjecutadas++;
    }

    public void registrarHit() {
        hits++;
    }

    public void registrarMiss() {
        misses++;
    }

    public void registrarPenalizacionPcie() {
        penalizacionesPcie++;
    }

    public int getInstruccionesEjecutadas() {
        return instruccionesEjecutadas;
    }

    public long getCiclosTotales() {
        return ciclosTotales;
    }

    public int getHits() {
        return hits;
    }

    public int getMisses() {
        return misses;
    }

    public int getPenalizacionesPcie() {
        return penalizacionesPcie;
    }

    public double getHitRate() {
        int accesos = hits + misses;
        if (accesos == 0) {
            return 0.0;
        }
        return (100.0 * hits) / accesos;
    }
}
