# Arquitectura y Flujos del Sistema — Control de Presencia (ULPGC)

Este documento describe de forma visual cómo fluyen las acciones en el sistema distribuido de control de presencia, separando cada ciclo en su propio diagrama de flujo.

---

## 1. Flujo 1: Registro y Emisión de un Fichaje (Módulo `tracking-service`)
Muestra cómo una petición HTTP externa entra por Javalin, atraviesa el caso de uso sin acoplamiento y viaja como mensaje ligero hacia el Topic de ActiveMQ.

```text
[ Cliente Web / Navegador / Torno: POST o GET http://localhost:7070/events?event=2026-11-02T15:00:00Z;emp-01;Oficina;In ]
       │
       ▼ (Petición HTTP entrante)
[ Javalin Router (tracking-service/Main: puerto 7070) ]
       │
       ▼
[ RegisterPresenceEndPoint.execute() ]
       │
       ├──> Extrae queryParam("event") ──> "2026-11-02T15:00:00Z;emp-01;Oficina;In"
       │
       ▼ (Parsea el evento con CsvTrackingEventParser)
[ TrackingEvent(ts, employeeId, placeName, type) ]
       │
       ▼ (Llamada al caso de uso puro)
[ RegisterPresenceOperation.execute() ]
       │
       ▼ (Delega en el puerto de salida)
[ EventPublisher.publish(event) ] (Interfaz del Core)
       │
       ▼ (Implementación concreta del adaptador)
[ ActiveMQEventPublisher.publish(event) ]
       │
       ├──> serializa(event) ───────────────> "2026-11-02T15:00:00Z;emp-01;Oficina;In"
       │
       ▼ (Usa la Session inyectada de ActiveMQBrokerConnection)
[ MessageProducer.send(textMessage) ]
       │
       ▼ (Viaja por la red TCP tcp://localhost:61616)
[ Topic ActiveMQ: "fichajes.topic" ] ────────> Mensaje distribuido a suscriptores durables
       │
       ▼
[ context.status(201).result("Presence registered successfully") ] ──> Respuesta HTTP 201 al cliente
```

---

## 2. Flujo 2: Consumo y Persistencia en el Data Lake (Módulo `storer`)
Muestra el procesamiento desde el Topic de ActiveMQ hacia el sistema de archivos cronológico en disco, con confirmación segura `CLIENT_ACKNOWLEDGE` y parada limpia sin hilos.

```text
[ Topic ActiveMQ: "fichajes.topic" (Durable Sub: "storer-sub") ]
       │
       ▼
[ ActiveMQEventReceiver.receive() ]
       │
       ▼ (consumer.receive(2000) ── Timeout de seguridad de 2 segundos)
       ├─ Si devuelve null ────────────────> Sin mensajes nuevos; el bucle sigue escuchando (AtomicBoolean)
       └─ Si hay mensaje (TextMessage) ────> Extrae String plano del evento
       │
       ▼
[ StoreEventOperation.execute(eventText) ] (Core de storer)
       │
       ▼ (Delega en el puerto EventWriter)
[ FileEventWriter.write(eventText) ]
       │
       ├──> Extrae timestamp del String: "2026-11-02T15:00:00Z"
       ├──> Calcula carpetas: store / YYYY / MM
       ├──> Calcula fichero: YYYYMMDD.jsonl  (ej: store/2026/11/20261102.jsonl)
       │
       ▼ (Escritura atómica en modo APPEND y UTF-8)
[ Files.writeString(jsonlFile, row, APPEND) ] ──> Fichaje guardado de forma permanente en disco
       │
       ▼ (Solo tras asegurar el guardado en disco)
[ message.acknowledge() ] ─────────────────────> ActiveMQ confirma la entrega a la suscripción durable
```

---

## 3. Flujo 3: Consulta del Histórico de Fichajes en el Data Lake (Módulo `storer`)
Muestra cómo el usuario o supervisor consulta en su navegador todos los eventos registrados sin necesidad de introducir parámetros obligatorios.

