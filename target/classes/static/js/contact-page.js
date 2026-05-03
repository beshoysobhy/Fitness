async function submitContact() {
    const payload = {
        name: document.getElementById('name').value.trim(),
        email: document.getElementById('email').value.trim(),
        subject: document.getElementById('subject').value.trim(),
        message: document.getElementById('message').value.trim()
    };

    try {
        await FitTrackApi.sendContact(payload);
        alert('Thank you! Your message has been sent.');
        document.getElementById('contactForm').reset();
    } catch (error) {
        alert(error.message || 'Could not send message');
    }
    return false;
}

document.addEventListener('DOMContentLoaded', updateNavbarAuthState);
