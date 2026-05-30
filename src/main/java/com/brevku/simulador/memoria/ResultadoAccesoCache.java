package com.brevku.simulador.memoria;

/**
 * Resultado de un acceso a caché (acierto/fallo y coste en ciclos).
 */
public record ResultadoAccesoCache(boolean hit, int ciclos, int dato) {}
