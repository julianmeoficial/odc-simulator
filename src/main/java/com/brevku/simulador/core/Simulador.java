package com.brevku.simulador.core;

import com.brevku.simulador.bus.Bus;
import com.brevku.simulador.cpu.ALU;
import com.brevku.simulador.cpu.BancoRegistros;
import com.brevku.simulador.cpu.CPU;
import com.brevku.simulador.isa.Instruccion;
import com.brevku.simulador.memoria.Cache;
import com.brevku.simulador.memoria.MemoriaPrincipal;

import java.util.List;
import java.util.function.Consumer;

/**
 * Ensambla el hardware simulado y ejecuta un programa bajo una política de memoria.
 */
public final class Simulador {

    private final SimulacionConfig config;
    private final PoliticaMemoria politicaMemoria;
    private final Estadisticas estadisticas = new Estadisticas();
    private final BancoRegistros registros;
    private final ALU alu;
    private final MemoriaPrincipal memoria;
    private final Bus bus;
    private final Cache cache;
    private final CPU cpu;

    public Simulador(SimulacionConfig config, PoliticaMemoria politicaMemoria) {
        this.config = config;
        this.politicaMemoria = politicaMemoria;
        this.registros = new BancoRegistros(SimulacionConfig.NUM_REGISTROS);
        this.alu = new ALU();
        this.memoria = new MemoriaPrincipal(config);
        this.bus = new Bus();
        this.cache = new Cache(memoria, bus, estadisticas, config);
        this.cpu = new CPU(registros, alu, cache, bus, estadisticas, config, politicaMemoria);
    }

    public PoliticaMemoria getPoliticaMemoria() {
        return politicaMemoria;
    }

    public Estadisticas getEstadisticas() {
        return estadisticas;
    }

    public BancoRegistros getRegistros() {
        return registros;
    }

    public Bus getBus() {
        return bus;
    }

    public void reiniciar() {
        estadisticas.reiniciar();
        registros.reiniciar();
        memoria.reiniciar();
        cache.reiniciar();
        bus.reiniciarHistorial();
        cpu.reiniciar();
    }

    public void setTraza(Consumer<String> traza) {
        cpu.setTraza(traza);
        if (traza != null) {
            bus.setObservador(t -> traza.accept("[BUS " + t.tipo() + "] " + t.descripcion()
                    + " → valor=" + t.valor()));
        } else {
            bus.setObservador(null);
        }
    }

    public Estadisticas ejecutar(List<Instruccion> programa) {
        return ejecutarConResultado(programa).estadisticas();
    }

    /**
     * Ejecuta el programa y devuelve estadísticas junto al estado final de registros.
     */
    public ResultadoEjecucion ejecutarConResultado(List<Instruccion> programa) {
        reiniciar();
        cpu.cargarPrograma(programa);
        cpu.ejecutarPrograma();
        return new ResultadoEjecucion(estadisticas, registros);
    }

    public static ComparacionResultado comparar(
            SimulacionConfig config,
            List<Instruccion> programa,
            boolean verbose,
            Consumer<String> salida) {
        Simulador uma = new Simulador(config, PoliticaMemoria.UNIFICADA);
        Simulador segmentada = new Simulador(config, PoliticaMemoria.SEGMENTADA);
        if (verbose) {
            salida.accept("=== Ejecución UMA (UNIFICADA) ===");
            uma.setTraza(salida);
        }
        Estadisticas statsUma = uma.ejecutar(programa);

        if (verbose) {
            salida.accept("");
            salida.accept("=== Ejecución SEGMENTADA (CPU+GPU / PCIe) ===");
            segmentada.setTraza(salida);
        }
        Estadisticas statsSeg = segmentada.ejecutar(programa);

        return new ComparacionResultado(statsUma, statsSeg);
    }

    public record ComparacionResultado(Estadisticas uma, Estadisticas segmentada) {

        public long diferenciaCiclos() {
            return segmentada.getCiclosTotales() - uma.getCiclosTotales();
        }
    }
}
