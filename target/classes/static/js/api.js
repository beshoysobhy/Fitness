const API_BASE = '/api';

const PLAN_METADATA = {
    'gainM.html': {
        title: 'Gain Muscle',
        image: 'photo/gain muscle.jpeg',
        badge: 'Easy',
        badgeClass: 'bg-success',
        category: 'workout'
    },
    'losefat.html': {
        title: 'Lose Fats',
        image: 'photo/lose fats.jpeg',
        badge: 'Intermediate',
        badgeClass: 'bg-warning text-dark',
        category: 'workout'
    },
    'gainlose.html': {
        title: 'Gain Muscle & Lose Fats',
        image: 'photo/gl fats.jpeg',
        badge: 'Difficult',
        badgeClass: 'bg-danger',
        category: 'workout'
    },
    'mealfit.html': {
        title: 'STAY FIT',
        image: 'photo/stay fit meal.jpeg',
        category: 'meal'
    },
    'meallose.html': {
        title: 'Lose Fats',
        image: 'photo/lose fats meal.jpeg',
        category: 'meal'
    }
};

const FitTrackApi = {
    getToken() {
        return localStorage.getItem('fittrackToken');
    },

    isLoggedIn() {
        return Boolean(this.getToken());
    },

    saveSession(authResponse) {
        localStorage.setItem('fittrackToken', authResponse.token);
        localStorage.setItem('registered', 'true');
        localStorage.setItem('userName', authResponse.user.username);
        localStorage.setItem('userEmail', authResponse.user.email);
        localStorage.setItem('userRole', authResponse.user.role);
    },

    clearSession() {
        localStorage.removeItem('fittrackToken');
        localStorage.removeItem('registered');
        localStorage.removeItem('userName');
        localStorage.removeItem('userEmail');
        localStorage.removeItem('userRole');
        localStorage.removeItem('favorites');
    },

    async request(path, options = {}) {
        const headers = options.headers || {};
        const token = this.getToken();
        if (token) {
            headers.Authorization = `Bearer ${token}`;
        }
        if (options.body && !(options.body instanceof FormData)) {
            headers['Content-Type'] = 'application/json';
        }

        const response = await fetch(`${API_BASE}${path}`, {
            ...options,
            headers
        });

        const contentType = response.headers.get('content-type') || '';
        const text = await response.text();
        const data = text && contentType.includes('application/json') ? JSON.parse(text) : text;

        if (!response.ok) {
            let message = data && data.message ? data.message : `Request failed with status ${response.status}`;
            if (data && Array.isArray(data.details) && data.details.length > 0) {
                message = data.details.join('\n');
            }
            throw new Error(message);
        }
        return data;
    },

    register(payload) {
        return this.request('/auth/register', { method: 'POST', body: JSON.stringify(payload) });
    },

    login(payload) {
        return this.request('/auth/login', { method: 'POST', body: JSON.stringify(payload) });
    },

    me() {
        return this.request('/auth/me');
    },

    async logout() {
        try {
            if (this.getToken()) {
                await this.request('/auth/logout', { method: 'POST' });
            }
        } finally {
            this.clearSession();
        }
    },

    getProfile() {
        return this.request('/profile');
    },

    saveProfile(profile) {
        return this.request('/profile', { method: 'PUT', body: JSON.stringify(profile) });
    },

    getWeights() {
        return this.request('/weights');
    },

    saveWeight(entry) {
        return this.request('/weights', { method: 'POST', body: JSON.stringify(entry) });
    },

    getWorkoutProgress() {
        return this.request('/workouts/progress');
    },

    completeWorkout() {
        return this.request('/workouts/complete', { method: 'POST' });
    },

    getFavorites() {
        return this.request('/favorites');
    },

    toggleFavorite(item) {
        return this.request('/favorites/toggle', { method: 'POST', body: JSON.stringify(item) });
    },

    removeFavoriteByUrl(url) {
        return this.request(`/favorites/by-url?url=${encodeURIComponent(url)}`, { method: 'DELETE' });
    },

    getPhotos() {
        return this.request('/photos');
    },

    savePhoto(type, dataUrl) {
        return this.request(`/photos/${type}`, { method: 'PUT', body: JSON.stringify({ dataUrl }) });
    },

    sendContact(payload) {
        return this.request('/contact', { method: 'POST', body: JSON.stringify(payload) });
    },

    subscribe(payload) {
        return this.request('/subscriptions', { method: 'POST', body: JSON.stringify(payload) });
    },

    adminSummary() {
        return this.request('/admin/summary');
    },

    adminUsers() {
        return this.request('/admin/users');
    },

    adminMessages() {
        return this.request('/admin/messages');
    },

    adminSubscriptions() {
        return this.request('/admin/subscriptions');
    },

    adminFavorites() {
        return this.request('/admin/favorites');
    },

    adminWeightEntries() {
        return this.request('/admin/weight-entries');
    },

    adminDeleteUser(userId) {
        return this.request(`/admin/users/${encodeURIComponent(userId)}`, { method: 'DELETE' });
    },

    // MR-11 (Perfective): food management endpoints for admin panel
    getFoods() {
        return this.request('/foods');
    },

    adminCreateFood(payload) {
        return this.request('/foods', { method: 'POST', body: JSON.stringify(payload) });
    },

    adminDeleteFood(foodId) {
        return this.request(`/foods/${encodeURIComponent(foodId)}`, { method: 'DELETE' });
    },

    // MR-14: admin waiting list
    adminWaitingList() {
        return this.request('/waitinglist/admin/all');
    },

    calculateCalories(food, grams) {
        return this.request(`/calories/calculate?food=${encodeURIComponent(food)}&grams=${encodeURIComponent(grams)}`);
    },

    // MR-14 (Enhancement): Waiting List
    getMyWaitingList() {
        return this.request('/waitinglist/me');
    },

    joinWaitingList(packageName) {
        return this.request('/waitinglist', { method: 'POST', body: JSON.stringify({ packageName }) });
    },

    leaveWaitingList(entryId) {
        return this.request(`/waitinglist/${encodeURIComponent(entryId)}`, { method: 'DELETE' });
    },

    getPackageStatus(packageName) {
        return this.request(`/subscriptions/package-status?packageName=${encodeURIComponent(packageName)}`);
    }
};

