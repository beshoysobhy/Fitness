async function loadFavorites() {
    if (!FitTrackApi.getToken()) {
        window.location.href = 'sign.html';
        return;
    }

    const favorites = await FitTrackApi.getFavorites();
    document.getElementById('emptyState').style.display = 'none';
    document.getElementById('workoutSection').style.display = 'none';
    document.getElementById('mealSection').style.display = 'none';

    if (favorites.length === 0) {
        document.getElementById('emptyState').style.display = 'block';
        return;
    }

    const workoutFavs = favorites.filter(item => item.category === 'workout');
    const mealFavs = favorites.filter(item => item.category === 'meal');

    if (workoutFavs.length > 0) {
        document.getElementById('workoutSection').style.display = 'block';
        document.getElementById('workoutFavorites').innerHTML = workoutFavs.map(createFavoriteCard).join('');
    }

    if (mealFavs.length > 0) {
        document.getElementById('mealSection').style.display = 'block';
        document.getElementById('mealFavorites').innerHTML = mealFavs.map(createFavoriteCard).join('');
    }
}

function createFavoriteCard(item) {
    const meta = FitTrackFavorites.getMeta(item.url);
    const badge = meta.badge ? `<span class="badge ${meta.badgeClass} mb-2">${meta.badge}</span>` : '';
    return `
        <div class="col-lg-4 col-md-6">
            <div class="item bg-white p-3 rounded shadow-sm text-center position-relative favorite-item">
                <div class="remove-favorite" onclick="removeFavorite('${item.url}')">
                    <i class="fas fa-times"></i>
                </div>
                <a href="${item.url}" class="text-decoration-none">
                    <img class="img-fluid mb-3 card-img-top" src="${item.image || meta.image}" alt="${item.title}">
                    ${badge}
                    <h4 class="text-dark">${item.title}</h4>
                </a>
            </div>
        </div>
    `;
}

async function removeFavorite(url) {
    try {
        await FitTrackApi.removeFavoriteByUrl(url);
        await FitTrackFavorites.syncCache();
        await loadFavorites();
    } catch (error) {
        alert(error.message || 'Could not remove favorite');
    }
}

document.addEventListener('DOMContentLoaded', async function () {
    try {
        await loadFavorites();
        updateNavbarAuthState();
    } catch (error) {
        alert(error.message || 'Could not load favorites');
    }
});
