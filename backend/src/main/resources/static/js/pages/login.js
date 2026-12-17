document.addEventListener('DOMContentLoaded', () => {
    const existingUser = window.HC_AUTH.getUser();
    if (existingUser && window.HC_AUTH.getToken()) {
        window.location.replace(window.HC_AUTH.getHomeUrl(existingUser.role));
        return;
    }

    const params = new URLSearchParams(window.location.search);
    const alertBox = document.getElementById('login-alert');
    if (params.get('expired') === '1') {
        alertBox.textContent = 'Your session expired. Please sign in again.';
        alertBox.classList.remove('hidden');
    }

    const form = document.getElementById('login-form');
    const usernameInput = document.getElementById('username');
    const passwordInput = document.getElementById('password');
    const submitBtn = document.getElementById('login-submit-btn');

    document.getElementById('fill-admin-btn').addEventListener('click', () => {
        usernameInput.value = 'admin';
        passwordInput.value = 'Admin@123';
    });

    document.getElementById('fill-sales-btn').addEventListener('click', () => {
        usernameInput.value = 'sales1';
        passwordInput.value = 'Sales@123';
    });

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        alertBox.classList.add('hidden');

        const username = usernameInput.value.trim();
        const password = passwordInput.value;

        if (!username || !password) {
            alertBox.textContent = 'Please enter both username and password.';
            alertBox.classList.remove('hidden');
            return;
        }

        window.HC_UI.setButtonLoading(submitBtn, true, 'Signing in...');
        try {
            const response = await window.HC_API.post('/auth/login', { username, password });
            window.HC_AUTH.saveSession(response);
            window.location.href = window.HC_AUTH.getHomeUrl(response.user.role);
        } catch (err) {
            alertBox.textContent = err.message || 'Unable to sign in. Please verify your credentials.';
            alertBox.classList.remove('hidden');
        } finally {
            window.HC_UI.setButtonLoading(submitBtn, false);
        }
    });
});
