let weightChart;
let weightEntriesCache = [];
let profileCache = {};
let workoutProgressCache = { completed: 0, total: 7, currentStreak: 0, percentage: 0 };

document.addEventListener('DOMContentLoaded', async function () {
    if (!FitTrackApi.getToken()) {
        window.location.href = 'sign.html';
        return;
    }

    document.getElementById('weightDate').valueAsDate = new Date();
    setupPhotoHandlers();
    setupLogoutPopup();

    try {
        await loadUserData();
        await loadProfile();
        await loadWeights();
        await loadWorkoutProgress();
        initializeWeightChart();
        await loadPhotos();
        loadStats();
        await loadWaitingList();
    } catch (error) {
        FitTrackUI.toast(error.message || 'Could not load dashboard data', 'error', 5000);
        if (error.message && error.message.toLowerCase().includes('sign in')) {
            FitTrackApi.clearSession();
            window.location.href = 'sign.html';
        }
    }
});

function setupLogoutPopup() {
    const popup = document.getElementById('logoutPopup');
    const cancelLogoutButton = document.getElementById('cancelLogoutButton');
    const confirmLogoutButton = document.getElementById('confirmLogoutButton');

    if (cancelLogoutButton) {
        cancelLogoutButton.addEventListener('click', closeLogoutPopup);
    }

    if (confirmLogoutButton) {
        confirmLogoutButton.addEventListener('click', confirmLogout);
    }

    if (!popup) return;

    popup.addEventListener('click', function (event) {
        if (event.target === popup) {
            closeLogoutPopup();
        }
    });

    document.addEventListener('keydown', function (event) {
        if (event.key === 'Escape' && popup.classList.contains('show')) {
            closeLogoutPopup();
        }
    });
}

async function loadUserData() {
    const user = await FitTrackApi.me();
    localStorage.setItem('userName', user.username);
    localStorage.setItem('userEmail', user.email);
    localStorage.setItem('userRole', user.role);
    document.getElementById('userName').textContent = user.username || 'User';

    const adminPageButton = document.getElementById('adminPageButton');
    if (adminPageButton) {
        adminPageButton.classList.toggle('d-none', user.role !== 'ADMIN');
    }
}

async function loadProfile() {
    profileCache = await FitTrackApi.getProfile();

    if (profileCache.height != null) document.getElementById('height').value = profileCache.height;
    if (profileCache.currentWeight != null) document.getElementById('currentWeight').value = profileCache.currentWeight;
    if (profileCache.targetWeight != null) document.getElementById('targetWeight').value = profileCache.targetWeight;
    if (profileCache.activityLevel) document.getElementById('activityLevel').value = profileCache.activityLevel;
    if (profileCache.calorieGoal != null) document.getElementById('calorieGoal').value = profileCache.calorieGoal;
}

async function saveProfile() {
    const profile = {
        height: toNumberOrNull(document.getElementById('height').value),
        currentWeight: toNumberOrNull(document.getElementById('currentWeight').value),
        targetWeight: toNumberOrNull(document.getElementById('targetWeight').value),
        activityLevel: document.getElementById('activityLevel').value || null,
        calorieGoal: toIntegerOrNull(document.getElementById('calorieGoal').value)
    };

    try {
        profileCache = await FitTrackApi.saveProfile(profile);

        if (profile.currentWeight) {
            const today = new Date().toISOString().split('T')[0];
            await FitTrackApi.saveWeight({ date: today, weight: profile.currentWeight });
            await loadWeights();
            updateWeightChart();
        }

        loadStats();
        FitTrackUI.toast('Profile saved successfully!', 'success');
    } catch (error) {
        FitTrackUI.toast(error.message || 'Could not save profile', 'error');
    }
}

async function loadWeights() {
    weightEntriesCache = await FitTrackApi.getWeights();
}

async function loadWorkoutProgress() {
    workoutProgressCache = await FitTrackApi.getWorkoutProgress();
}

