package com.brevku.simulador.app.cli;

import com.brevku.simulador.core.ExcepcionSimulador;
import com.brevku.simulador.core.PoliticaMemoria;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalizadorArgumentosTest {

    @Test
    void opcionesPorDefecto() {
        OpcionesCli opciones = AnalizadorArgumentos.analizar(new String[] {});
        assertEquals(NivelSalida.NORMAL, opciones.nivelSalida());
        assertEquals(PoliticaMemoria.UNIFICADA, opciones.politica());
        assertTrue(opciones.usarProgramaDemo());
    }

    @Test
    void modoComparativoYVerbose() {
        OpcionesCli opciones = AnalizadorArgumentos.analizar(new String[] {"--compare", "-v"});
        assertTrue(opciones.modoComparativo());
        assertEquals(NivelSalida.VERBOSE, opciones.nivelSalida());
    }

    @Test
    void archivoInexistenteFalla(@TempDir Path temp) {
        Path inexistente = temp.resolve("no.asm");
        assertThrows(ExcepcionSimulador.class,
                () -> AnalizadorArgumentos.analizar(new String[] {"-f", inexistente.toString()}));
    }

    @Test
    void archivoValido(@TempDir Path temp) throws Exception {
        Path asm = temp.resolve("p.asm");
        Files.writeString(asm, "NOP\nHALT\n");
        OpcionesCli opciones = AnalizadorArgumentos.analizar(new String[] {"-f", asm.toString()});
        assertTrue(opciones.archivoPrograma().isPresent());
        assertEquals(asm.toRealPath(), opciones.archivoPrograma().get().toRealPath());
    }

    @Test
    void pciePenaltyPersonalizado() {
        OpcionesCli opciones = AnalizadorArgumentos.analizar(new String[] {"--pcie-penalty", "200"});
        assertEquals(200, opciones.configuracion().getPenalizacionPcie());
    }
}
