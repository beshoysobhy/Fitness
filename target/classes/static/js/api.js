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

        if (response.status === 204) {
            return null;
        }

        const contentType = response.headers.get('content-type') || '';
        const data = contentType.includes('application/json') ? await response.json() : await response.text();

        if (!response.ok) {
            const message = data && data.message ? data.message : `Request failed with status ${response.status}`;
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

    calculateCalories(food, grams) {
        return this.request(`/calories/calculate?food=${encodeURIComponent(food)}&grams=${encodeURIComponent(grams)}`);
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