function loadStats() {
    const completed = workoutProgressCache.completed || 0;
    const total = workoutProgressCache.total || 7;
    const workoutPercentage = total === 0 ? 0 : Math.round((completed / total) * 100);

    document.getElementById('streakCount').textContent = workoutProgressCache.currentStreak || 0;
    document.getElementById('workoutPercentage').textContent = workoutPercentage + '%';
    document.getElementById('workoutProgressText').textContent = workoutPercentage + '%';
    updateCircularProgress(workoutPercentage);

    const currentWeight = Number(profileCache.currentWeight || 0);
    const targetWeight = Number(profileCache.targetWeight || 0);
    if (currentWeight && targetWeight && weightEntriesCache.length > 0) {
        const initialWeight = Number(weightEntriesCache[0].weight || currentWeight);
        const progress = initialWeight - currentWeight;
        document.getElementById('weightProgress').textContent = progress.toFixed(1) + ' kg';

        const totalGoal = initialWeight - targetWeight;
        let goalPercentage = totalGoal === 0 ? 100 : Math.round((progress / totalGoal) * 100);
        goalPercentage = Math.max(0, Math.min(goalPercentage, 100));
        document.getElementById('goalPercentage').textContent = goalPercentage + '%';
    }
}

function updateCircularProgress(percentage) {
    const circle = document.getElementById('workoutProgressCircle');
    if (!circle) return;
    const circumference = 339.292;
    const offset = circumference - (percentage / 100) * circumference;
    circle.style.strokeDashoffset = offset;
}

async function markWorkoutComplete() {
    const today = new Date().toISOString().split('T')[0];
    const lastCompletedDate = localStorage.getItem('lastWorkoutCompletedDate');

    if (lastCompletedDate === today) {
        FitTrackUI.toast('Workout already marked for today', 'warning');
        return;
    }

    try {
        workoutProgressCache = await FitTrackApi.completeWorkout();
        localStorage.setItem('lastWorkoutCompletedDate', today);
        loadStats();
    } catch (error) {
        FitTrackUI.toast(error.message || 'Could not update workout progress', 'warning');
    }
}

