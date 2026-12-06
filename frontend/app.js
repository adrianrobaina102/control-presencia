const API = {
    auth: 'http://localhost:8080/api/v1/auth_service',
    tracking: 'http://localhost:8080/api/v1/tracking_service',
    storer: 'http://localhost:8080/api/v1/storer',
    employees: 'http://localhost:8080/api/v1/employee_service',
    employeesAdmin: 'http://localhost:8080/api/v1/employee_admin',
    buildings: 'http://localhost:8080/api/v1/building_service',
    buildingsAdmin: 'http://localhost:8080/api/v1/building_admin',
    schedules: 'http://localhost:8080/api/v1/schedule_service',
    reporting: 'http://localhost:8080/api/v1/reporting_service'
};

let editingEmployeeId = null;
let editingBuildingId = null;
let editingScheduleId = null;
let isRegisterMode = false;

function notify(message, isError = false) {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.className = isError ? 'toast error' : 'toast';
    setTimeout(() => toast.classList.add('hidden'), 3500);
}

async function request(url, options = {}) {
    const res = await fetch(url, options);
    const text = await res.text();
    let data = text;
    try { data = JSON.parse(text); } catch (_) {}
    if (!res.ok) {
        throw new Error(typeof data === 'string' && data ? data : `HTTP ${res.status}`);
    }
    return data;
}

// Auth & Session
function getSession() {
    try {
        return JSON.parse(sessionStorage.getItem('cp_session'));
    } catch (_) {
        return null;
    }
}

function setSession(user) {
    sessionStorage.setItem('cp_session', JSON.stringify(user));
    applySession();
}

function clearSession() {
    sessionStorage.removeItem('cp_session');
    applySession();
}

function activateTab(tabName) {
    document.querySelectorAll('.tab').forEach(b => b.classList.toggle('active', b.dataset.tab === tabName));
    document.querySelectorAll('.panel').forEach(p => p.classList.toggle('active', p.id === `tab-${tabName}`));
}

function applySession() {
    const session = getSession();
    const authView = document.getElementById('auth-view');
    const appView = document.getElementById('app-view');
    const navTabs = document.getElementById('nav-tabs');
    const userBadge = document.getElementById('user-badge');
    const logoutBtn = document.getElementById('logout-btn');
    const remoteLink = document.getElementById('remote-link');

    if (!session) {
        authView.classList.remove('hidden');
        appView.classList.add('hidden');
        navTabs.classList.add('hidden');
        userBadge.classList.add('hidden');
        logoutBtn.classList.add('hidden');
        remoteLink.classList.remove('hidden');
        return;
    }

    authView.classList.add('hidden');
    appView.classList.remove('hidden');
    navTabs.classList.remove('hidden');
    userBadge.classList.remove('hidden');
    logoutBtn.classList.remove('hidden');
    remoteLink.classList.add('hidden');
    userBadge.textContent = `${session.id} (${session.role})`;

    const termEmp = document.getElementById('term-emp');
    if (termEmp) {
        if (session.role === 'ADMIN') {
            termEmp.disabled = false;
        } else {
            termEmp.value = session.id;
            termEmp.disabled = true;
        }
    }
    const swingCard = document.getElementById('admin-swing-card');
    if (swingCard) {
        swingCard.classList.toggle('hidden', session.role !== 'ADMIN');
    }

    let firstVisibleTab = null;
    document.querySelectorAll('.tab').forEach(btn => {
        const allowed = (btn.dataset.roles || '').split(',');
        const visible = allowed.includes(session.role);
        btn.classList.toggle('hidden', !visible);
        if (visible && !firstVisibleTab) firstVisibleTab = btn.dataset.tab;
    });

    activateTab(firstVisibleTab || 'terminal');
    loadEmployees();
    loadBuildings();
    if (session.role === 'ADMIN') loadSchedules();
}

document.getElementById('auth-toggle').addEventListener('click', () => {
    isRegisterMode = !isRegisterMode;
    document.getElementById('auth-title').textContent = isRegisterMode ? 'Activar cuenta' : 'Iniciar sesión';
    document.getElementById('auth-subtitle').textContent = isRegisterMode
        ? 'Introduce tu ID de empleado dado de alta y elige una contraseña.'
        : 'Accede con tu ID de empleado y contraseña.';
    document.getElementById('auth-submit').textContent = isRegisterMode ? 'Registrar' : 'Entrar';
    document.getElementById('auth-toggle').textContent = isRegisterMode ? 'Volver a Login' : 'Activar cuenta';
});

