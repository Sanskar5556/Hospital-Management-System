
const API = 'api';
const content = document.getElementById('content');

const titles = {
  dashboard: 'Dashboard',
  patients: 'Patients',
  doctors: 'Doctors',
  appointments: 'Appointments',
  bills: 'Billing'
};

const state = { page: 'dashboard', data: {} };

document.getElementById('today').textContent =
  new Intl.DateTimeFormat(undefined, {
    weekday: 'short',
    month: 'short',
    day: 'numeric'
  }).format(new Date());

async function request(path, options = {}) {
  const response = await fetch(`${API}/${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {})
    },
    ...options
  });

  const data = response.status === 204
    ? null
    : await response.json().catch(() => null);

  if (!response.ok)
    throw new Error(data?.message || `Request failed (${response.status})`);

  return data;
}

function esc(value) {
  return String(value ?? '—').replace(/[&<>"']/g, c => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
  }[c]));
}

function toast(message, error = false) {
  const el = document.getElementById('toast');
  el.textContent = message;
  el.className = error ? 'show error' : 'show';

  clearTimeout(toast.timer);
  toast.timer = setTimeout(() => el.className = '', 3000);
}

function badge(value) {
  const v = String(value || '').toLowerCase();
  return `<span class="badge badge-${esc(v)}">${esc(value || '—')}</span>`;
}

function setPage(page) {
  state.page = page;

  document.querySelectorAll('.nav-item').forEach(b =>
    b.classList.toggle('active', b.dataset.page === page)
  );

  document.getElementById('page-title').textContent = titles[page];
  document.getElementById('crumb').textContent = page.toUpperCase();

  loadPage();
}

document.getElementById('navigation').addEventListener('click', e => {
  const button = e.target.closest('[data-page]');
  if (button) setPage(button.dataset.page);
});

async function loadPage() {
  content.innerHTML = '<div class="loading">Loading workspace…</div>';

  try {
    if (state.page === 'dashboard')
      await renderDashboard();
    else
      await renderModule(state.page);

  } catch (error) {
    content.innerHTML =
      `<div class="error-box">${esc(error.message)}. Check that the web app is running and the database connection is available.</div>`;
  }
}

async function renderDashboard() {
  const stats = await request('dashboard');

  content.innerHTML = `
    <div class="welcome">
      <div>
        <h2>Good day, welcome back</h2>
        <p>Here is the current overview of your hospital operations.</p>
      </div>
      <button class="secondary-btn" id="refresh">↻ &nbsp;Refresh data</button>
    </div>

    <div class="cards">
      ${statCard('Total patients', stats.patients, '♙', 'teal', 'Registered patients')}
      ${statCard('Medical staff', stats.doctors, '⚕', 'blue', 'Active doctors')}
      ${statCard('Appointments', stats.appointments, '▣', 'violet', 'All recorded appointments')}
      ${statCard('Pending bills', stats.pendingBills, '▤', 'amber', 'Awaiting payment')}
    </div>

    <div class="panel">
      <div class="panel-head">
        <div>
          <h3>Quick actions</h3>
          <p>Jump into a common task</p>
        </div>
      </div>
      <div class="panel-body">
        <div class="quick-grid">
          ${quickCard('＋', 'Register a patient', 'Add patient details', 'patients')}
          ${quickCard('＋', 'Add a doctor', 'Update your medical directory', 'doctors')}
          ${quickCard('▣', 'Book an appointment', 'Schedule a patient visit', 'appointments')}
        </div>
      </div>
    </div>
  `;

  document.getElementById('refresh').onclick = loadPage;

  content.querySelectorAll('[data-quick]').forEach(el =>
    el.onclick = () => {
      setPage(el.dataset.quick);
      if (el.dataset.quick !== 'dashboard')
        setTimeout(() => document.getElementById('add-record')?.click(), 0);
    }
  );
}

function statCard(label, num, icon, color, note) {
  return `
    <article class="stat-card">
      <div class="stat-top">${label}
        <span class="stat-icon icon-${color}">${icon}</span>
      </div>
      <div class="stat-number">${esc(num)}</div>
      <div class="stat-note">${note}</div>
    </article>
  `;
}

function quickCard(icon, title, note, page) {
  return `
    <button class="quick-card" data-quick="${page}">
      <span class="quick-icon">${icon}</span>
      <b>${title}</b>
      <span>${note}</span>
    </button>
  `;
}

const configs = {
  patients: {
    endpoint: 'patients',
    title: 'Patient directory',
    add: 'Add patient',
    search: 'Search by ID, name or phone',
    columns: [
      ['ID', x => `#${x.patientId}`],
      ['Patient', x => esc(x.name)],
      ['Age', x => esc(x.age)],
      ['Gender', x => esc(x.gender)],
      ['Phone', x => esc(x.phone)],
      ['Email', x => esc(x.email)],
      ['Address', x => esc(x.address)]
    ],
    fields: [
      ['name', 'Full name', 'text', true],
      ['age', 'Age', 'number', true],
      ['gender', 'Gender', 'select', true, ['Female', 'Male', 'Other']],
      ['phone', 'Phone number', 'tel', true],
      ['email', 'Email address', 'email', false],
      ['address', 'Address', 'textarea', false, 'full']
    ]
  },

  doctors: {
    endpoint: 'doctors',
    title: 'Doctor directory',
    add: 'Add doctor',
    search: 'Search by ID, name or phone',
    columns: [
      ['ID', x => `#${x.doctorId}`],
      ['Doctor', x => esc(x.name)],
      ['Specialization', x => esc(x.specialization)],
      ['Phone', x => esc(x.phone)],
      ['Email', x => esc(x.email)],
      ['Consultation fee', x => esc(x.consultationFee)],
      ['Availability', x => badge(x.availability)]
    ],
    fields: [
      ['name', 'Full name', 'text', true],
      ['specialization', 'Specialization', 'text', true],
      ['phone', 'Phone number', 'tel', true],
      ['email', 'Email address', 'email', false],
      ['consultationFee', 'Consultation fee', 'number', true],
      ['availability', 'Availability', 'select', true, ['AVAILABLE', 'UNAVAILABLE']]
    ]
  },

  appointments: {
    endpoint: 'appointments',
    title: 'Appointment schedule',
    add: 'Book appointment',
    search: 'Search appointment ID or reason',
    columns: [
      ['ID', x => `#${x.appointmentId}`],
      ['Patient ID', x => `#${x.patientId}`],
      ['Doctor ID', x => `#${x.doctorId}`],
      ['Date & time', x => esc(formatDate(x.appointmentDateTime))],
      ['Reason', x => esc(x.reason)],
      ['Status', x => badge(x.status)]
    ],
    fields: [
      ['patientId', 'Patient', 'select', true, 'patients'],
      ['doctorId', 'Doctor', 'select', true, 'doctors'],
      ['appointmentDateTime', 'Date & time', 'datetime-local', true],
      ['reason', 'Visit reason', 'textarea', true, 'full']
    ]
  },

  bills: {
    endpoint: 'bills',
    title: 'Billing records',
    add: 'Generate bill',
    search: 'Search by bill or appointment ID',
    columns: [
      ['Bill ID', x => `#${x.billId}`],
      ['Appointment ID', x => `#${x.appointmentId}`],
      ['Amount', x => esc(x.amount)],
      ['Payment status', x => badge(x.paymentStatus)],
      ['Payment date', x => esc(x.paymentDate || '—')],
      ['Generated', x => esc(formatDate(x.generatedAt))]
    ],
    fields: [
      ['appointmentId', 'Appointment ID', 'number', true],
      ['amount', 'Amount', 'number', true]
    ]
  }
};

