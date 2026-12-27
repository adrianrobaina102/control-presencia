# Sistema Distribuido de Control de Presencia y Gestión Horaria

[![Java](https://img.shields.io/badge/Java-JDK%2027-orange?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Maven](https://img.shields.io/badge/Build-Maven%20Multimodule-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![ActiveMQ](https://img.shields.io/badge/Broker-Apache%20ActiveMQ%20(JMS)-blue?logo=apache&logoColor=white)](https://activemq.apache.org/)
[![Javalin](https://img.shields.io/badge/Web-Javalin%206.1.3-brightgreen)](https://javalin.io/)
[![Testing](https://img.shields.io/badge/Testing-JUnit%20Jupiter%20%7C%20AssertJ-25A162?logo=junit5&logoColor=white)](https://junit.org/junit5/)
[![Architecture](https://img.shields.io/badge/Architecture-Hexagonal%20(Ports%20%26%20Adapters)-blueviolet)](docs/README.md)

Proyecto de la asignatura **Ingeniería del Software 2 (ULPGC)**. Sistema distribuido de control de presencia, gestión de turnos laborales y auditoría horaria diseñado bajo **Arquitectura Hexagonal (Puertos y Adaptadores)**, Inversión de Dependencias pura (**Pure DI**) y mensajería asíncrona tolerante a fallos.

> **Centro de Documentación Técnica:** Consulta [`docs/README.md`](docs/README.md) para el índice general, [`docs/architecture.md`](docs/architecture.md) para los flujos de red y [`docs/diagrams/`](docs/diagrams/README.md) para los diagramas de clases UML completos.

---

## 1. Objetivo y Modelo de Negocio

El sistema gestiona de forma distribuida el registro puntual de asistencia (`In` / `Out`) de empleados, desacoplando completamente los dispositivos de captura de presencia del almacenamiento histórico y de los servicios de consulta.

### Regímenes Horarios Soportados (Rúbrica IS2)
El sistema modela y audita **3 regímenes laborales** bien diferenciados:
1. **Jornada Continua de Oficina:** Horario fijo estándar (ej. 08:00 a 16:00).
2. **Jornada Partida Comercial:** Dos bloques diarios con descanso intermedio (ej. 09:00 a 14:00 y 17:00 a 20:00).
3. **Turnos Rotativos 24/7 (Hospitalario / Industrial):** Turnos rotativos continuos (Mañana, Tarde y Noche).

---

## 2. Arquitectura y Diagramas UML

Cada microservicio aísla estrictamente su Core (`architecture`) de la infraestructura y frameworks (`infrastructure`) bajo **Arquitectura Hexagonal** y **Pure DI**. A continuación se muestra el diagrama principal de cada bloque arquitectónico y los enlaces al resto de vistas detalladas ([índice completo en `docs/diagrams/`](docs/diagrams/README.md)):

### 2.1. Visión Global e Interacción entre Servicios (CQRS + Gateway)
Muestra la topología completa del sistema: los frontends entran por **Nginx (`:8080`)** con descubrimiento dinámico en **Consul (`:8500`)**; los fichajes emitidos por `tracking-service` viajan por el Topic **`fichajes.topic`** de ActiveMQ hacia dos suscriptores durables: el Data Lake (`storer`, JSON Lines) y el Datamart analítico (`reporting-service`, `reporting.db`).

![Interacción entre Servicios](docs/diagrams/interactions/service-interactions.jpg)

*También en este bloque:* [Casos de Uso (`use-cases.jpg`)](docs/diagrams/use-cases/use-cases.jpg).

### 2.2. Bloque Core y Motor Analítico (`core-services/`)
Representa el núcleo de `reporting-service`, encargado de cruzar fichajes del Datamart con contratos y los 3 regímenes horarios (`CONTINUOUS`, `SPLIT`, `ROTATING`) mediante `DailyReportCalculator` e `IncidentDetector` para generar reportes diarios y mensuales sin acoplamiento a infraestructura.

![Núcleo Analítico reporting-service](docs/diagrams/core-services/reporting-service-core.jpg)

*Resto de diagramas del bloque:* [`reporting-service-infra.jpg`](docs/diagrams/core-services/reporting-service-infra.jpg) | [`tracking-service-core.jpg`](docs/diagrams/core-services/tracking-service-core.jpg) | [`tracking-service-infra.jpg`](docs/diagrams/core-services/tracking-service-infra.jpg) | [`storer.jpg`](docs/diagrams/core-services/storer.jpg) | [`auth-service.jpg`](docs/diagrams/core-services/auth-service.jpg).

### 2.3. Bloque de Catálogos y Administración CRUD (`read-services/` y `admin-services/`)
Ilustra el patrón hexagonal estándar replicado en los 6 servicios de maestros (`employee`, `building` y `schedule`): modelos inmutables (`record`/`enum`), contrato `Operation<I, O>` con `Output<T>`, segregación de puertos (`*Reader` / `*Writer`), persistencia SQLite WAL y adaptadores `EndPoint` desacoplados.

![Administración de Empleados employee-admin](docs/diagrams/admin-services/employee-admin.jpg)

*Resto de diagramas del bloque:* [`employee-service.jpg`](docs/diagrams/read-services/employee-service.jpg) | [`building-service.jpg`](docs/diagrams/read-services/building-service.jpg) | [`building-admin.jpg`](docs/diagrams/admin-services/building-admin.jpg) | [`schedule-service.jpg`](docs/diagrams/read-services/schedule-service.jpg) | [`schedule-admin.jpg`](docs/diagrams/admin-services/schedule-admin.jpg).

| Módulo | Puerto | Responsabilidad Principal | Persistencia |
| :--- | :---: | :--- | :--- |
| **`tracking-service`** | `7070` | Captura de fichajes (HTTP / Swing) y emisión a `fichajes.topic` | ActiveMQ |
| **`storer`** | `7071` | Suscriptor durable al Topic y Data Lake inmutable (`store/YYYY/MM/YYYYMMDD.jsonl`) | JSON Lines |
| **`employee-service` / `-admin`** | `7072` / `7076` | Consulta y CRUD de empleados, roles y contratos | `employees.db` |
| **`building-service` / `-admin`** | `7073` / `7077` | Consulta y CRUD de edificios y sedes | `buildings.db` |
| **`schedule-service` / `-admin`** | `7074` / `7079` | Consulta y CRUD de regímenes horarios (`CONTINUOUS`, `SPLIT`, `ROTATING`) | `schedules.db` |
| **`reporting-service`** | `7075` | Proyector CQRS (Datamart) y reportes diarios/mensuales | `reporting.db` |
| **`auth-service`** | `7078` | Login y registro con SHA-256 validado contra `employee-service` | `users.db` |

---

## 3. Dependencias y Entorno de Desarrollo

- **JDK:** Oracle OpenJDK 27 (compatible con JDK 21+).
- **Gestor de construcción:** Apache Maven multimodular (`pom.xml` padre en raíz y módulos bajo `backend/`).
- **Librerías principales:**
  - `Javalin 6.1.3`: Servidor HTTP ligero y sin reflexión para los adaptadores web.
  - `SLF4J Simple 2.0.9`: Fachada de logging para Javalin y ActiveMQ.
  - `ActiveMQ Client 5.18.3`: Conexión JMS con el broker de mensajería.
  - `Gson 2.11.0`: Deserialización JSON desacoplada de la lógica de dominio.
  - `SQLite JDBC (3.47.1.0)`: Persistencia relacional ligera en modo WAL (`employees.db`, `buildings.db`, `schedules.db`, `users.db`, `reporting.db`).
  - `JUnit Jupiter (6.1.3)` & `AssertJ Core (3.27.7)`: Pruebas unitarias automatizadas con aserciones fluidas.
  - `DataFaker 2.0.2`: Generación de datos sintéticos realistas para pruebas de carga.

---

## 4. Compilación y Ejecución

### Paso 1: Levantar infraestructura Docker (Consul + Nginx + ActiveMQ)
```bash
cd backend/load-balancer
docker compose up -d --wait
```
- **Gateway Nginx:** `http://localhost:8080/api/v1/<servicio>`
- **Consul UI:** `http://localhost:8500`
- **ActiveMQ Console:** `http://localhost:8161` (JMS en `tcp://localhost:61616`)

### Paso 2: Arrancar todos los microservicios Java
En Windows (desde `backend/load-balancer`):
```powershell
.\start.ps1
```
O manualmente desde IntelliJ ejecutando `Main.java` de cada módulo (`7070`–`7079`).

### Paso 3: Abrir el Frontend
- **Aplicación Web (`frontend/index.html`):** abrir en el navegador (usuario inicial: `admin` / `admin`) para acceder al login, fichaje web, reportes diarios/mensuales y administración CRUD.
- **Torno Físico (Swing):** el usuario `ADMIN` puede abrirlo desde la pestaña *Fichaje* (`POST /api/v1/tracking_service/swing?buildingId=...`).

### Tests
```bash
mvn test -pl backend/employee-service,backend/employee-admin,backend/building-service,backend/building-admin,backend/schedule-service,backend/schedule-admin,backend/reporting-service,backend/auth-service
```

### Ejecución de los Servicios Distribuidos
Cada microservicio corre de forma autónoma en su propio puerto y proceso:

1. **Arrancar el Ingestor / Consumidor (`storer` - Puerto 7071):**  
   Ejecutar la clase `Main` en `backend/storer`.
   - Escucha de forma continua y sin hilos manuales el Topic `fichajes.topic` (suscripción durable `storer-sub`, timeout de 2000 ms).
   - Persiste de forma atómica en el Data Lake (`CLIENT_ACKNOWLEDGE`) y mantiene activo el servidor web en `http://localhost:7071/` para consulta.
2. **Arrancar el Capturador / Productor (`tracking-service` - Puerto 7070):**  
   Ejecutar la clase `Main` en `backend/tracking-service`.
   - Expone la API HTTP en el puerto 7070 (`/events` y `/swing` para abrir las ventanas *Torno Físico* y *Tarjeta NFC*) y emite eventos a ActiveMQ.
3. **Arrancar los Servicios de Consulta (`*-service` - Puertos 7072, 7073, 7074, 7075, 7078):**  
   `employee-service` (`:7072`), `building-service` (`:7073`), `schedule-service` (`:7074`), `reporting-service` (`:7075`) y `auth-service` (`:7078`).
4. **Arrancar los Servicios de Administración (`*-admin` - Puertos 7076, 7077, 7079):**  
   `employee-admin` (`:7076`), `building-admin` (`:7077`) y `schedule-admin` (`:7079`). Crean automáticamente las tablas SQLite WAL e insertan los datos iniciales si la base está vacía.

---

## 5. Estructura del Repositorio

```text
├── .github/workflows/ci-and-release.yml                # Pipeline CI/CD (Maven, JaCoCo, SonarCloud y Release)
├── acceptance-tests/AcceptanceTests.java               # Pruebas de aceptación E2E contra Nginx (:8080)
├── load-tests/                                         # Pruebas de carga y estrés (Locust + MassiveSeeder)
├── docs/                                               # Centro de documentación técnica
│   ├── README.md                                       # Índice maestro de documentación
│   ├── system-architecture.md                          # Arquitectura de sistema (Event-Driven + CQRS)
│   ├── architecture.md                                 # Red de microservicios y flujos detallados
│   ├── agent.md                                        # Architecture Guardrails & Directrices de Calidad
│   ├── roadmap.md                                      # Planificación por fases y control de entrega
│   ├── load-testing.md                                 # Informe de pruebas de carga y estrés (Locust)
│   ├── quality-report.md                               # Informe de calidad estática (SonarQube / JaCoCo)
│   ├── reestructuracion-arquitectura.md                # Propuesta histórica de reestructuración REST
│   ├── diagrams/                                       # Diagramas UML y arquitectura exportados (.jpg)
│   │   ├── README.md                                   # Índice por categorías y detalles técnicos
│   │   ├── use-cases/use-cases.jpg                     # Casos de uso (Terminal, Empleado, Manager, Admin)
│   │   ├── interactions/service-interactions.jpg       # Flujos Gateway, Consul, ActiveMQ y SQLite WAL
│   │   ├── core-services/                              # tracking-service (core/infra), storer, reporting-service (core/infra), auth-service
│   │   ├── read-services/                              # employee-service, building-service, schedule-service
│   │   └── admin-services/                             # employee-admin, building-admin, schedule-admin
│   └── images/                                         # Esquemas conceptuales y capturas
├── frontend/                                           # Aplicación web SPA por roles (index.html, app.js, styles.css)
├── backend/                                            # Módulos del backend distribuido
│   ├── tracking-service/                               # Captura y emisión (Puerto 7070 & Swing GUI)
│   ├── storer/                                         # Consumo JMS y Data Lake (Puerto 7071)
│   ├── employee-service/                               # Consulta de empleados y contratos (Puerto 7072)
│   ├── employee-admin/                                 # Administración CRUD de empleados (Puerto 7076)
│   ├── building-service/                               # Consulta de sedes y edificios (Puerto 7073)
│   ├── building-admin/                                 # Administración CRUD de sedes (Puerto 7077)
│   ├── schedule-service/                               # Consulta de regímenes horarios (Puerto 7074)
│   ├── schedule-admin/                                 # Administración CRUD de horarios (Puerto 7079)
│   ├── reporting-service/                              # Motor analítico y Datamart SQLite (Puerto 7075)
│   ├── auth-service/                                   # Autenticación y registro de usuarios (Puerto 7078)
│   └── load-balancer/                                  # Docker Compose (Nginx, Consul, ActiveMQ) y start.ps1
└── store/                                              # Data Lake particionado cronológicamente
    └── YYYY/
        └── MM/
            └── YYYYMMDD.jsonl
```

---

## 6. Contrato de Comunicación HTTP

| Microservicio | Método | Ruta | Descripción | Código |
| :--- | :---: | :--- | :--- | :---: |
| **`tracking-service`** | `POST` / `GET` | `/events?event={ts;emp;place;type}` | Registra un fichaje y lo publica a ActiveMQ | `201 Created` |
| **`storer`** | `GET` | `/` o `/events` | Consulta el histórico completo del Data Lake | `200 OK` |
| **`employee-service`** | `GET` | `/employees` | Lista todos los empleados con contratos y horarios | `200 OK` |
| **`employee-service`** | `GET` | `/employees/{id}` | Obtiene la ficha detallada de un empleado por ID | `200 OK` / `404` |
| **`building-service`** | `GET` | `/buildings` | Lista todas las sedes y centros de trabajo | `200 OK` |
| **`schedule-service`** | `GET` | `/schedules` | Lista todos los regímenes horarios | `200 OK` |
| **`reporting-service`** | `GET` | `/reports/daily` / `/reports/monthly` | Genera reportes diarios y mensuales | `200 OK` / `404` |
| **`auth-service`** | `POST` | `/login` / `/register` | Autentica o registra usuarios en `users.db` | `200` / `201` |

---

## 7. Verificación y Pruebas Unitarias

El proyecto cuenta con una batería completa de pruebas automatizadas con JUnit Jupiter y AssertJ en todos sus módulos:
- **`tracking-service`:** `RegisterPresenceOperationTest`, `JsonConfigurationReaderTest`, `ActiveMQEventPublisherTest`.
- **`storer`:** `StoreEventOperationTest`, `GetEventsOperationTest`, `FileEventWriterTest`, `ActiveMQEventReceiverTest`.
- **`employee-service` / `employee-admin`:** `GetEmployeeOperationTest`, `ListEmployeesOperationTest`, `SqlEmployeeReaderTest`, `Create/Update/DeleteEmployeeOperationTest`, `SqlEmployeeWriterTest`.
- **`building-service` / `building-admin`:** `GetBuildingOperationTest`, `ListBuildingsOperationTest`, `JsonBuildingReaderTest`, `Create/Update/DeleteBuildingOperationTest`, `JsonFileBuildingWriterTest`.
- **`schedule-service` / `schedule-admin`:** `GetScheduleOperationTest`, `ListSchedulesOperationTest`, `SqlScheduleReaderTest`, `Create/Update/DeleteScheduleOperationTest`, `SqlScheduleWriterTest`.
- **`reporting-service`:** `DailyReportCalculatorTest`, `GenerateDailyReportOperationTest`, `GenerateMonthlyReportOperationTest`, `HttpEmployeeReaderTest`, `HttpEventReaderTest`, `HttpScheduleReaderTest`, `SqlDatamartEventStoreTest`, `SyncDatamartOperationTest`.
- **`auth-service`:** `LoginOperationTest`, `RegisterUserOperationTest`, `SqlUserWriterTest`.

### Pruebas de Carga y Estrés (Locust + BD Llena)

El sistema completo (Nginx + Consul + ActiveMQ + 10 microservicios con SQLite WAL y Datamart CQRS) ha sido sometido a pruebas de carga y estrés con [`load-tests/locustfile.py`](load-tests/locustfile.py) y seeding masivo ([`load-tests/MassiveSeeder.java`](load-tests/MassiveSeeder.java): **500 empleados**, **20 edificios** y **30,000 eventos**):

- **400 usuarios concurrentes (BD llena):** 8,335 peticiones (`416.11 req/s`), **0.00% de errores**, mediana 210 ms.
- **2,000 usuarios concurrentes (BD llena):** 11,113 peticiones (`453.88 req/s`), **0.00% de errores**, p95 1,300 ms.

Consulta el informe completo y los pasos de reproducción en [`docs/load-testing.md`](docs/load-testing.md).

### Pruebas de Aceptación (E2E) y Calidad Estática (SonarQube / JaCoCo)

- **Aceptación End-to-End ([`acceptance-tests/AcceptanceTests.java`](acceptance-tests/AcceptanceTests.java)):** 5/5 escenarios verificados contra Nginx (`:8080`) cubriendo autenticación, CRUD de catálogos, flujo CQRS completo (Tracking -> ActiveMQ Topic -> Storer + Datamart), los 3 regímenes horarios y reporte mensual.
- **Calidad Estática ([`docs/quality-report.md`](docs/quality-report.md)):** análisis automatizado con SonarCloud/SonarQube y JaCoCo en GitHub Actions (`.github/workflows/ci-and-release.yml`) alcanzando **0 bugs, 0 vulnerabilidades y 0 code smells (A/A/A)**.

---

## 8. Principios de Diseño para la Defensa (IS2)

1. **Pure DI:** Cero `new` dentro de clases de negocio o adaptadores. Todas las dependencias técnicas entran por constructor (`private final`) y se ensamblan únicamente en el Composition Root (`Main.java`).
2. **Sin Concurrencia Manual:** No se usan `Thread`, `Runnable` ni `ExecutorService` para la gestión de colas; el consumo se gestiona secuencialmente mediante timeouts JMS.
3. **Persistencia Garantizada:** `storer` solo confirma (`CLIENT_ACKNOWLEDGE`) tras asegurar el volcado físico en disco mediante `Files.writeString`.

---

## 9. Evidencias y Capturas

### Login y Panel de Fichaje
![Login](docs/images/frontend-login.png)
![Fichaje](docs/images/frontend-fichaje.png)

### Gestión de Empleados y Reportes / Eventos
![Empleados](docs/images/frontend-empleados.png)
![Reportes](docs/images/frontend-reportes.png)

### Service Discovery en Consul
![Consul](docs/images/consul-services.png)
