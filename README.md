# Simulador ODC — Organización de Computadores

[![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Maven](https://img.shields.io/badge/Maven-3.9+-blue?logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![JUnit](https://img.shields.io/badge/JUnit-5-green?logo=junit5&logoColor=white)](https://junit.org/junit5/)
[![Proyecto académico](https://img.shields.io/badge/ODC-Proyecto%20académico-lightgrey)]()

Simulador determinista en **Java 21** que modela el ciclo de instrucción, la jerarquía de memoria (caché HIT/MISS) y un contraste reproducible entre **memoria unificada (UMA)** y **memoria segmentada (CPU + GPU / PCIe)**.

---

## ¿Por qué existe este proyecto?

Este repositorio es la **parte práctica** de un trabajo de la asignatura **Organización de Computadores**: un análisis comparativo entre dos formas de organizar la memoria en sistemas heterogéneos (CPU + GPU). No se trata solo de “cuánta RAM hay”, sino de **cómo se conecta** esa memoria a los procesadores y qué cuesta hacer llegar un dato donde hace falta.

En sistemas reales, dos referencias ilustran el contraste:

| | Memoria unificada (UMA) | Memoria segmentada |
|---|-------------------------|-------------------|
| **Referencia conceptual** | Apple Silicon (pool compartido CPU/GPU, ~307 GB/s, coherencia por hardware) | CPU + GPU discreta (RAM + VRAM, enlace PCIe ~63 GB/s) |
| **Idea clave** | Un solo dominio; sin copia explícita entre CPU y GPU | Dominios separados; el bus obliga a **copiar** datos |
| **En este simulador** | Sin penalización PCIe en accesos al espacio GPU | `+N` ciclos por transferencia al rango GPU modelado |

> **Hipótesis:** el rendimiento depende de **cómo se organiza y conecta** la memoria con los procesadores, no solo de la capacidad bruta. **El dato más caro es el que hay que mover** — un MISS de caché o una transferencia entre dominios.

El simulador reduce ese debate a escala pedagógica: registros, buses, caché y **conteo de ciclos**. Misma entrada → misma secuencia de hits/misses y mismos totales: ideal para enlazar la redacción teórica con mediciones concretas en consola.

---

## ¿Qué demuestra?

- **Ciclo FETCH → DECODE → EXECUTE** con latencias por fase — ver [Arquitectura del simulador](docs/arquitectura.md)
- Instrucciones **ADD, SUB, LOAD, STORE, NOP, HALT** — ver [ISA](docs/isa.md)
- **Caché** con eventos HIT (~1–10 ciclos) y MISS (~100+ ciclos) al acceder a memoria principal
- Modo **`--compare`**: el mismo programa bajo UMA y segmentada; tabla de ciclos y veredicto — ver [Memoria comparativa](docs/memoria-comparativa.md)
- **CLI** con traza opcional (`-v`) para seguir PC, IR, buses y caché — ver [Guía de usuario](docs/guia-usuario.md)

### Vista del modelo

```mermaid
flowchart LR
    subgraph cpu [CPU]
        BR[BancoRegistros]
        ALU[ALU]
    end
  subgraph mem [Memoria]
        CACHE[Cache]
        MP[MemoriaPrincipal]
    end
    BUS[Bus]
    cpu --> BUS
    BUS --> CACHE
    CACHE --> MP
```

---

## Inicio rápido

**Requisitos:** JDK 21+, Maven 3.9+

```bash
mvn package
java -jar target/odc-simulator-1.0.0-SNAPSHOT.jar
java -jar target/odc-simulator-1.0.0-SNAPSHOT.jar --compare
```

Desarrollo sin empaquetar JAR:

```bash
mvn exec:java -Dexec.args="--compare -v"
```

Opciones frecuentes: `-v` (traza), `-q` (solo resúmenes), `-f programa.asm`, `--seg` / `--uma`. Detalle en la [guía de usuario](docs/guia-usuario.md).

---

## Ejemplo de salida (`--compare -q`)

```text
  COMPARATIVA — UMA vs SEGMENTADA
  Métrica                         UMA   SEGMENTADA
  ------------------------------------------------------------
  Ciclos totales                  731          891
  Hits caché                        3            3
  Misses caché                      3            3
  Hit-rate                     50.00%       50.00%
  Penalización PCIe                 0            2
  ------------------------------------------------------------
  Diferencia (SEG − UMA)     : +160 ciclos

  Veredicto: la memoria SEGMENTADA costó 160 ciclos más. El dato más caro es moverlo…
```

Mismo hit-rate en ambas políticas; la diferencia viene del **movimiento CPU↔GPU** modelado en segmentada, no de la capacidad simulada.

---

## Documentación

| Documento | Lee esto si… |
|-----------|----------------|
| [docs/README.md](docs/README.md) | Quieres el índice completo de la documentación |
| [docs/guia-usuario.md](docs/guia-usuario.md) | Vas a usar la CLI a diario |
| [docs/isa.md](docs/isa.md) | Escribes o cargas programas `.asm` |
| [docs/arquitectura.md](docs/arquitectura.md) | Quieres entender paquetes y ciclo de instrucción |
| [docs/memoria-comparativa.md](docs/memoria-comparativa.md) | Profundizas en UMA vs segmentada y experimentos |
| [docs/desarrollo.md](docs/desarrollo.md) | Compilas, pruebas o extiendes el código |

---

## Stack y estructura

**Java 21 SE** + **Maven** + **JUnit 5** — sin frameworks pesados; una clase por componente de hardware.

```
src/main/java/com/brevku/simulador/
├── app/       # Main, CLI, orquestación
├── cpu/       # Registros, ALU, CPU
├── memoria/   # Memoria principal, caché
├── bus/       # Buses dirección/datos
├── isa/       # Opcodes e instrucciones
└── core/      # Simulador, config, estadísticas
```

---

## Programa de demostración

Sin `-f` se ejecuta un programa integrado que combina **ADD**, **LOAD** y **STORE**, provoca **hits y misses** de caché y accede al **espacio GPU** (direcciones 64–127):

- [src/main/resources/programas/demo.asm](src/main/resources/programas/demo.asm)
- [docs/ejemplos/demo.asm](docs/ejemplos/demo.asm)

---

## Pruebas

```bash
mvn test
```

---

Proyecto académico — **Organización de Computadores**.
Semestre VI - Ingeniería de Software.
Universidad de Cartagena - Centro Tutorial Cereté.