function formatDate(value) {
  if (!value) return '—';

  const d = new Date(value);

  return Number.isNaN(d.getTime())
    ? value
    : d.toLocaleString();
}

async function renderModule(page) {
  const cfg = configs[page];

  const [rows, extra] = await Promise.all([
    request(cfg.endpoint),

    page === 'appointments'
      ? request('patients').then(async patients => ({
          patients,
          doctors: await request('doctors')
        }))
      : Promise.resolve(null)
  ]);

  state.data[page] = rows;

  if (extra) state.data.lookup = extra;

  content.innerHTML = `
    <div class="page-heading">
      <div>
        <h2>${cfg.title}</h2>
        <p>${rows.length} ${rows.length === 1 ? 'record' : 'records'} in this workspace</p>
      </div>
      <button id="add-record" class="primary-btn">＋ &nbsp;${cfg.add}</button>
    </div>

    <div class="toolbar">
      <div class="search-wrap">
        <input id="search" class="search-input"
          placeholder="${cfg.search}" autocomplete="off">
      </div>

      ${page === 'doctors'
        ? '<select id="specialization" class="filter-select"><option value="">All specializations</option></select>'
        : ''}

      ${page === 'appointments'
        ? '<select id="patient-filter" class="filter-select"><option value="">All patients</option></select><select id="doctor-filter" class="filter-select"><option value="">All doctors</option></select>'
        : ''}

      ${page === 'bills'
        ? '<select id="status-filter" class="filter-select"><option value="">All payment statuses</option><option>PAID</option><option>PENDING</option></select>'
        : ''}
    </div>

    <div class="panel">
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              ${cfg.columns.map(([label]) => `<th>${label}</th>`).join('')}
              <th>Actions</th>
            </tr>
          </thead>
          <tbody id="table-body"></tbody>
        </table>
      </div>
    </div>
  `;

  if (page === 'appointments') {
    populate('patient-filter', extra.patients, 'patientId', 'name');
    populate('doctor-filter', extra.doctors, 'doctorId', 'name');
  }

  if (page === 'doctors') {
    [...new Set(rows.map(x => x.specialization).filter(Boolean))]
      .sort()
      .forEach(value => addOption('specialization', value, value));
  }

  document.getElementById('add-record').onclick = () => openForm(page);

  document.getElementById('search').addEventListener('input', filterRows);

  document.getElementById('specialization')
    ?.addEventListener('change', filterRows);

  ['patient-filter', 'doctor-filter', 'status-filter'].forEach(id =>
    document.getElementById(id)?.addEventListener('change', reloadServiceFilter)
  );

  content.querySelector('tbody').addEventListener('click', onTableAction);

  drawRows(rows);
}

