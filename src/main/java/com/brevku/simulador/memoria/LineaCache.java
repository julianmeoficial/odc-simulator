package com.brevku.simulador.memoria;

/**
 * Línea de caché: etiqueta, validez, bloque de datos y marca temporal LRU.
 */
final class LineaCache {

    private int etiqueta = -1;
    private boolean valida;
    private int[] bloque;
    private long ultimoAcceso;

    void invalidar() {
        valida = false;
        etiqueta = -1;
    }

    boolean coincide(int etiquetaBuscada) {
        return valida && etiqueta == etiquetaBuscada;
    }

    int getEtiqueta() {
        return etiqueta;
    }

    void cargar(int etiquetaNueva, int[] datosBloque, long tiempo) {
        this.etiqueta = etiquetaNueva;
        this.bloque = datosBloque.clone();
        this.valida = true;
        this.ultimoAcceso = tiempo;
    }

    int leerPalabra(int offset) {
        return bloque[offset];
    }

    void escribirPalabra(int offset, int valor) {
        bloque[offset] = valor;
    }

    long getUltimoAcceso() {
        return ultimoAcceso;
    }

    void tocar(long tiempo) {
        ultimoAcceso = tiempo;
    }

    int[] getBloque() {
        return bloque.clone();
    }
}
