# Documentación del simulador ODC

**Visión general, hipótesis y motivación del proyecto** → [README del repositorio](../README.md)

Este directorio recoge la documentación técnica y de uso. El [README principal](../README.md) está pensado como carta de presentación en GitHub; aquí encontrarás el detalle por tema.

## Contenido

| Documento | Descripción |
|-----------|-------------|
| [Guía de usuario](guia-usuario.md) | CLI, ejemplos y salida por consola |
| [Conjunto de instrucciones (ISA)](isa.md) | Sintaxis ASM y semántica |
| [Arquitectura del simulador](arquitectura.md) | Componentes, paquetes y ciclo FETCH–DECODE–EXECUTE |
| [Memoria comparativa UMA vs segmentada](memoria-comparativa.md) | Hipótesis, modelo PCIe y espacio GPU |
| [Guía de desarrollo](desarrollo.md) | Build, pruebas y extensión del código |

## Programas de ejemplo

- `src/main/resources/programas/demo.asm` — demo integrada (ADD, LOAD, STORE, hits/misses, GPU)
- Copia de referencia en [ejemplos/demo.asm](ejemplos/demo.asm)
