import { request } from './client';

export function shortenUrl({ originalUrl, customAlias, expiresAt }) {
    const normalizedExpiry = expiresAt
        ? new Date(expiresAt).toISOString().slice(0, 19)
        : null;

    return request('/api/v1/urls/shorten', {
        method: 'POST',
        body: JSON.stringify({
            originalUrl,
            customAlias: customAlias?.trim() ? customAlias.trim() : null,
            expiresAt: normalizedExpiry,
        }),
    });
}

export function deleteUrl(shortCode) {
    return request(`/api/v1/urls/${encodeURIComponent(shortCode)}`, {
        method: 'DELETE',
    });
}