const FitTrackFavorites = {
    getMeta(url) {
        const cleanUrl = (url || '').split('/').pop();
        return PLAN_METADATA[cleanUrl] || { title: cleanUrl, image: '', category: 'plan' };
    },

    async syncCache() {
        if (!FitTrackApi.getToken()) return [];
        try {
            const favorites = await FitTrackApi.getFavorites();
            localStorage.setItem('favorites', JSON.stringify(favorites.map(item => item.url)));
            return favorites;
        } catch (error) {
            console.warn('Could not sync favorites:', error.message);
            return [];
        }
    },

    async toggle(url, heartElement) {
        if (!FitTrackApi.getToken()) {
            window.location.href = 'register.html';
            return;
        }

        const cleanUrl = (url || '').split('/').pop();
        const meta = this.getMeta(cleanUrl);
        const result = await FitTrackApi.toggleFavorite({
            title: meta.title,
            url: cleanUrl,
            image: meta.image,
            category: meta.category
        });

        let favorites = JSON.parse(localStorage.getItem('favorites') || '[]');
        if (result.favorite) {
            if (!favorites.includes(cleanUrl)) favorites.push(cleanUrl);
            this.setHeartFilled(heartElement, true);
        } else {
            favorites = favorites.filter(item => item !== cleanUrl);
            this.setHeartFilled(heartElement, false);
        }
        localStorage.setItem('favorites', JSON.stringify(favorites));
    },

    setHeartFilled(heartElement, filled) {
        if (!heartElement) return;
        const icon = heartElement.tagName && heartElement.tagName.toLowerCase() === 'i'
            ? heartElement
            : heartElement.querySelector('i');
        if (!icon) return;
        icon.classList.toggle('fas', filled);
        icon.classList.toggle('far', !filled);
    },

    async markFavoriteHearts(selector, getUrlFromHeart) {
        await this.syncCache();
        const favorites = JSON.parse(localStorage.getItem('favorites') || '[]');
        document.querySelectorAll(selector).forEach(heartElement => {
            const url = getUrlFromHeart(heartElement);
            this.setHeartFilled(heartElement, favorites.includes((url || '').split('/').pop()));
        });
    }
};


