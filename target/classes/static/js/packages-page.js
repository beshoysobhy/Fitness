// MR-14: map HTML card titles to backend package names (lowercase, no "Plan" suffix)
const PACKAGE_NAME_MAP = {
    'Basic Plan':   'basic',
    'Premium Plan': 'premium',
    'Elite Plan':   'elite'
};

async function initPackageButtons() {
    updateNavbarAuthState();

    const buttons = document.querySelectorAll('.plan-card .btn-custom');

    for (const button of buttons) {
        const card        = button.closest('.plan-card');
        const displayName = button.dataset.packageName || card.querySelector('.card-title').textContent.trim();
        const backendName = PACKAGE_NAME_MAP[displayName] || displayName.toLowerCase().replace(' plan', '');
        const price       = Number(button.dataset.price || (card.querySelector('.price').textContent.match(/\d+(\.\d+)?/) || ['0'])[0]);
        const billingCycle = button.dataset.billingCycle || 'MONTHLY';

        try {
            const status = await FitTrackApi.getPackageStatus(backendName);
            if (status.full) {
                button.textContent = 'Join Waiting List';
                button.classList.add('btn-waiting');
                button.dataset.waitingPackage = backendName;
                button.dataset.waitingDisplay = displayName;
            }
        } catch (_) { /* no token or network error — keep Subscribe button */ }

        button.addEventListener('click', async function (event) {
            event.preventDefault();

            if (!FitTrackApi.getToken()) {
                window.location.href = 'register.html';
                return;
            }

            if (this.dataset.waitingPackage) {
                await handleJoinWaitingList(this.dataset.waitingPackage, this.dataset.waitingDisplay, this);
            } else {
                const selectedPlan = { packageName: displayName, price, billingCycle };
                localStorage.setItem('pendingSubscription', JSON.stringify(selectedPlan));
                const params = new URLSearchParams({ packageName: displayName, price: String(price), billingCycle });
                window.location.href = `payment.html?${params.toString()}`;
            }
        });
    }
}

async function handleJoinWaitingList(packageName, displayName, button) {
    button.disabled = true;
    button.textContent = 'Joining…';
    try {
        await FitTrackApi.joinWaitingList(packageName);
        button.textContent = '✓ On Waiting List';
        button.classList.add('btn-success');
        button.classList.remove('btn-waiting');
        showPackageAlert(`You have been added to the waiting list for the ${displayName}. We will notify you when a spot opens up.`, 'success');
    } catch (err) {
        button.disabled = false;
        button.textContent = 'Join Waiting List';
        showPackageAlert(err.message, 'danger');
    }
}

function showPackageAlert(message, type) {
    let alert = document.getElementById('packageAlert');
    if (!alert) {
        alert = document.createElement('div');
        alert.id = 'packageAlert';
        alert.className = 'container mt-3';
        document.querySelector('.container.my-5').before(alert);
    }
    alert.innerHTML = `<div class="alert alert-${type} alert-dismissible fade show" role="alert">
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>`;
}

document.addEventListener('DOMContentLoaded', initPackageButtons);