```text
[ Navegador Web: GET http://localhost:7071/ ]
       │
       ▼
[ Javalin Router (storer/Main: puerto 7071) ]
       │
       ▼
[ GetEventsEndPoint.execute() ]
       │
       ▼ (Llamada limpia sin parámetros)
[ GetEventsOperation.execute() ] (Core / architecture.operations)
       │
       ▼ (Delega en el puerto EventReader)
[ FileEventReader.read() ] (infrastructure.adapters.out)
       │
       ├──> Files.walk(storeRoot) ─────────> Recorre todas las carpetas del Data Lake
       ├──> Filtra ficheros *.jsonl ────────> Lee cada línea cronológicamente
       │
       ▼
[ Retorna List<String> con todos los fichajes ]
       │
       ▼
[ String.join("\n", events) ]
       │
       ▼
[ context.result(listadoTexto) ] ───────────> Respuesta HTTP 200 con el histórico en pantalla
```

---

## 4. Mapa de Componentes: ¿Dónde vive cada pieza?

Para ubicar cualquier archivo en 2 segundos según la **Arquitectura Hexagonal** y la separación estricta de responsabilidades:

### Módulo `tracking-service` (Captura y Producción)
```text
backend/tracking-service/src/main/java/software/ulpgc/controlpresencia/
│
├── architecture/                        <-- EL CORE (Cero librerías externas ni frameworks web)
│   ├── model/                           <-- Entidades inmutables: TrackingEvent, TrackingType, Configuration
│   ├── ports/                           <-- Contratos in/, processing/, out/ (DeviceReader, EventPublisher, etc.)
│   └── operations/                      <-- Operaciones: Operation<I, O>, RegisterPresenceOperation
│
├── infrastructure/                      <-- INFRAESTRUCTURA (Conexiones reales, Swing y web)
│   └── adapters/
│       ├── in/                          <-- SwingDeviceReader, TurnstileFrame, CardReaderFrame, WebService, endpoints/
│       ├── processing/                  <-- CsvTrackingEventParser, CsvTrackingEventSerializer
│       └── out/                         <-- ActiveMQBrokerConnection, ActiveMQEventPublisher
│
├── factories/                           <-- Generador simulado: TrackingEventFactory (DataFaker)
└── Main.java                            <-- COMPOSITION ROOT (Puerto 7070, ensambla con Pure DI y arranca)
```

### Módulo `storer` (Persistencia y Data Lake)
```text
backend/storer/src/main/java/software/ulpgc/controlpresencia/
│
├── architecture/                         <-- EL CORE (Reglas de persistencia puras)
│   ├── ports/                            <-- Contratos: EventReceiver, EventWriter, EventReader
│   └── operations/                       <-- Casos de uso: Operation, StoreEventOperation, GetEventsOperation
│
├── infrastructure/                       <-- INFRAESTRUCTURA (Ficheros, ActiveMQ y Web)
│   └── adapters/
│       ├── in/                           <-- Entradas JMS y HTTP:
│       │   ├── ActiveMQBrokerConnection.java <-- Conexión JMS con CLIENT_ACKNOWLEDGE y ClientID
│       │   ├── ActiveMQEventReceiver.java    <-- Suscripción durable (storer-sub) con timeout de 2000ms
│       │   ├── WebService.java               <-- Servidor Javalin + registro en Consul
│       │   ├── ConsulRegistry.java           <-- Registro HTTP en Consul
│       │   ├── EndPoint.java                 <-- Contrato de endpoints
│       │   └── GetEventsEndPoint.java        <-- Sirve el listado en GET / y GET /events
│       └── out/                          <-- Persistencia en disco:
│           ├── FileEventWriter.java          <-- Escribe JSON Lines en store/YYYY/MM/YYYYMMDD.jsonl
│           └── FileEventReader.java          <-- Lee recursivamente los ficheros *.jsonl de store/
│
└── Main.java                             <-- COMPOSITION ROOT (Puerto 7071, bucle AtomicBoolean sobre fichajes.topic)
```

