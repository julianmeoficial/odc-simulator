# Demo: suma en registros, accesos a caché y espacio GPU (direcciones 64+)
ADD R1, R0, R0
ADD R2, R1, R1
STORE 0, R2
LOAD R3, 0
LOAD R4, 16
LOAD R5, 0
STORE 64, R2
LOAD R6, 64
NOP
HALT
