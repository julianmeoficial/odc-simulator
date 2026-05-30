package com.brevku.simulador.cpu;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ALUTest {

    private ALU alu;

    @BeforeEach
    void setUp() {
        alu = new ALU();
    }

    @Test
    void sumar() {
        assertEquals(7, alu.sumar(3, 4));
    }

    @Test
    void restar() {
        assertEquals(-1, alu.restar(3, 4));
    }
}