document.getElementById('auth-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('auth-id').value.trim();
    const password = document.getElementById('auth-password').value;
    const endpoint = isRegisterMode ? '/register' : '/login';
    try {
        const user = await request(`${API.auth}${endpoint}`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ id, password })
        });
        document.getElementById('auth-form').reset();
        setSession(user);
        notify(isRegisterMode ? `Cuenta ${user.id} activada` : `Bienvenido, ${user.id}`);
    } catch (err) {
        notify(`Error de acceso: ${err.message}`, true);
    }
});

document.getElementById('logout-btn').addEventListener('click', () => {
    clearSession();
    notify('Sesión cerrada');
});

// Tabs
document.querySelectorAll('.tab').forEach(btn => {
    btn.addEventListener('click', () => activateTab(btn.dataset.tab));
});

// Fichaje remoto y torno físico Swing
async function sendTrackingEvent(emp, bld, type, outputEl) {
    const eventPayload = `${emp};${bld};${type}`;
    try {
        const res = await request(`${API.tracking}/events?event=${encodeURIComponent(eventPayload)}`, { method: 'POST' });
        outputEl.textContent = typeof res === 'string' ? res : JSON.stringify(res, null, 2);
        outputEl.classList.remove('hidden');
        notify(`Fichaje enviado: ${eventPayload}`);
    } catch (err) {
        notify(`Error al fichar: ${err.message}`, true);
    }
}

document.getElementById('checkin-form').addEventListener('submit', (e) => {
    e.preventDefault();
    const emp = document.getElementById('term-emp').value.trim();
    const bld = document.getElementById('term-bld').value.trim();
    const type = document.getElementById('term-type').value;
    sendTrackingEvent(emp, bld, type, document.getElementById('term-result'));
});

document.getElementById('swing-open-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const bld = document.getElementById('swing-bld').value.trim() || 'bld-01';
    try {
        await request(`${API.tracking}/swing?buildingId=${encodeURIComponent(bld)}`, { method: 'POST' });
        notify(`Torno físico abierto para ${bld}`);
    } catch (err) {
        notify(`Error al abrir torno: ${err.message}`, true);
    }
});

