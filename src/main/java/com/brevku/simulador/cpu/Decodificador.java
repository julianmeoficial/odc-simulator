package com.brevku.simulador.cpu;

import com.brevku.simulador.core.ExcepcionSimulador;
import com.brevku.simulador.core.SimulacionConfig;
import com.brevku.simulador.isa.Instruccion;
import com.brevku.simulador.isa.Opcode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Traduce una línea de programa ASM a {@link Instruccion}.
 */
public final class Decodificador {

    private static final Pattern SEPARADOR = Pattern.compile("[,\\s]+");
    private static final Pattern REGISTRO_GENERAL = Pattern.compile("^R\\d+$", Pattern.CASE_INSENSITIVE);
    private static final Pattern DIRECCION = Pattern.compile("^\\[?\\d+\\]?$");

    private final int numRegistros;

    public Decodificador() {
        this(SimulacionConfig.NUM_REGISTROS);
    }

    public Decodificador(int numRegistros) {
        this.numRegistros = numRegistros;
    }

    public Instruccion decodificar(String linea) {
        return decodificar(linea, -1);
    }

    public Instruccion decodificar(String linea, int numeroLinea) {
        if (linea == null || linea.isBlank()) {
            throw conContexto(numeroLinea, "Línea de instrucción vacía");
        }
        String original = linea.trim();
        String sinComentario = original.split("#")[0].trim();
        if (sinComentario.isEmpty()) {
            throw conContexto(numeroLinea, "Línea sin instrucción");
        }

        String[] partes = SEPARADOR.split(sinComentario);
        String mnemonico = partes[0].toUpperCase(Locale.ROOT);
        Opcode opcode = parseOpcode(mnemonico, numeroLinea);

        List<String> operandos = new ArrayList<>();
        if (partes.length > 1) {
            operandos.addAll(Arrays.asList(partes).subList(1, partes.length));
        }
        validarOperandos(opcode, operandos, original, numeroLinea);
        return new Instruccion(opcode, List.copyOf(operandos), original);
    }

    private Opcode parseOpcode(String mnemonico, int numeroLinea) {
        try {
            return Opcode.valueOf(mnemonico);
        } catch (IllegalArgumentException e) {
            throw conContexto(numeroLinea, "Opcode inválido: " + mnemonico);
        }
    }

    private void validarOperandos(Opcode opcode, List<String> operandos, String linea, int numeroLinea) {
        switch (opcode) {
            case ADD, SUB -> {
                if (operandos.size() != 3) {
                    throw conContexto(numeroLinea, "Se esperan 3 registros en: " + linea);
                }
                validarRegistro(operandos.get(0), numeroLinea);
                validarRegistro(operandos.get(1), numeroLinea);
                validarRegistro(operandos.get(2), numeroLinea);
            }
            case LOAD -> {
                if (operandos.size() != 2) {
                    throw conContexto(numeroLinea, "LOAD requiere registro y dirección: " + linea);
                }
                validarRegistro(operandos.get(0), numeroLinea);
                validarDireccion(operandos.get(1), numeroLinea);
            }
            case STORE -> {
                if (operandos.size() != 2) {
                    throw conContexto(numeroLinea, "STORE requiere dirección y registro: " + linea);
                }
                validarDireccion(operandos.get(0), numeroLinea);
                validarRegistro(operandos.get(1), numeroLinea);
            }
            case NOP, HALT -> {
                if (!operandos.isEmpty()) {
                    throw conContexto(numeroLinea, opcode + " no lleva operandos: " + linea);
                }
            }
        }
    }

    private void validarRegistro(String nombre, int numeroLinea) {
        String n = nombre.trim().toUpperCase(Locale.ROOT);
        if (!REGISTRO_GENERAL.matcher(n).matches()) {
            throw conContexto(numeroLinea, "Registro inválido: " + nombre);
        }
        int indice = Integer.parseInt(n.substring(1));
        if (indice < 0 || indice >= numRegistros) {
            throw conContexto(numeroLinea,
                    "Registro fuera de rango: " + nombre + " (válido R0..R" + (numRegistros - 1) + ")");
        }
    }

    private void validarDireccion(String operando, int numeroLinea) {
        String limpio = operando.trim().replace("[", "").replace("]", "");
        if (!DIRECCION.matcher(limpio).matches() && !DIRECCION.matcher("[" + limpio + "]").matches()) {
            try {
                Integer.parseInt(limpio);
            } catch (NumberFormatException e) {
                throw conContexto(numeroLinea, "Dirección inválida: " + operando);
            }
        }
        try {
            int dir = Integer.parseInt(limpio);
            if (dir < 0) {
                throw conContexto(numeroLinea, "Dirección negativa: " + dir);
            }
        } catch (NumberFormatException e) {
            throw conContexto(numeroLinea, "Dirección inválida: " + operando);
        }
    }

    private static ExcepcionSimulador conContexto(int numeroLinea, String mensaje) {
        if (numeroLinea > 0) {
            return new ExcepcionSimulador(mensaje);
        }
        return new ExcepcionSimulador(mensaje);
    }
}
