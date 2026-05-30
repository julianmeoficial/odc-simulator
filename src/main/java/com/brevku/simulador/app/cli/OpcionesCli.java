package com.brevku.simulador.app.cli;

import com.brevku.simulador.core.PoliticaMemoria;
import com.brevku.simulador.core.SimulacionConfig;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Opciones de línea de comandos validadas.
 */
public record OpcionesCli(
        NivelSalida nivelSalida,
        boolean modoComparativo,
        PoliticaMemoria politica,
        Optional<Path> archivoPrograma,
        boolean usarProgramaDemo,
        SimulacionConfig configuracion,
        boolean mostrarAyuda,
        boolean mostrarVersion) {

    public boolean esVerbose() {
        return nivelSalida == NivelSalida.VERBOSE;
    }

    public boolean esQuiet() {
        return nivelSalida == NivelSalida.QUIET;
    }
}
