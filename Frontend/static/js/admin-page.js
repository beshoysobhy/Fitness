let adminCurrentUser = null;
let adminMessagesCache = [];
let adminUsersCache = [];
let adminSubscriptionsCache = [];
let adminFavoritesCache = [];
let adminWeightEntriesCache = [];

const ADMIN_SECTIONS = {
    users: 'usersDetails',
    messages: 'messagesDetails',
    newMessages: 'messagesDetails',
    favorites: 'favoritesDetails',
    subscriptions: 'subscriptionsDetails',
    weights: 'weightEntriesDetails',
    foods: 'foodsDetails'
};

document.addEventListener('DOMContentLoaded', loadAdminDashboard);

async function loadAdminDashboard() {
    const token = FitTrackApi.getToken();

    if (!token) {
        window.location.href = 'sign.html';
        return;
    }

    try {
        adminCurrentUser = await FitTrackApi.me();

        if (adminCurrentUser.role !== 'ADMIN') {
            FitTrackApi.clearSession();
            await FitTrackUI.alert('Admin account required. Please sign in using the admin account.', 'warning');
            window.location.href = 'sign.html';
            return;
        }

        const [summary, users, messages, subscriptions, favorites, weightEntries] = await Promise.all([
            FitTrackApi.adminSummary(),
            FitTrackApi.adminUsers(),
            FitTrackApi.adminMessages(),
            FitTrackApi.adminSubscriptions(),
            FitTrackApi.adminFavorites(),
            FitTrackApi.adminWeightEntries()
        ]);

        adminMessagesCache = messages;
        adminUsersCache = users;
        adminSubscriptionsCache = subscriptions;
        adminFavoritesCache = favorites;
        adminWeightEntriesCache = weightEntries;
        renderSummary(summary);
        renderUsers(users);
        renderMessages(messages);
        renderSubscriptions(subscriptions);
        renderFavorites(favorites);
        renderWeightEntries(weightEntries);
        await loadFoods();
        await loadAdminWaitingList();
        openAdminDetails('users', false);

    } catch (error) {
        showAdminAlert(error.message || 'Could not load admin dashboard. Use admin@fittrack.com / Admin@12345');
    }
}

function renderSummary(summary) {
    const cards = [
        ['Users', summary.users, 'fa-users', 'users'],
        ['Messages', summary.contactMessages, 'fa-envelope', 'messages'],
        ['New Messages', summary.newContactMessages, 'fa-bell', 'newMessages'],
        ['Favorites', summary.favorites, 'fa-heart', 'favorites'],
        ['Subscriptions', summary.subscriptions, 'fa-credit-card', 'subscriptions'],
        ['Weight Entries', summary.weightEntries, 'fa-chart-line', 'weights'],
        ['Foods', summary.foods != null ? summary.foods : adminFoodsCache.length, 'fa-utensils', 'foods']
    ];

    document.getElementById('summaryCards').innerHTML = cards.map(card => `
        <div class="col">
            <div class="summary-card admin-summary-card text-center h-100" data-view="${card[3]}" role="button" tabindex="0">
                <i class="fas ${card[2]} fs-3 mb-2"></i>
                <h3>${card[1]}</h3>
                <p class="mb-0">${card[0]}</p>
            </div>
        </div>
    `).join('');

    document.querySelectorAll('.admin-summary-card').forEach(card => {
        card.addEventListener('click', () => openAdminDetails(card.dataset.view));
        card.addEventListener('keydown', event => {
            if (event.key === 'Enter' || event.key === ' ') {
                event.preventDefault();
                openAdminDetails(card.dataset.view);
            }
        });
    });
}

function openAdminDetails(view, shouldScroll = true) {
    if (view === 'messages') {
        renderMessages(adminMessagesCache, false);
    }

    if (view === 'newMessages') {
        renderMessages(adminMessagesCache, true);
    }

    const sectionId = ADMIN_SECTIONS[view];
    const section = sectionId ? document.getElementById(sectionId) : null;

    document.querySelectorAll('.admin-detail-section').forEach(detailSection => {
        detailSection.classList.toggle('d-none', detailSection.id !== sectionId);
    });

    document.querySelectorAll('.admin-summary-card').forEach(card => {
        card.classList.toggle('active', card.dataset.view === view);
    });

    if (section) {
        section.classList.add('detail-flash');
        setTimeout(() => section.classList.remove('detail-flash'), 500);

        if (shouldScroll) {
            section.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }
    }
}

