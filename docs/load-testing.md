# Pruebas de Carga y Estrés (Locust + BD Llena)

Este documento recoge los resultados de rendimiento, concurrencia y resistencia bajo estrés del sistema **Control de Presencia**, ejecutados contra el API Gateway **Nginx (`:8080`)** con **Consul (`:8500`)**, **Apache ActiveMQ (`:61616`, Topic `fichajes.topic`)** y los 10 microservicios Java (`-Xmx128m` por servicio).

---

## 1. Escenarios y Herramientas

* **Generador de carga:** `load-tests/locustfile.py` (`locustio/locust:latest`).
* **Tráfico mixto simulado:**
  * Lectura de catálogos: `GET /employees` (peso 3), `GET /buildings` (peso 2), `GET /schedules` (peso 2).
  * Consultas analíticas CQRS / Datamart: `GET /reports/daily` (peso 2), `GET /reports/monthly` (peso 1).
  * Ingesta asíncrona por Broker: `POST /tracking/events` (peso 2).
* **Seeding masivo (`load-tests/MassiveSeeder.java`):**
  * **500 empleados** (`emp-001`..`emp-500`) repartidos entre los 3 regímenes horarios (`CONTINUOUS`, `SPLIT`, `ROTATING`).
  * **20 edificios** (`bld-001`..`bld-020`).
  * **30,000 eventos de fichaje** (30 días históricos) persistidos tanto en el **Datamart SQLite (`reporting.db`)** como en el **Datalake (`store/YYYY/MM/YYYYMMDD.jsonl`)**, generados en **792 ms**.

---

## 2. Resumen de Resultados

| Escenario | Usuarios | Duración | Total Reqs | Throughput (req/s) | Fallos | Mediana | Media | p95 |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **BD Base (inicial, sin sync SQLite)** | 20 | 20s | 642 | 33.18 | 13 (`2.02%`) | 22 ms | 52 ms | 190 ms |
| **BD Base (tras fix `synchronized`)** | 20 | 20s | 706 | 36.04 | **0 (`0.00%`)** | 16 ms | 21 ms | 43 ms |
| **BD Base — Carga Alta** | 400 | 20–25s | 14,140 | 574.04 | **0 (`0.00%`)** | 28 ms | 64 ms | 210 ms |
| **BD Base — Estrés Extremo** | 2,000 | 25s | 13,671 | 535.63 | 202 (`1.48%`) | 310 ms | 1,198 ms | 9,600 ms |
| **BD Llena (30k eventos) — Carga Alta** | 400 | 20s | 8,335 | 416.11 | **0 (`0.00%`)** | 210 ms | 203 ms | ~360 ms |
| **BD Llena (30k eventos) — Estrés Extremo** | 2,000 | 20s | 11,113 | 453.88 | **0 (`0.00%`)** | 840 ms | 1,029 ms | 1,300 ms |

---

## 3. Desglose con BD Llena (`500` empleados, `20` edificios, `30,000` eventos)

### 3.1. Carga Alta (`400` usuarios, rampa `40/s`, `20s`)
* **Resultado:** **8,335 peticiones**, **416.11 req/s**, **0 errores (`0.00%`)**.

| Endpoint | Reqs | Fallos | Mediana | Media |
| :--- | :---: | :---: | :---: | :---: |
| `GET /employees` | 2,044 | 0 (0.00%) | 220 ms | 218 ms |
| `GET /buildings` | 1,394 | 0 (0.00%) | 190 ms | 184 ms |
| `GET /schedules` | 1,390 | 0 (0.00%) | 180 ms | 177 ms |
| `GET /reports/daily` | 1,440 | 0 (0.00%) | 230 ms | 225 ms |
| `GET /reports/monthly` | 707 | 0 (0.00%) | 230 ms | 226 ms |
| `POST /tracking/events` | 1,360 | 0 (0.00%) | 200 ms | 193 ms |

### 3.2. Estrés Extremo (`2,000` usuarios, rampa `200/s`, `20s`)
* **Resultado:** **11,113 peticiones**, **453.88 req/s**, **0 errores (`0.00%`)**, p95 global **1,300 ms**.

| Endpoint | Reqs | Fallos | Mediana | Media | p95 |
| :--- | :---: | :---: | :---: | :---: | :---: |
| `GET /employees` | 2,764 | 0 (0.00%) | 920 ms | 1,100 ms | 1,300 ms |
| `GET /buildings` | 1,850 | 0 (0.00%) | 730 ms | 868 ms | 1,200 ms |
| `GET /schedules` | 1,939 | 0 (0.00%) | 720 ms | 940 ms | 1,200 ms |
| `GET /reports/daily` | 1,712 | 0 (0.00%) | 960 ms | 1,175 ms | 1,400 ms |
| `GET /reports/monthly` | 900 | 0 (0.00%) | 960 ms | 1,111 ms | 1,300 ms |
| `POST /tracking/events` | 1,948 | 0 (0.00%) | 800 ms | 1,003 ms | 1,300 ms |

---

## 4. Hallazgos y Mejoras Verificadas

1. **Detección y corrección de concurrencia en SQLite:** en la primera prueba con 20 usuarios se detectó un `2.02%` de errores `500` porque los lectores SQLite compartían un único `Statement`/`PreparedStatement` entre hilos de Javalin sin sincronización. Tras añadir `synchronized` en `SqlEmployeeReader`, `SqliteBuildingReader`, `SqlScheduleReader` y `SqlUserReader`, los errores bajaron a **`0.00%`**.
2. **Estabilidad del Datamart CQRS con 30,000 filas:** gracias al modo **SQLite WAL** y al índice `idx_tracking_emp_date(employee_id, event_date)` en `reporting.db`, `GET /reports/daily` y `GET /reports/monthly` mantuvieron **`0.00%` de fallos** incluso con 2,000 usuarios concurrentes y 500 empleados.
3. **Límite de CPU del generador:** a partir de 400–2,000 usuarios en una sola máquina local, el propio contenedor de Locust alcanza >90% de CPU generando tráfico; el backend Java (`-Xmx128m` por microservicio) y ActiveMQ mantienen estabilidad sin caídas.

---

## 5. Cómo Reproducir

```powershell
# 1. Poblar BD masiva (500 empleados, 20 edificios, 30,000 eventos)
java -cp "$env:USERPROFILE\.m2\repository\org\xerial\sqlite-jdbc\3.47.1.0\sqlite-jdbc-3.47.1.0.jar" load-tests/MassiveSeeder.java

# 2. Arrancar infraestructura y microservicios
powershell -ExecutionPolicy Bypass -File .\backend\load-balancer\start.ps1

# 3. Ejecutar Locust (ej. 400 usuarios durante 20s)
docker run --rm -v "${PWD}/load-tests:/mnt/locust" locustio/locust:latest `
  -f /mnt/locust/locustfile.py --host http://host.docker.internal:8080 `
  --headless -u 400 -r 40 -t 20s --only-summary
```
