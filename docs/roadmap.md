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

## Plan de Ataque y Orden de Ejecución Recomendado

¿Por dónde empezamos y cómo lo afrontamos sin romper nada? Este es el orden natural óptimo:

```
┌────────────────────────────────────────────────────────────────────────┐
│ PASO 1: Terminar la Funcionalidad Central (Fase 6: reporting-service)   │
│ -> 25% de la nota de la rúbrica. Cerramos la lógica analítica.         │
│ -> Nace directamente con la arquitectura limpia y desacoplada.         │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│ PASO 2: Estandarizar Contratos REST & Desacoplamiento (Fase 7)         │
│ -> Aplicar patrón Output<T> (200, 201, 400, 404).                      │
│ -> Validación defensiva en endpoints HTTP.                             │
│ -> Adaptadores EndPoint independientes del Context de Javalin.         │
│ -> Validar compilación y tests unitarios tras cada servicio.          │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│ PASO 3: Cuentas, Autenticación y Persistencia Bidireccional (Fase 8)   │
│ -> AuthService / RegisterService desacoplado del Employee de fichaje.  │
│ -> Puertos Store/Repository para CRUD completo.                        │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│ PASO 4: Frontends & UI de Administración y Fichaje (Fase 9)            │
│ -> Terminal de fichaje para empleados.                                 │
│ -> Dashboard administrativo con reportes y visualización.              │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│ PASO 5: Despliegue con Docker y Nginx Reverse Proxy (Fase 10)          │
│ -> docker-compose unificado (ActiveMQ + microservicios + Nginx).       │
│ -> Enrutamiento único (/api/v1/...) y cabeceras X-Forwarded-*.         │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│ PASO 6: Auditoría Final contra Rúbrica y Tag v6.0.0 / Entrega          │
└────────────────────────────────────────────────────────────────────────┘
```

---

## Tabla General de Fases y Microservicios

| Orden | Fase | Módulo / Componente | Puerto | Estado | Dificultad | Responsabilidad Clave |
| :---: | :--- | :--- | :---: | :---: | :---: | :--- |
| **1** | **Fase 1** | **`tracking-service`** | `7070` | **Completado** (`v1.0.0`) | Media | Ingesta de fichajes y publicación JMS a ActiveMQ. |
| **2** | **Fase 2** | **`storer`** | `7071` | **Completado** (`v2.0.0`) | Media | Persistencia append-only particionada en disco (`events/YYYY/MM/DD`). |
| **3** | **Fase 3** | **`employee-service`** | `7072` | **Completado** (`v4.0.0`) | Baja | Gestión y consulta de empleados, contratos y horarios. |
| **4** | **Fase 4** | **`building-service`** | `7073` | **Completado** (`v4.0.0`) | Baja | Consulta de sedes físicas y organizaciones. |
| **5** | **Fase 5** | **`schedule-service`** | `7074` | **Completado** | Baja | Regímenes horarios (continuo, partido, 24/7). |
| **6** | **Fase 6** | **`reporting-service`** | `7075` | **Completado** | **Alta** | **Núcleo analítico**: Cruza eventos + contratos + horarios para balance e incidentes. |
| **7** | **Fase 7** | **Reestructuración REST & SOLID** | - | **Completado** | Media | `Output<T>`, validadores, ISP (`*Finder`/`*Lister`), SQLite WAL y unificación de paquetes. |
| **8** | **Fase 8** | **Cuentas & CRUD Admin**| `7076-7079` | **Completado** | Media | `auth-service` (`users.db`) y módulos `*-admin` (`employee`, `building`, `schedule`). |
| **9** | **Fase 9** | **Frontends & UI** | - | **Completado** | Media | SPA web unificada por roles (`frontend/index.html`) y torno Swing (`TurnstileFrame` / `CardReaderFrame`). |
| **10**| **Fase 10**| **Docker, Nginx & Consul**| `8080/8500` | **Completado** | Media | Orquestación `compose.yaml`, API Gateway Nginx, Consul y `start.ps1`. |
| **11**| **Fase 11**| **Datamart CQRS, QA & Cierre** | - | **En curso** | Media | Datamart SQLite, **SonarQube**, **GitHub Actions**, pruebas de **Aceptación**, estrés con **Locust** (BD llena) y tag `v6.0.0`. |

---

## Detalle de Tareas: Paso 1 Inmediato (`reporting-service`)

