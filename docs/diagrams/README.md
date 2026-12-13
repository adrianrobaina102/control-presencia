# 📐 Diagramas de Arquitectura y Diseño

> **Nota de formato:** Todos los diagramas se mantienen y versionan en formato editable **Draw.io** (`.drawio`) para que puedan inspeccionarse y actualizarse de forma continua.

---

## 🧭 Índice por Carpetas

### 1. Casos de Uso (`use-cases/`)
- **Casos de Uso (actores y permisos):** [`use-cases/use-cases.drawio`](use-cases/use-cases.drawio)

### 2. Interacción entre Servicios (`interactions/`)
- **Interacción entre Servicios (Gateway, Consul, ActiveMQ y SQLite):** [`interactions/service-interactions.drawio`](interactions/service-interactions.drawio)

### 3. Core de Fichajes, Almacenamiento, Reportes y Auth (`core-services/`)
- **Captura y Publicación (`tracking-service`):** [`core-services/tracking-service.drawio`](core-services/tracking-service.drawio)
- **Ingesta y Data Lake (`storer`):** [`core-services/storer.drawio`](core-services/storer.drawio)
- **Núcleo Analítico (`reporting-service`):** [`core-services/reporting-service.drawio`](core-services/reporting-service.drawio)
- **Autenticación (`auth-service`):** [`core-services/auth-service.drawio`](core-services/auth-service.drawio)

### 4. Servicios de Consulta (`read-services/`)
- **Empleados (`employee-service`):** [`read-services/employee-service.drawio`](read-services/employee-service.drawio)
- **Edificios y Sedes (`building-service`):** [`read-services/building-service.drawio`](read-services/building-service.drawio)
- **Regímenes Horarios (`schedule-service`):** [`read-services/schedule-service.drawio`](read-services/schedule-service.drawio)

### 5. Servicios de Administración CRUD (`admin-services/`)
- **Administración de Empleados (`employee-admin`):** [`admin-services/employee-admin.drawio`](admin-services/employee-admin.drawio)
- **Administración de Edificios (`building-admin`):** [`admin-services/building-admin.drawio`](admin-services/building-admin.drawio)
- **Administración de Horarios (`schedule-admin`):** [`admin-services/schedule-admin.drawio`](admin-services/schedule-admin.drawio)

---

## Detalles de Diseño Comunes
- **Arquitectura Hexagonal + Pure DI:** Entidades inmutables (`record` y `enum`), puertos segregados, operaciones (`Operation<I, O>`) desacopladas y dependencias inyectadas por constructor desde `Main`.
- **Clean Code, SOLID y DRY por Servicio:** Validadores compartidos (`*Validator`), segregación de interfaces de lectura (`*Finder` / `*Lister` para ISP), métodos `default` en `EndPoint` (`parseBody`, `writeResponse`), inicialización idempotente (`DatabaseSeeder`), mapeadores JDBC (`*SqlMapper`), registro en Consul separado (`ConsulRegistry`), y helpers dedicados en dominio/UI (`HttpGetHelper`, `IncidentDetector`, `MonthlySummaryBuilder`, `SwingTerminalTheme`, `TurnstileFrame`, `CardReaderFrame`).
- **Persistencia SQLite WAL:** `auth-service`, `employee-*`, `building-*` y `schedule-*` comparten sus bases `.db` con `PRAGMA journal_mode=WAL` y `PRAGMA busy_timeout=5000`, usando un `SqliteDialect` dedicado por servicio.
- **Mensajería Asíncrona:** `tracking-service` publica en `fichajes.queue` (Apache ActiveMQ) y `storer` consume con `CLIENT_ACKNOWLEDGE` persistiendo en `store/YYYY/MM/YYYYMMDD.log`.
