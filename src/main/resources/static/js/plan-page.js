async function toggleHeart(event) {
    event.stopPropagation();
    event.preventDefault();
    const currentPage = window.location.pathname.split('/').pop();
    try {
        await FitTrackFavorites.toggle(currentPage, event.currentTarget);
    } catch (error) {
        FitTrackUI.toast(error.message || 'Could not update favorites', 'error');
    }
}

document.addEventListener('DOMContentLoaded', async function () {
    const currentPage = window.location.pathname.split('/').pop();
    await FitTrackFavorites.markFavoriteHearts('.heart-icon', () => currentPage);
    updateNavbarAuthState();
});
