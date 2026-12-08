# 📐 Diagramas de Arquitectura y Diseño

> **Nota de formato:** Todos los diagramas se mantienen y versionan en formato editable **Draw.io** (`.drawio`) para que puedan inspeccionarse y actualizarse de forma continua.

---

## 🧭 Índice por Categorías

### 1. Vista Global (Casos de Uso e Interacciones)
- **Casos de Uso (actores y permisos):** [`use-cases.drawio`](use-cases.drawio)
- **Interacción entre Servicios (Gateway, Consul, ActiveMQ y SQLite):** [`service-interactions.drawio`](service-interactions.drawio)

### 2. Core de Fichajes, Almacenamiento y Reportes
- **Captura y Publicación (`tracking-service`):** [`tracking-service.drawio`](tracking-service.drawio)
- **Ingesta y Data Lake (`storer`):** [`storer.drawio`](storer.drawio)
- **Núcleo Analítico (`reporting-service`):** [`reporting-service.drawio`](reporting-service.drawio)
- **Autenticación (`auth-service`):** [`auth-service.drawio`](auth-service.drawio)

### 3. Servicios de Consulta (Lectura)
- **Empleados (`employee-service`):** [`employee-service.drawio`](employee-service.drawio)
- **Edificios y Sedes (`building-service`):** [`building-service.drawio`](building-service.drawio)
- **Regímenes Horarios (`schedule-service`):** [`schedule-service.drawio`](schedule-service.drawio)

### 4. Servicios de Administración (Escritura CRUD)
- **Administración de Empleados (`employee-admin`):** [`employee-admin.drawio`](employee-admin.drawio)
- **Administración de Edificios (`building-admin`):** [`building-admin.drawio`](building-admin.drawio)
- **Administración de Horarios (`schedule-admin`):** [`schedule-admin.drawio`](schedule-admin.drawio)

---

## Detalles de Diseño Comunes
- **Arquitectura Hexagonal + Pure DI:** Entidades inmutables (`record` y `enum`), puertos segregados, operaciones (`Operation<I, O>`) desacopladas y dependencias inyectadas por constructor desde `Main`.
- **Persistencia SQLite WAL:** `auth-service`, `employee-*`, `building-*` y `schedule-*` comparten sus bases `.db` con `PRAGMA journal_mode=WAL` y `PRAGMA busy_timeout=5000`, usando un `SqliteDialect` dedicado por servicio.
- **Mensajería Asíncrona:** `tracking-service` publica en `fichajes.queue` (Apache ActiveMQ) y `storer` consume con `CLIENT_ACKNOWLEDGE` persistiendo en `store/YYYY/MM/YYYYMMDD.log`.
