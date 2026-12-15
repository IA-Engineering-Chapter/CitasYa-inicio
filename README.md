# CitasYa-inicio

Agenda de citas de un consultorio. Microservicio Spring Boot 3.3 (Java 17) con arquitectura
hexagonal y repositorio en memoria: no necesita base de datos ni Docker.

## Arquitectura

```
com.nttdata.citas
|-- domain          Cita, EstadoCita, excepciones, puertos in/out (sin Spring)
|-- application     CitaService implementa los casos de uso
`-- infrastructure  CitaController (REST), InMemoryCitaRepository, BeanConfig
```

## Ejecutar

```
mvn spring-boot:run
```
- API: http://localhost:8080/api/citas
- Salud: http://localhost:8080/actuator/health
- Pruebas: `mvn clean test`

### Detener la app
- Terminal abierta: `Ctrl+C`.
- Por URL: `POST http://localhost:8080/actuator/shutdown` -> **200** `{"message":"Shutting down, bye..."}`
  (`curl -X POST http://localhost:8080/actuator/shutdown`). Solo para el laboratorio local.
- Si cerraste la terminal (la app sigue ocupando el 8080), en PowerShell:
  ```
  Get-NetTCPConnection -LocalPort 8080 -State Listen | ForEach-Object { Stop-Process -Id $_.OwningProcess -Force }
  ```
  o en cmd: `netstat -ano | findstr :8080` y luego `taskkill /PID <pid> /F`.
- Comprueba: `http://localhost:8080/actuator/health` ya no responde.

> En Windows usa una ruta sin tildes ni espacios (por ejemplo `C:\cursos\citas-ya`).

## Endpoints

| Metodo | URL | Que hace | Estados |
|---|---|---|---|
| POST | `/api/citas` | Agenda una cita | 201 / 400 / 409 |
| GET | `/api/citas/{id}` | Consulta una cita | 200 / 404 |
| GET | `/api/citas?fecha=AAAA-MM-DD` | Citas del dia | 200 / 400 |

Datos iniciales: 1 Ana Rojas (Cardiologia, 2026-12-10 09:00, PROGRAMADA), 2 Luis Vargas
(Pediatria, 2026-12-10 10:30, PROGRAMADA), 3 Marta Silva (Dermatologia, 2026-12-11 15:00, ATENDIDA).

## Postman

Importa `CitasYa.postman_collection.json`. Header en los POST: `Content-Type: application/json`.

### 1. Consultar una cita
`GET http://localhost:8080/api/citas/1` -> **200**
```json
{"id":1,"paciente":"Ana Rojas","especialidad":"Cardiologia","fechaHora":"2026-12-10T09:00:00","estado":"PROGRAMADA"}
```

### 2. Citas de un dia
`GET http://localhost:8080/api/citas?fecha=2026-12-10` -> **200** (citas 1 y 2)

### 3. Agendar
`POST http://localhost:8080/api/citas` -> **201**, header `Location: /api/citas/4`
```json
{"paciente":"Sofia Vega","especialidad":"Pediatria","fechaHora":"2026-12-12T11:00"}
```

### 4. Agendar a una hora ocupada
`POST http://localhost:8080/api/citas` con `{"paciente":"Pedro Luna","especialidad":"Cardiologia","fechaHora":"2026-12-10T09:00"}` -> **409**
```json
{"title":"Regla de negocio","status":409,"detail":"Ya hay una cita de Cardiologia a esa hora"}
```

## Que falta (se completa en la sesion)
- Reglas del repositorio para Copilot (`.github/copilot-instructions.md`).
- Cancelar una cita: `PATCH /api/citas/{id}/cancelar`.
- Un skill que revise la arquitectura hexagonal.
