import random
from datetime import date, timedelta
from locust import HttpUser, task, between


EMPLOYEES = [f"emp-{i:03d}" for i in range(1, 501)]
PLACES = [f"bld-{i:03d}" for i in range(1, 21)]
TYPES = ["In", "Out"]


class ControlPresenciaUser(HttpUser):
    wait_time = between(0.2, 0.8)

    @task(3)
    def list_employees(self):
        self.client.get("/api/v1/employee_service/employees", name="GET /employees")

    @task(2)
    def list_buildings(self):
        self.client.get("/api/v1/building_service/buildings", name="GET /buildings")

    @task(2)
    def list_schedules(self):
        self.client.get("/api/v1/schedule_service/schedules", name="GET /schedules")

    @task(2)
    def daily_report(self):
        emp = random.choice(EMPLOYEES)
        target_day = (date.today() - timedelta(days=random.randint(0, 29))).isoformat()
        self.client.get(
            f"/api/v1/reporting_service/reports/daily?employeeId={emp}&date={target_day}",
            name="GET /reports/daily",
        )

    @task(1)
    def monthly_report(self):
        emp = random.choice(EMPLOYEES)
        month = date.today().strftime("%Y-%m")
        self.client.get(
            f"/api/v1/reporting_service/reports/monthly?employeeId={emp}&month={month}",
            name="GET /reports/monthly",
        )

    @task(2)
    def register_presence(self):
        emp = random.choice(EMPLOYEES)
        place = random.choice(PLACES)
        kind = random.choice(TYPES)
        self.client.post(
            "/api/v1/tracking_service/events",
            params={"event": f"{emp};{place};{kind}"},
            name="POST /tracking/events",
        )
