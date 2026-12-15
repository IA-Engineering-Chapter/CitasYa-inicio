---
name: nuevo-endpoint
description: 'Plantilla para agregar un endpoint REST respetando la arquitectura hexagonal.'
argument-hint: '<METODO> <ruta> - <que hace>'
disable-model-invocation: true
---

# Agregar un endpoint REST

Usa este flujo cuando necesites agregar un endpoint REST al proyecto CitasYa. Sigue los pasos en orden y limita los cambios a los necesarios para implementar el comportamiento solicitado. No agregues dependencias.

## Pasos

1. Crea el caso de uso en `domain/port/in` como una interfaz con un solo método.
2. Implementa el caso de uso en `application/service/CitaService`, usando únicamente puertos de salida.
3. Expón el endpoint en `CitaController`: delega la operación en el caso de uso y declara `@PathVariable("id")` con el nombre explícito cuando corresponda.
4. Crea los DTO como `record` en `infrastructure/adapter/in/rest/dto`.
5. Agrega el manejo de errores en `GlobalExceptionHandler` y devuelve `ProblemDetail` para los errores 400, 404 y 409 que correspondan.
6. Escribe pruebas de servicio y de controlador que cubran un caso feliz y un caso de error; ejecuta `mvn test`.

## Criterio de finalización

El endpoint debe seguir la arquitectura hexagonal: el controlador delega en el caso de uso, el servicio depende solo de puertos de salida y las pruebas terminan correctamente con `mvn test`.