function populate(id, rows, value, label) {
  rows.forEach(x => addOption(id, x[value], `${x[value]} · ${x[label]}`));
}

function addOption(id, value, label) {
  const option = document.createElement('option');
  option.value = value;
  option.textContent = label;
  document.getElementById(id).append(option);
}

async function reloadServiceFilter() {
  const page = state.page;
  let path = configs[page].endpoint;

  if (page === 'appointments') {
    const patient = document.getElementById('patient-filter').value;
    const doctor = document.getElementById('doctor-filter').value;

    const params = new URLSearchParams();

    if (patient) params.set('patientId', patient);
    if (doctor) params.set('doctorId', doctor);

    if (params.size) path += `?${params}`;

  } else if (page === 'bills') {
    const status = document.getElementById('status-filter').value;

    if (status) path += `?status=${encodeURIComponent(status)}`;
  }

  try {
    state.data[page] = await request(path);
    filterRows();
  } catch (error) {
    toast(error.message, true);
  }
}

function filterRows() {
  const page = state.page;
  const query = document.getElementById('search').value.trim().toLowerCase();

  let rows = state.data[page] || [];

  if (query) {
    rows = rows.filter(x =>
      Object.values(x).some(v =>
        String(v ?? '').toLowerCase().includes(query)
      )
    );
  }

  if (page === 'doctors') {
    const value = document.getElementById('specialization').value;

    if (value)
      rows = rows.filter(x => x.specialization === value);
  }

  drawRows(rows);
}

