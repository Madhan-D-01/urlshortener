const LEGACY_KEY = 'short_recent_links';
const MAX = 10;

function getStorageKey(user) {
    const cleanUser = typeof user === 'string' ? user.trim() : '';
    return cleanUser ? `short_recent_links_user_${cleanUser}` : 'short_recent_links_guest';
}

export function getRecentLinks(user = '') {
    const key = getStorageKey(user);
    try {
        let raw = localStorage.getItem(key);
        if (!raw && !user) {
            raw = localStorage.getItem(LEGACY_KEY);
            if (raw) {
                localStorage.setItem(key, raw);
                localStorage.removeItem(LEGACY_KEY);
            }
        }
        const parsed = raw ? JSON.parse(raw) : [];
        return Array.isArray(parsed) ? parsed : [];
    } catch {
        return [];
    }
}

export function saveRecentLink(link, user = '') {
    if (!link?.shortCode) return;
    const key = getStorageKey(user);
    const existing = getRecentLinks(user).filter((item) => item.shortCode !== link.shortCode);
    const next = [
        {
            shortCode: link.shortCode,
            shortUrl: link.shortUrl,
            originalUrl: link.originalUrl,
            createdAt: link.createdAt || new Date().toISOString(),
            expiresAt: link.expiresAt || null,
            clicks: link.clicks ?? 0,
            owner: user || null,
        },
        ...existing,
    ].slice(0, MAX);
    try {
        localStorage.setItem(key, JSON.stringify(next));
    } catch { }
}

export function removeRecentLink(shortCode, user = '') {
    const key = getStorageKey(user);
    const next = getRecentLinks(user).filter((item) => item.shortCode !== shortCode);
    try {
        localStorage.setItem(key, JSON.stringify(next));
    } catch { }
}