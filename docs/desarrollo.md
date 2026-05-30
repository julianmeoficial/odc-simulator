# Guía de desarrollo

## Estructura del repositorio

```
odc-simulator/
├── docs/                 # Documentación
├── src/main/java/        # Código de producción
├── src/main/resources/   # Programas ASM embebidos
├── src/test/java/        # Pruebas JUnit 5
└── pom.xml
```

## Comandos útiles

```bash
mvn test              # Pruebas unitarias
mvn package           # Compilar y empaquetar JAR
mvn -q exec:java -Dexec.args="-v"   # Ejecutar sin JAR
```

## Pruebas

Cobertura principal:

- `ALUTest` — operaciones aritméticas
- `DecodificadorTest` — parsing y errores
- `CacheTest` — HIT y MISS forzados
- `CPUTest` — ciclo e instrucciones integradas
- `ComparativoTest` — segmentada más costosa con GPU
- `SimuladorDeterminismoTest` — reproducibilidad
- `AnalizadorArgumentosTest` — CLI

## Extender el simulador

1. Añadir opcode en `Opcode` y ramas en `CPU` / `Decodificador`.
2. Ajustar latencias en `SimulacionConfig` (evitar constantes mágicas en lógica).
3. Documentar cambios en `docs/isa.md` y, si aplica, `docs/arquitectura.md`.

## Convenciones

- Una clase por componente de hardware.
- Errores de usuario → `ExcepcionSimulador` con mensaje claro.
- Salida de usuario solo desde `com.brevku.simulador.app.cli.Consola`.
