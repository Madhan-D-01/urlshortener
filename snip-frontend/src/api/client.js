import { API_BASE_URL, TOKEN_STORAGE_KEY } from '../config';

export function getAuthToken() {
    try {
        return localStorage.getItem(TOKEN_STORAGE_KEY) || '';
    } catch {
        return '';
    }
}

export function setAuthSession(token, username) {
    try {
        if (token) localStorage.setItem(TOKEN_STORAGE_KEY, token);
        if (username) localStorage.setItem('short_auth_user', username);
    } catch { }
}

export function clearAuthSession() {
    try {
        localStorage.removeItem(TOKEN_STORAGE_KEY);
        localStorage.removeItem('short_auth_user');
    } catch { }
}

export async function request(path, options = {}) {
    const token = getAuthToken();
    const headers = {
        ...(options.body ? { 'Content-Type': 'application/json' } : {}),
        ...(token && options.auth !== false ? { Authorization: `Bearer ${token}` } : {}),
        ...(options.headers || {}),
    };

    const res = await fetch(`${API_BASE_URL}${path}`, {
        ...options,
        headers,
    });

    const data = await res.json().catch(() => null);

    if (!res.ok) {
        if (res.status === 401 && token && !path.startsWith('/api/v1/auth')) {
            clearAuthSession();
            window.location.assign('/login');
        }
        if (data && typeof data === 'object') {
            const firstFieldError = Object.values(data).find((v) => typeof v === 'string');
            throw new Error(
                data.message || data.error || firstFieldError || `Request failed (${res.status})`
            );
        }
        throw new Error(`Request failed (${res.status})`);
    }

    return data;
}