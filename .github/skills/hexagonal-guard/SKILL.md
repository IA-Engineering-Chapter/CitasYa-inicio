---
name: hexagonal-guard
description: 'Revisa que el código Java respete la arquitectura hexagonal de CitasYa: dominio sin Spring ni Jakarta, servicios sin infraestructura y controladores sin repositorios. Usar al revisar la arquitectura, antes de un commit o de abrir un pull request.'
---

# Hexagonal Guard

## Cuándo usarlo

Cuando el usuario pida revisar la arquitectura o las capas, antes de un commit o de abrir un pull request.

## Cómo usarlo

1. Ejecuta desde la raíz del proyecto el [script](./scripts/HexagonalGuard.java):

   ```sh
   java .github/skills/hexagonal-guard/scripts/HexagonalGuard.java src/main/java
   ```

2. Lee la salida: aparece una línea por incumplimiento con archivo, línea y regla.
3. Si hay incumplimientos, explica cada uno y propone la corrección. No modifiques archivos salvo que el usuario lo pida.

## Reglas que valida el script

- R1: `domain/` no importa `org.springframework` ni `jakarta`.
- R2: `application/` no importa `infrastructure`.
- R3: `adapter/in` no importa `adapter/out`.

## Límites

El script solo lee archivos; no compila el proyecto ni ejecuta pruebas. El código de salida 0 significa que cumple y el 1 indica incumplimientos. Un error de lectura o de argumentos también devuelve 1 y se comunica por la salida de error; en ese caso no se ha completado la revisión.