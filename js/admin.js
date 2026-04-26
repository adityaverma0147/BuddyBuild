let adminView = 'users';
let adminData = {
  users: [],
  teams: [],
  requests: [],
  ratings: [],
  skills: [],
  projects: []
};

const ADMIN_COPY = {
  users: ['Users', 'Manage accounts, locks, roles, and soft deletion.'],
  teams: ['Teams', 'Manage team state and remove teams safely.'],
  requests: ['Requests', 'Review and delete join requests.'],
  ratings: ['Ratings', 'Review and delete teammate ratings.'],
  skills: ['Skills', 'Review and delete skill records.'],
  projects: ['Projects', 'Review and delete project history entries.']
};

function esc(value) {
  return String(value ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;');
}

function fmtDate(value) {
  return value ? new Date(value).toLocaleString() : '-';
}

async function adminFetch(endpoint, options = {}) {
  try {
    return await apiFetch(`/admin${endpoint}`, options);
  } catch (error) {
    showToast(error.message || 'Admin request failed', 'error');
    throw error;
  }
}

async function assertAdmin() {
  const res = await apiFetch('/users/me');
  if (normalizeRole(res.data.role) !== 'admin') {
    localStorage.clear();
    window.location.replace('login.html');
  }
}

async function loadAdminData() {
  const content = document.getElementById('admin-content');
  content.innerHTML = '<div class="admin-empty">Loading admin data...</div>';

  const [users, teams, requests, ratings, skills, projects] = await Promise.all([
    adminFetch('/users'),
    adminFetch('/teams'),
    adminFetch('/requests'),
    adminFetch('/ratings'),
    adminFetch('/skills'),
    adminFetch('/projects')
  ]);

  adminData = {
    users: users.data || [],
    teams: teams.data || [],
    requests: requests.data || [],
    ratings: ratings.data || [],
    skills: skills.data || [],
    projects: projects.data || []
  };

  renderSummary();
  renderCurrentView();
}

function renderSummary() {
  const summary = document.getElementById('admin-summary');
  const locked = adminData.users.filter((user) => user.accountLocked).length;
  const deleted = adminData.users.filter((user) => user.deleted).length;

  summary.innerHTML = [
    ['Users', adminData.users.length],
    ['Teams', adminData.teams.length],
    ['Locked', locked],
    ['Deleted', deleted]
  ].map(([label, value]) => `
    <div class="admin-stat">
      <strong>${value}</strong>
      <span>${label}</span>
    </div>
  `).join('');
}

function switchAdminView(view, btn) {
  adminView = view;
  document.querySelectorAll('.admin-tabs button').forEach((tab) => tab.classList.remove('active'));
  btn.classList.add('active');
  renderCurrentView();
}

function renderCurrentView() {
  const [title, desc] = ADMIN_COPY[adminView];
  document.getElementById('admin-title').textContent = title;
  document.getElementById('admin-desc').textContent = desc;

  const renderers = {
    users: renderUsers,
    teams: renderTeams,
    requests: renderRequests,
    ratings: renderRatings,
    skills: renderSkills,
    projects: renderProjects
  };
  renderers[adminView]();
}

function table(headers, rows) {
  if (!rows.length) {
    document.getElementById('admin-content').innerHTML = '<div class="admin-empty">No records found.</div>';
    return;
  }

  document.getElementById('admin-content').innerHTML = `
    <table class="admin-table">
      <thead><tr>${headers.map((header) => `<th>${esc(header)}</th>`).join('')}</tr></thead>
      <tbody>${rows.join('')}</tbody>
    </table>
  `;
}

function renderUsers() {
  table(['User', 'Role', 'Team', 'Skills', 'Status', 'Attempts', 'Actions'], adminData.users.map((user) => `
    <tr>
      <td><strong>${esc(user.fullName)}</strong><br>${esc(user.email)}</td>
      <td><span class="badge">${esc(user.role)}</span></td>
      <td>${esc(user.teamName || '-')}</td>
      <td>${esc((user.skills || []).map((skill) => skill.skillName).join(', ') || '-')}</td>
      <td>
        <span class="badge ${user.deleted ? 'bad' : 'good'}">${user.deleted ? 'Deleted' : 'Active'}</span>
        <span class="badge ${user.accountLocked ? 'bad' : 'good'}">${user.accountLocked ? 'Locked' : 'Unlocked'}</span>
        <br>${user.accountLockedUntil ? esc(fmtDate(user.accountLockedUntil)) : ''}
      </td>
      <td>${esc(user.failedLoginAttempts ?? 0)}</td>
      <td>
        <div class="admin-actions">
          <button class="admin-action" onclick="unlockUser(${user.id})">Unlock</button>
          <button class="admin-action danger" onclick="deleteUser(${user.id}, '${esc(user.fullName)}')">Delete</button>
        </div>
      </td>
    </tr>
  `));
}

function renderTeams() {
  table(['Team', 'Leader', 'Members', 'Status', 'Open', 'Actions'], adminData.teams.map((team) => `
    <tr>
      <td><strong>${esc(team.name)}</strong><br>${esc(team.techStack || '-')}</td>
      <td>${esc(team.leaderName)}</td>
      <td>${esc(team.currentMembers)} / ${esc(team.maxMembers)}</td>
      <td><span class="badge">${esc(team.status)}</span></td>
      <td><span class="badge ${team.open ? 'good' : 'bad'}">${team.open ? 'Open' : 'Closed'}</span></td>
      <td>
        <div class="admin-actions">
          <button class="admin-action" onclick="toggleTeam(${team.id})">Toggle Open</button>
          <button class="admin-action" onclick="completeTeam(${team.id})">Complete</button>
          <button class="admin-action danger" onclick="deleteTeam(${team.id}, '${esc(team.name)}')">Delete</button>
        </div>
      </td>
    </tr>
  `));
}

function renderRequests() {
  table(['Sender', 'Team', 'Status', 'Message', 'Created', 'Actions'], adminData.requests.map((request) => `
    <tr>
      <td>${esc(request.senderName)}<br>${esc(request.senderEmail)}</td>
      <td>${esc(request.teamName)}</td>
      <td><span class="badge">${esc(request.status)}</span></td>
      <td>${esc(request.message || '-')}</td>
      <td>${esc(fmtDate(request.createdAt))}</td>
      <td><button class="admin-action danger" onclick="deleteRecord('requests', ${request.id})">Delete</button></td>
    </tr>
  `));
}

function renderRatings() {
  table(['Rater', 'Ratee', 'Team', 'Score', 'Comment', 'Actions'], adminData.ratings.map((rating) => `
    <tr>
      <td>${esc(rating.raterName)}</td>
      <td>${esc(rating.rateeName)}</td>
      <td>${esc(rating.teamName)}</td>
      <td>${esc(rating.score)} / 5</td>
      <td>${esc(rating.comment || '-')}</td>
      <td><button class="admin-action danger" onclick="deleteRecord('ratings', ${rating.id})">Delete</button></td>
    </tr>
  `));
}

function renderSkills() {
  table(['Skill', 'Category', 'Actions'], adminData.skills.map((skill) => `
    <tr>
      <td><strong>${esc(skill.name)}</strong></td>
      <td>${esc(skill.category || '-')}</td>
      <td><button class="admin-action danger" onclick="deleteRecord('skills', ${skill.id})">Delete</button></td>
    </tr>
  `));
}

function renderProjects() {
  table(['Project', 'User', 'Role', 'Stack', 'Actions'], adminData.projects.map((project) => `
    <tr>
      <td><strong>${esc(project.projectName)}</strong><br>${esc(project.semester || '-')}</td>
      <td>${esc(project.userName)}</td>
      <td>${esc(project.role || '-')}</td>
      <td>${esc(project.techStack || '-')}</td>
      <td><button class="admin-action danger" onclick="deleteRecord('projects', ${project.id})">Delete</button></td>
    </tr>
  `));
}

async function unlockUser(id) {
  await adminFetch(`/users/${id}/unlock`, { method: 'PATCH' });
  showToast('User unlocked', 'success');
  loadAdminData();
}

async function deleteUser(id, name) {
  if (!window.confirm(`Delete ${name}? This anonymizes the user and disables login.`)) return;
  await adminFetch(`/users/${id}`, { method: 'DELETE' });
  showToast('User deleted', 'info');
  loadAdminData();
}

async function toggleTeam(id) {
  await adminFetch(`/teams/${id}/toggle-open`, { method: 'PATCH' });
  showToast('Team updated', 'success');
  loadAdminData();
}

async function completeTeam(id) {
  await adminFetch(`/teams/${id}/complete`, { method: 'PATCH' });
  showToast('Team completed', 'success');
  loadAdminData();
}

async function deleteTeam(id, name) {
  if (!window.confirm(`Delete team ${name}? This removes team requests, ratings, tasks and links.`)) return;
  await adminFetch(`/teams/${id}`, { method: 'DELETE' });
  showToast('Team deleted', 'info');
  loadAdminData();
}

async function deleteRecord(type, id) {
  if (!window.confirm(`Delete this ${type.slice(0, -1)}?`)) return;
  await adminFetch(`/${type}/${id}`, { method: 'DELETE' });
  showToast('Record deleted', 'info');
  loadAdminData();
}

document.addEventListener('DOMContentLoaded', async () => {
  try {
    await assertAdmin();
    await loadAdminData();
  } catch (error) {
    console.error('Admin bootstrap failed:', error);
  }
});