// Empleados CRUD
async function loadEmployees() {
    const tbody = document.getElementById('employees-tbody');
    const datalist = document.getElementById('employees-datalist');
    try {
        const list = await request(`${API.employees}/employees`);
        tbody.innerHTML = '';
        datalist.innerHTML = '';
        list.forEach(emp => {
            const opt = document.createElement('option');
            opt.value = emp.id;
            opt.label = emp.name;
            datalist.appendChild(opt);

            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td><code>${emp.id}</code></td>
                <td>${emp.name}</td>
                <td>${emp.role ?? ''}</td>
                <td><code>${emp.contract?.scheduleId ?? ''}</code></td>
                <td class="actions">
                    <button class="btn" data-edit="${emp.id}">Editar</button>
                    <button class="btn danger" data-del="${emp.id}">Borrar</button>
                </td>
            `;
            tr.querySelector('[data-edit]').addEventListener('click', () => fillEmployeeForm(emp));
            tr.querySelector('[data-del]').addEventListener('click', () => deleteEmployee(emp.id));
            tbody.appendChild(tr);
        });
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="5">No disponible (${err.message})</td></tr>`;
    }
}

function fillEmployeeForm(emp) {
    editingEmployeeId = emp.id;
    document.getElementById('emp-form-title').textContent = `Editar ${emp.id}`;
    document.getElementById('emp-id').value = emp.id;
    document.getElementById('emp-id').disabled = true;
    document.getElementById('emp-name').value = emp.name ?? '';
    document.getElementById('emp-email').value = emp.contact?.email ?? '';
    document.getElementById('emp-phone').value = emp.contact?.phone ?? '';
    document.getElementById('emp-role').value = emp.role ?? 'EMPLOYEE';
    document.getElementById('emp-ctr-id').value = emp.contract?.id ?? '';
    document.getElementById('emp-sch-id').value = emp.contract?.scheduleId ?? '';
    document.getElementById('emp-ctr-start').value = emp.contract?.startDate ?? '';
}

function resetEmployeeForm() {
    editingEmployeeId = null;
    document.getElementById('emp-form-title').textContent = 'Nuevo Empleado';
    document.getElementById('emp-id').disabled = false;
    document.getElementById('employee-form').reset();
}

async function deleteEmployee(id) {
    try {
        await request(`${API.employeesAdmin}/employees/${encodeURIComponent(id)}`, { method: 'DELETE' });
        notify(`Empleado ${id} eliminado`);
        loadEmployees();
    } catch (err) {
        notify(`Error al eliminar: ${err.message}`, true);
    }
}

document.getElementById('emp-reset').addEventListener('click', resetEmployeeForm);
document.getElementById('reload-employees').addEventListener('click', loadEmployees);
document.getElementById('employee-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('emp-id').value.trim();
    const body = {
        id,
        name: document.getElementById('emp-name').value.trim(),
        contact: {
            email: document.getElementById('emp-email').value.trim(),
            phone: document.getElementById('emp-phone').value.trim()
        },
        role: document.getElementById('emp-role').value,
        contract: {
            id: document.getElementById('emp-ctr-id').value.trim(),
            scheduleId: document.getElementById('emp-sch-id').value.trim(),
            startDate: document.getElementById('emp-ctr-start').value,
            status: 'ACTIVE'
        }
    };
    try {
        if (editingEmployeeId) {
            await request(`${API.employeesAdmin}/employees/${encodeURIComponent(editingEmployeeId)}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(body)
            });
            notify(`Empleado ${id} actualizado`);
        } else {
            await request(`${API.employeesAdmin}/employees`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(body)
            });
            notify(`Empleado ${id} creado`);
        }
        resetEmployeeForm();
        loadEmployees();
    } catch (err) {
        notify(`Error al guardar empleado: ${err.message}`, true);
    }
});

// Edificios CRUD
async function loadBuildings() {
    const tbody = document.getElementById('buildings-tbody');
    const datalist = document.getElementById('buildings-datalist');
    const swingSelect = document.getElementById('swing-bld');
    try {
        const list = await request(`${API.buildings}/buildings`);
        tbody.innerHTML = '';
        datalist.innerHTML = '';
        if (swingSelect) swingSelect.innerHTML = '';
        list.forEach(bld => {
            const opt = document.createElement('option');
            opt.value = bld.id;
            opt.label = bld.name;
            datalist.appendChild(opt);

            if (swingSelect) {
                const selOpt = document.createElement('option');
                selOpt.value = bld.id;
                selOpt.textContent = `${bld.id} — ${bld.name}`;
                swingSelect.appendChild(selOpt);
            }

            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td><code>${bld.id}</code></td>
                <td>${bld.name}</td>
                <td>${bld.address ?? ''}</td>
                <td>${bld.active ? 'Sí' : 'No'}</td>
                <td class="actions">
                    <button class="btn" data-edit="${bld.id}">Editar</button>
                    <button class="btn danger" data-del="${bld.id}">Borrar</button>
                </td>
            `;
            tr.querySelector('[data-edit]').addEventListener('click', () => fillBuildingForm(bld));
            tr.querySelector('[data-del]').addEventListener('click', () => deleteBuilding(bld.id));
            tbody.appendChild(tr);
        });
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="5">No disponible (${err.message})</td></tr>`;
    }
}

function fillBuildingForm(bld) {
    editingBuildingId = bld.id;
    document.getElementById('bld-form-title').textContent = `Editar ${bld.id}`;
    document.getElementById('bld-id').value = bld.id;
    document.getElementById('bld-id').disabled = true;
    document.getElementById('bld-name').value = bld.name ?? '';
    document.getElementById('bld-address').value = bld.address ?? '';
    document.getElementById('bld-org-id').value = bld.organization?.id ?? '';
    document.getElementById('bld-org-name').value = bld.organization?.name ?? '';
    document.getElementById('bld-org-tax').value = bld.organization?.taxId ?? '';
    document.getElementById('bld-active').checked = Boolean(bld.active);
}

function resetBuildingForm() {
    editingBuildingId = null;
    document.getElementById('bld-form-title').textContent = 'Nuevo Edificio';
    document.getElementById('bld-id').disabled = false;
    document.getElementById('building-form').reset();
    document.getElementById('bld-active').checked = true;
}

async function deleteBuilding(id) {
    try {
        await request(`${API.buildingsAdmin}/buildings/${encodeURIComponent(id)}`, { method: 'DELETE' });
        notify(`Edificio ${id} eliminado`);
        loadBuildings();
    } catch (err) {
        notify(`Error al eliminar edificio: ${err.message}`, true);
    }
}

document.getElementById('bld-reset').addEventListener('click', resetBuildingForm);
document.getElementById('reload-buildings').addEventListener('click', loadBuildings);
document.getElementById('building-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('bld-id').value.trim();
    const body = {
        id,
        name: document.getElementById('bld-name').value.trim(),
        address: document.getElementById('bld-address').value.trim(),
        organization: {
            id: document.getElementById('bld-org-id').value.trim(),
            name: document.getElementById('bld-org-name').value.trim(),
            taxId: document.getElementById('bld-org-tax').value.trim()
        },
        active: document.getElementById('bld-active').checked
    };
    try {
        if (editingBuildingId) {
            await request(`${API.buildingsAdmin}/buildings/${encodeURIComponent(editingBuildingId)}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(body)
            });
            notify(`Edificio ${id} actualizado`);
        } else {
            await request(`${API.buildingsAdmin}/buildings`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(body)
            });
            notify(`Edificio ${id} creado`);
        }
        resetBuildingForm();
        loadBuildings();
    } catch (err) {
        notify(`Error al guardar edificio: ${err.message}`, true);
    }
});

