# Informe de Calidad Estática (SonarCloud / SonarQube)

Este documento resume los resultados del análisis estático sobre **Control de Presencia** (`6.3k` líneas de código Java, Quality Gate: **Passed**, cobertura **52.6%** con JaCoCo en GitHub Actions) y las correcciones aplicadas.

---

## 1. Hallazgos Iniciales

| Categoría | Valor Inicial | Regla / Origen Principal |
| :--- | :---: | :--- |
| **Quality Gate** | **Passed** | Todas las condiciones del gate superadas. |
| **Reliability** | **E** (17 Blockers) | Recursos JDBC (`Statement` / `PreparedStatement`) abiertos en constructores sin `try-with-resources`. |
| **Security** | **B** (3 Low) | `java:S5301` en `ActiveMQBrokerConnection` (`ActiveMQConnectionFactory` sin `setTrustedPackages`). |
| **Duplications** | **19.8%** | Replicación intencional de infraestructura común (`WebService`, `ConsulRegistry`, `EndPoint`, `Operation`, `Output`) entre 10 microservicios autónomos. |
| **Coverage** | **52.6%** | Cobertura medida con JaCoCo (`-Pcoverage`) en tests unitarios. |

---

## 2. Correcciones Aplicadas

### 2.1. Seguridad — `java:S5301` (ActiveMQ Deserialization)
* **Problema:** `ActiveMQConnectionFactory` en `tracking-service`, `storer` y `reporting-service` no restringía los paquetes confiables para `ObjectMessage`.
* **Solución:** añadida la llamada `factory.setTrustedPackages(List.of());` en los 3 adaptadores `ActiveMQBrokerConnection`. Como el sistema intercambia únicamente mensajes de texto (`TextMessage` en formato CSV), bloquear toda deserialización de objetos Java elimina el riesgo sin afectar a la funcionalidad.

### 2.2. Fiabilidad — Cierre de Recursos JDBC (`try-with-resources`)
* **Problema:** los adaptadores SQLite (`SqlEmployeeReader`, `SqlEmployeeWriter`, `SqlBuildingReader`, `SqliteBuildingReader`, `SqlBuildingWriter`, `SqlScheduleReader`, `SqlScheduleWriter`, `SqlUserReader`, `SqlUserWriter`) mantenían `Statement` y `PreparedStatement` abiertos como campos de instancia.
* **Solución:** eliminados esos atributos de estado mutable y refactorizados todos los métodos para abrir y cerrar cada `Statement`/`PreparedStatement` dentro de bloques `try (...)` (manteniendo `synchronized` para concurrencia HTTP), igual que en `SqlDatamartEventStore`.

---

## 3. Resultados tras las Correcciones

Verificación ejecutada sobre la rama `develop` en SonarQube local tras aplicar las correcciones anteriores (el análisis en SonarCloud se actualiza automáticamente en cada push mediante `.github/workflows/ci-and-release.yml`):

| Métrica | Antes | Después |
| :--- | :---: | :---: |
| **Bugs / Reliability** | 17 Blockers (**E**) | **0 Bugs (A)** |
| **Vulnerabilities / Security** | 3 Low (**B**) | **0 Vulnerabilities (A)** |
| **Code Smells / Maintainability** | — | **0 Code Smells (A)** |
| **Lines of Code (`ncloc`)** | ~6,300 | **6,232** |
| **Duplications** | 19.8% | **20.3%** |

---

## 4. Justificación de Duplicación (`~20%`)

En una arquitectura de **10 microservicios independientes (*shared-nothing*)**, cada módulo mantiene su propia copia de `WebService`, `ConsulRegistry`, `EndPoint`, `Operation` y `Output` (y `ActiveMQBrokerConnection` en los 3 servicios JMS) para evitar acoplar despliegues y compilaciones a un módulo compartido. El núcleo de dominio (`architecture/`) dentro de cada servicio está refactorizado bajo principios DRY y SOLID.
