# Memoria comparativa: UMA vs segmentada

## Contexto académico

El simulador apoya un análisis entre dos organizaciones de memoria:

| Modelo | Referencia conceptual | Comportamiento en el simulador |
|--------|----------------------|------------------------------|
| **Unificada (UMA)** | Apple Silicon M5 Pro | Un pool compartido; sin penalización extra CPU↔GPU |
| **Segmentada** | Ryzen + GPU discreta | RAM (CPU) y VRAM (GPU); bus PCIe modelado como ciclos extra |

## Hipótesis

El rendimiento depende de **cómo se organiza y conecta** la memoria con los procesadores, no solo de la capacidad bruta. El coste dominante modelado es **mover el dato** (miss de caché, transferencia entre dominios).

## Implementación

- Direcciones **`gpu-inicio` … `gpu-fin`** (por defecto 64–127) representan el espacio GPU.
- En política **SEGMENTADA**, cada `LOAD` o `STORE` a ese rango suma `--pcie-penalty` ciclos (por defecto 80).
- En política **UNIFICADA**, esos accesos no añaden penalización PCIe.
- Hits y misses de caché son **idénticos** en ambas políticas para el mismo programa; la diferencia de ciclos proviene del movimiento entre dominios.

## Experimentación

```bash
java -jar target/odc-simulator-1.0.0-SNAPSHOT.jar --compare
java -jar target/odc-simulator-1.0.0-SNAPSHOT.jar --compare --pcie-penalty 160 --gpu-inicio 32
```

Compare la columna **Penalización PCIe** y la **diferencia de ciclos** en la tabla final.
