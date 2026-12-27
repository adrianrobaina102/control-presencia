# Diagramas de Arquitectura y Diseño

> **Nota de formato:** Todos los diagramas de arquitectura y UML se publican en formato **JPG** (`.jpg`) para su visualización directa en GitHub. Los servicios más extensos (`tracking-service` y `reporting-service`) se dividen en **Core** (modelo, dominio, operaciones y puertos) e **Infraestructura** (adaptadores y endpoints) para garantizar una lectura limpia.

---

## Índice por Carpetas

### 1. Casos de Uso (`use-cases/`)
- **Casos de Uso (actores y permisos):** [`use-cases.jpg`](use-cases/use-cases.jpg)

### 2. Interacción entre Servicios (`interactions/`)
- **Interacción entre Servicios (Gateway, Consul, ActiveMQ Topic, Datalake y Datamart):** [`service-interactions.jpg`](interactions/service-interactions.jpg)

### 3. Core de Fichajes, Almacenamiento, Reportes y Auth (`core-services/`)
- **Captura y Publicación (`tracking-service`) — Core:** [`tracking-service-core.jpg`](core-services/tracking-service-core.jpg)
- **Captura y Publicación (`tracking-service`) — Infraestructura:** [`tracking-service-infra.jpg`](core-services/tracking-service-infra.jpg)
- **Ingesta y Data Lake (`storer`):** [`storer.jpg`](core-services/storer.jpg)
- **Núcleo Analítico y Datamart (`reporting-service`) — Core:** [`reporting-service-core.jpg`](core-services/reporting-service-core.jpg)
- **Núcleo Analítico y Datamart (`reporting-service`) — Infraestructura:** [`reporting-service-infra.jpg`](core-services/reporting-service-infra.jpg)
- **Autenticación (`auth-service`):** [`auth-service.jpg`](core-services/auth-service.jpg)

### 4. Servicios de Consulta (`read-services/`)
- **Empleados (`employee-service`):** [`employee-service.jpg`](read-services/employee-service.jpg)
- **Edificios y Sedes (`building-service`):** [`building-service.jpg`](read-services/building-service.jpg)
- **Regímenes Horarios (`schedule-service`):** [`schedule-service.jpg`](read-services/schedule-service.jpg)

### 5. Servicios de Administración CRUD (`admin-services/`)
- **Administración de Empleados (`employee-admin`):** [`employee-admin.jpg`](admin-services/employee-admin.jpg)
- **Administración de Edificios (`building-admin`):** [`building-admin.jpg`](admin-services/building-admin.jpg)
- **Administración de Horarios (`schedule-admin`):** [`schedule-admin.jpg`](admin-services/schedule-admin.jpg)

---

## Detalles de Diseño Comunes
- **Arquitectura Hexagonal + Pure DI:** Entidades inmutables (`record` y `enum`), puertos segregados, operaciones (`Operation<I, O>`) desacopladas y dependencias inyectadas por constructor desde `Main`.
- **Clean Code, SOLID y DRY por Servicio:** Validadores compartidos (`*Validator`), segregación de interfaces de lectura (`*Finder` / `*Lister` para ISP), métodos `default` en `EndPoint` (`parseBody`, `writeResponse`), inicialización idempotente (`DatabaseSeeder`), mapeadores JDBC (`*SqlMapper`), registro en Consul separado (`ConsulRegistry`) y helpers dedicados en dominio/UI (`HttpGetHelper`, `IncidentDetector`, `MonthlySummaryBuilder`, `SwingTerminalTheme`, `TurnstileFrame`, `CardReaderFrame`).
- **Persistencia SQLite WAL:** `auth-service`, `employee-*`, `building-*`, `schedule-*` y `reporting-service` (`reporting.db`) utilizan SQLite con `PRAGMA journal_mode=WAL`, `PRAGMA busy_timeout=5000` y un `SqliteDialect` dedicado por servicio.
- **Mensajería Asíncrona (CQRS):** `tracking-service` publica en el Topic `fichajes.topic` (Apache ActiveMQ) con suscripciones durables para `storer` (Datalake `store/YYYY/MM/YYYYMMDD.jsonl`) y `reporting-service` (Datamart SQLite `reporting.db`), ambos con `CLIENT_ACKNOWLEDGE`.
