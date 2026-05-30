package com.brevku.simulador.cpu;

import com.brevku.simulador.bus.Bus;
import com.brevku.simulador.core.Estadisticas;
import com.brevku.simulador.core.PoliticaMemoria;
import com.brevku.simulador.core.SimulacionConfig;
import com.brevku.simulador.isa.Instruccion;
import com.brevku.simulador.isa.Opcode;
import com.brevku.simulador.memoria.Cache;
import com.brevku.simulador.memoria.ResultadoAccesoCache;

import java.util.List;
import java.util.function.Consumer;

/**
 * Orquesta el ciclo FETCH → DECODE → EXECUTE.
 */
public final class CPU {

    private final BancoRegistros registros;
    private final ALU alu;
    private final Cache cache;
    private final Bus bus;
    private final Estadisticas estadisticas;
    private final SimulacionConfig config;
    private final PoliticaMemoria politicaMemoria;
    private final Decodificador decodificador = new Decodificador();

    private List<Instruccion> programa = List.of();
    private boolean ejecutando = true;
    private Consumer<String> traza;

    public CPU(
            BancoRegistros registros,
            ALU alu,
            Cache cache,
            Bus bus,
            Estadisticas estadisticas,
            SimulacionConfig config,
            PoliticaMemoria politicaMemoria) {
        this.registros = registros;
        this.alu = alu;
        this.cache = cache;
        this.bus = bus;
        this.estadisticas = estadisticas;
        this.config = config;
        this.politicaMemoria = politicaMemoria;
    }

    public void cargarPrograma(List<Instruccion> instrucciones) {
        this.programa = List.copyOf(instrucciones);
    }

    public void reiniciar() {
        registros.reiniciar();
        ejecutando = true;
    }

    public void setTraza(Consumer<String> traza) {
        this.traza = traza;
    }

    public boolean isEjecutando() {
        return ejecutando;
    }

    public void ejecutarPrograma() {
        while (ejecutando) {
            cicloInstruccion();
        }
    }

    public void cicloInstruccion() {
        Instruccion instruccion = fetch();
        decode(instruccion);
        execute(instruccion);
    }

    private Instruccion fetch() {
        int pc = registros.leer(BancoRegistros.PC);
        if (pc < 0 || pc >= programa.size()) {
            ejecutando = false;
            throw new com.brevku.simulador.core.ExcepcionSimulador(
                    "PC fuera del programa: " + pc + " (tamaño " + programa.size() + ")");
        }
        estadisticas.sumarCiclos(SimulacionConfig.CICLOS_FETCH);
        Instruccion cruda = programa.get(pc);
        registros.escribir(BancoRegistros.IR, cruda.opcode().ordinal());
        registros.escribir(BancoRegistros.PC, pc + 1);
        log("FETCH", "PC=" + pc + " → IR=" + cruda.opcode() + " | siguiente PC=" + (pc + 1));
        return cruda;
    }

    private void decode(Instruccion instruccion) {
        estadisticas.sumarCiclos(SimulacionConfig.CICLOS_DECODE);
        log("DECODE", instruccion.textoOriginal());
    }

    private void execute(Instruccion instruccion) {
        switch (instruccion.opcode()) {
            case ADD -> ejecutarAdd(instruccion);
            case SUB -> ejecutarSub(instruccion);
            case LOAD -> ejecutarLoad(instruccion);
            case STORE -> ejecutarStore(instruccion);
            case NOP -> ejecutarNop();
            case HALT -> ejecutarHalt();
        }
        if (instruccion.opcode() != Opcode.HALT) {
            estadisticas.incrementarInstrucciones();
        }
    }

    private void ejecutarAdd(Instruccion instruccion) {
        estadisticas.sumarCiclos(SimulacionConfig.CICLOS_EXECUTE_ALU + SimulacionConfig.CICLOS_BUS);
        String dest = instruccion.operando(0);
        int v2 = registros.leer(instruccion.operando(1));
        int v3 = registros.leer(instruccion.operando(2));
        int resultado = alu.sumar(v2, v3);
        registros.escribir(dest, resultado);
        log("EXECUTE", "ADD " + dest + " ← " + v2 + " + " + v3 + " = " + resultado);
    }

    private void ejecutarSub(Instruccion instruccion) {
        estadisticas.sumarCiclos(SimulacionConfig.CICLOS_EXECUTE_ALU + SimulacionConfig.CICLOS_BUS);
        String dest = instruccion.operando(0);
        int v2 = registros.leer(instruccion.operando(1));
        int v3 = registros.leer(instruccion.operando(2));
        int resultado = alu.restar(v2, v3);
        registros.escribir(dest, resultado);
        log("EXECUTE", "SUB " + dest + " ← " + v2 + " - " + v3 + " = " + resultado);
    }

    private void ejecutarLoad(Instruccion instruccion) {
        String dest = instruccion.operando(0);
        int direccion = instruccion.operandoInmediato(1);
        ResultadoAccesoCache acceso = cache.leer(direccion);
        long ciclos = acceso.ciclos() + SimulacionConfig.CICLOS_BUS;
        ciclos += penalizacionTransferencia(direccion);
        estadisticas.sumarCiclos(ciclos);
        registros.escribir(dest, acceso.dato());
        log("EXECUTE", "LOAD " + dest + " ← [" + direccion + "] "
                + (acceso.hit() ? "HIT" : "MISS") + " dato=" + acceso.dato() + " (+" + ciclos + " ciclos)");
    }

    private void ejecutarStore(Instruccion instruccion) {
        int direccion = instruccion.operandoInmediato(0);
        String origen = instruccion.operando(1);
        int valor = registros.leer(origen);
        ResultadoAccesoCache acceso = cache.escribir(direccion, valor);
        long ciclos = acceso.ciclos() + SimulacionConfig.CICLOS_BUS;
        ciclos += penalizacionTransferencia(direccion);
        estadisticas.sumarCiclos(ciclos);
        log("EXECUTE", "STORE [" + direccion + "] ← " + origen + "=" + valor + " "
                + (acceso.hit() ? "HIT" : "MISS") + " (+" + ciclos + " ciclos)");
    }

    private void ejecutarNop() {
        estadisticas.sumarCiclos(SimulacionConfig.CICLOS_EXECUTE_NOP);
        log("EXECUTE", "NOP");
    }

    private void ejecutarHalt() {
        ejecutando = false;
        log("EXECUTE", "HALT — fin de ejecución");
    }

    private long penalizacionTransferencia(int direccion) {
        if (politicaMemoria == PoliticaMemoria.UNIFICADA) {
            return 0;
        }
        if (config.esDireccionGpu(direccion)) {
            estadisticas.registrarPenalizacionPcie();
            log("PCIe", "Transferencia CPU↔GPU a dirección " + direccion
                    + " (+" + config.getPenalizacionPcie() + " ciclos, segmentada)");
            return config.getPenalizacionPcie();
        }
        return 0;
    }

    private void log(String fase, String detalle) {
        if (traza != null) {
            traza.accept("[" + fase + "] " + detalle);
        }
    }
}
