package com.brevku.simulador.core;

/**
 * Política de organización de memoria para el modo comparativo UMA vs segmentada.
 */
public enum PoliticaMemoria {
    /** Pool unificado CPU/GPU: sin penalización por copia entre procesadores. */
    UNIFICADA,
    /** RAM y VRAM separadas: penalización PCIe en accesos al espacio GPU. */
    SEGMENTADA
}
