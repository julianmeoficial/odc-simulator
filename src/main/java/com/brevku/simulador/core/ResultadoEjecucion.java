package com.brevku.simulador.core;

import com.brevku.simulador.cpu.BancoRegistros;

/**
 * Resultado completo de una ejecución (estadísticas y estado de registros).
 */
public record ResultadoEjecucion(Estadisticas estadisticas, BancoRegistros registros) {}
