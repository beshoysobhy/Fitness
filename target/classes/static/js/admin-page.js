document.addEventListener('DOMContentLoaded', loadAdminDashboard);

async function loadAdminDashboard() {
    const token = FitTrackApi.getToken();

    if (!token) {
        window.location.href = 'sign.html';
        return;
    }

    try {
        const meResponse = await fetch('/api/auth/me', {
            headers: {
                'Authorization': 'Bearer ' + token
            }
        });

        if (!meResponse.ok) {
            localStorage.removeItem('fittrackToken');
            window.location.href = 'sign.html';
            return;
        }

        const currentUser = await meResponse.json();

        if (currentUser.role !== 'ADMIN') {
            alert('Admin only page');
            window.location.href = 'Home.html';
            return;
        }

        window.currentUser = currentUser;

        const [summary, users, messages] = await Promise.all([
            FitTrackApi.adminSummary(),
            FitTrackApi.adminUsers(),
            FitTrackApi.adminMessages()
        ]);

        renderSummary(summary);
        renderUsers(users);
        renderMessages(messages);

    } catch (error) {
        showAdminAlert(error.message || 'Could not load admin dashboard. Use admin@fittrack.com / Admin@12345');
    }
}

function renderSummary(summary) {
    const cards = [
        ['Users', summary.users, 'fa-users'],
        ['Messages', summary.contactMessages, 'fa-envelope'],
        ['New Messages', summary.newContactMessages, 'fa-bell'],
        ['Favorites', summary.favorites, 'fa-heart'],
        ['Subscriptions', summary.subscriptions, 'fa-credit-card'],
        ['Weight Entries', summary.weightEntries, 'fa-chart-line']
    ];

    document.getElementById('summaryCards').innerHTML = cards.map(card => `
        <div class="col-md-4 col-lg-2">
            <div class="summary-card text-center h-100">
                <i class="fas ${card[2]} fs-3 mb-2"></i>
                <h3>${card[1]}</h3>
                <p class="mb-0">${card[0]}</p>
            </div>
        </div>
    `).join('');
}

function renderUsers(users) {
    document.getElementById('usersTable').innerHTML = users.map(user => `
        <tr>
            <td>${user.id}</td>
            <td>${user.username}</td>
            <td>${user.email}</td>
            <td><span class="badge ${user.role === 'ADMIN' ? 'bg-warning text-dark' : 'bg-primary'}">${user.role}</span></td>
        </tr>
    `).join('');
}

function renderMessages(messages) {
    const container = document.getElementById('messagesList');
    if (messages.length === 0) {
        container.innerHTML = '<p class="text-white-50">No contact messages yet.</p>';
        return;
    }

    container.innerHTML = messages.map(message => `
        <div class="message-item">
            <div class="d-flex justify-content-between align-items-start gap-2">
                <div>
                    <strong>${escapeHtml(message.subject)}</strong>
                    <div>${escapeHtml(message.name)} — ${escapeHtml(message.email)}</div>
                </div>
                <span class="badge bg-warning text-dark">${message.status}</span>
            </div>
            <p class="mt-2 mb-1">${escapeHtml(message.message)}</p>
            <small>${new Date(message.createdAt).toLocaleString()}</small>
        </div>
    `).join('');
}

function showAdminAlert(message) {
    const alert = document.getElementById('adminAlert');
    alert.textContent = message;
    alert.classList.remove('d-none');
}

async function adminLogout() {
    await FitTrackApi.logout();
    window.location.href = 'sign.html';
}

function escapeHtml(value) {
    return String(value || '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}