function renderUsers(users) {
    if (users.length === 0) {
        document.getElementById('usersTable').innerHTML = `
            <tr>
                <td colspan="5" class="text-center text-white-50 py-4">No users found.</td>
            </tr>
        `;
        return;
    }

    document.getElementById('usersTable').innerHTML = users.map(user => {
        const isCurrentAdmin = adminCurrentUser && Number(adminCurrentUser.id) === Number(user.id);
        const action = isCurrentAdmin
            ? '<span class="badge bg-secondary">Current admin</span>'
            : `<button type="button" class="btn btn-sm btn-danger delete-user-btn" onclick="deleteUser(${user.id})"><i class="fas fa-trash"></i> Delete</button>`;

        return `
            <tr>
                <td>${user.id}</td>
                <td>${escapeHtml(user.username)}</td>
                <td>${escapeHtml(user.email)}</td>
                <td><span class="badge ${user.role === 'ADMIN' ? 'bg-warning text-dark' : 'bg-primary'}">${escapeHtml(user.role)}</span></td>
                <td>${action}</td>
            </tr>
        `;
    }).join('');
}

function renderMessages(messages, onlyNew = false) {
    const container = document.getElementById('messagesList');
    const title = document.getElementById('messagesTitle');
    const visibleMessages = onlyNew
        ? messages.filter(message => String(message.status || '').toUpperCase() === 'NEW')
        : messages;

    title.innerHTML = onlyNew
        ? '<i class="fas fa-bell"></i> New Contact Messages'
        : '<i class="fas fa-envelope"></i> Contact Messages';

    if (visibleMessages.length === 0) {
        container.innerHTML = onlyNew
            ? '<p class="text-white-50">No new contact messages.</p>'
            : '<p class="text-white-50">No contact messages yet.</p>';
        return;
    }

    container.innerHTML = visibleMessages.map(message => `
        <div class="message-item">
            <div class="d-flex justify-content-between align-items-start gap-2">
                <div>
                    <strong>${escapeHtml(message.subject)}</strong>
                    <div>${escapeHtml(message.name)} — ${escapeHtml(message.email)}</div>
                </div>
                <span class="badge bg-warning text-dark">${escapeHtml(message.status)}</span>
            </div>
            <p class="mt-2 mb-1">${escapeHtml(message.message)}</p>
            <small>${formatDateTime(message.createdAt)}</small>
        </div>
    `).join('');
}

function renderSubscriptions(subscriptions) {
    const tableBody = document.getElementById('subscriptionsTable');
    const countBadge = document.getElementById('subscribersCount');

    countBadge.textContent = `${subscriptions.length} subscription${subscriptions.length === 1 ? '' : 's'}`;

    if (subscriptions.length === 0) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="7" class="text-center text-white-50 py-4">No subscriptions yet.</td>
            </tr>
        `;
        return;
    }

    tableBody.innerHTML = subscriptions.map(subscription => `
        <tr>
            <td>
                <strong>${escapeHtml(subscription.username)}</strong>
                <div class="text-white-50 small">ID: ${subscription.userId}</div>
            </td>
            <td>${escapeHtml(subscription.email)}</td>
            <td>${escapeHtml(subscription.packageName)}</td>
            <td>$${Number(subscription.price || 0).toFixed(2)}</td>
            <td>${escapeHtml(subscription.billingCycle)}</td>
            <td><span class="badge bg-success">${escapeHtml(subscription.status)}</span></td>
            <td>${formatDateTime(subscription.startedAt)}</td>
        </tr>
    `).join('');
}

function renderFavorites(favorites) {
    const tableBody = document.getElementById('favoritesTable');
    const countBadge = document.getElementById('favoritesCount');

    countBadge.textContent = `${favorites.length} favorite${favorites.length === 1 ? '' : 's'}`;

    if (favorites.length === 0) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="6" class="text-center text-white-50 py-4">No favorites yet.</td>
            </tr>
        `;
        return;
    }

    tableBody.innerHTML = favorites.map(favorite => `
        <tr>
            <td>
                <strong>${escapeHtml(favorite.username)}</strong>
                <div class="text-white-50 small">ID: ${favorite.userId}</div>
            </td>
            <td>${escapeHtml(favorite.email)}</td>
            <td>${escapeHtml(favorite.title)}</td>
            <td>${escapeHtml(favorite.category || '-')}</td>
            <td>${escapeHtml(favorite.url)}</td>
            <td>${formatDateTime(favorite.createdAt)}</td>
        </tr>
    `).join('');
}

