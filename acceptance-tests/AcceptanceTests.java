import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.YearMonth;

public class AcceptanceTests {
    private static final String GATEWAY = System.getProperty("gateway.url", "http://localhost:8080/api/v1");
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    public static void main(String[] args) throws Exception {
        System.out.println("=== INICIANDO PRUEBAS DE ACEPTACION (E2E) ===");
        testAuth();
        testCatalogsCrudAndCqrsAndReports();
        testThreeScheduleModelsAndIncidents();
        testMonthlyReport();
        System.out.println("=== TODAS LAS PRUEBAS DE ACEPTACION PASARON (5/5) ===");
    }

    private static void testAuth() throws Exception {
        HttpResponse<String> ok = post("/auth_service/login",
                "{\"id\":\"admin\",\"password\":\"admin\"}");
        assertTrue(ok.statusCode() == 200, "Login valido debe devolver 200, fue " + ok.statusCode());
        assertTrue(ok.body().contains("ADMIN"), "Login admin debe devolver rol ADMIN");

        HttpResponse<String> bad = post("/auth_service/login",
                "{\"id\":\"admin\",\"password\":\"clave-incorrecta\"}");
        assertTrue(bad.statusCode() == 401, "Login invalido debe devolver 401, fue " + bad.statusCode());
        System.out.println("[PASS] Escenario 1: Autenticacion (200 valido / 401 invalido)");
    }

    private static void testCatalogsCrudAndCqrsAndReports() throws Exception {
        String bldId = "bld-acc-01";
        String schId = "SCH-ACC-01";
        String empId = "emp-acc-01";
        try {
            HttpResponse<String> bldRes = post("/building_admin/buildings", """
                    {"id":"%s","name":"Sede Aceptacion","address":"Campus Tafira","active":true,
                     "organization":{"id":"ORG-01","name":"Empresa Demo","taxId":"B12345678"}}
                    """.formatted(bldId));
            assertTrue(bldRes.statusCode() == 200 || bldRes.statusCode() == 201,
                    "Crear edificio fallo: " + bldRes.statusCode() + " " + bldRes.body());
            assertTrue(get("/building_service/buildings/" + bldId).statusCode() == 200,
                    "Edificio creado debe leerse en building-service");

            HttpResponse<String> schRes = post("/schedule_admin/schedules", """
                    {"id":"%s","name":"Horario Aceptacion","courtesyMinutes":10,"exitMarginMinutes":5,
                     "type":"CONTINUOUS","intervals":[{"start":"08:00","end":"16:00"}],
                     "days":["MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY","SATURDAY","SUNDAY"]}
                    """.formatted(schId));
            assertTrue(schRes.statusCode() == 200 || schRes.statusCode() == 201,
                    "Crear horario fallo: " + schRes.statusCode() + " " + schRes.body());
            assertTrue(get("/schedule_service/schedules/" + schId).statusCode() == 200,
                    "Horario creado debe leerse en schedule-service");

            HttpResponse<String> empRes = post("/employee_admin/employees", """
                    {"id":"%s","name":"Usuario Aceptacion","role":"EMPLOYEE",
                     "contact":{"email":"acc@empresa.com","phone":"+34 600 000 999"},
                     "contract":{"id":"CTR-ACC-01","scheduleId":"SCH-HOSPITAL-SHIFT","startDate":"2026-01-01","status":"ACTIVE"}}
                    """.formatted(empId));
            assertTrue(empRes.statusCode() == 200 || empRes.statusCode() == 201,
                    "Crear empleado fallo: " + empRes.statusCode() + " " + empRes.body());
            assertTrue(get("/employee_service/employees/" + empId).statusCode() == 200,
                    "Empleado creado debe leerse en employee-service");
            System.out.println("[PASS] Escenario 2: CRUD Catálogos (building, schedule, employee)");

            HttpResponse<String> trkRes = post("/tracking_service/events?event=" + empId + ";" + bldId + ";In", "");
            assertTrue(trkRes.statusCode() == 200 || trkRes.statusCode() == 201 || trkRes.statusCode() == 202,
                    "Fichaje In fallo: " + trkRes.statusCode());

            Thread.sleep(2000);
            HttpResponse<String> lakeRes = get("/storer/events");
            assertTrue(lakeRes.statusCode() == 200 && lakeRes.body().contains(empId),
                    "El fichaje debe persistirse en el Datalake (storer)");

            String today = LocalDate.now().toString();
            HttpResponse<String> dailyRes = get("/reporting_service/reports/daily?employeeId=" + empId + "&date=" + today);
            String compactDaily = dailyRes.body().replaceAll("\\s+", "");
            assertTrue(dailyRes.statusCode() == 200 && dailyRes.body().contains(empId),
                    "El Datamart debe generar el reporte diario de " + empId + ": " + dailyRes.body());
            assertTrue(compactDaily.contains("\"expectedMinutes\":480"),
                    "El reporte diario de " + empId + " debe calcular 480 minutos esperados para turno ROTATING: " + dailyRes.body());
            assertTrue(!dailyRes.body().contains("UNJUSTIFIED_ABSENCE"),
                    "El fichaje In debe haber llegado al Datamart evitando UNJUSTIFIED_ABSENCE: " + dailyRes.body());
            System.out.println("[PASS] Escenario 3: Flujo CQRS completo (Tracking -> ActiveMQ Topic -> Storer + Datamart)");
        } finally {
            delete("/employee_admin/employees/" + empId);
            delete("/schedule_admin/schedules/" + schId);
            delete("/building_admin/buildings/" + bldId);
        }
    }

