# Roadmap y Estrategia de Ejecución — Control de Presencia (v6.0.0)

Este documento detalla el estado actual, el orden de ataque paso a paso y la guía estratégica para abordar la implementación y reestructuración del sistema **Control de Presencia (ULPGC - IS2)**.

---

## Resumen Ejecutivo del Estado

```
[███████████████████████████████████░] 98% Completado (Fases 1 a 10 y bloques 11.1–11.5 cerrados)
```

- **Fases Completadas (10/11 + QA/CQRS):** `tracking-service`, `storer`, `employee-*`, `building-*`, `schedule-*`, `reporting-service` (con Datamart CQRS), `auth-service`, SQLite WAL + SOLID/DRY, Frontends, Docker/Nginx/Consul, GitHub Actions, SonarQube A/A/A, Aceptación E2E y Locust con BD llena.
- **Cierre Final (Bloque 11.6):** Revisión final y merge/tag de entrega (`v6.0.0`).

---

## Plan de Ejecución Seguido (Fases 6 a 11)

Secuencia incremental aplicada desde la implementación analítica hasta el cierre final:

```text
┌────────────────────────────────────────────────────────────────────────┐
│ PASO 1 [COMPLETADO]: Funcionalidad Central (Fase 6: reporting-service) │
│ -> 25% de la nota de la rúbrica. Lógica analítica cerrada.             │
│ -> Nacido directamente con arquitectura limpia y desacoplada.          │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│ PASO 2 [COMPLETADO]: Contratos REST & Desacoplamiento (Fase 7)         │
│ -> Patrón Output<T> (200, 201, 400, 404).                              │
│ -> Validación defensiva en endpoints HTTP y SQLite WAL.                │
│ -> Adaptadores EndPoint desacoplados con métodos default compartidos.  │
│ -> Compilación y tests unitarios validados tras cada servicio.         │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│ PASO 3 [COMPLETADO]: Cuentas, Auth y Administración CRUD (Fase 8)      │
│ -> auth-service desacoplado del Employee de fichaje (users.db).        │
│ -> Servicios *-admin con puertos *Reader/*Writer para CRUD completo.   │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│ PASO 4 [COMPLETADO]: Frontends & UI de Administración y Fichaje (F9)   │
│ -> SPA web unificada por roles (frontend/index.html).                  │
│ -> Simulador Swing de torno físico y lector NFC en tracking-service.   │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│ PASO 5 [COMPLETADO]: Docker, Consul, Nginx y Arranque (Fase 10)        │
│ -> compose.yaml unificado (ActiveMQ + Consul + Nginx) y start.ps1.     │
│ -> Enrutamiento único (/api/v1/...) y Service Discovery dinámico.      │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│ PASO 6 [EN CURSO]: Auditoría Final contra Rúbrica y Tag v6.0.0         │
└────────────────────────────────────────────────────────────────────────┘
```

---

## Tabla General de Fases y Microservicios

| Orden | Fase | Módulo / Componente | Puerto | Estado | Dificultad | Responsabilidad Clave |
| :---: | :--- | :--- | :---: | :---: | :---: | :--- |
| **1** | **Fase 1** | **`tracking-service`** | `7070` | **Completado** (`v1.0.0`) | Media | Ingesta de fichajes y publicación JMS a ActiveMQ. |
| **2** | **Fase 2** | **`storer`** | `7071` | **Completado** (`v2.0.0`) | Media | Persistencia append-only particionada en disco (`store/YYYY/MM/YYYYMMDD.jsonl`). |
| **3** | **Fase 3** | **`employee-service`** | `7072` | **Completado** (`v4.0.0`) | Baja | Gestión y consulta de empleados, contratos y horarios. |
| **4** | **Fase 4** | **`building-service`** | `7073` | **Completado** (`v4.0.0`) | Baja | Consulta de sedes físicas y organizaciones. |
| **5** | **Fase 5** | **`schedule-service`** | `7074` | **Completado** | Baja | Regímenes horarios (continuo, partido, 24/7). |
| **6** | **Fase 6** | **`reporting-service`** | `7075` | **Completado** | **Alta** | **Núcleo analítico**: Cruza eventos + contratos + horarios para balance e incidentes. |
| **7** | **Fase 7** | **Reestructuración REST & SOLID** | - | **Completado** | Media | `Output<T>`, validadores, ISP (`*Finder`/`*Lister`), SQLite WAL y unificación de paquetes. |
| **8** | **Fase 8** | **Cuentas & CRUD Admin** | `7076-7079` | **Completado** | Media | `auth-service` (`users.db`) y módulos `*-admin` (`employee`, `building`, `schedule`). |
| **9** | **Fase 9** | **Frontends & UI** | - | **Completado** | Media | SPA web unificada por roles (`frontend/index.html`) y torno Swing (`TurnstileFrame` / `CardReaderFrame`). |
| **10**| **Fase 10**| **Docker, Nginx & Consul**| `8080/8500` | **Completado** | Media | Orquestación `compose.yaml`, API Gateway Nginx, Consul y `start.ps1`. |
| **11**| **Fase 11**| **Datamart CQRS, QA & Cierre** | - | **En curso** | Media | Datamart SQLite, **SonarQube**, **GitHub Actions**, pruebas de **Aceptación**, estrés con **Locust** (BD llena) y tag `v6.0.0`. |