function renderWeightEntries(weightEntries) {
    const tableBody = document.getElementById('weightEntriesTable');
    const countBadge = document.getElementById('weightEntriesCount');

    countBadge.textContent = `${weightEntries.length} entr${weightEntries.length === 1 ? 'y' : 'ies'}`;

    if (weightEntries.length === 0) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="5" class="text-center text-white-50 py-4">No weight entries yet.</td>
            </tr>
        `;
        return;
    }

    tableBody.innerHTML = weightEntries.map(entry => `
        <tr>
            <td>
                <strong>${escapeHtml(entry.username)}</strong>
                <div class="text-white-50 small">ID: ${entry.userId}</div>
            </td>
            <td>${escapeHtml(entry.email)}</td>
            <td>${escapeHtml(entry.entryDate)}</td>
            <td>${Number(entry.weight || 0).toFixed(2)} kg</td>
            <td>${formatDateTime(entry.updatedAt)}</td>
        </tr>
    `).join('');
}

async function deleteUser(userId) {
    const confirmed = await FitTrackUI.confirm(
        'Delete this account? The account will be disabled and hidden from the users list.',
        {
            title: 'Delete account',
            confirmText: 'Delete',
            cancelText: 'Cancel',
            type: 'warning',
            danger: true
        }
    );
    if (!confirmed) return;

    try {
        await FitTrackApi.adminDeleteUser(userId);
        const [summary, users, subscriptions, favorites, weightEntries] = await Promise.all([
            FitTrackApi.adminSummary(),
            FitTrackApi.adminUsers(),
            FitTrackApi.adminSubscriptions(),
            FitTrackApi.adminFavorites(),
            FitTrackApi.adminWeightEntries()
        ]);

        adminUsersCache = users;
        adminSubscriptionsCache = subscriptions;
        adminFavoritesCache = favorites;
        adminWeightEntriesCache = weightEntries;
        renderSummary(summary);
        renderUsers(users);
        renderSubscriptions(subscriptions);
        renderFavorites(favorites);
        renderWeightEntries(weightEntries);
        await loadFoods();
        await loadAdminWaitingList();
        openAdminDetails('users', false);
        showAdminSuccess('Account deleted successfully.');
    } catch (error) {
        FitTrackUI.toast(error.message || 'Could not delete account', 'error');
    }
}

function showAdminAlert(message) {
    const alert = document.getElementById('adminAlert');
    alert.textContent = message;
    alert.classList.remove('d-none');
    alert.classList.remove('alert-success');
    alert.classList.add('alert-danger');
    FitTrackUI.toast(message, 'error', 5000);
}

function showAdminSuccess(message) {
    const alert = document.getElementById('adminAlert');
    alert.textContent = message;
    alert.classList.remove('d-none', 'alert-danger');
    alert.classList.add('alert-success');
    FitTrackUI.toast(message, 'success');

    setTimeout(() => {
        alert.classList.add('d-none');
    }, 2500);
}

async function adminLogout() {
    await FitTrackApi.logout();
    window.location.href = 'sign.html';
}

function formatDateTime(value) {
    if (!value) return '-';
    return new Date(value).toLocaleString();
}

function escapeHtml(value) {
    return String(value || '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}

let adminFoodsCache = [];

async function loadFoods() {
    try {
        const foods = await FitTrackApi.getFoods();
        adminFoodsCache = foods;
        renderFoods(foods);
    } catch (error) {
        FitTrackUI.toast(error.message || 'Could not load foods', 'error');
    }
}

function renderFoods(foods) {
    const tableBody = document.getElementById('foodsTable');
    const countBadge = document.getElementById('foodsCount');
    countBadge.textContent = `${foods.length} food${foods.length === 1 ? '' : 's'}`;

    if (foods.length === 0) {
        tableBody.innerHTML = `<tr><td colspan="7" class="text-center text-white-50 py-4">No foods yet.</td></tr>`;
        return;
    }

    tableBody.innerHTML = foods.map(food => `
        <tr>
            <td>${food.id}</td>
            <td>${escapeHtml(food.name)}</td>
            <td>${Number(food.caloriesPer100g || 0).toFixed(1)}</td>
            <td>${food.proteinPer100g != null ? Number(food.proteinPer100g).toFixed(1) : '-'}</td>
            <td>${food.carbsPer100g != null ? Number(food.carbsPer100g).toFixed(1) : '-'}</td>
            <td>${food.fatPer100g != null ? Number(food.fatPer100g).toFixed(1) : '-'}</td>
            <td><button type="button" class="btn btn-sm btn-danger" onclick="deleteFood(${food.id})"><i class="fas fa-trash"></i> Delete</button></td>
        </tr>
    `).join('');
}

async function addFood(event) {
    event.preventDefault();
    const payload = {
        name: document.getElementById('foodName').value.trim(),
        caloriesPer100g: parseFloat(document.getElementById('foodCalories').value),
        proteinPer100g: parseFloat(document.getElementById('foodProtein').value),
        carbsPer100g: parseFloat(document.getElementById('foodCarbs').value),
        fatPer100g: parseFloat(document.getElementById('foodFat').value)
    };

    try {
        await FitTrackApi.adminCreateFood(payload);
        document.getElementById('addFoodForm').reset();
        await loadFoods();
        showAdminSuccess(`Food "${payload.name}" added successfully.`);
    } catch (error) {
        FitTrackUI.toast(error.message || 'Could not add food', 'error');
    }
}

async function deleteFood(foodId) {
    const confirmed = await FitTrackUI.confirm('Delete this food item?', {
        title: 'Delete food',
        confirmText: 'Delete',
        cancelText: 'Cancel',
        type: 'warning',
        danger: true
    });
    if (!confirmed) return;

    try {
        await FitTrackApi.adminDeleteFood(foodId);
        await loadFoods();
        showAdminSuccess('Food deleted successfully.');
    } catch (error) {
        FitTrackUI.toast(error.message || 'Could not delete food', 'error');
    }
}

// MR-14: Waiting List admin view
async function loadAdminWaitingList() {
    try {
        const entries = await FitTrackApi.adminWaitingList();
        const tbody  = document.getElementById('waitingListAdminTable');
        const badge  = document.getElementById('waitingListCount');
        const active = entries.filter(e => e.status === 'WAITING' || e.status === 'PROMOTED');
        badge.textContent = `${active.length} entr${active.length === 1 ? 'y' : 'ies'}`;
        if (!entries.length) {
            tbody.innerHTML = `<tr><td colspan="6" class="text-center text-white-50 py-4">No waiting list entries.</td></tr>`;
            return;
        }
        tbody.innerHTML = entries.map(e => `
            <tr>
                <td>${escapeHtml(e.username)}</td>
                <td>${escapeHtml(e.email)}</td>
                <td class="text-capitalize">${escapeHtml(e.packageName)}</td>
                <td>${e.status === 'WAITING' ? '#' + e.position : '—'}</td>
                <td><span class="badge ${e.status === 'PROMOTED' ? 'bg-success' : e.status === 'CANCELLED' ? 'bg-secondary' : 'bg-warning text-dark'}">${e.status}</span></td>
                <td>${new Date(e.joinedAt).toLocaleDateString()}</td>
            </tr>`).join('');
    } catch (error) {
        FitTrackUI.toast(error.message || 'Could not load waiting list', 'error');
    }
}
