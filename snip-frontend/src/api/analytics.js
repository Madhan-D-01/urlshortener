import { request } from './client';

export function getAnalytics(shortCode) {
    return request(`/api/v1/analytics/${encodeURIComponent(shortCode)}`);
}