### ¿Cómo afrontar `reporting-service`?
1. [x] **Diagrama UML:** Diagrama editable versionado en `docs/diagrams/core-services/reporting-service.drawio`.
2. [x] **Setup Maven:** Configurado `backend/reporting-service/pom.xml` con Javalin, Gson, JUnit 5, AssertJ.
3. [x] **Objetos de Negocio (`architecture.model`):** `IncidentType`, `Incident`, `DailyReport`, `MonthlyReport` (con Builders).
4. [x] **Lógica de Dominio (`architecture.domain`):** Reglas puras y calculador de horas/incidencias que manejan los objetos de `model`.
5. [x] **Puertos de Salida (`architecture.ports`):** `EventReader`, `EmployeeReader`, `ScheduleReader`, `EventWriter`, `HistoricalEventReader`.
6. [x] **Casos de Uso (`architecture.operations`) con `Output`:**
   * `GenerateDailyReportOperation` $\rightarrow$ devuelve `Output<DailyReport>` (`200 OK` si procesa, `404 Not Found` si no existe el empleado/horario, `400 Bad Request` si la fecha no es válida).
   * `GenerateMonthlyReportOperation` $\rightarrow$ devuelve `Output<MonthlyReport>`.
   * `SaveTrackingEventOperation` y `SyncDatamartOperation`.
7. [x] **Adaptadores HTTP y SQLite:** `HttpEmployeeReader`, `HttpEventReader`, `HttpScheduleReader` y `SqlDatamartEventStore` (`SqliteDialect` + `DatamartSqlMapper`).
8. [x] **Adaptadores de Entrada (`adapters/in`):** `GetDailyReportEndPoint`, `GetMonthlyReportEndPoint`, `ActiveMQBrokerConnection`, `ActiveMQEventReceiver`.
9. [x] **Composition Root `Main.java`:** Pure DI en el puerto 7075.
10. [x] **Tests Unitarios:** 21 tests en `reporting-service` verificando cálculos, lectores HTTP, Datamart SQLite y replay.

---

## Alineación con Arquitectura de Sistema CQRS (Feeder $\rightarrow$ Datalake $\rightarrow$ Datamart)

Para cumplir al 100% con el patrón **CQRS** visto en clase:
```text
[Feeder (tracking-service)] ──(JMS Topic)──┬──▶ [Datalake (storer)] (store/YYYY/MM/YYYYMMDD.log)
                                           │
                                           └──▶ [Proyector (reporting-service)] ──▶ [Datamart SQLite (reporting.db)]
```

| Componente | Estado Actual | Qué falta para completarlo |
| :--- | :--- | :--- |
| **Feeder (`tracking-service`)** | Implementado | Publica eventos CSV en el Topic JMS `fichajes.topic` de ActiveMQ. |
| **Datalake (`storer`)** | Implementado | Suscripción durable (`storer-sub`) al Topic; almacén inmutable en disco (`store/YYYY/MM/YYYYMMDD.log`) + `GET /events`. |
| **Proyector & Datamart (`reporting-service`)** | Implementado | Suscripción durable (`reporting-sub`) al Topic + replay batch inicial (`SyncDatamartOperation`) + Datamart SQLite WAL (`reporting.db`). |

---

## Detalle de Tareas: Paso 2 (Reestructuración REST & Desacoplamiento)

Una vez cerrado `reporting-service`, aplicamos de forma incremental en los servicios existentes:

| Subtarea | Qué hacemos | Cómo afrontarlo |
| :--- | :--- | :--- |
| **7.1 Contrato Común `Output<T>`** | Crear `Output<T>` (`status`, `result`, `error`) y actualizar `Operation<I, O>`. | Se crea en un paquete compartido o se replica limpiamente en cada servicio para independencia total. |
| **7.2 Desacoplar Endpoints de Javalin** | En vez de inyectar `Context` en el constructor del EndPoint, el EndPoint solo define `void register(Javalin app)` o procesa un `Request` agnóstico. | Modificar `GetEmployeeEndPoint`, `GetBuildingEndPoint`, `GetScheduleEndPoint`. |
| **7.3 Validación Defensiva** | Validar rigurosamente que los IDs y parámetros no vengan vacíos ni con caracteres inválidos antes del caso de uso. | Si falla $\rightarrow$ retorna inmediatamente `400 Bad Request` con mensaje de error claro en JSON. |
| **7.4 Validación de Compilación & Tests** | Ejecutar `mvn test` tras actualizar cada microservicio. | Garantizar que no haya regresiones paso a paso. |

---

## Detalle de Tareas: Paso 3 (Cuentas, Auth & Repositorios)

