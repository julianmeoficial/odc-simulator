package com.brevku.simulador.app.cli;

import com.brevku.simulador.core.ExcepcionSimulador;
import com.brevku.simulador.core.PoliticaMemoria;
import com.brevku.simulador.core.SimulacionConfig;
import com.brevku.simulador.memoria.PoliticaReemplazoCache;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Parsea y valida los argumentos de la CLI.
 */
public final class AnalizadorArgumentos {

    private AnalizadorArgumentos() {}

    public static OpcionesCli analizar(String[] args) {
        NivelSalida nivel = NivelSalida.NORMAL;
        boolean comparar = false;
        PoliticaMemoria politica = PoliticaMemoria.UNIFICADA;
        Path archivo = null;
        boolean ayuda = false;
        boolean version = false;
        Map<String, String> overrides = new HashMap<>();

        for (int i = 0; i < args.length; i++) {
            String arg = args[i].toLowerCase(Locale.ROOT);
            switch (arg) {
                case "-q", "--quiet" -> nivel = NivelSalida.QUIET;
                case "-v", "--verbose", "--trace" -> nivel = NivelSalida.VERBOSE;
                case "--compare", "--comparar" -> comparar = true;
                case "--segmentada", "--seg" -> politica = PoliticaMemoria.SEGMENTADA;
                case "--unificada", "--uma" -> politica = PoliticaMemoria.UNIFICADA;
                case "--help", "-h" -> ayuda = true;
                case "--version", "-V" -> version = true;
                case "--file", "-f" -> archivo = leerRuta(args, ++i, arg);
                case "--pcie-penalty" -> overrides.put("pcie", leerValor(args, ++i, arg));
                case "--gpu-inicio" -> overrides.put("gpuInicio", leerValor(args, ++i, arg));
                case "--gpu-fin" -> overrides.put("gpuFin", leerValor(args, ++i, arg));
                default -> {
                    if (arg.startsWith("-")) {
                        throw new ExcepcionSimulador("Opción desconocida: " + args[i] + ". Use --help.");
                    }
                    throw new ExcepcionSimulador(
                            "Argumento posicional no soportado: " + args[i] + ". Indique el programa con -f <archivo>.");
                }
            }
        }

        if (ayuda || version) {
            return new OpcionesCli(
                    nivel, comparar, politica, Optional.empty(), true,
                    SimulacionConfig.porDefecto(), ayuda, version);
        }

        Optional<Path> rutaOpt = Optional.empty();
        boolean demo = true;
        if (archivo != null) {
            validarArchivo(archivo);
            rutaOpt = Optional.of(archivo.toAbsolutePath().normalize());
            demo = false;
        }

        SimulacionConfig config = construirConfig(overrides);
        return new OpcionesCli(nivel, comparar, politica, rutaOpt, demo, config, false, false);
    }

    private static Path leerRuta(String[] args, int indice, String opcion) {
        if (indice >= args.length) {
            throw new ExcepcionSimulador("La opción " + opcion + " requiere una ruta de archivo.");
        }
        return Path.of(args[indice]);
    }

    private static String leerValor(String[] args, int indice, String opcion) {
        if (indice >= args.length) {
            throw new ExcepcionSimulador("La opción " + opcion + " requiere un valor numérico.");
        }
        return args[indice];
    }

    private static void validarArchivo(Path ruta) {
        if (!Files.exists(ruta)) {
            throw new ExcepcionSimulador("No se encontró el archivo de programa: " + ruta);
        }
        if (!Files.isRegularFile(ruta)) {
            throw new ExcepcionSimulador("La ruta no es un archivo regular: " + ruta);
        }
        if (!Files.isReadable(ruta)) {
            throw new ExcepcionSimulador("No se puede leer el archivo: " + ruta);
        }
    }

    private static SimulacionConfig construirConfig(Map<String, String> overrides) {
        SimulacionConfig base = SimulacionConfig.porDefecto();
        int pcie = parseEntero(overrides.get("pcie"), base.getPenalizacionPcie(), "pcie");
        int gpuInicio = parseEntero(overrides.get("gpuInicio"), base.getGpuMemInicio(), "gpu-inicio");
        int gpuFin = parseEntero(overrides.get("gpuFin"), base.getGpuMemFin(), "gpu-fin");
        if (gpuInicio > gpuFin) {
            throw new ExcepcionSimulador("gpu-inicio no puede ser mayor que gpu-fin.");
        }
        return new SimulacionConfig(
                base.getTamanoMemoria(),
                base.getLineasCache(),
                base.getTamanoBloque(),
                base.getLatenciaHit(),
                base.getLatenciaMiss(),
                base.getLatenciaMemoria(),
                pcie,
                gpuInicio,
                gpuFin,
                base.getPoliticaReemplazo());
    }

    private static int parseEntero(String valor, int porDefecto, String nombre) {
        if (valor == null) {
            return porDefecto;
        }
        try {
            int n = Integer.parseInt(valor);
            if (n < 0) {
                throw new ExcepcionSimulador(nombre + " debe ser >= 0.");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new ExcepcionSimulador("Valor numérico inválido para " + nombre + ": " + valor);
        }
    }
}
