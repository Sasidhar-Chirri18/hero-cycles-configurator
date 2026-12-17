// Authentication & role-based page guard.
window.HC_AUTH = (() => {
    const TOKEN_KEY = 'hc_auth_token';
    const USER_KEY = 'hc_auth_user';

    function getUser() {
        const raw = localStorage.getItem(USER_KEY);
        if (!raw) return null;
        try {
            return JSON.parse(raw);
        } catch {
            return null;
        }
    }

    function getToken() {
        return localStorage.getItem(TOKEN_KEY);
    }

    function saveSession(loginResponse) {
        localStorage.setItem(TOKEN_KEY, loginResponse.token);
        localStorage.setItem(USER_KEY, JSON.stringify(loginResponse.user));
    }

    function clearSession() {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_KEY);
    }

    function getHomeUrl(role) {
        return role === 'ADMIN' ? 'admin-dashboard.html' : 'sales-dashboard.html';
    }

    function requireAuth(allowedRoles = null) {
        const token = getToken();
        const user = getUser();

        if (!token || !user) {
            clearSession();
            window.location.href = 'login.html';
            return null;
        }

        if (Array.isArray(allowedRoles) && allowedRoles.length > 0 && !allowedRoles.includes(user.role)) {
            window.HC_UI.showToast('You do not have permission to access that page.', 'error');
            window.location.href = getHomeUrl(user.role);
            return null;
        }

        return user;
    }

    async function logout() {
        try {
            await window.HC_API.post('/auth/logout', {});
        } catch {
            // Proceed with local token cleanup regardless of network state
        } finally {
            clearSession();
            window.location.href = 'login.html';
        }
    }

    return {
        getUser,
        getToken,
        saveSession,
        clearSession,
        getHomeUrl,
        requireAuth,
        logout
    };
})();
