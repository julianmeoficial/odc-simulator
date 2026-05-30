package com.brevku.simulador.core;

import com.brevku.simulador.cpu.Decodificador;
import com.brevku.simulador.isa.Instruccion;
import com.brevku.simulador.isa.Opcode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Carga programas ASM desde archivo o lista de líneas.
 */
public final class CargadorPrograma {

    private final Decodificador decodificador = new Decodificador();

    public List<Instruccion> desdeArchivo(Path ruta) throws IOException {
        List<String> lineas = Files.readAllLines(ruta);
        return desdeLineas(lineas, ruta.toString());
    }

    public List<Instruccion> desdeLineas(List<String> lineas) {
        return desdeLineas(lineas, "programa");
    }

    private List<Instruccion> desdeLineas(List<String> lineas, String origen) {
        List<Instruccion> programa = new ArrayList<>();
        for (int i = 0; i < lineas.size(); i++) {
            String linea = lineas.get(i);
            if (linea == null) {
                continue;
            }
            String limpia = linea.trim();
            if (limpia.isEmpty() || limpia.startsWith("#")) {
                continue;
            }
            int numeroLinea = i + 1;
            try {
                programa.add(decodificador.decodificar(limpia, numeroLinea));
            } catch (ExcepcionSimulador e) {
                throw new ExcepcionSimulador(origen + ", línea " + numeroLinea + ": " + e.getMessage());
            }
        }
        if (programa.isEmpty()) {
            throw new ExcepcionSimulador(origen + ": no contiene instrucciones válidas");
        }
        if (programa.get(programa.size() - 1).opcode() != Opcode.HALT) {
            throw new ExcepcionSimulador(origen + ": la última instrucción debe ser HALT");
        }
        return List.copyOf(programa);
    }
}
