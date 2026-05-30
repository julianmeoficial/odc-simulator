# Guía de usuario

## Requisitos

- JDK 21 o superior
- Maven 3.9+

## Compilación

```bash
mvn package
```

El JAR ejecutable queda en `target/odc-simulator-1.0.0-SNAPSHOT.jar`.

## Ejecución

### JAR

```bash
java -jar target/odc-simulator-1.0.0-SNAPSHOT.jar [opciones]
```

### Maven (desarrollo)

```bash
mvn -q exec:java -Dexec.args="--compare"
```

## Opciones de la CLI

### Nivel de salida

| Opción | Efecto |
|--------|--------|
| *(ninguna)* | Cabecera, listado numerado del programa y resumen |
| `-q`, `--quiet` | Solo resúmenes (sin listado del programa) |
| `-v`, `--verbose`, `--trace` | Traza por instrucción y eventos de bus/caché |

### Modo de ejecución

| Opción | Efecto |
|--------|--------|
| `--uma`, `--unificada` | Memoria unificada (predeterminado) |
| `--seg`, `--segmentada` | RAM/VRAM separadas + penalización PCIe en GPU |
| `--compare`, `--comparar` | Ejecuta ambas políticas y muestra tabla comparativa |
| `-f`, `--file <ruta>` | Carga programa desde `.asm` / `.txt` |

### Parámetros del modelo

| Opción | Descripción |
|--------|-------------|
| `--pcie-penalty <n>` | Ciclos extra por acceso al espacio GPU (segmentada) |
| `--gpu-inicio <dir>` | Primera dirección del rango GPU |
| `--gpu-fin <dir>` | Última dirección del rango GPU |

### Información

| Opción | Descripción |
|--------|-------------|
| `-h`, `--help` | Ayuda en consola |
| `-V`, `--version` | Versión del artefacto |

## Ejemplos

```bash
# Demo integrada con traza completa
java -jar target/odc-simulator-1.0.0-SNAPSHOT.jar -v

# Comparativa UMA vs segmentada (salida resumida)
java -jar target/odc-simulator-1.0.0-SNAPSHOT.jar --compare

# Solo números finales
java -jar target/odc-simulator-1.0.0-SNAPSHOT.jar --compare -q

# Programa externo, política segmentada
java -jar target/odc-simulator-1.0.0-SNAPSHOT.jar -f docs/ejemplos/demo.asm --seg

# Ajustar penalización PCIe para experimentos
java -jar target/odc-simulator-1.0.0-SNAPSHOT.jar --compare --pcie-penalty 120
```

## Códigos de salida

| Código | Significado |
|--------|-------------|
| `0` | Ejecución correcta |
| `1` | Error de simulación (programa, opcode, dirección, etc.) |
| `2` | Error de E/S al leer el archivo |

## Interpretación de la salida

- **Hits / Misses**: accesos a caché en LOAD y STORE.
- **Hit-rate**: porcentaje de aciertos sobre accesos totales a caché.
- **Penalización PCIe**: solo en modo segmentada, al acceder a direcciones del rango GPU configurado.
- **Veredicto comparativo**: resume la diferencia de ciclos y el coste de mover datos entre CPU y GPU.
