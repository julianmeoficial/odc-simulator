package com.brevku.simulador.app.cli;

import com.brevku.simulador.core.Estadisticas;
import com.brevku.simulador.core.PoliticaMemoria;
import com.brevku.simulador.core.SimulacionConfig;
import com.brevku.simulador.core.Simulador;
import com.brevku.simulador.cpu.BancoRegistros;
import com.brevku.simulador.isa.Instruccion;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Salida formateada por consola (secciones, tablas, trazas).
 */
public final class Consola {

    private static final int ANCHO_TABLA = 62;

    private final PrintStream out;
    private final PrintStream err;
    private final NivelSalida nivel;

    public Consola(NivelSalida nivel) {
        this(nivel, System.out, System.err);
    }

    public Consola(NivelSalida nivel, PrintStream out, PrintStream err) {
        this.nivel = nivel;
        this.out = out;
        this.err = err;
    }

    public Consumer<String> trazador() {
        if (nivel != NivelSalida.VERBOSE) {
            return s -> {};
        }
        return this::traza;
    }

    public void traza(String linea) {
        out.println("  │ " + linea);
    }

    public void error(String mensaje) {
        err.println("[ERROR] " + mensaje);
    }

    public void error(String mensaje, Throwable causa) {
        err.println("[ERROR] " + mensaje);
        if (nivel == NivelSalida.VERBOSE && causa != null) {
            causa.printStackTrace(err);
        }
    }

    public void imprimirAyuda() {
        out.println("""
                
                Simulador ODC — Organización de Computadores
                Uso: java -jar odc-simulator.jar [opciones]
                
                Modos de salida:
                  -q, --quiet              Solo resumen final (sin listado de programa)
                  -v, --verbose, --trace   Traza FETCH/DECODE/EXECUTE, buses y caché
                
                Ejecución:
                  --compare, --comparar    Compara UMA vs memoria segmentada
                  --uma, --unificada       Política unificada (predeterminada)
                  --seg, --segmentada      Política segmentada (+ penalización PCIe en GPU)
                  -f, --file <ruta>        Programa .asm / .txt (debe terminar en HALT)
                
                Configuración (opcional):
                  --pcie-penalty <n>       Ciclos extra por transferencia CPU↔GPU
                  --gpu-inicio <dir>       Primera dirección del espacio GPU
                  --gpu-fin <dir>          Última dirección del espacio GPU
                
                Información:
                  -h, --help               Muestra esta ayuda
                  -V, --version            Versión del simulador
                
                Sin -f se ejecuta el programa demo precargado.
                Documentación: docs/README.md
                """);
    }

    public void imprimirVersion(String version) {
        out.println("odc-simulator " + (version != null ? version : "desarrollo"));
    }

    public void cabeceraEjecucion(OpcionesCli opciones, List<Instruccion> programa, String origenPrograma) {
        if (nivel == NivelSalida.QUIET) {
            return;
        }
        separador();
        out.println("  Simulador ODC — Organización de Computadores");
        separador();
        out.printf(Locale.ROOT, "  Programa      : %s%n", origenPrograma);
        out.printf(Locale.ROOT, "  Instrucciones : %d%n", programa.size());
        if (opciones.modoComparativo()) {
            out.println("  Modo          : COMPARATIVO (UMA vs SEGMENTADA)");
        } else {
            out.printf(Locale.ROOT, "  Política      : %s%n", opciones.politica());
        }
        if (nivel == NivelSalida.NORMAL) {
            imprimirListadoPrograma(programa);
        }
        out.println();
    }

    public void imprimirListadoPrograma(List<Instruccion> programa) {
        out.println();
        out.println("  Listado:");
        for (int i = 0; i < programa.size(); i++) {
            out.printf(Locale.ROOT, "    %3d  %s%n", i, programa.get(i).textoOriginal());
        }
    }

    public void seccionEjecucion(PoliticaMemoria politica) {
        if (nivel != NivelSalida.VERBOSE) {
            return;
        }
        out.println();
        separador();
        out.printf(Locale.ROOT, "  Ejecución — %s%n", politica);
        separador();
    }

