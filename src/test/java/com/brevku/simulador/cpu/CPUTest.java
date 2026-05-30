package com.brevku.simulador.cpu;

import com.brevku.simulador.bus.Bus;
import com.brevku.simulador.core.Estadisticas;
import com.brevku.simulador.core.PoliticaMemoria;
import com.brevku.simulador.core.SimulacionConfig;
import com.brevku.simulador.isa.Instruccion;
import com.brevku.simulador.isa.Opcode;
import com.brevku.simulador.memoria.Cache;
import com.brevku.simulador.memoria.MemoriaPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CPUTest {

    private CPU cpu;
    private BancoRegistros registros;
    private Estadisticas estadisticas;

    @BeforeEach
    void setUp() {
        SimulacionConfig config = new SimulacionConfig();
        estadisticas = new Estadisticas();
        registros = new BancoRegistros(SimulacionConfig.NUM_REGISTROS);
        MemoriaPrincipal memoria = new MemoriaPrincipal(config);
        Cache cache = new Cache(memoria, new Bus(), estadisticas, config);
        cpu = new CPU(registros, new ALU(), cache, new Bus(), estadisticas, config, PoliticaMemoria.UNIFICADA);
    }

    @Test
    void ejecutaAddLoadStoreHalt() {
        List<Instruccion> programa = List.of(
                new Instruccion(Opcode.ADD, List.of("R1", "R0", "R0"), "ADD R1, R0, R0"),
                new Instruccion(Opcode.ADD, List.of("R2", "R1", "R1"), "ADD R2, R1, R1"),
                new Instruccion(Opcode.STORE, List.of("0", "R2"), "STORE 0, R2"),
                new Instruccion(Opcode.LOAD, List.of("R3", "0"), "LOAD R3, 0"),
                new Instruccion(Opcode.HALT, List.of(), "HALT")
        );
        cpu.cargarPrograma(programa);
        cpu.ejecutarPrograma();
        assertFalse(cpu.isEjecutando());
        assertEquals(0, registros.leer("R1"));
        assertEquals(0, registros.leer("R2"));
        assertEquals(0, registros.leer("R3"));
        assertEquals(4, estadisticas.getInstruccionesEjecutadas());
        assertTrue(estadisticas.getCiclosTotales() > 0);
    }

    @Test
    void cicloFetchIncrementaPc() {
        cpu.cargarPrograma(List.of(
                new Instruccion(Opcode.NOP, List.of(), "NOP"),
                new Instruccion(Opcode.HALT, List.of(), "HALT")
        ));
        cpu.cicloInstruccion();
        assertEquals(1, registros.leer(BancoRegistros.PC));
    }
}