// Horarios CRUD
async function loadSchedules() {
    const tbody = document.getElementById('schedules-tbody');
    try {
        const list = await request(`${API.schedules}/schedules`);
        tbody.innerHTML = '';
        list.forEach(sch => {
            const tr = document.createElement('tr');
            const intervals = (sch.intervals ?? []).map(i => `${i.start}-${i.end}`).join(', ');
            tr.innerHTML = `
                <td><code>${sch.id}</code></td>
                <td>${sch.name ?? sch.description ?? ''}</td>
                <td>${sch.type ?? ''}</td>
                <td>${intervals}</td>
                <td class="actions">
                    <button class="btn" data-edit="${sch.id}">Editar</button>
                    <button class="btn danger" data-del="${sch.id}">Borrar</button>
                </td>
            `;
            tr.querySelector('[data-edit]').addEventListener('click', () => fillScheduleForm(sch));
            tr.querySelector('[data-del]').addEventListener('click', () => deleteSchedule(sch.id));
            tbody.appendChild(tr);
        });
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="5">No disponible (${err.message})</td></tr>`;
    }
}

function fillScheduleForm(sch) {
    editingScheduleId = sch.id;
    document.getElementById('sch-form-title').textContent = `Editar ${sch.id}`;
    document.getElementById('sch-id').value = sch.id;
    document.getElementById('sch-id').disabled = true;
    document.getElementById('sch-name').value = sch.name ?? '';
    document.getElementById('sch-type').value = sch.type ?? 'CONTINUOUS';
    document.getElementById('sch-courtesy').value = sch.courtesyMinutes ?? 10;
    document.getElementById('sch-exit-margin').value = sch.exitMarginMinutes ?? 5;
    const firstInterval = (sch.intervals ?? [])[0];
    document.getElementById('sch-start').value = (firstInterval?.start ?? '08:00').slice(0, 5);
    document.getElementById('sch-end').value = (firstInterval?.end ?? '16:00').slice(0, 5);
    document.getElementById('sch-days').value = (sch.days ?? []).join(',');
}

function resetScheduleForm() {
    editingScheduleId = null;
    document.getElementById('sch-form-title').textContent = 'Nuevo Horario';
    document.getElementById('sch-id').disabled = false;
    document.getElementById('schedule-form').reset();
}

async function deleteSchedule(id) {
    try {
        await request(`${API.schedules}/schedules/${encodeURIComponent(id)}`, { method: 'DELETE' });
        notify(`Horario ${id} eliminado`);
        loadSchedules();
    } catch (err) {
        notify(`Error al eliminar horario: ${err.message}`, true);
    }
}

document.getElementById('sch-reset').addEventListener('click', resetScheduleForm);
document.getElementById('reload-schedules').addEventListener('click', loadSchedules);
document.getElementById('schedule-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('sch-id').value.trim();
    const start = document.getElementById('sch-start').value;
    const end = document.getElementById('sch-end').value;
    const body = {
        id,
        name: document.getElementById('sch-name').value.trim(),
        courtesyMinutes: Number(document.getElementById('sch-courtesy').value || 0),
        exitMarginMinutes: Number(document.getElementById('sch-exit-margin').value || 0),
        intervals: [{
            start: start.length === 5 ? `${start}:00` : start,
            end: end.length === 5 ? `${end}:00` : end
        }],
        type: document.getElementById('sch-type').value,
        days: document.getElementById('sch-days').value.split(',').map(d => d.trim()).filter(Boolean)
    };
    try {
        if (editingScheduleId) {
            await request(`${API.schedules}/schedules/${encodeURIComponent(editingScheduleId)}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(body)
            });
            notify(`Horario ${id} actualizado`);
        } else {
            await request(`${API.schedules}/schedules`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(body)
            });
            notify(`Horario ${id} creado`);
        }
        resetScheduleForm();
        loadSchedules();
    } catch (err) {
        notify(`Error al guardar horario: ${err.message}`, true);
    }
});

