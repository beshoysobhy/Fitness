document.addEventListener('DOMContentLoaded', function () {
    updateNavbarAuthState();

    document.querySelectorAll('.plan-card .btn-custom').forEach(button => {
        button.addEventListener('click', async function (event) {
            event.preventDefault();

            if (!FitTrackApi.getToken()) {
                window.location.href = 'register.html';
                return;
            }

            const card = event.currentTarget.closest('.plan-card');
            const packageName = card.querySelector('.card-title').textContent.trim();
            const priceText = card.querySelector('.price').textContent;
            const price = Number((priceText.match(/\d+(\.\d+)?/) || ['0'])[0]);

            try {
                await FitTrackApi.subscribe({ packageName, price, billingCycle: 'MONTHLY' });
                alert(`${packageName} saved to your account.`);
            } catch (error) {
                alert(error.message || 'Could not save subscription');
            }
        });
    });
});