    private static void testThreeScheduleModelsAndIncidents() throws Exception {
        String continuous = get("/schedule_service/schedules/SCH-OFFICE-CONTINUOUS").body();
        String split = get("/schedule_service/schedules/SCH-STORE-SPLIT").body();
        String rotating = get("/schedule_service/schedules/SCH-HOSPITAL-SHIFT").body();
        assertTrue(continuous.contains("CONTINUOUS"), "Falta horario CONTINUOUS");
        assertTrue(split.contains("SPLIT"), "Falta horario SPLIT");
        assertTrue(rotating.contains("ROTATING"), "Falta horario ROTATING");

        String sampleEmp = resolveSampleEmployeeId();
        String dateWithEvents = LocalDate.now().minusDays(1).toString();
        HttpResponse<String> report = get("/reporting_service/reports/daily?employeeId=" + sampleEmp + "&date=" + dateWithEvents);
        assertTrue(report.statusCode() == 200 && report.body().contains("actualMinutes"),
                "Reporte diario de " + sampleEmp + " debe devolver calculos: " + report.statusCode());
        System.out.println("[PASS] Escenario 4: Los 3 regimenes horarios (CONTINUOUS, SPLIT, ROTATING) y calculo de reporte");
    }

    private static void testMonthlyReport() throws Exception {
        String sampleEmp = resolveSampleEmployeeId();
        String month = YearMonth.now().toString();
        HttpResponse<String> monthly = get("/reporting_service/reports/monthly?employeeId=" + sampleEmp + "&month=" + month);
        assertTrue(monthly.statusCode() == 200, "Reporte mensual debe devolver 200, fue " + monthly.statusCode());
        assertTrue(monthly.body().contains("totalExpectedHours") && monthly.body().contains("totalActualHours"),
                "Reporte mensual debe contener totales agregados");
        System.out.println("[PASS] Escenario 5: Reporte Mensual agregado");
    }

    private static String resolveSampleEmployeeId() throws Exception {
        if (get("/employee_service/employees/emp-01").statusCode() == 200) return "emp-01";
        return "emp-001";
    }

    private static HttpResponse<String> get(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(GATEWAY + path)).GET().build();
        return CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> post(String path, String jsonBody) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(GATEWAY + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        return CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private static void delete(String path) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(GATEWAY + path)).DELETE().build();
            CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
        } catch (Exception ignored) {}
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) throw new AssertionError("FAIL: " + message);
    }
}