function drawRows(rows) {
  const cfg = configs[state.page];
  const body = document.getElementById('table-body');

  if (!body) return;

  body.innerHTML = rows.length
    ? rows.map(row => `
        <tr>
          ${cfg.columns.map(([, render]) => `<td>${render(row)}</td>`).join('')}

          <td>
            <div class="table-actions">

              ${state.page === 'bills'
                ? `<button class="secondary-btn"
                    data-action="status"
                    data-id="${row.billId}">
                    ${row.paymentStatus === 'PAID' ? 'Mark pending' : 'Mark paid'}
                  </button>`

                : state.page === 'appointments'
                  ? String(row.status).toUpperCase() === 'SCHEDULED'
                    ? `
                      <select class="filter-select appointment-status"
                        data-status-id="${row.appointmentId}">
                        <option value="COMPLETED">Mark Completed</option>
                        <option value="CANCELLED">Cancel Appointment</option>
                      </select>

                      <button class="secondary-btn"
                        data-action="update-appointment-status"
                        data-id="${row.appointmentId}">
                        Update
                      </button>
                    `
                    : badge(row.status)

                  : `
                    <button class="secondary-btn"
                      data-action="edit"
                      data-id="${row[`${state.page === 'patients' ? 'patient' : 'doctor'}Id`]}">
                      Edit
                    </button>

                    <button class="danger-btn"
                      data-action="delete"
                      data-id="${row[`${state.page === 'patients' ? 'patient' : 'doctor'}Id`]}">
                      Delete
                    </button>
                  `
              }

            </div>
          </td>
        </tr>
      `).join('')

    : `<tr><td colspan="${cfg.columns.length + 1}" class="empty">
        No records match this view.
      </td></tr>`;
}

async function onTableAction(event) {
  const button = event.target.closest('[data-action]');

  if (!button) return;

  const action = button.dataset.action;
  const id = button.dataset.id;
  const page = state.page;

  try {
    if (action === 'edit') {
      const key = page === 'patients' ? 'patientId' : 'doctorId';

      const row = state.data[page].find(x => String(x[key]) === id);

      openForm(page, row);
      return;
    }

    if (action === 'delete') {
      if (!confirm('Delete this record? This action cannot be undone.'))
        return;

      await request(`${configs[page].endpoint}/${id}`, {
        method: 'DELETE'
      });

      toast('Record deleted');
    }

    if (action === 'update-appointment-status') {
      const select = document.querySelector(
        `[data-status-id="${id}"]`
      );

      if (!select) return;

      const status = select.value;

      const confirmation = status === 'COMPLETED'
        ? 'Mark this appointment as completed?'
        : 'Cancel this appointment?';

      if (!confirm(confirmation))
        return;

      await request(`appointments/${id}`, {
        method: 'PUT',
        body: JSON.stringify({ status })
      });

      toast(
        status === 'COMPLETED'
          ? 'Appointment marked as completed'
          : 'Appointment cancelled'
      );
    }

    if (action === 'status') {
      const row = state.data.bills.find(x => String(x.billId) === id);

      const status = row.paymentStatus === 'PAID'
        ? 'PENDING'
        : 'PAID';

      await request(`bills/${id}/status`, {
        method: 'PUT',
        body: JSON.stringify({ status })
      });

      toast(`Bill marked ${status.toLowerCase()}`);
    }

    await loadPage();

  } catch (error) {
    toast(error.message, true);
  }
}

