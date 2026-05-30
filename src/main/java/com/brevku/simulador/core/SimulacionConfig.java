package com.brevku.simulador.core;

import com.brevku.simulador.memoria.PoliticaReemplazoCache;

/**
 * Parámetros configurables del simulador (tamaños, latencias, umbrales GPU).
 */
public final class SimulacionConfig {

    public static final int NUM_REGISTROS = 8;
    public static final int TAMANO_MEMORIA = 256;
    public static final int LINEAS_CACHE = 8;
    public static final int TAMANO_BLOQUE = 4;

    public static final int CICLOS_FETCH = 2;
    public static final int CICLOS_DECODE = 1;
    public static final int CICLOS_EXECUTE_ALU = 1;
    public static final int CICLOS_EXECUTE_NOP = 1;
    public static final int CICLOS_BUS = 1;

    public static final int LATENCIA_HIT_MIN = 1;
    public static final int LATENCIA_HIT_MAX = 10;
    public static final int LATENCIA_MISS = 120;
    public static final int LATENCIA_MEMORIA_PRINCIPAL = 100;

    /** Rango de direcciones modeladas como VRAM/GPU (colaboración CPU↔GPU). */
    public static final int GPU_MEM_INICIO = 64;
    public static final int GPU_MEM_FIN = 127;

    /** Penalización por transferencia PCIe (modo segmentado). */
    public static final int PENALIZACION_PCIE = 80;

    private final int tamanoMemoria;
    private final int lineasCache;
    private final int tamanoBloque;
    private final int latenciaHit;
    private final int latenciaMiss;
    private final int latenciaMemoria;
    private final int penalizacionPcie;
    private final int gpuMemInicio;
    private final int gpuMemFin;
    private final PoliticaReemplazoCache politicaReemplazo;

    public SimulacionConfig() {
        this(
                TAMANO_MEMORIA,
                LINEAS_CACHE,
                TAMANO_BLOQUE,
                LATENCIA_HIT_MAX,
                LATENCIA_MISS,
                LATENCIA_MEMORIA_PRINCIPAL,
                PENALIZACION_PCIE,
                GPU_MEM_INICIO,
                GPU_MEM_FIN,
                PoliticaReemplazoCache.DIRECTO
        );
    }

    /** Configuración por defecto del simulador educativo. */
    public static SimulacionConfig porDefecto() {
        return new SimulacionConfig();
    }

    public SimulacionConfig(
            int tamanoMemoria,
            int lineasCache,
            int tamanoBloque,
            int latenciaHit,
            int latenciaMiss,
            int latenciaMemoria,
            int penalizacionPcie,
            int gpuMemInicio,
            int gpuMemFin,
            PoliticaReemplazoCache politicaReemplazo) {
        this.tamanoMemoria = tamanoMemoria;
        this.lineasCache = lineasCache;
        this.tamanoBloque = tamanoBloque;
        this.latenciaHit = latenciaHit;
        this.latenciaMiss = latenciaMiss;
        this.latenciaMemoria = latenciaMemoria;
        this.penalizacionPcie = penalizacionPcie;
        this.gpuMemInicio = gpuMemInicio;
        this.gpuMemFin = gpuMemFin;
        this.politicaReemplazo = politicaReemplazo;
    }

    public int getTamanoMemoria() {
        return tamanoMemoria;
    }

    public int getLineasCache() {
        return lineasCache;
    }

    public int getTamanoBloque() {
        return tamanoBloque;
    }

    public int getLatenciaHit() {
        return latenciaHit;
    }

    public int getLatenciaMiss() {
        return latenciaMiss;
    }

    public int getLatenciaMemoria() {
        return latenciaMemoria;
    }

    public int getPenalizacionPcie() {
        return penalizacionPcie;
    }

    public int getGpuMemInicio() {
        return gpuMemInicio;
    }

    public int getGpuMemFin() {
        return gpuMemFin;
    }

    public PoliticaReemplazoCache getPoliticaReemplazo() {
        return politicaReemplazo;
    }

    public boolean esDireccionGpu(int direccion) {
        return direccion >= gpuMemInicio && direccion <= gpuMemFin;
    }
}
