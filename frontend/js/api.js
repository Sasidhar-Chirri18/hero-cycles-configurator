// Centralized REST API client with JWT injection and standardized error extraction.
window.HC_API = (() => {
    const TOKEN_KEY = 'hc_auth_token';
    const USER_KEY = 'hc_auth_user';

    function getToken() {
        return localStorage.getItem(TOKEN_KEY);
    }

    async function request(path, options = {}) {
        const url = `${window.HC_CONFIG.API_BASE_URL}${path}`;
        const headers = {
            'Content-Type': 'application/json',
            ...(options.headers || {})
        };

        const token = getToken();
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }

        const response = await fetch(url, {
            ...options,
            headers
        });

        let data = null;
        const text = await response.text();
        if (text) {
            try {
                data = JSON.parse(text);
            } catch {
                data = { message: text };
            }
        }

        if (!response.ok) {
            if (response.status === 401 && !path.startsWith('/auth/login')) {
                localStorage.removeItem(TOKEN_KEY);
                localStorage.removeItem(USER_KEY);
                window.location.href = 'login.html?expired=1';
            }

            let errorMessage = data?.message || `Request failed with status ${response.status}`;
            if (data?.fieldErrors && typeof data.fieldErrors === 'object') {
                const details = Object.values(data.fieldErrors).join(' ');
                if (details) errorMessage = `${errorMessage} ${details}`;
            }

            const err = new Error(errorMessage);
            err.status = response.status;
            err.data = data;
            throw err;
        }

        return data;
    }

    return {
        get: (path) => request(path, { method: 'GET' }),
        post: (path, body) => request(path, { method: 'POST', body: JSON.stringify(body) }),
        put: (path, body) => request(path, { method: 'PUT', body: JSON.stringify(body) }),
        patch: (path, body) => request(path, { method: 'PATCH', body: JSON.stringify(body) })
    };
})();
