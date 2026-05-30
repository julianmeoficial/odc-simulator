package com.brevku.simulador.app;

import com.brevku.simulador.app.cli.AnalizadorArgumentos;
import com.brevku.simulador.app.cli.Consola;
import com.brevku.simulador.app.cli.NivelSalida;
import com.brevku.simulador.app.cli.OpcionesCli;
import com.brevku.simulador.core.CargadorPrograma;
import com.brevku.simulador.core.ExcepcionSimulador;
import com.brevku.simulador.core.PoliticaMemoria;
import com.brevku.simulador.core.ProgramaEjemplo;
import com.brevku.simulador.core.ResultadoEjecucion;
import com.brevku.simulador.core.Simulador;
import com.brevku.simulador.isa.Instruccion;

import java.io.IOException;
import java.util.List;

/**
 * Orquesta la ejecución del simulador según las opciones de la CLI.
 */
public final class SimuladorApplication {

    private final CargadorPrograma cargador = new CargadorPrograma();

    public int ejecutar(String[] args) {
        Consola consola = null;
        try {
            OpcionesCli opciones = AnalizadorArgumentos.analizar(args);
            consola = new Consola(opciones.nivelSalida());

            if (opciones.mostrarAyuda()) {
                consola.imprimirAyuda();
                return 0;
            }
            if (opciones.mostrarVersion()) {
                consola.imprimirVersion(leerVersion());
                return 0;
            }

            List<Instruccion> programa = cargarPrograma(opciones);
            String origen = describirOrigen(opciones);
            consola.cabeceraEjecucion(opciones, programa, origen);

            if (opciones.modoComparativo()) {
                ejecutarComparativo(opciones, consola, programa);
            } else {
                ejecutarSimple(opciones, consola, programa);
            }
            return 0;
        } catch (ExcepcionSimulador e) {
            if (consola == null) {
                consola = new Consola(NivelSalida.NORMAL);
            }
            consola.error(e.getMessage());
            return 1;
        } catch (IOException e) {
            if (consola == null) {
                consola = new Consola(NivelSalida.NORMAL);
            }
            consola.error("No se pudo leer el programa: " + e.getMessage(), e);
            return 2;
        }
    }

    private void ejecutarSimple(OpcionesCli opciones, Consola consola, List<Instruccion> programa) {
        Simulador simulador = new Simulador(opciones.configuracion(), opciones.politica());
        consola.seccionEjecucion(opciones.politica());
        if (opciones.esVerbose()) {
            simulador.setTraza(consola.trazador());
        }
        ResultadoEjecucion resultado = simulador.ejecutarConResultado(programa);
        consola.imprimirResumen(
                opciones.politica(),
                resultado.estadisticas(),
                resultado.registros());
    }

    private void ejecutarComparativo(OpcionesCli opciones, Consola consola, List<Instruccion> programa) {
        Simulador uma = new Simulador(opciones.configuracion(), PoliticaMemoria.UNIFICADA);
        Simulador segmentada = new Simulador(opciones.configuracion(), PoliticaMemoria.SEGMENTADA);

        consola.seccionEjecucion(PoliticaMemoria.UNIFICADA);
        if (opciones.esVerbose()) {
            uma.setTraza(consola.trazador());
        }
        ResultadoEjecucion resUma = uma.ejecutarConResultado(programa);
        if (!opciones.esQuiet()) {
            consola.imprimirResumen(PoliticaMemoria.UNIFICADA, resUma.estadisticas(), resUma.registros());
        }

        consola.seccionEjecucion(PoliticaMemoria.SEGMENTADA);
        if (opciones.esVerbose()) {
            segmentada.setTraza(consola.trazador());
        }
        ResultadoEjecucion resSeg = segmentada.ejecutarConResultado(programa);
        if (!opciones.esQuiet()) {
            consola.imprimirResumen(PoliticaMemoria.SEGMENTADA, resSeg.estadisticas(), resSeg.registros());
        }

        var comparacion = new Simulador.ComparacionResultado(resUma.estadisticas(), resSeg.estadisticas());
        consola.imprimirComparativa(comparacion, opciones.configuracion());
    }

    private List<Instruccion> cargarPrograma(OpcionesCli opciones) throws IOException {
        if (opciones.archivoPrograma().isPresent()) {
            return cargador.desdeArchivo(opciones.archivoPrograma().get());
        }
        return ProgramaEjemplo.cargar(cargador);
    }

    private static String describirOrigen(OpcionesCli opciones) {
        return opciones.archivoPrograma()
                .map(p -> p.toString())
                .orElse("demo precargado (ProgramaEjemplo)");
    }

    private static String leerVersion() {
        Package pkg = SimuladorApplication.class.getPackage();
        if (pkg != null && pkg.getImplementationVersion() != null) {
            return pkg.getImplementationVersion();
        }
        return "1.0.0-SNAPSHOT";
    }
}
