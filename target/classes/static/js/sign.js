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

        await Swal.fire({
            icon: 'success',
            title: 'Signed in successfully!',
            timer: 1500,
            showConfirmButton: false
        });

        window.location.href = 'userdashboard.html';

    } catch (error) {
        Swal.fire({
            icon: 'error',
            title: 'Sign in failed',
            text: error.message || 'Please try again'
        });
    }
}