function initializeWeightChart() {
    const ctx = document.getElementById('weightChart').getContext('2d');

    const gradient = ctx.createLinearGradient(0, 0, 0, 300);
    gradient.addColorStop(0, 'rgba(255, 102, 0, 0.5)');
    gradient.addColorStop(1, 'rgba(255, 102, 0, 0.0)');

    weightChart = new Chart(ctx, {
        type: 'line',
        data: {
            labels: getWeightChartLabels(),
            datasets: [{
                label: 'Weight (kg)',
                data: getWeightChartValues(),
                borderColor: '#ff6600',
                backgroundColor: gradient,
                borderWidth: 3,
                fill: true,
                tension: 0.4,
                pointRadius: 5,
                pointBackgroundColor: '#ff6600',
                pointBorderColor: '#fff',
                pointBorderWidth: 2,
                pointHoverRadius: 7
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: true,
            plugins: {
                legend: {
                    display: true,
                    labels: { color: '#fff', font: { size: 14, weight: 'bold' } }
                },
                tooltip: {
                    backgroundColor: 'rgba(0, 0, 0, 0.8)',
                    titleColor: '#ff6600',
                    bodyColor: '#fff',
                    borderColor: '#ff6600',
                    borderWidth: 1,
                    padding: 12,
                    displayColors: false
                }
            },
            scales: {
                y: {
                    beginAtZero: false,
                    ticks: { color: '#fff', font: { size: 12 } },
                    grid: { color: 'rgba(255, 255, 255, 0.1)' }
                },
                x: {
                    ticks: { color: '#fff', font: { size: 12 } },
                    grid: { color: 'rgba(255, 255, 255, 0.1)' }
                }
            }
        }
    });
}

function getWeightChartLabels() {
    return weightEntriesCache.map(entry => {
        const date = new Date(entry.date);
        return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric' });
    });
}

function getWeightChartValues() {
    return weightEntriesCache.map(entry => Number(entry.weight));
}

function addWeightEntry() {
    const modal = new bootstrap.Modal(document.getElementById('weightModal'));
    modal.show();
}

async function saveWeightEntry() {
    const date = document.getElementById('weightDate').value;
    const weight = parseFloat(document.getElementById('weightValue').value);

    if (!date || !weight) {
        FitTrackUI.toast('Please fill in all fields', 'warning');
        return;
    }

    try {
        await FitTrackApi.saveWeight({ date, weight });
        await loadWeights();
        profileCache.currentWeight = weight;
        document.getElementById('currentWeight').value = weight;
        updateWeightChart();
        loadStats();

        bootstrap.Modal.getInstance(document.getElementById('weightModal')).hide();
        document.getElementById('weightValue').value = '';
        document.getElementById('weightDate').valueAsDate = new Date();
    } catch (error) {
        FitTrackUI.toast(error.message || 'Could not save weight entry', 'error');
    }
}

function updateWeightChart() {
    if (!weightChart) return;
    weightChart.data.labels = getWeightChartLabels();
    weightChart.data.datasets[0].data = getWeightChartValues();
    weightChart.update();
}

function setupPhotoHandlers() {
    document.getElementById('beforePhotoInput').addEventListener('change', function (e) {
        handlePhotoUpload(e, 'before');
    });

    document.getElementById('afterPhotoInput').addEventListener('change', function (e) {
        handlePhotoUpload(e, 'after');
    });
}

function handlePhotoUpload(event, type) {
    const file = event.target.files[0];
    if (!file) return;

    const reader = new FileReader();
    reader.onload = async function (e) {
        const photoData = e.target.result;
        try {
            await FitTrackApi.savePhoto(type, photoData);
            displayPhoto(type, photoData);
        } catch (error) {
            FitTrackUI.toast(error.message || 'Could not upload photo', 'error');
        }
    };
    reader.readAsDataURL(file);
}

function displayPhoto(type, photoData) {
    const preview = document.getElementById(`${type}PhotoPreview`);
    preview.innerHTML = `<img src="${photoData}" alt="${type} photo">`;
}

async function loadPhotos() {
    const photos = await FitTrackApi.getPhotos();
    if (photos.BEFORE && photos.BEFORE.dataUrl) {
        displayPhoto('before', photos.BEFORE.dataUrl);
    }
    if (photos.AFTER && photos.AFTER.dataUrl) {
        displayPhoto('after', photos.AFTER.dataUrl);
    }
}

async function logout() {
    const popup = document.getElementById('logoutPopup');
    if (!popup) {
        const confirmed = await FitTrackUI.confirm('Are you sure you want to logout?', {
            title: 'Logout?',
            confirmText: 'Logout',
            cancelText: 'Cancel',
            type: 'warning'
        });
        if (confirmed) {
            await confirmLogout();
        }
        return;
    }

    popup.classList.add('show');
    popup.setAttribute('aria-hidden', 'false');
}

function closeLogoutPopup() {
    const popup = document.getElementById('logoutPopup');
    if (!popup) return;

    popup.classList.remove('show');
    popup.setAttribute('aria-hidden', 'true');
}

async function confirmLogout() {
    await FitTrackApi.logout();
    window.location.href = 'sign.html';
}

window.logout = logout;
window.closeLogoutPopup = closeLogoutPopup;
window.confirmLogout = confirmLogout;

function toNumberOrNull(value) {
    if (value === null || value === undefined || value === '') return null;
    return Number(value);
}

function toIntegerOrNull(value) {
    if (value === null || value === undefined || value === '') return null;
    return parseInt(value, 10);
}

// MR-14: Waiting List
async function loadWaitingList() {
    try {
        const entries = await FitTrackApi.getMyWaitingList();
        const active = entries.filter(e => e.status === 'WAITING' || e.status === 'PROMOTED');
        const section = document.getElementById('waitingListSection');
        const tbody   = document.getElementById('waitingListTable');
        if (!active.length) { section.style.display = 'none'; return; }
        section.style.display = '';
        tbody.innerHTML = active.map(e => `
            <tr>
                <td class="text-capitalize">${e.packageName}</td>
                <td>${e.status === 'PROMOTED' ? '—' : '#' + e.position}</td>
                <td><span class="badge ${e.status === 'PROMOTED' ? 'bg-success' : 'bg-warning text-dark'}">${e.status}</span></td>
                <td>${new Date(e.joinedAt).toLocaleDateString()}</td>
                <td>${e.status === 'WAITING'
                    ? `<button class="btn btn-sm btn-outline-danger" onclick="leaveWaitingList(${e.id}, this)">Leave</button>`
                    : '<span class="text-success small">Go subscribe!</span>'}</td>
            </tr>`).join('');
    } catch (_) { /* non-critical */ }
}

async function leaveWaitingList(entryId, btn) {
    btn.disabled = true;
    try {
        await FitTrackApi.leaveWaitingList(entryId);
        await loadWaitingList();
        FitTrackUI.toast('Removed from waiting list', 'success', 3000);
    } catch (err) {
        btn.disabled = false;
        FitTrackUI.toast(err.message, 'error', 4000);
    }
}
