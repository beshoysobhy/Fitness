function validateSignin() {
    let valid = true;

    const email = document.getElementById('signin-email').value.trim();
    const emailRegex = /^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
    if (!emailRegex.test(email)) {
        document.getElementById('signEmailError').textContent = 'Invalid email format';
        valid = false;
    } else {
        document.getElementById('signEmailError').textContent = '';
    }

    const password = document.getElementById('signin-password').value;
    if (password === '') {
        document.getElementById('signPasswordError').textContent = 'Password required';
        valid = false;
    } else {
        document.getElementById('signPasswordError').textContent = '';
    }

    if (valid) {
        signinUser(email, password);
    }
    return false;
}

async function signinUser(email, password) {
    try {
        const response = await FitTrackApi.login({ email, password });
        FitTrackApi.saveSession(response);
        FitTrackUI.toast('Sign in successful!', 'success');

        const requestedRedirect = localStorage.getItem('fittrackRedirectAfterLogin');
        localStorage.removeItem('fittrackRedirectAfterLogin');

        if (requestedRedirect === 'admin.html' && response.user.role === 'ADMIN') {
            window.location.href = 'admin.html';
            return;
        }

        if (requestedRedirect === 'admin.html' && response.user.role !== 'ADMIN') {
            FitTrackUI.toast('This is not an admin account. Opening the normal dashboard instead.', 'warning', 4500);
        }

        window.location.href = 'userdashboard.html';
    } catch (error) {
        FitTrackUI.toast(error.message || 'Sign in failed', 'error', 5000);
    }
}


document.addEventListener('DOMContentLoaded', function () {
    const notice = localStorage.getItem('fittrackAuthNotice');
    if (notice) {
        localStorage.removeItem('fittrackAuthNotice');
        FitTrackUI.toast(notice, 'warning', 5000);
    }
});
