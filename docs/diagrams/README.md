# Diagramas de Arquitectura y Diseño

> **Nota de formato:** Todos los diagramas de arquitectura y UML se publican en formato **JPG** (`.jpg`) para su visualización directa en GitHub. Los servicios más extensos (`tracking-service` y `reporting-service`) se dividen en **Core** (modelo, dominio, operaciones y puertos) e **Infraestructura** (adaptadores y endpoints) para garantizar una lectura limpia.

---

## Vistas Principales por Bloque

### 1. Visión Global e Interacción entre Servicios (CQRS + Gateway)
Muestra la comunicación de extremo a extremo: los clientes entran por **Nginx (`:8080`)** con descubrimiento en **Consul (`:8500`)**; los fichajes de `tracking-service` viajan por el Topic **`fichajes.topic`** de ActiveMQ hacia el Data Lake (`storer`, JSON Lines) y el Datamart (`reporting-service`, `reporting.db`).

![Interacción entre Servicios](interactions/service-interactions.jpg)

- **También en este bloque:** [Casos de Uso (`use-cases.jpg`)](use-cases/use-cases.jpg) | [Interacción entre Servicios (`service-interactions.jpg`)](interactions/service-interactions.jpg)

### 2. Bloque Core y Motor Analítico (`core-services/`)
Representa el núcleo de `reporting-service`, responsable de calcular horas efectivas e incidencias sobre los 3 regímenes horarios (`CONTINUOUS`, `SPLIT`, `ROTATING`) leyendo del Datamart CQRS.

![Núcleo Analítico reporting-service](core-services/reporting-service-core.jpg)

- **Resto del bloque Core:**
  - **Captura y Publicación (`tracking-service`) — Core:** [`tracking-service-core.jpg`](core-services/tracking-service-core.jpg)
  - **Captura y Publicación (`tracking-service`) — Infraestructura:** [`tracking-service-infra.jpg`](core-services/tracking-service-infra.jpg)
  - **Ingesta y Data Lake (`storer`):** [`storer.jpg`](core-services/storer.jpg)
  - **Núcleo Analítico (`reporting-service`) — Core:** [`reporting-service-core.jpg`](core-services/reporting-service-core.jpg)
  - **Núcleo Analítico (`reporting-service`) — Infraestructura:** [`reporting-service-infra.jpg`](core-services/reporting-service-infra.jpg)
  - **Autenticación (`auth-service`):** [`auth-service.jpg`](core-services/auth-service.jpg)

### 3. Bloque de Catálogos y Administración CRUD (`read-services/` y `admin-services/`)
Ilustra el patrón hexagonal estándar replicado en los 6 servicios maestros (`employee`, `building` y `schedule`): modelos `record`/`enum`, contrato `Operation<I, O>` con `Output<T>`, puertos segregados (`*Reader` / `*Writer`), SQLite WAL y `EndPoint` desacoplados.

![Administración de Empleados employee-admin](admin-services/employee-admin.jpg)

- **Servicios de Consulta (`read-services/`):**
  - **Empleados (`employee-service`):** [`employee-service.jpg`](read-services/employee-service.jpg)
  - **Edificios y Sedes (`building-service`):** [`building-service.jpg`](read-services/building-service.jpg)
  - **Regímenes Horarios (`schedule-service`):** [`schedule-service.jpg`](read-services/schedule-service.jpg)
- **Servicios de Administración CRUD (`admin-services/`):**
  - **Administración de Empleados (`employee-admin`):** [`employee-admin.jpg`](admin-services/employee-admin.jpg)
  - **Administración de Edificios (`building-admin`):** [`building-admin.jpg`](admin-services/building-admin.jpg)
  - **Administración de Horarios (`schedule-admin`):** [`schedule-admin.jpg`](admin-services/schedule-admin.jpg)

---

## Detalles de Diseño Comunes
- **Arquitectura Hexagonal + Pure DI:** Entidades inmutables (`record` y `enum`), puertos segregados, operaciones (`Operation<I, O>`) desacopladas y dependencias inyectadas por constructor desde `Main`.
- **Clean Code, SOLID y DRY por Servicio:** Validadores compartidos (`*Validator`), segregación de interfaces de lectura (`*Finder` / `*Lister` para ISP), métodos `default` en `EndPoint` (`parseBody`, `writeResponse`), inicialización idempotente (`DatabaseSeeder`), mapeadores JDBC (`*SqlMapper`), registro en Consul separado (`ConsulRegistry`) y helpers dedicados en dominio/UI (`HttpGetHelper`, `IncidentDetector`, `MonthlySummaryBuilder`, `SwingTerminalTheme`, `TurnstileFrame`, `CardReaderFrame`).
- **Persistencia SQLite WAL:** `auth-service`, `employee-*`, `building-*`, `schedule-*` y `reporting-service` (`reporting.db`) utilizan SQLite con `PRAGMA journal_mode=WAL`, `PRAGMA busy_timeout=5000` y un `SqliteDialect` dedicado por servicio.
- **Mensajería Asíncrona (CQRS):** `tracking-service` publica en el Topic `fichajes.topic` (Apache ActiveMQ) con suscripciones durables para `storer` (Datalake `store/YYYY/MM/YYYYMMDD.jsonl`) y `reporting-service` (Datamart SQLite `reporting.db`), ambos con `CLIENT_ACKNOWLEDGE`.