---

## Detalle Completado: Paso 1 (`reporting-service`)

### Implementación realizada en `reporting-service`
1. [x] **Diagrama UML:** Diagramas divididos en Core e Infraestructura (`reporting-service-core.jpg`, `reporting-service-infra.jpg`).
2. [x] **Setup Maven:** Configurado `backend/reporting-service/pom.xml` con Javalin, Gson, JUnit Jupiter, AssertJ y SQLite JDBC.
3. [x] **Objetos de Negocio (`architecture.model`):** `IncidentType`, `Incident`, `DailyReport`, `MonthlyReport`, `ScheduleInfo`, `ShiftType`, `TimeInterval`.
4. [x] **Lógica de Dominio (`architecture.domain`):** Reglas puras y calculador de horas/incidencias (`DailyReportCalculator`, `IncidentDetector`, `MonthlySummaryBuilder`) incluyendo turnos continuos, partidos, rotativos y nocturnos.
5. [x] **Puertos de Salida (`architecture.ports`):** `EventReader`, `EmployeeReader`, `ScheduleReader`, `EventWriter`, `HistoricalEventReader`.
6. [x] **Casos de Uso (`architecture.operations`) con `Output`:**
   * `GenerateDailyReportOperation` -> devuelve `Output<DailyReport>` (`200 OK` si procesa, `404 Not Found` si no existe el empleado/horario, `400 Bad Request` si la fecha no es válida).
   * `GenerateMonthlyReportOperation` -> devuelve `Output<MonthlyReport>`.
   * `SaveTrackingEventOperation` y `SyncDatamartOperation`.
7. [x] **Adaptadores HTTP y SQLite:** `HttpEmployeeReader`, `HttpEventReader`, `HttpScheduleReader` y `SqlDatamartEventStore` (`SqliteDialect` + `DatamartSqlMapper`).
8. [x] **Adaptadores de Entrada (`adapters/in`):** `GetDailyReportEndPoint`, `GetMonthlyReportEndPoint`, `ActiveMQBrokerConnection`, `ActiveMQEventReceiver`.
9. [x] **Composition Root `Main.java`:** Pure DI en el puerto 7075.
10. [x] **Tests Unitarios:** 24 tests en `reporting-service` verificando cálculos (incluidos turnos `ROTATING`, `SPLIT` y nocturnos), lectores HTTP, Datamart SQLite y replay.

---

## Alineación con Arquitectura de Sistema CQRS (Feeder -> Datalake -> Datamart)

Para cumplir al 100% con el patrón **CQRS** visto en clase:
```text
[Feeder (tracking-service)] ──(JMS Topic)──┬──▶ [Datalake (storer)] (store/YYYY/MM/YYYYMMDD.jsonl)
                                           │
                                           └──▶ [Proyector (reporting-service)] ──▶ [Datamart SQLite (reporting.db)]
```

| Componente | Estado Actual | Implementación Verificada |
| :--- | :--- | :--- |
| **Feeder (`tracking-service`)** | Implementado | Publica eventos CSV en el Topic JMS `fichajes.topic` de ActiveMQ. |
| **Datalake (`storer`)** | Implementado | Suscripción durable (`storer-sub`) al Topic; almacén inmutable en disco (`store/YYYY/MM/YYYYMMDD.jsonl`) + `GET /events`. |
| **Proyector & Datamart (`reporting-service`)** | Implementado | Suscripción durable (`reporting-sub`) al Topic + replay batch inicial (`SyncDatamartOperation`) + Datamart SQLite WAL (`reporting.db`). |

---

## Detalle Completado: Paso 2 (Reestructuración REST & Desacoplamiento)

Aplicado de forma incremental en todos los servicios:

| Subtarea | Estado | Resultado Implementado |
| :--- | :---: | :--- |
| **7.1 Contrato Común `Output<T>`** | Completado | Definido `Output<T>` (`status`, `result`, `error`) y `Operation<I, O>` en cada microservicio independiente. |
| **7.2 Desacoplar Endpoints de Javalin** | Completado | Endpoints desacoplados con `register(Javalin app)` / `execute(Javalin app)` y métodos `default` compartidos (`parseBody`, `writeResponse`). |
| **7.3 Validación Defensiva** | Completado | Validadores dedicados (`*Validator`) que retornan `400 Bad Request` en JSON antes de ejecutar persistencia si faltan campos o son inválidos. |
| **7.4 Validación de Compilación & Tests** | Completado | Suite Maven ejecutada con éxito en los 12 módulos tras cada servicio. |

