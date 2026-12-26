# Documentación Técnica — Control de Presencia (ULPGC)

Bienvenido al centro de documentación técnica del sistema distribuido de **Control de Presencia**, proyecto de la asignatura **Ingeniería del Software 2** en la Escuela de Ingeniería Informática de la ULPGC.

---

## Índice de Secciones

| Documento | Descripción |
| :--- | :--- |
| **[`roadmap.md`](roadmap.md)** | **Roadmap y Estado del Proyecto**: Planificación por fases, estado de microservicios y avance hacia la rúbrica oficial. |
| **[`diagrams/`](diagrams/README.md)** | **Diagramas de Arquitectura y UML**: Casos de uso, interacción entre servicios y diagramas de clases de los 10 microservicios. |
| **[`system-architecture.md`](system-architecture.md)** | **Arquitectura del Sistema (Nivel Macro)**: Visión global Event-Driven + CQRS (**Feeder -> Broker -> Datalake -> Datamart**), microservicios maestros y Gateway. |
| **[`architecture.md`](architecture.md)** | **Arquitectura de Aplicación y Flujos**: Diseño interno por servicio, particionado del Data Lake y reglas para defender la arquitectura. |
| **[`agent.md`](agent.md)** | **Architecture Guardrails & Guidelines**: Especificaciones técnicas, Clean Code, Pure DI y cumplimiento de la rúbrica oficial. |
| **[`load-testing.md`](load-testing.md)** | **Pruebas de Carga y Estrés (Locust)**: Resultados hasta 2,000 usuarios concurrentes con BD llena (500 empleados y 30,000 eventos). |
| **[`quality-report.md`](quality-report.md)** | **Informe de Calidad Estática (SonarQube / JaCoCo)**: Análisis de fiabilidad, seguridad (`java:S5301`), cierre JDBC y cobertura. |
| **[`reestructuracion-arquitectura.md`](reestructuracion-arquitectura.md)** | **Propuesta Histórica de Reestructuración**: Documento de diseño previo a las Fases 6–8 (patrón `Output`, validación HTTP y desacople REST). |
| **[`images/`](images/)** | Esquemas conceptuales originales de pizarra y capturas reales de los frontends y Consul. |

---

## Principios Arquitectónicos Fundamentales

1. **Arquitectura Hexagonal (Puertos y Adaptadores):**  
   El Core (`architecture`) está completamente aislado del exterior. No contiene librerías web (Javalin), mensajería (ActiveMQ/JMS), serializadores (Gson), acceso a bases de datos (JDBC/SQLite) ni acceso al sistema de archivos (`java.io.File`).
2. **Inversión de Dependencias Pura (Pure DI):**  
   Los adaptadores reciben todas sus dependencias técnicas por constructor (`private final`). El `Main.java` (Composition Root) de cada servicio es el único responsable de instanciar y ensamblar el grafo.
3. **Persistencia Garantizada y Event Sourcing:**  
   Cada fichaje es un evento inmutable (`When`, `Who`, `Where`, `What`). En `storer`, la confirmación JMS (`CLIENT_ACKNOWLEDGE`) solo se ejecuta tras confirmar la escritura física en disco (`Files.writeString`).
4. **Tolerancia a Fallos sin Concurrencia Manual:**  
   Se prohíben hilos manuales (`Thread`, `ExecutorService`). El drenaje de eventos de ActiveMQ se realiza de forma secuencial y limpia mediante el timeout nativo `consumer.receive(2000)`.