| Subtarea | Qué hacemos | Cómo afrontarlo |
| :--- | :--- | :--- |
| **8.1 Desacoplar Cuenta de Empleado** | Crear el modelo `UserAccount` / `Credential` (usuario, rol, hash/token) independiente de `Employee` (datos de fichaje/contrato). | Permite cambiar el sistema de autenticación sin alterar la lógica de presencia. |
| **8.2 `AuthService` / `RegisterService`** | Casos de uso de login/registro (`LoginOperation`, `RegisterOperation`). | Se definen puertos de entrada y adaptadores HTTP correspondientes. |
| **8.3 Puertos `Store` / `Repository`** | Ampliar los readers de solo lectura a interfaces `Repository` con métodos `save`, `findById`, `findAll`. | Permite crear y modificar empleados/sedes por API (`POST`, `PUT`, `DELETE`). |

---

## Detalle de Tareas: Fase 11 (Datamart CQRS, SonarQube, Aceptación, Estrés, CI/CD y Cierre)

| Bloque | Tareas Pendientes | Objetivo |
| :--- | :--- | :--- |
| **11.1 Datamart CQRS (`reporting-service`)** | - [x] Publicar eventos de fichaje en **Topic** de ActiveMQ (`fichajes.topic`).<br>- [x] Implementar Proyector en streaming (`receive(timeout)`, sin hilos manuales) + replay batch desde `storer` (`SyncDatamartOperation`).<br>- [x] Persistir vistas de lectura en SQLite `reporting.db` (`SqlDatamartEventStore`) y consultar reportes desde el Datamart. | Cerrar el patrón **Feeder -> Broker -> Datalake / Datamart** sin recalcular en memoria en cada consulta. |
| **11.2 Calidad Estática con SonarQube** | - [x] Levantar / conectar **SonarCloud** (`adrianrobaina102_control-presencia`) y JaCoCo en CI.<br>- [x] **Estudiar los resultados de SonarCloud / SonarQube** y documentarlos en [quality-report.md](quality-report.md).<br>- [x] Corregir hallazgos (`java:S5301` con `setTrustedPackages` y cierre JDBC `try-with-resources`). | Verificar cumplimiento de calidad, duplicación (DRY) y mantenibilidad. |
| **11.3 Pruebas de Aceptación (E2E)** | - [x] Batería automatizada de aceptación en [AcceptanceTests.java](../acceptance-tests/AcceptanceTests.java) (auth -> CRUD catálogos -> fichaje -> Datalake -> Datamart/Reportes).<br>- [x] Verificados los **3 regímenes horarios** (`CONTINUOUS`, `SPLIT`, `ROTATING`), cálculo de reporte diario/mensual y flujo CQRS completo (5/5 PASS). | Garantizar que el sistema completo cumple cada requisito funcional de la rúbrica de extremo a extremo. |
| **11.4 Carga y Estrés con BD Llena (Locust)** | - [x] Crear `load-tests/locustfile.py` y ejecutar pruebas base/estrés (20, 400 con 0% fallos, y 2,000 usuarios).<br>- [x] Crear `load-tests/MassiveSeeder.java` (500 empleados, 20 edificios, 30,000 eventos en `reporting.db` y `store/`).<br>- [x] Re-ejecutar Locust con **BD llena** (400 y 2,000 usuarios con **0.00% fallos**) y documentar resultados en [load-testing.md](load-testing.md). | Validar estabilidad con volumen real de datos y documentar hasta dónde aguanta el sistema. |
| **11.5 CI/CD con GitHub Actions** | - [x] Crear workflow `.github/workflows/ci-and-release.yml` ejecutado en `push` y `pull_request` (`develop`, `master`).<br>- [x] Compilar todos los módulos Maven y ejecutar `mvn test -Pcoverage` (Java 25 + JaCoCo + ActiveMQ service).<br>- [x] Integrar paso de escaneo **SonarCloud** (pendiente `SONAR_TOKEN` en GitHub Secrets) y empaquetado/release en tags `v*`. | Automatizar la verificación continua de compilación, cobertura y tests en cada cambio del repositorio. |
| **11.6 Cierre GitFlow y Entrega** | - [ ] *(Opcional)* Auditoría de sesiones en `auth-service` (`LOGIN` / `LOGOUT` en tabla `session_logs` + `POST /logout`, separado de `fichajes.topic`).<br>- [x] Actualizar diagramas `.drawio` afectados (CQRS / Datamart).<br>- [ ] Merge final de `develop` a `master` y creación del tag `v6.0.0` (Release). | Entrega final lista y verificada. |