// Reportes visuales & Eventos en tabla
function renderReport(summaryCards, rows) {
    const summaryEl = document.getElementById('report-summary');
    const wrapEl = document.getElementById('report-table-wrap');
    const tbody = document.getElementById('report-tbody');

    summaryEl.innerHTML = summaryCards.map(c => `
        <div class="kpi-card">
            <div class="kpi-label">${c.label}</div>
            <div class="kpi-value">${c.value}</div>
        </div>
    `).join('');
    summaryEl.classList.remove('hidden');

    tbody.innerHTML = rows.map(r => `
        <tr>
            <td><code>${r.date}</code></td>
            <td>${r.actualMinutes}</td>
            <td>${r.expectedMinutes}</td>
            <td>${r.balanceMinutes}</td>
            <td>${(r.incidents ?? []).join(', ') || '—'}</td>
        </tr>
    `).join('');
    wrapEl.classList.remove('hidden');
}

document.getElementById('btn-daily').addEventListener('click', async () => {
    const emp = document.getElementById('rep-emp').value.trim();
    const date = document.getElementById('rep-date').value;
    try {
        const data = await request(`${API.reporting}/reports/daily?employeeId=${encodeURIComponent(emp)}&date=${encodeURIComponent(date)}`);
        renderReport([
            { label: 'Empleado', value: data.employeeId },
            { label: 'Min. reales', value: data.actualMinutes },
            { label: 'Min. esperados', value: data.expectedMinutes },
            { label: 'Balance (min)', value: data.balanceMinutes }
        ], [data]);
    } catch (err) {
        notify(`Error en reporte diario: ${err.message}`, true);
    }
});

document.getElementById('btn-monthly').addEventListener('click', async () => {
    const emp = document.getElementById('rep-emp').value.trim();
    const month = document.getElementById('rep-month').value.trim();
    try {
        const data = await request(`${API.reporting}/reports/monthly?employeeId=${encodeURIComponent(emp)}&month=${encodeURIComponent(month)}`);
        renderReport([
            { label: 'Horas esperadas', value: `${data.totalExpectedHours}h` },
            { label: 'Horas reales', value: `${data.totalActualHours}h` },
            { label: 'Retraso total', value: `${data.totalDelayMinutes} min` },
            { label: 'Días ausentes', value: data.daysAbsent }
        ], data.reportList ?? []);
    } catch (err) {
        notify(`Error en reporte mensual: ${err.message}`, true);
    }
});

document.getElementById('reload-events').addEventListener('click', async () => {
    const tbody = document.getElementById('events-tbody');
    try {
        const raw = await request(`${API.storer}/events`);
        const lines = (typeof raw === 'string' ? raw : '').split(/\r?\n/).map(l => l.trim()).filter(Boolean);
        if (!lines.length) {
            tbody.innerHTML = '<tr><td colspan="4" class="muted">No hay eventos registrados.</td></tr>';
            return;
        }
        tbody.innerHTML = lines.reverse().map(line => {
            let parts;
            try {
                parts = JSON.parse(line);
            } catch (_) {
                parts = line.split(';');
            }
            const [ts = '', emp = '', bld = '', type = ''] = Array.isArray(parts) ? parts : [];
            const badgeClass = type.toLowerCase() === 'in' ? 'in' : 'out';
            const formattedTs = ts.replace('T', ' ').split('.')[0];
            return `
                <tr>
                    <td><code>${formattedTs}</code></td>
                    <td><code>${emp}</code></td>
                    <td>${bld}</td>
                    <td><span class="badge ${badgeClass}">${type}</span></td>
                </tr>
            `;
        }).join('');
    } catch (err) {
        notify(`Error al cargar eventos: ${err.message}`, true);
    }
});

applySession();
