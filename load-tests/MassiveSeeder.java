import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

public class MassiveSeeder {
    private static final int EMPLOYEES = 500;
    private static final int BUILDINGS = 20;
    private static final int DAYS = 30;
    private static final List<String> SCHEDULES = List.of(
            "SCH-OFFICE-CONTINUOUS", "SCH-STORE-SPLIT", "SCH-HOSPITAL-SHIFT"
    );

    public static void main(String[] args) throws Exception {
        long start = System.currentTimeMillis();
        seedEmployees("backend/employee-service/employees.db");
        seedBuildings("backend/building-service/buildings.db");
        int events = seedDatamartAndDatalake("reporting.db", Path.of("store"));
        long elapsed = System.currentTimeMillis() - start;
        System.out.printf("Seeding masivo completado en %d ms: %d empleados, %d edificios, %d eventos (%d dias).%n",
                elapsed, EMPLOYEES, BUILDINGS, events, DAYS);
    }

    private static void seedEmployees(String dbPath) throws Exception {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath)) {
            try (Statement st = conn.createStatement()) {
                st.execute("PRAGMA journal_mode=WAL;");
                st.execute("""
                        CREATE TABLE IF NOT EXISTS contracts (
                            id TEXT PRIMARY KEY, schedule_id TEXT NOT NULL,
                            start_date TEXT NOT NULL, end_date TEXT, status TEXT NOT NULL
                        );""");
                st.execute("""
                        CREATE TABLE IF NOT EXISTS employees (
                            id TEXT PRIMARY KEY, name TEXT NOT NULL, email TEXT NOT NULL,
                            phone TEXT NOT NULL, role TEXT NOT NULL, contract_id TEXT NOT NULL,
                            FOREIGN KEY (contract_id) REFERENCES contracts(id)
                        );""");
            }
            conn.setAutoCommit(false);
            try (PreparedStatement psCtr = conn.prepareStatement(
                    "INSERT OR IGNORE INTO contracts (id, schedule_id, start_date, end_date, status) VALUES (?, ?, ?, ?, ?)");
                 PreparedStatement psEmp = conn.prepareStatement(
                         "INSERT OR IGNORE INTO employees (id, name, email, phone, role, contract_id) VALUES (?, ?, ?, ?, ?, ?)")) {
                for (int i = 1; i <= EMPLOYEES; i++) {
                    String empId = String.format("emp-%03d", i);
                    String ctrId = String.format("CTR-MASS-%03d", i);
                    psCtr.setString(1, ctrId);
                    psCtr.setString(2, SCHEDULES.get(i % SCHEDULES.size()));
                    psCtr.setString(3, "2026-01-01");
                    psCtr.setString(4, null);
                    psCtr.setString(5, "ACTIVE");
                    psCtr.addBatch();

                    psEmp.setString(1, empId);
                    psEmp.setString(2, "Empleado Masivo " + i);
                    psEmp.setString(3, "emp" + i + "@empresa.com");
                    psEmp.setString(4, String.format("+34 600 %03d %03d", i / 100, i % 1000));
                    psEmp.setString(5, i % 10 == 0 ? "MANAGER" : "EMPLOYEE");
                    psEmp.setString(6, ctrId);
                    psEmp.addBatch();
                }
                psCtr.executeBatch();
                psEmp.executeBatch();
            }
            conn.commit();
        }
    }

    private static void seedBuildings(String dbPath) throws Exception {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath)) {
            try (Statement st = conn.createStatement()) {
                st.execute("PRAGMA journal_mode=WAL;");
                st.execute("""
                        CREATE TABLE IF NOT EXISTS buildings (
                            id TEXT PRIMARY KEY, name TEXT NOT NULL, address TEXT NOT NULL,
                            org_id TEXT NOT NULL, org_name TEXT NOT NULL, org_tax_id TEXT NOT NULL,
                            active INTEGER NOT NULL
                        );""");
            }
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT OR IGNORE INTO buildings (id, name, address, org_id, org_name, org_tax_id, active) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                for (int i = 1; i <= BUILDINGS; i++) {
                    ps.setString(1, String.format("bld-%03d", i));
                    ps.setString(2, "Sede Masiva " + i);
                    ps.setString(3, "Calle Prueba " + i);
                    ps.setString(4, "ORG-01");
                    ps.setString(5, "Empresa Demo S.L.");
                    ps.setString(6, "B12345678");
                    ps.setInt(7, 1);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit();
        }
    }

    private static int seedDatamartAndDatalake(String dbPath, Path storeDir) throws Exception {
        int count = 0;
        LocalDate today = LocalDate.now();
        ZoneId zone = ZoneId.systemDefault();
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath)) {
            try (Statement st = conn.createStatement()) {
                st.execute("PRAGMA journal_mode=WAL;");
                st.execute("""
                        CREATE TABLE IF NOT EXISTS tracking_events (
                            ts TEXT NOT NULL, employee_id TEXT NOT NULL, place TEXT NOT NULL,
                            type TEXT NOT NULL, event_date TEXT NOT NULL,
                            UNIQUE(ts, employee_id, place, type)
                        );""");
                st.execute("CREATE INDEX IF NOT EXISTS idx_tracking_emp_date ON tracking_events(employee_id, event_date);");
            }
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT OR IGNORE INTO tracking_events (ts, employee_id, place, type, event_date) VALUES (?, ?, ?, ?, ?)")) {
                for (int d = 0; d < DAYS; d++) {
                    LocalDate date = today.minusDays(d);
                    Path logFile = storeDir.resolve(String.valueOf(date.getYear()))
                            .resolve(String.format("%02d", date.getMonthValue()))
                            .resolve(String.format("%04d%02d%02d.jsonl", date.getYear(), date.getMonthValue(), date.getDayOfMonth()));
                    Files.createDirectories(logFile.getParent());
                    try (BufferedWriter writer = Files.newBufferedWriter(logFile)) {
                        for (int e = 1; e <= EMPLOYEES; e++) {
                            String empId = String.format("emp-%03d", e);
                            String place = "Sede Masiva " + ((e % BUILDINGS) + 1);
                            String tsIn = date.atTime(LocalTime.of(8, (e % 15))).atZone(zone).toInstant().toString();
                            String tsOut = date.atTime(LocalTime.of(16, (e % 15))).atZone(zone).toInstant().toString();
                            addEvent(ps, writer, tsIn, empId, place, "In", date.toString());
                            addEvent(ps, writer, tsOut, empId, place, "Out", date.toString());
                            count += 2;
                        }
                    }
                    ps.executeBatch();
                }
            }
            conn.commit();
        }
        return count;
    }

    private static void addEvent(PreparedStatement ps, BufferedWriter writer,
                                 String ts, String empId, String place, String type, String eventDate)
            throws Exception {
        ps.setString(1, ts);
        ps.setString(2, empId);
        ps.setString(3, place);
        ps.setString(4, type);
        ps.setString(5, eventDate);
        ps.addBatch();
        writer.write(String.format("[\"%s\",\"%s\",\"%s\",\"%s\"]%n", ts, empId, place, type));
    }
}