    public void imprimirResumen(PoliticaMemoria politica, Estadisticas stats, BancoRegistros registros) {
        out.println();
        separador();
        out.printf(Locale.ROOT, "  RESUMEN — %s%n", politica);
        separador();
        out.printf(Locale.ROOT, "  Instrucciones ejecutadas : %d%n", stats.getInstruccionesEjecutadas());
        out.printf(Locale.ROOT, "  Ciclos totales             : %d%n", stats.getCiclosTotales());
        out.printf(Locale.ROOT, "  Hits caché                 : %d%n", stats.getHits());
        out.printf(Locale.ROOT, "  Misses caché               : %d%n", stats.getMisses());
        out.printf(Locale.ROOT, "  Hit-rate                   : %.2f%%%n", stats.getHitRate());
        if (stats.getPenalizacionesPcie() > 0) {
            out.printf(Locale.ROOT, "  Penalizaciones PCIe        : %d%n", stats.getPenalizacionesPcie());
        }
        if (nivel != NivelSalida.QUIET && registros != null) {
            out.println("  Registros finales          : " + registros.resumen());
        }
        out.println();
    }

    public void imprimirComparativa(Simulador.ComparacionResultado comparacion, SimulacionConfig config) {
        Estadisticas uma = comparacion.uma();
        Estadisticas seg = comparacion.segmentada();
        long diff = comparacion.diferenciaCiclos();

        out.println();
        separador();
        out.println("  COMPARATIVA — UMA vs SEGMENTADA");
        separador();
        out.printf(Locale.ROOT, "  %-22s %12s %12s%n", "Métrica", "UMA", "SEGMENTADA");
        out.println("  " + "-".repeat(ANCHO_TABLA - 2));
        filaTabla("Ciclos totales", uma.getCiclosTotales(), seg.getCiclosTotales());
        filaTabla("Hits caché", uma.getHits(), seg.getHits());
        filaTabla("Misses caché", uma.getMisses(), seg.getMisses());
        filaTablaPorcentaje("Hit-rate", uma.getHitRate(), seg.getHitRate());
        filaTabla("Penalización PCIe", uma.getPenalizacionesPcie(), seg.getPenalizacionesPcie());
        out.println("  " + "-".repeat(ANCHO_TABLA - 2));
        out.printf(Locale.ROOT, "  Diferencia (SEG − UMA)     : %+d ciclos%n", diff);
        out.printf(Locale.ROOT, "  Espacio GPU modelado       : [%d .. %d]%n",
                config.getGpuMemInicio(), config.getGpuMemFin());
        out.printf(Locale.ROOT, "  Penalización PCIe/unidad   : %d ciclos%n", config.getPenalizacionPcie());
        out.println();
        out.println("  " + veredicto(diff, seg.getPenalizacionesPcie()));
        out.println();
    }

    private void filaTabla(String etiqueta, long uma, long seg) {
        out.printf(Locale.ROOT, "  %-22s %12d %12d%n", etiqueta, uma, seg);
    }

    private void filaTablaPorcentaje(String etiqueta, double uma, double seg) {
        out.printf(Locale.ROOT, "  %-22s %11.2f%% %11.2f%%%n", etiqueta, uma, seg);
    }

    private static String veredicto(long diferenciaCiclos, int penalizacionesPcie) {
        if (diferenciaCiclos <= 0) {
            return "Veredicto: en este programa la memoria unificada no fue más costosa que la segmentada.";
        }
        return "Veredicto: la memoria SEGMENTADA costó " + diferenciaCiclos + " ciclos más. "
                + "El dato más caro es moverlo: " + penalizacionesPcie
                + " acceso(s) al espacio GPU sumaron penalización tipo PCIe (copia CPU↔VRAM), "
                + "ausente en UMA. El rendimiento depende de cómo se organiza y conecta la memoria.";
    }

    private void separador() {
        out.println("  " + "─".repeat(ANCHO_TABLA - 2));
    }
}
