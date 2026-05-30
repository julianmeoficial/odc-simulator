package com.brevku.simulador.cpu;

import com.brevku.simulador.core.ExcepcionSimulador;
import com.brevku.simulador.isa.Opcode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DecodificadorTest {

    private final Decodificador decodificador = new Decodificador();

    @Test
    void decodificaAdd() {
        var instr = decodificador.decodificar("ADD R1, R2, R3");
        assertEquals(Opcode.ADD, instr.opcode());
        assertEquals(3, instr.operandos().size());
    }

    @Test
    void rechazaOpcodeInvalido() {
        assertThrows(ExcepcionSimulador.class, () -> decodificador.decodificar("FOO R1"));
    }

    @Test
    void rechazaRegistroFueraDeRango() {
        assertThrows(ExcepcionSimulador.class, () -> decodificador.decodificar("ADD R9, R0, R0"));
    }
}
