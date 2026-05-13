let selectedSubscription = null;
let shouldRedirectAfterModal = false;

document.addEventListener('DOMContentLoaded', function () {
    if (!FitTrackApi.getToken()) {
        window.location.href = 'sign.html';
        return;
    }

    selectedSubscription = readSelectedSubscription();
    if (!selectedSubscription) {
        window.location.href = 'packages.html';
        return;
    }

    renderSelectedSubscription(selectedSubscription);
    setupPaymentMethodSelection();
    setupCardFormatting();

    document.getElementById('paymentForm').addEventListener('submit', processPayment);
});

function readSelectedSubscription() {
    const params = new URLSearchParams(window.location.search);
    const packageName = params.get('packageName');
    const price = Number(params.get('price'));
    const billingCycle = params.get('billingCycle') || 'MONTHLY';

    if (packageName && price) {
        const plan = { packageName, price, billingCycle };
        localStorage.setItem('pendingSubscription', JSON.stringify(plan));
        return plan;
    }

    try {
        const storedPlan = JSON.parse(localStorage.getItem('pendingSubscription') || 'null');
        if (storedPlan && storedPlan.packageName && Number(storedPlan.price)) {
            return storedPlan;
        }
    } catch (error) {
        localStorage.removeItem('pendingSubscription');
    }

    return null;
}

function renderSelectedSubscription(plan) {
    document.getElementById('selectedPackageName').textContent = plan.packageName;
    document.getElementById('selectedPackagePrice').textContent = `$${Number(plan.price).toFixed(2)} / ${formatBillingCycle(plan.billingCycle)}`;
    document.getElementById('payButton').innerHTML = `<i class="fas fa-lock"></i> Pay $${Number(plan.price).toFixed(2)}`;
}

function setupPaymentMethodSelection() {
    const methods = document.querySelectorAll('.payment-methods img');

    methods.forEach(method => {
        method.addEventListener('click', function () {
            selectPaymentMethod(methods, method);
        });

        method.addEventListener('keydown', function (event) {
            if (event.key === 'Enter' || event.key === ' ') {
                event.preventDefault();
                selectPaymentMethod(methods, method);
            }
        });
    });
}

function selectPaymentMethod(methods, selectedMethod) {
    methods.forEach(method => method.classList.remove('active'));
    selectedMethod.classList.add('active');
}

function setupCardFormatting() {
    const cardInput = document.getElementById('cardNumber');
    const expiryInput = document.getElementById('expiry');
    const cvvInput = document.getElementById('cvv');

    cardInput.addEventListener('input', function () {
        const value = cardInput.value.replace(/\D/g, '').slice(0, 16);
        cardInput.value = value.replace(/(.{4})/g, '$1 ').trim();
    });

    expiryInput.addEventListener('input', function () {
        const value = expiryInput.value.replace(/\D/g, '').slice(0, 4);
        expiryInput.value = value.length > 2 ? `${value.slice(0, 2)}/${value.slice(2)}` : value;
    });

    cvvInput.addEventListener('input', function () {
        cvvInput.value = cvvInput.value.replace(/\D/g, '').slice(0, 4);
    });
}

async function processPayment(event) {
    event.preventDefault();

    const payButton = document.getElementById('payButton');
    const errorElement = document.getElementById('paymentError');
    errorElement.textContent = '';

    const cardNumber = document.getElementById('cardNumber').value.replace(/\s/g, '');
    const expiry = document.getElementById('expiry').value.trim();
    const cvv = document.getElementById('cvv').value.trim();

    if (!isValidPaymentForm(cardNumber, expiry, cvv)) {
        errorElement.textContent = 'Please enter a valid card number, expiry date, and CVV.';
        return;
    }

    try {
        payButton.disabled = true;
        payButton.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Processing...';

        await FitTrackApi.subscribe({
            packageName: selectedSubscription.packageName,
            price: Number(selectedSubscription.price),
            billingCycle: selectedSubscription.billingCycle || 'MONTHLY'
        });

        localStorage.removeItem('pendingSubscription');
        shouldRedirectAfterModal = true;
        showModal('success', 'Payment Successful!', `${selectedSubscription.packageName} is now active on your account.`);
    } catch (error) {
        showModal('failed', 'Payment Failed', error.message || 'Sorry, your payment could not be processed. Try again.');
    } finally {
        payButton.disabled = false;
        payButton.innerHTML = `<i class="fas fa-lock"></i> Pay $${Number(selectedSubscription.price).toFixed(2)}`;
    }
}

function isValidPaymentForm(cardNumber, expiry, cvv) {
    if (!/^\d{16}$/.test(cardNumber)) return false;
    if (!/^\d{2}\/\d{2}$/.test(expiry)) return false;
    if (!/^\d{3,4}$/.test(cvv)) return false;

    const [monthText, yearText] = expiry.split('/');
    const month = Number(monthText);
    const year = Number(`20${yearText}`);
    if (month < 1 || month > 12) return false;

    const now = new Date();
    const expiryDate = new Date(year, month, 0, 23, 59, 59);
    return expiryDate >= now;
}

function showModal(type, title, message) {
    const modal = document.getElementById('paymentModal');
    const modalContent = modal.querySelector('.modal-content');
    const modalIcon = document.getElementById('modalIcon');
    const modalTitle = document.getElementById('modalTitle');
    const modalMessage = document.getElementById('modalMessage');

    modalContent.classList.remove('success-modal', 'failed-modal');
    if (type === 'success') {
        modalContent.classList.add('success-modal');
        modalIcon.className = 'modal-icon fas fa-check-circle success';
        modalTitle.className = 'success';
    } else {
        modalContent.classList.add('failed-modal');
        modalIcon.className = 'modal-icon fas fa-times-circle failed';
        modalTitle.className = 'failed';
    }

    modalTitle.textContent = title;
    modalMessage.textContent = message;
    modal.style.display = 'flex';
}

function closeModal() {
    document.getElementById('paymentModal').style.display = 'none';
    if (shouldRedirectAfterModal) {
        window.location.href = 'userdashboard.html';
    }
}

function formatBillingCycle(cycle) {
    return String(cycle || 'MONTHLY').toLowerCase();
}

window.onclick = function (event) {
    const modal = document.getElementById('paymentModal');
    if (event.target === modal) {
        closeModal();
    }
};
