document.addEventListener('DOMContentLoaded', () => {
    const existingUser = window.HC_AUTH.getUser();
    if (existingUser && window.HC_AUTH.getToken()) {
        window.location.replace(window.HC_AUTH.getHomeUrl(existingUser.role));
        return;
    }

    const form = document.getElementById('register-form');
    const alertBox = document.getElementById('register-alert');
    const submitBtn = document.getElementById('register-submit-btn');

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        alertBox.classList.add('hidden');

        const fullName = document.getElementById('reg-fullname').value.trim();
        const username = document.getElementById('reg-username').value.trim();
        const email = document.getElementById('reg-email').value.trim();
        const password = document.getElementById('reg-password').value;

        if (!fullName || username.length < 3 || !email || password.length < 6) {
            alertBox.textContent = 'Please fill all fields (username >= 3 chars, password >= 6 chars).';
            alertBox.classList.remove('hidden');
            return;
        }

        window.HC_UI.setButtonLoading(submitBtn, true, 'Creating account...');
        try {
            const response = await window.HC_API.post('/auth/register', {
                fullName,
                username,
                email,
                password
            });
            window.HC_AUTH.saveSession(response);
            window.location.href = window.HC_AUTH.getHomeUrl(response.user.role);
        } catch (err) {
            alertBox.textContent = err.message || 'Unable to create account.';
            alertBox.classList.remove('hidden');
        } finally {
            window.HC_UI.setButtonLoading(submitBtn, false);
        }
    });
});
