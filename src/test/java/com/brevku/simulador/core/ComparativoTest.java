package com.brevku.simulador.core;

import com.brevku.simulador.isa.Instruccion;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ComparativoTest {

    @Test
    void segmentadaCuestaMasConAccesosGpu() {
        SimulacionConfig config = SimulacionConfig.porDefecto();
        List<Instruccion> programa = ProgramaEjemplo.cargar(new CargadorPrograma());

        Simulador.ComparacionResultado resultado = Simulador.comparar(config, programa, false, s -> {});

        assertTrue(resultado.diferenciaCiclos() > 0);
        assertTrue(resultado.segmentada().getPenalizacionesPcie() >= 2);
        assertEquals(0, resultado.uma().getPenalizacionesPcie());
    }
}
