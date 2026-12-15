---
name: 'Pruebas de CitasYa'
description: 'Reglas para crear o modificar pruebas'
applyTo: 'src/test/**/*.java'
---

- Utiliza JUnit 5 y AssertJ o Assertions de JUnit.
- Los nombres de los métodos deben describir el caso probado.
- Las pruebas de servicios deben ser unitarias y usar un repositorio falso sin Spring.
- Las pruebas de controladores deben usar @WebMvcTest y @MockBean para los casos de uso.
- Cada regla de negocio nueva debe tener una prueba del caso feliz y otra del caso de error.