---

## 5. Evolución hacia Microservicios Distribuidos (Esquemas Iniciales)

> **Nota histórica:** Esta sección documenta los esquemas originales de pizarra que originaron la evolución hacia microservicios independientes. Para la topología actual completa (incluyendo `schedule-*`, `reporting-service` con Datamart CQRS, `auth-service`, Nginx y Consul), consulta [`system-architecture.md`](system-architecture.md).

### 5.1. Esquemas de Pizarra y Red de Servicios

![Arquitectura de Servicios](images/architecture-services.jpg)
*Esquema 1: Relación entre Tracking Service (Dispositivo/Phone), Employee Service/Admin, Building Service/Admin y la API.*

![Mesh y Configuración Externa](images/mesh-and-configuration.jpg)
*Esquema 2: Red Mesh con Gateway y formato del fichero de configuración (broker-url, token, employee-service-url, building-service-url).*

### 5.2. Mapa General de la Red de Servicios (Fase Inicial)
```text
                       [ Fichero configuration.json ]
                       (broker-url, broker-token, employee-url, building-url)
                                        │
                                        ▼
[ Device (NFC / Swing / Web) ] ──> [ tracking-service ]
                                        │
        ┌───────────────────────────────┼───────────────────────────────┐
        │ (HTTP: valida/consulta)       │ (JMS: publica evento)         │ (HTTP: valida/consulta)
        ▼                               ▼                               ▼
[ employee-service ]            [ ActiveMQ Broker ]             [ building-service ]
        ▲                               │                               ▲
        │ (HTTP: gestiona)              ▼ (JMS: consume topic)          │ (HTTP: gestiona)
[ employee-admin ]                 [ storer ]                   [ building-admin ]
(Employee Console)              (Guarda en store/)
```

### 5.3. Módulos Base del Sistema
1. **`tracking-service`**: Servicio de captura de eventos de presencia desde dispositivos (físicos o simulados). Lee configuración externa (`configuration.json`), valida si procede contra servicios satélite y publica eventos en el Broker.
2. **`storer`**: Servicio de ingestión y archivo histórico. Consume los eventos publicados en el broker y los persiste en disco con alta disponibilidad y confirmación segura.
3. **`employee-service`**: Microservicio con API REST para la consulta de empleados y contratos.
4. **`employee-admin`**: Microservicio administrativo CRUD para la gestión del ciclo de vida de los empleados.
5. **`building-service`**: Microservicio con API REST para la consulta de edificios y sedes.
6. **`building-admin`**: Microservicio administrativo CRUD para la gestión de edificios y sedes.

---

## 6. Reglas de Oro para Defender la Arquitectura
1. **Pure DI (Inversión de dependencias pura):** Ningún adaptador hace `new` de URLs, conexiones o librerías dentro de sí mismo. Todo entra por constructor (`private final`). El `Main` es el único lugar donde se instancian las herramientas técnicas.
2. **Sin Concurrencia Manual:** No se usan `Thread`, `Runnable` ni `ExecutorService` para gestionar los consumidores JMS. El consumo continuo en `storer` y `reporting-service` se resuelve secuencialmente con `consumer.receive(2000)` dentro de un bucle controlado por `AtomicBoolean` y apagado limpio mediante shutdown hook.
3. **Seguridad contra pérdidas de datos:** `storer` solo confirma (`acknowledge`) después de que `Files.writeString` termine con éxito en disco. Si el disco falla, el mensaje permanece seguro en ActiveMQ.
4. **Endpoints Limpios y Reutilizables:** Los adaptadores HTTP implementan `EndPoint` aprovechando sus métodos `default` (`parseBody`, `writeResponse`) para centralizar el parseo y escritura de respuestas `Output<T>` manteniendo un único nivel de abstracción por método.