---

## Detalle Completado: Paso 3 (Cuentas, Auth & CRUD Admin)

| Subtarea | Estado | Resultado Implementado |
| :--- | :---: | :--- |
| **8.1 Desacoplar Cuenta de Empleado** | Completado | Modelo `User` / `Credentials` con hash SHA-256 en `auth-service` (`users.db`), independiente de `Employee` (`employees.db`). |
| **8.2 Autenticación y Registro** | Completado | `LoginOperation` y `RegisterUserOperation` expuestos en `auth-service` (`:7078`), verificando contrato activo en `employee-service`. |
| **8.3 Puertos `*Reader` / `*Writer` (CRUD)** | Completado | Separación de microservicios de lectura (`*-service`) y administración CRUD (`employee-admin`, `building-admin`, `schedule-admin`) sobre SQLite WAL. |

---

## Detalle de Tareas: Fase 11 (Datamart CQRS, SonarQube, Aceptación, Estrés, CI/CD y Cierre)

| Bloque | Tareas | Objetivo |
| :--- | :--- | :--- |
| **11.1 Datamart CQRS (`reporting-service`)** | - [x] Publicar eventos de fichaje en **Topic** de ActiveMQ (`fichajes.topic`).<br>- [x] Implementar Proyector en streaming (`receive(timeout)`, sin hilos manuales) + replay batch desde `storer` (`SyncDatamartOperation`).<br>- [x] Persistir vistas de lectura en SQLite `reporting.db` (`SqlDatamartEventStore`) y consultar reportes desde el Datamart. | Cerrar el patrón **Feeder -> Broker -> Datalake / Datamart** sin recalcular en memoria en cada consulta. |
| **11.2 Calidad Estática con SonarQube** | - [x] Levantar / conectar **SonarCloud** (`adrianrobaina102_control-presencia`) y JaCoCo en CI.<br>- [x] **Estudiar los resultados de SonarCloud / SonarQube** y documentarlos en [quality-report.md](quality-report.md).<br>- [x] Corregir hallazgos (`java:S5301` con `setTrustedPackages` y cierre JDBC `try-with-resources`). | Verificar cumplimiento de calidad, duplicación (DRY) y mantenibilidad. |
| **11.3 Pruebas de Aceptación (E2E)** | - [x] Batería automatizada de aceptación en [AcceptanceTests.java](../acceptance-tests/AcceptanceTests.java) (auth -> CRUD catálogos -> fichaje -> Datalake -> Datamart/Reportes).<br>- [x] Verificados los **3 regímenes horarios** (`CONTINUOUS`, `SPLIT`, `ROTATING`), cálculo de reporte diario/mensual y flujo CQRS completo (5/5 PASS). | Garantizar que el sistema completo cumple cada requisito funcional de la rúbrica de extremo a extremo. |
| **11.4 Carga y Estrés con BD Llena (Locust)** | - [x] Crear `load-tests/locustfile.py` y ejecutar pruebas base/estrés (20, 400 con 0% fallos, y 2,000 usuarios).<br>- [x] Crear `load-tests/MassiveSeeder.java` (500 empleados, 20 edificios, 30,000 eventos en `reporting.db` y `store/`).<br>- [x] Re-ejecutar Locust con **BD llena** (400 y 2,000 usuarios con **0.00% fallos**) y documentar resultados en [load-testing.md](load-testing.md). | Validar estabilidad con volumen real de datos y documentar hasta dónde aguanta el sistema. |
| **11.5 CI/CD con GitHub Actions** | - [x] Crear workflow `.github/workflows/ci-and-release.yml` ejecutado en `push` y `pull_request` (`develop`, `master`).<br>- [x] Compilar todos los módulos Maven y ejecutar `mvn test -Pcoverage` (Java 25 + JaCoCo + ActiveMQ service).<br>- [x] Integrar paso de escaneo **SonarCloud** (`SONAR_TOKEN` configurado en GitHub Secrets) y empaquetado/release automático en tags `v*` (próximo: `v6.0.0`). | Automatizar la verificación continua de compilación, cobertura y tests en cada cambio del repositorio. |
| **11.6 Cierre GitFlow y Entrega** | - [ ] *(Opcional)* Auditoría de sesiones en `auth-service` (`LOGIN` / `LOGOUT` en tabla `session_logs` + `POST /logout`, separado de `fichajes.topic`).<br>- [x] Actualizar y exportar todos los diagramas UML (`.jpg`) sin solapamientos ni cortes.<br>- [ ] Merge final de `develop` a `master` y creación del tag `v6.0.0` (Release). | Entrega final lista y verificada. |
