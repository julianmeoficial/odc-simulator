package com.brevku.simulador.memoria;

import com.brevku.simulador.bus.Bus;
import com.brevku.simulador.core.Estadisticas;
import com.brevku.simulador.core.SimulacionConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CacheTest {

    private Estadisticas estadisticas;
    private MemoriaPrincipal memoria;
    private Cache cache;

    @BeforeEach
    void setUp() {
        SimulacionConfig config = new SimulacionConfig();
        estadisticas = new Estadisticas();
        memoria = new MemoriaPrincipal(config);
        cache = new Cache(memoria, new Bus(), estadisticas, config);
        memoria.escribir(0, 42);
        memoria.escribir(16, 99);
    }

    @Test
    void primerAccesoEsMiss() {
        ResultadoAccesoCache r = cache.leer(0);
        assertFalse(r.hit());
        assertEquals(1, estadisticas.getMisses());
        assertEquals(42, r.dato());
    }

    @Test
    void segundoAccesoMismaLineaEsHit() {
        cache.leer(0);
        estadisticas.reiniciar();
        ResultadoAccesoCache r = cache.leer(0);
        assertTrue(r.hit());
        assertEquals(1, estadisticas.getHits());
        assertEquals(0, estadisticas.getMisses());
    }

    @Test
    void direccionDistintoBloqueProvocaMiss() {
        cache.leer(0);
        cache.leer(16);
        assertEquals(2, estadisticas.getMisses());
    }
}
