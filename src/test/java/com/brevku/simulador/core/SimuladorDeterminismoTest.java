package com.brevku.simulador.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SimuladorDeterminismoTest {

    @Test
    void mismaEntradaMismosCiclos() {
        SimulacionConfig config = SimulacionConfig.porDefecto();
        var programa = ProgramaEjemplo.cargar(new CargadorPrograma());

        Simulador a = new Simulador(config, PoliticaMemoria.UNIFICADA);
        Simulador b = new Simulador(config, PoliticaMemoria.UNIFICADA);

        var s1 = a.ejecutar(programa);
        var s2 = b.ejecutar(programa);

        assertEquals(s1.getCiclosTotales(), s2.getCiclosTotales());
        assertEquals(s1.getHits(), s2.getHits());
        assertEquals(s1.getMisses(), s2.getMisses());
    }
}
