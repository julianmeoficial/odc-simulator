# Conjunto de instrucciones (ISA)

Sintaxis textual, una instrucción por línea. Los comentarios empiezan con `#`.

## Instrucciones

| Mnemónico | Formato | Efecto |
|-----------|---------|--------|
| `ADD` | `ADD Rd, Ra, Rb` | `Rd ← Ra + Rb` (ALU, sin memoria) |
| `SUB` | `SUB Rd, Ra, Rb` | `Rd ← Ra - Rb` |
| `LOAD` | `LOAD Rd, dir` | `Rd ← Mem[dir]` vía caché (HIT/MISS) |
| `STORE` | `STORE dir, Rs` | `Mem[dir] ← Rs` vía caché |
| `NOP` | `NOP` | No operación |
| `HALT` | `HALT` | Fin de programa (**obligatorio al final**) |

## Operandos

- **Registros**: `R0` … `R7` (configurable en `SimulacionConfig.NUM_REGISTROS`).
- **Direcciones**: entero no negativo; admite `10` o `[10]`.
- **PC** e **IR**: registros internos de la CPU (no usables en programas ASM).

## Ejemplo

```asm
# Inicializa y accede a memoria
ADD R1, R0, R0
ADD R2, R1, R1
STORE 0, R2
LOAD R3, 0
LOAD R4, 16
HALT
```

## Errores habituales

- Programa sin `HALT` final.
- Opcode desconocido o número incorrecto de operandos.
- Registro fuera de rango (`R8` con 8 registros).
- Dirección negativa o fuera de `Mem[0..N-1]` en tiempo de ejecución.