async function openForm(page, record = null) {
  const cfg = configs[page];
  let fields = cfg.fields;

  if (page === 'appointments') {
    const lookups = state.data.lookup || {
      patients: await request('patients'),
      doctors: await request('doctors')
    };

    fields = fields.map(f =>
      f[0] === 'patientId'
        ? [f[0], f[1], 'select', true,
            lookups.patients.map(x => [x.patientId, `${x.patientId} · ${x.name}`])]

        : f[0] === 'doctorId'
          ? [f[0], f[1], 'select', true,
              lookups.doctors.map(x => [x.doctorId, `${x.doctorId} · ${x.name}`])]

          : f
    );
  }

  if (page === 'bills' && state.data.appointments === undefined)
    state.data.appointments = await request('appointments');

  const inputs = fields.map(([name, label, type, required, options]) => {
    const value = record?.[name] ??
      (name === 'availability' ? 'AVAILABLE' : name === 'gender' ? 'Female' : '');

    let control;

    if (type === 'select') {
      const list = Array.isArray(options)
        ? options.map(item => Array.isArray(item) ? item : [item, item])

        : options === 'patients'
          ? (state.data.lookup?.patients || []).map(x => [x.patientId, `${x.patientId} · ${x.name}`])

          : options === 'doctors'
            ? (state.data.lookup?.doctors || []).map(x => [x.doctorId, `${x.doctorId} · ${x.name}`])

            : [];

      control = `
        <select name="${name}" ${required ? 'required' : ''}>
          <option value="">Choose…</option>
          ${list.map(([v, l]) =>
            `<option value="${esc(v)}"
              ${String(v) === String(value) ? 'selected' : ''}>
              ${esc(l)}
            </option>`
          ).join('')}
        </select>
      `;

    } else if (type === 'textarea') {
      control = `
        <textarea name="${name}" ${required ? 'required' : ''}>
          ${esc(value === '—' ? '' : value)}
        </textarea>
      `;

    } else {
      let shown = value;

      if (type === 'datetime-local' && shown)
        shown = String(shown).slice(0, 16);

      control = `
        <input name="${name}" type="${type}" value="${esc(shown)}"
          ${required ? 'required' : ''}
          ${type === 'number'
            ? (name === 'age' ? 'min="1" max="120" step="1"' : 'min="0" step="0.01"')
            : ''}>
      `;
    }

    return `
      <div class="field ${options === 'full' ? 'full' : ''}">
        <label>${label}${required ? ' *' : ''}</label>
        ${control}
      </div>
    `;
  }).join('');

  const root = document.getElementById('dialog-root');

  root.innerHTML = `
    <div class="modal-backdrop">
      <form class="modal" id="record-form">

        <div class="modal-head">
          <div>
            <h3>${record ? 'Update' : 'Create'}
              ${page === 'bills' ? 'bill' : page.slice(0, -1)}
            </h3>
            <p>Enter the details below to ${record ? 'save changes' : 'continue'}.</p>
          </div>

          <button class="close-btn" type="button" aria-label="Close">×</button>
        </div>

        <div class="form-grid">${inputs}</div>

        <div class="modal-foot">
          <button type="button" class="secondary-btn" id="close-form">Cancel</button>
          <button class="primary-btn" type="submit">
            ${record ? 'Save changes' : 'Save record'}
          </button>
        </div>

      </form>
    </div>
  `;

  const close = () => root.innerHTML = '';

  root.querySelector('.close-btn').onclick = close;
  root.querySelector('#close-form').onclick = close;

  root.querySelector('.modal-backdrop').addEventListener('click', e => {
    if (e.target.classList.contains('modal-backdrop'))
      close();
  });

  root.querySelector('form').onsubmit = async event => {
    event.preventDefault();

    const form = new FormData(event.currentTarget);
    const payload = {};

    for (const [key, value] of form.entries())
      payload[key] = value;

    for (const [name, , type] of fields) {
      if (type === 'number' && payload[name] !== undefined)
        payload[name] = Number(payload[name]);
    }

    if (page === 'bills')
      payload.amount = String(payload.amount);

    if (page === 'doctors' && !payload.availability)
      payload.availability = 'AVAILABLE';

    try {
      const endpoint = cfg.endpoint +
        (record ? `/${record[page === 'patients' ? 'patientId' : 'doctorId']}` : '');

      await request(endpoint, {
        method: record ? 'PUT' : 'POST',
        body: JSON.stringify(payload)
      });

      close();

      toast(record ? 'Changes saved' : 'Record created');

      await loadPage();

    } catch (error) {
      toast(error.message, true);
    }
  };
}

loadPage();
