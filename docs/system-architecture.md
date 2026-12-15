# Arquitectura del Sistema — Control de Presencia (ULPGC)

Este documento describe la **Arquitectura de Sistema** (nivel macro: cómo se organizan, comunican y persisten los datos entre todos los servicios distribuidos), diferenciándola de la **Arquitectura de Aplicación** (nivel micro: Arquitectura Hexagonal + Pure DI dentro de cada servicio).

---

## 1. Visión Global: Event-Driven + CQRS

El sistema combina una arquitectura **Orientada a Eventos (Event-Driven)** con el patrón **CQRS (Command Query Responsibility Segregation)** y **Microservicios REST** detrás de un API Gateway:

```text
  [ Frontend Web / Terminal Swing ]
                 │
                 ▼ HTTP (:8080/api/v1/*)
  ┌─────────────────────────────┐
  │ Nginx Gateway (:8080)       │ ◀── Consul (:8500 Service Discovery)
  └──────────────┬──────────────┘
                 │
       ┌─────────┴────────────────────────────────────┐
       ▼                                              ▼
  [ Lado Command (Eventos) ]                     [ Lado Query / Analítico ]
  tracking-service (:7070)                       reporting-service (:7075)
       │ JMS (fichajes.queue)                         │ HTTP Async (bajo demanda)
       ▼                                              ├──▶ storer (:7071)
  Apache ActiveMQ (:61616)                            ├──▶ employee-service (:7072)
       │ CLIENT_ACKNOWLEDGE                           └──▶ schedule-service (:7074)
       ▼
  storer (:7071) ──▶ store/YYYY/MM/YYYYMMDD.log
```

---

## 2. Rol de Cada Componente en la Arquitectura de Sistema

| Rol en el Sistema | Módulo Real | Puerto | Estado | Responsabilidad Principal |
| :--- | :--- | :---: | :---: | :--- |
| **Feeder** | `tracking-service` | `7070` | Implementado | Puerta de entrada de fichajes (Swing o HTTP). Valida credenciales si usa Swing, serializa (`ts;employeeId;place;type`) y publica en ActiveMQ. |
| **Message Broker** | Apache ActiveMQ | `61616` | Integrado | Cola JMS (`fichajes.queue`) que desacopla el Feeder del Datalake y garantiza entrega persistente ante caídas. |
| **Datalake** | `storer` | `7071` | Implementado | Almacén histórico inmutable (*append-only*) particionado por fecha en disco. Confirma mensajes JMS solo tras escribir (`CLIENT_ACKNOWLEDGE`). |
| **Servicio Analítico (Proyección bajo demanda)** | `reporting-service` | `7075` | Implementado | Calcula al vuelo informes diarios y mensuales (`/reports/daily`, `/reports/monthly`) cruzando eventos de `storer`, empleados y horarios. *(Un Datamart persistente precalculado quedaría como posible extensión futura).* |
| **Servicios Maestros (Lectura)** | `employee-service`, `building-service`, `schedule-service` | `7072`, `7073`, `7074` | Implementado | Microservicios REST autónomos de consulta sobre SQLite WAL (`employees.db`, `buildings.db`, `schedules.db`). |
| **Servicios de Administración (Escritura CRUD)** | `employee-admin`, `building-admin`, `schedule-admin` | `7076`, `7077`, `7079` | Implementado | Microservicios de escritura (`POST`/`PUT`/`DELETE`) con inicialización idempotente (`DatabaseSeeder`). |
| **Autenticación** | `auth-service` | `7078` | Implementado | Login y registro de usuarios con SHA-256 sobre SQLite WAL (`users.db`). |
| **API Gateway & Service Discovery** | Nginx + Consul | `8080`, `8500` | Implementado | Punto de entrada único (`/api/v1/*`) para los frontends y descubrimiento dinámico de servicios. |

---

## 3. Separación de Responsabilidades

* **Flujo Event-Driven / CQRS de Fichajes:**
  - **Command:** `tracking-service` -> `ActiveMQ` -> `storer` (escritura asíncrona 1 a 1 e inmutable en disco).
  - **Query:** `reporting-service` consulta el histórico de `storer` bajo demanda junto con `employee-service` y `schedule-service`, sin acoplarse a la cola JMS.
* **Separación Lectura / Escritura en Catálogos:**
  - `employee`, `building` y `schedule` separan sus endpoints de consulta (`*-service`) de los de administración CRUD (`*-admin`) compartiendo su base SQLite en modo WAL.
