document.addEventListener('DOMContentLoaded', function () {
    updateNavbarAuthState();

    document.querySelectorAll('.plan-card .btn-custom').forEach(button => {
        button.addEventListener('click', function (event) {
            event.preventDefault();

            if (!FitTrackApi.getToken()) {
                window.location.href = 'register.html';
                return;
            }

            const card = event.currentTarget.closest('.plan-card');
            const packageName = event.currentTarget.dataset.packageName
                || card.querySelector('.card-title').textContent.trim();
            const price = Number(event.currentTarget.dataset.price
                || (card.querySelector('.price').textContent.match(/\d+(\.\d+)?/) || ['0'])[0]);
            const billingCycle = event.currentTarget.dataset.billingCycle || 'MONTHLY';

            const selectedPlan = { packageName, price, billingCycle };
            localStorage.setItem('pendingSubscription', JSON.stringify(selectedPlan));

            const params = new URLSearchParams({
                packageName,
                price: String(price),
                billingCycle
            });
            window.location.href = `payment.html?${params.toString()}`;
        });
    });
});