const FitTrackUI = (() => {
    const nativeAlert = window.alert ? window.alert.bind(window) : null;

    function ensureStyles() {
        if (document.getElementById('fittrack-ui-styles')) return;

        const style = document.createElement('style');
        style.id = 'fittrack-ui-styles';
        style.textContent = `
            .fittrack-toast-container {
                position: fixed;
                top: 22px;
                right: 22px;
                z-index: 99999;
                display: flex;
                flex-direction: column;
                gap: 12px;
                pointer-events: none;
            }

            .fittrack-toast {
                width: min(360px, calc(100vw - 32px));
                background: rgba(17, 24, 39, 0.96);
                color: #fff;
                border-radius: 16px;
                padding: 14px 16px;
                box-shadow: 0 16px 45px rgba(0, 0, 0, 0.35);
                border-left: 5px solid #ff6600;
                display: flex;
                align-items: flex-start;
                gap: 12px;
                transform: translateX(120%);
                opacity: 0;
                transition: transform 0.25s ease, opacity 0.25s ease;
                pointer-events: auto;
                white-space: pre-line;
            }

            .fittrack-toast.show {
                transform: translateX(0);
                opacity: 1;
            }

            .fittrack-toast.success { border-left-color: #22c55e; }
            .fittrack-toast.error { border-left-color: #ef4444; }
            .fittrack-toast.warning { border-left-color: #f59e0b; }
            .fittrack-toast.info { border-left-color: #3b82f6; }

            .fittrack-toast-icon {
                width: 32px;
                height: 32px;
                min-width: 32px;
                border-radius: 50%;
                background: rgba(255, 102, 0, 0.16);
                color: #ff6600;
                display: grid;
                place-items: center;
                font-weight: 800;
            }

            .fittrack-toast.success .fittrack-toast-icon { background: rgba(34, 197, 94, 0.16); color: #22c55e; }
            .fittrack-toast.error .fittrack-toast-icon { background: rgba(239, 68, 68, 0.16); color: #ef4444; }
            .fittrack-toast.warning .fittrack-toast-icon { background: rgba(245, 158, 11, 0.16); color: #f59e0b; }
            .fittrack-toast.info .fittrack-toast-icon { background: rgba(59, 130, 246, 0.16); color: #3b82f6; }

            .fittrack-toast-message {
                line-height: 1.45;
                font-size: 0.95rem;
            }

            .fittrack-modal-backdrop {
                position: fixed;
                inset: 0;
                z-index: 99998;
                background: rgba(0, 0, 0, 0.68);
                backdrop-filter: blur(5px);
                display: flex;
                align-items: center;
                justify-content: center;
                padding: 18px;
                opacity: 0;
                transition: opacity 0.2s ease;
            }

            .fittrack-modal-backdrop.show {
                opacity: 1;
            }

            .fittrack-modal-card {
                width: min(430px, 100%);
                background: #ffffff;
                color: #1f2937;
                border-radius: 22px;
                padding: 26px;
                text-align: center;
                box-shadow: 0 24px 70px rgba(0, 0, 0, 0.42);
                transform: translateY(16px) scale(0.96);
                transition: transform 0.2s ease;
            }

            .fittrack-modal-backdrop.show .fittrack-modal-card {
                transform: translateY(0) scale(1);
            }

            .fittrack-modal-icon {
                width: 70px;
                height: 70px;
                margin: 0 auto 14px;
                border-radius: 50%;
                display: grid;
                place-items: center;
                font-size: 2rem;
                font-weight: 900;
                background: rgba(255, 102, 0, 0.14);
                color: #ff6600;
            }

            .fittrack-modal-card.success .fittrack-modal-icon { background: rgba(34, 197, 94, 0.14); color: #16a34a; }
            .fittrack-modal-card.error .fittrack-modal-icon { background: rgba(239, 68, 68, 0.14); color: #dc2626; }
            .fittrack-modal-card.warning .fittrack-modal-icon { background: rgba(245, 158, 11, 0.16); color: #d97706; }
            .fittrack-modal-card.info .fittrack-modal-icon { background: rgba(59, 130, 246, 0.14); color: #2563eb; }

            .fittrack-modal-title {
                font-size: 1.35rem;
                font-weight: 800;
                margin-bottom: 8px;
            }

            .fittrack-modal-message {
                color: #4b5563;
                line-height: 1.55;
                white-space: pre-line;
                margin-bottom: 22px;
            }

            .fittrack-modal-actions {
                display: flex;
                gap: 12px;
                justify-content: center;
                flex-wrap: wrap;
            }

            .fittrack-modal-btn {
                border: none;
                border-radius: 999px;
                padding: 10px 24px;
                font-weight: 700;
                cursor: pointer;
                transition: transform 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
                min-width: 110px;
            }

            .fittrack-modal-btn:hover {
                transform: translateY(-1px);
            }

            .fittrack-modal-btn.primary {
                background: linear-gradient(135deg, #ff6600, #ff8533);
                color: white;
                box-shadow: 0 8px 18px rgba(255, 102, 0, 0.28);
            }

            .fittrack-modal-btn.danger {
                background: linear-gradient(135deg, #dc2626, #ef4444);
                color: white;
                box-shadow: 0 8px 18px rgba(239, 68, 68, 0.24);
            }

            .fittrack-modal-btn.secondary {
                background: #e5e7eb;
                color: #374151;
            }

            @media (max-width: 576px) {
                .fittrack-toast-container {
                    right: 12px;
                    left: 12px;
                    top: 12px;
                }

                .fittrack-toast {
                    width: 100%;
                }
            }
        `;
        document.head.appendChild(style);
    }

    function getIcon(type) {
        if (type === 'success') return '✓';
        if (type === 'error') return '!';
        if (type === 'warning') return '!';
        return 'i';
    }

    function normalizeType(type) {
        return ['success', 'error', 'warning', 'info'].includes(type) ? type : 'info';
    }

    function ensureToastContainer() {
        ensureStyles();
        let container = document.getElementById('fittrackToastContainer');
        if (!container) {
            container = document.createElement('div');
            container.id = 'fittrackToastContainer';
            container.className = 'fittrack-toast-container';
            document.body.appendChild(container);
        }
        return container;
    }

    function toast(message, type = 'info', duration = 3200) {
        if (!document.body) {
            if (nativeAlert) nativeAlert(message);
            return;
        }

        const normalizedType = normalizeType(type);
        const container = ensureToastContainer();
        const toastElement = document.createElement('div');
        toastElement.className = `fittrack-toast ${normalizedType}`;
        toastElement.innerHTML = `
            <div class="fittrack-toast-icon">${getIcon(normalizedType)}</div>
            <div class="fittrack-toast-message">${escapeUiHtml(message)}</div>
        `;
        container.appendChild(toastElement);
        requestAnimationFrame(() => toastElement.classList.add('show'));

        setTimeout(() => {
            toastElement.classList.remove('show');
            setTimeout(() => toastElement.remove(), 260);
        }, duration);
    }

    function modal({ title = 'FitTrack', message = '', type = 'info', confirmText = 'OK', cancelText = null, danger = false } = {}) {
        if (!document.body) {
            if (nativeAlert) nativeAlert(message || title);
            return Promise.resolve(true);
        }

        ensureStyles();
        const normalizedType = normalizeType(type);
        const backdrop = document.createElement('div');
        backdrop.className = 'fittrack-modal-backdrop';
        backdrop.innerHTML = `
            <div class="fittrack-modal-card ${normalizedType}" role="dialog" aria-modal="true">
                <div class="fittrack-modal-icon">${getIcon(normalizedType)}</div>
                <div class="fittrack-modal-title">${escapeUiHtml(title)}</div>
                <div class="fittrack-modal-message">${escapeUiHtml(message)}</div>
                <div class="fittrack-modal-actions">
                    ${cancelText ? `<button type="button" class="fittrack-modal-btn secondary" data-action="cancel">${escapeUiHtml(cancelText)}</button>` : ''}
                    <button type="button" class="fittrack-modal-btn ${danger ? 'danger' : 'primary'}" data-action="confirm">${escapeUiHtml(confirmText)}</button>
                </div>
            </div>
        `;

        document.body.appendChild(backdrop);
        requestAnimationFrame(() => backdrop.classList.add('show'));

        return new Promise(resolve => {
            const keyHandler = event => {
                if (event.key === 'Escape' && cancelText) {
                    close(false);
                }
            };

            function close(result) {
                document.removeEventListener('keydown', keyHandler);
                backdrop.classList.remove('show');
                setTimeout(() => backdrop.remove(), 220);
                resolve(result);
            }

            backdrop.addEventListener('click', event => {
                if (event.target === backdrop && cancelText) close(false);
            });

            backdrop.querySelector('[data-action="confirm"]').addEventListener('click', () => close(true));
            const cancelButton = backdrop.querySelector('[data-action="cancel"]');
            if (cancelButton) cancelButton.addEventListener('click', () => close(false));

            document.addEventListener('keydown', keyHandler);
        });
    }

    function escapeUiHtml(value) {
        return String(value || '')
            .replaceAll('&', '&amp;')
            .replaceAll('<', '&lt;')
            .replaceAll('>', '&gt;')
            .replaceAll('"', '&quot;')
            .replaceAll("'", '&#039;');
    }

    return {
        toast,
        alert(message, type = 'info', title) {
            return modal({ title: title || (type === 'success' ? 'Success' : type === 'error' ? 'Error' : type === 'warning' ? 'Attention' : 'Message'), message, type });
        },
        confirm(message, options = {}) {
            return modal({
                title: options.title || 'Are you sure?',
                message,
                type: options.type || 'warning',
                confirmText: options.confirmText || 'Yes',
                cancelText: options.cancelText || 'Cancel',
                danger: Boolean(options.danger)
            });
        }
    };
})();

window.FitTrackUI = FitTrackUI;
window.alert = function (message) {
    return FitTrackUI.alert(message, 'info');
};

function updateNavbarAuthState() {
    if (!FitTrackApi.isLoggedIn()) return;
    const registerButtons = document.querySelectorAll('.navbar .btn-primary[href="register.html"], .navbar-nav.ms-auto .btn-primary[href="register.html"]');
    registerButtons.forEach(button => {
        const li = button.closest('li');
        if (li) {
            li.innerHTML = '<a class="btn btn-primary" href="userdashboard.html"><i class="fas fa-user"></i> DASHBOARD</a>';
        }
    });
}

document.addEventListener('DOMContentLoaded', function () {
    updateNavbarAuthState();
    FitTrackFavorites.syncCache();
});
