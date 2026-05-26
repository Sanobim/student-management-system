// ─── API Base URL ─────────────────────────────────────────
const API = '/api';

// ─── Auth Helpers ─────────────────────────────────────────
const Auth = {
  getToken: () => localStorage.getItem('sms_token'),
  getUser:  () => JSON.parse(localStorage.getItem('sms_user') || '{}'),
  setToken: (token) => localStorage.setItem('sms_token', token),
  setUser:  (user)  => localStorage.setItem('sms_user', JSON.stringify(user)),
  logout: () => {
    localStorage.removeItem('sms_token');
    localStorage.removeItem('sms_user');
    window.location.href = '/login.html';
  },
  requireAuth: () => {
    if (!Auth.getToken()) window.location.href = '/login.html';
  }
};

// ─── HTTP Client ──────────────────────────────────────────
const Http = {
  async request(method, url, body = null) {
    const opts = {
      method,
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${Auth.getToken()}`
      }
    };
    if (body) opts.body = JSON.stringify(body);
    const res = await fetch(url, opts);
    if (res.status === 401) { Auth.logout(); return; }
    const data = await res.json();
    if (!res.ok) throw new Error(data.message || 'Request failed');
    return data;
  },
  get:    (url)        => Http.request('GET', url),
  post:   (url, body)  => Http.request('POST', url, body),
  put:    (url, body)  => Http.request('PUT', url, body),
  delete: (url)        => Http.request('DELETE', url)
};

// ─── Toast Notification ───────────────────────────────────
function showToast(message, type = 'success') {
  let toast = document.getElementById('toast');
  if (!toast) {
    toast = document.createElement('div');
    toast.id = 'toast';
    toast.className = 'toast';
    document.body.appendChild(toast);
  }
  toast.textContent = message;
  toast.className = `toast show toast-${type}`;
  setTimeout(() => toast.classList.remove('show'), 3500);
}

// ─── Sidebar Toggle ───────────────────────────────────────
function initSidebar() {
  const toggle = document.getElementById('sidebarToggle');
  const sidebar = document.getElementById('sidebar');
  const main = document.getElementById('mainContent');
  if (toggle) {
    toggle.addEventListener('click', () => {
      sidebar.classList.toggle('collapsed');
      main.classList.toggle('expanded');
    });
  }

  // Set active nav link
  const links = document.querySelectorAll('.nav-item');
  links.forEach(link => {
    link.addEventListener('click', function() {
      links.forEach(l => l.classList.remove('active'));
      this.classList.add('active');
    });
    if (link.dataset.page === window.location.pathname.split('/').pop()) {
      link.classList.add('active');
    }
  });

  // Set user name
  const user = Auth.getUser();
  const nameEl = document.getElementById('adminName');
  if (nameEl && user.fullName) nameEl.textContent = user.fullName;
}

// ─── Sidebar HTML ─────────────────────────────────────────
function renderSidebar(activePage) {
  const pages = [
    { id: 'dashboard.html', icon: '📊', label: 'Dashboard' },
    { id: 'courses.html',   icon: '📖', label: 'Courses'   },
    { id: 'students.html',  icon: '🎓', label: 'Students'  },
    { id: 'enroll.html',    icon: '✏️',  label: 'Enroll to Course' },
  ];
  const navItems = pages.map(p => `
    <div class="nav-item ${activePage === p.id ? 'active' : ''}" onclick="location.href='/pages/${p.id}'">
      <span class="nav-icon">${p.icon}</span> ${p.label}
    </div>`).join('');

  return `
    <div id="sidebar" class="sidebar">
      <div class="sidebar-brand"><span>🎓</span> SMS Admin</div>
      <nav class="sidebar-nav">
        ${navItems}
        <div class="nav-item" onclick="Auth.logout()">
          <span class="nav-icon">🚪</span> Logout
        </div>
      </nav>
    </div>`;
}

// ─── Topbar HTML ──────────────────────────────────────────
function renderTopbar() {
  const user = Auth.getUser();
  return `
    <div class="topbar">
      <div class="topbar-left">
        <button class="toggle-btn" id="sidebarToggle">☰</button>
      </div>
      <div class="topbar-right">
        👤 <strong id="adminName">${user.fullName || 'Admin User'}</strong> ▾
      </div>
    </div>`;
}

// ─── Confirmation Dialog ──────────────────────────────────
function confirmDelete(message) {
  return window.confirm(message || 'Are you sure you want to delete this?');
}
