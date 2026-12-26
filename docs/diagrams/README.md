# Diagramas de Arquitectura y Diseño

> **Nota de formato:** Todos los diagramas se mantienen en formato editable **Draw.io** (`.drawio`) junto a su exportación en **JPG** (`.jpg`) para visualización directa en GitHub.

---

## Índice por Carpetas

### 1. Casos de Uso (`use-cases/`)
- **Casos de Uso (actores y permisos):** [`use-cases.drawio`](use-cases/use-cases.drawio) | [`use-cases.jpg`](use-cases/use-cases.jpg)

### 2. Interacción entre Servicios (`interactions/`)
- **Interacción entre Servicios (Gateway, Consul, ActiveMQ Topic, Datalake y Datamart):** [`service-interactions.drawio`](interactions/service-interactions.drawio) | [`service-interactions.jpg`](interactions/service-interactions.jpg)

### 3. Core de Fichajes, Almacenamiento, Reportes y Auth (`core-services/`)
- **Captura y Publicación (`tracking-service`):** [`tracking-service.drawio`](core-services/tracking-service.drawio) | [`tracking-service.jpg`](core-services/tracking-service.jpg)
- **Ingesta y Data Lake (`storer`):** [`storer.drawio`](core-services/storer.drawio) | [`storer.jpg`](core-services/storer.jpg)
- **Núcleo Analítico y Datamart (`reporting-service`):** [`reporting-service.drawio`](core-services/reporting-service.drawio) | [`reporting-service.jpg`](core-services/reporting-service.jpg)
- **Autenticación (`auth-service`):** [`auth-service.drawio`](core-services/auth-service.drawio) | [`auth-service.jpg`](core-services/auth-service.jpg)

### 4. Servicios de Consulta (`read-services/`)
- **Empleados (`employee-service`):** [`employee-service.drawio`](read-services/employee-service.drawio) | [`employee-service.jpg`](read-services/employee-service.jpg)
- **Edificios y Sedes (`building-service`):** [`building-service.drawio`](read-services/building-service.drawio) | [`building-service.jpg`](read-services/building-service.jpg)
- **Regímenes Horarios (`schedule-service`):** [`schedule-service.drawio`](read-services/schedule-service.drawio) | [`schedule-service.jpg`](read-services/schedule-service.jpg)

### 5. Servicios de Administración CRUD (`admin-services/`)
- **Administración de Empleados (`employee-admin`):** [`employee-admin.drawio`](admin-services/employee-admin.drawio) | [`employee-admin.jpg`](admin-services/employee-admin.jpg)
- **Administración de Edificios (`building-admin`):** [`building-admin.drawio`](admin-services/building-admin.drawio) | [`building-admin.jpg`](admin-services/building-admin.jpg)
- **Administración de Horarios (`schedule-admin`):** [`schedule-admin.drawio`](admin-services/schedule-admin.drawio) | [`schedule-admin.jpg`](admin-services/schedule-admin.jpg)

---

## Detalles de Diseño Comunes
- **Arquitectura Hexagonal + Pure DI:** Entidades inmutables (`record` y `enum`), puertos segregados, operaciones (`Operation<I, O>`) desacopladas y dependencias inyectadas por constructor desde `Main`.
- **Clean Code, SOLID y DRY por Servicio:** Validadores compartidos (`*Validator`), segregación de interfaces de lectura (`*Finder` / `*Lister` para ISP), métodos `default` en `EndPoint` (`parseBody`, `writeResponse`), inicialización idempotente (`DatabaseSeeder`), mapeadores JDBC (`*SqlMapper`), registro en Consul separado (`ConsulRegistry`) y helpers dedicados en dominio/UI (`HttpGetHelper`, `IncidentDetector`, `MonthlySummaryBuilder`, `SwingTerminalTheme`, `TurnstileFrame`, `CardReaderFrame`).
- **Persistencia SQLite WAL:** `auth-service`, `employee-*`, `building-*`, `schedule-*` y `reporting-service` (`reporting.db`) utilizan SQLite con `PRAGMA journal_mode=WAL`, `PRAGMA busy_timeout=5000` y un `SqliteDialect` dedicado por servicio.
- **Mensajería Asíncrona (CQRS):** `tracking-service` publica en el Topic `fichajes.topic` (Apache ActiveMQ) con suscripciones durables para `storer` (Datalake `store/YYYY/MM/YYYYMMDD.jsonl`) y `reporting-service` (Datamart SQLite `reporting.db`), ambos con `CLIENT_ACKNOWLEDGE`.
