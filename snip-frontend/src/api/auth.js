import { request } from './client';

export function loginUser({ username, password }) {
    return request('/api/v1/auth/login', {
        method: 'POST',
        auth: false,
        body: JSON.stringify({ username, password }),
    });
}

export function registerUser({ username, email, password }) {
    return request('/api/v1/auth/register', {
        method: 'POST',
        auth: false,
        body: JSON.stringify({ username, email, password }),
    });
}