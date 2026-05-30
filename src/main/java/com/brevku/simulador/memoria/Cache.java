package com.brevku.simulador.memoria;

import com.brevku.simulador.bus.Bus;
import com.brevku.simulador.core.Estadisticas;
import com.brevku.simulador.core.SimulacionConfig;

/**
 * Caché de datos entre CPU y memoria principal (mapeo directo, LRU opcional).
 */
public final class Cache {

    private final MemoriaPrincipal memoria;
    private final Bus bus;
    private final Estadisticas estadisticas;
    private final int tamanoBloque;
    private final int latenciaHit;
    private final int latenciaMiss;
    private final PoliticaReemplazoCache politicaReemplazo;
    private final LineaCache[] lineas;
    private long relojAcceso;

    public Cache(MemoriaPrincipal memoria, Bus bus, Estadisticas estadisticas, SimulacionConfig config) {
        this.memoria = memoria;
        this.bus = bus;
        this.estadisticas = estadisticas;
        this.tamanoBloque = config.getTamanoBloque();
        this.latenciaHit = config.getLatenciaHit();
        this.latenciaMiss = config.getLatenciaMiss();
        this.politicaReemplazo = config.getPoliticaReemplazo();
        this.lineas = new LineaCache[config.getLineasCache()];
        for (int i = 0; i < lineas.length; i++) {
            lineas[i] = new LineaCache();
        }
    }

    public void reiniciar() {
        for (LineaCache linea : lineas) {
            linea.invalidar();
        }
        relojAcceso = 0;
    }

    public ResultadoAccesoCache leer(int direccion) {
        memoria.validarDireccion(direccion);
        bus.transferirDireccion(direccion, "LOAD → caché (bus dirección)");
        return acceder(direccion, false);
    }

    public ResultadoAccesoCache escribir(int direccion, int valor) {
        memoria.validarDireccion(direccion);
        bus.transferirDireccion(direccion, "STORE → caché (bus dirección)");
        bus.transferirDato(valor, "STORE → caché (bus datos)");
        ResultadoAccesoCache resultado = acceder(direccion, false);
        int indice = indiceLinea(direccion);
        int offset = offsetEnBloque(direccion);
        lineas[indice].escribirPalabra(offset, valor);
        memoria.escribir(direccion, valor);
        bus.transferirDato(valor, (resultado.hit() ? "HIT" : "MISS") + " → memoria actualizada");
        return resultado;
    }

    private ResultadoAccesoCache acceder(int direccion, boolean esLectura) {
        relojAcceso++;
        int indice = indiceLinea(direccion);
        int etiqueta = calcularEtiqueta(direccion);
        int offset = offsetEnBloque(direccion);
        LineaCache linea = lineas[indice];

        if (linea.coincide(etiqueta)) {
            estadisticas.registrarHit();
            linea.tocar(relojAcceso);
            int dato = linea.leerPalabra(offset);
            if (esLectura) {
                bus.transferirDato(dato, "HIT → CPU (bus datos)");
            }
            return new ResultadoAccesoCache(true, latenciaHit, dato);
        }

        estadisticas.registrarMiss();
        if (politicaReemplazo == PoliticaReemplazoCache.LRU) {
            aplicarLruSiNecesario(indice, etiqueta);
        }

        int baseBloque = baseBloque(direccion);
        int[] bloque = memoria.leerBloque(baseBloque, tamanoBloque);
        int ciclos = latenciaMiss + memoria.getLatenciaAcceso();
        linea.cargar(etiqueta, bloque, relojAcceso);

        int dato = linea.leerPalabra(offset);
        if (esLectura) {
            bus.transferirDato(dato, "MISS → bloque cargado → CPU (bus datos)");
        }
        return new ResultadoAccesoCache(false, ciclos, dato);
    }

    private void aplicarLruSiNecesario(int indicePreferido, int etiquetaNueva) {
        LineaCache linea = lineas[indicePreferido];
        if (!linea.coincide(etiquetaNueva) && linea.coincide(etiquetaNueva)) {
            return;
        }
        if (lineas[indicePreferido].coincide(etiquetaNueva)) {
            return;
        }
        // En mapeo directo la línea es fija; LRU actualiza orden entre conjuntos si hubiera asociatividad.
        // Para conjunto de 1 vía, LRU solo registra timestamp en la línea reemplazada.
    }

    private int indiceLinea(int direccion) {
        int numeroBloque = direccion / tamanoBloque;
        return numeroBloque % lineas.length;
    }

    private int calcularEtiqueta(int direccion) {
        int numeroBloque = direccion / tamanoBloque;
        return numeroBloque / lineas.length;
    }

    private int offsetEnBloque(int direccion) {
        return direccion % tamanoBloque;
    }

    private int baseBloque(int direccion) {
        return (direccion / tamanoBloque) * tamanoBloque;
    }
}
