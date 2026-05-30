# Arquitectura del simulador

## Vista general

```mermaid
flowchart LR
    subgraph CPU
        PC[PC]
        IR[IR]
        BR[BancoRegistros]
        ALU[ALU]
    end
    subgraph Memoria
        CACHE[Cache]
        MP[MemoriaPrincipal]
    end
    BUS[Bus dirección/datos]
    CPU --> BUS
    BUS --> CACHE
    CACHE --> MP
```

## Ciclo de instrucción

1. **FETCH**: lee la instrucción en `PC`, actualiza `IR` y `PC ← PC + 1`.
2. **DECODE**: interpreta la instrucción (ya decodificada al cargar el programa).
3. **EXECUTE**: ALU para aritmética; caché + buses para LOAD/STORE.

Cada fase suma ciclos configurables en `SimulacionConfig`.

## Paquetes Java

| Paquete | Responsabilidad |
|---------|-----------------|
| `com.brevku.simulador.app` | Entrada `Main`, orquestación `SimuladorApplication` |
| `com.brevku.simulador.app.cli` | Parser de argumentos y salida `Consola` |
| `com.brevku.simulador.cpu` | Registros, ALU, decodificador, CPU |
| `com.brevku.simulador.memoria` | Memoria principal y caché |
| `com.brevku.simulador.bus` | Transporte dirección/datos |
| `com.brevku.simulador.isa` | Opcode e instrucción decodificada |
| `com.brevku.simulador.core` | Simulador, configuración, estadísticas, carga de programas |

## Caché

- Mapeo directo por defecto.
- Bloque configurable; en MISS se carga el bloque desde memoria principal con latencia alta.
- En HIT la latencia es baja (1–10 ciclos típicos).

## Capa de aplicación

`SimuladorApplication` separa la lógica de negocio de la CLI:

- Valida argumentos (`AnalizadorArgumentos`).
- Carga el programa (`CargadorPrograma`).
- Ejecuta en modo simple o comparativo.
- Formatea resultados (`Consola`).
