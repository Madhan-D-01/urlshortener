import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { shortenUrl } from '../api/urls';
import { REDIRECT_BASE_URL, SHORT_PREFIX_LABEL } from '../config';
import { formatDateTime } from '../utils/formatDate';
import { getRecentLinks, saveRecentLink } from '../utils/recentLinks';

export default function Home({ user = '', onCopy, onToast }) {
    const [longUrl, setLongUrl] = useState('');
    const [customAlias, setCustomAlias] = useState('');
    const [expiresAt, setExpiresAt] = useState('');
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);
    const [latest, setLatest] = useState(null);
    const [links, setLinks] = useState(() => getRecentLinks(user));

    useEffect(() => {
        setLinks(getRecentLinks(user));
        setLatest(null);
    }, [user]);

    async function handleSubmit(e) {
        e.preventDefault();
        setError('');
        const trimmed = longUrl.trim();
        if (!/^https?:\/\/.+/i.test(trimmed) || trimmed.length > 5000) {
            setError('Please enter a valid http:// or https:// URL (max 5,000 characters).');
            return;
        }
        if (expiresAt && new Date(expiresAt) <= new Date()) {
            setError('Expiration date and time must be in the future.');
            return;
        }

        setLoading(true);
        try {
            const data = await shortenUrl({
                originalUrl: trimmed,
                customAlias,
                expiresAt,
            });
            const shortUrl = data.shortUrl || `${REDIRECT_BASE_URL}${data.shortCode}`;
            const record = { ...data, shortUrl };
            setLatest(record);
            saveRecentLink(record, user);
            setLinks(getRecentLinks(user));
            onToast(`Created ${shortUrl}`);
            setLongUrl('');
            setCustomAlias('');
            setExpiresAt('');
        } catch (err) {
            setError(err.message || 'Failed to shorten URL.');
        } finally {
            setLoading(false);
        }
    }

    return (
        <main className="short-main">
            <div className="mx-auto" style={{ maxWidth: '896px' }}>
                <section className="mb-5">
                    <div className="short-pill mb-2">
                        <span className="material-symbols-outlined" style={{ fontSize: '14px' }}>bolt</span>
                        <span>Fast, deterministic link infrastructure</span>
                    </div>
                    <h1 className="fw-bold mb-2" style={{ fontSize: '32px', letterSpacing: '-0.02em' }}>
                        Shorten &amp; track developer links
                    </h1>
                    <p className="fs-6 mb-0" style={{ color: 'var(--text-muted)', maxWidth: '640px' }}>
                        Create clean, memorable short URLs with custom aliases, optional expiration windows, and real-time click telemetry.
                    </p>
                </section>

                <section className="short-card mb-5" aria-labelledby="shorten-heading">
                    <div className="d-flex align-items-start justify-content-between gap-3 mb-4">
                        <div>
                            <h2 id="shorten-heading" className="h5 fw-semibold mb-1">Create a short link</h2>
                            <p className="mb-0" style={{ color: 'var(--text-muted)' }}>
                                Paste any valid HTTP or HTTPS destination URL below.
                            </p>
                        </div>
                        <span className="short-endpoint-badge d-none d-sm-inline-flex">
                            <span className="method">POST</span>
                            <span>/api/v1/urls/shorten</span>
                        </span>
                    </div>

                    <form onSubmit={handleSubmit} noValidate className="d-flex flex-column gap-4">
                        <div>
                            <label htmlFor="long-url" className="form-label fw-medium">
                                Destination URL <span style={{ color: 'var(--error)' }}>*</span>
                            </label>
                            <input
                                id="long-url"
                                type="url"
                                className="short-input"
                                placeholder="https://docs.example.com/v2/guides/authentication?utm_source=dev"
                                value={longUrl}
                                onChange={(e) => setLongUrl(e.target.value)}
                                required
                            />
                        </div>

                        <div className="row g-3">
                            <div className="col-12 col-md-6">
                                <label htmlFor="custom-alias" className="form-label fw-medium">
                                    Custom alias <span className="small" style={{ color: 'var(--text-muted)' }}>(optional)</span>
                                </label>
                                <div className="short-input-group">
                                    <span className="short-input-group-addon">{SHORT_PREFIX_LABEL}</span>
                                    <input
                                        id="custom-alias"
                                        type="text"
                                        className="short-input font-mono-code"
                                        placeholder="auth-docs-v2"
                                        pattern="[A-Za-z0-9_-]{3,20}"
                                        maxLength={20}
                                        value={customAlias}
                                        onChange={(e) => setCustomAlias(e.target.value)}
                                    />
                                </div>
                                <div className="form-text" style={{ color: 'var(--text-muted)' }}>
                                    3–20 chars: letters, numbers, hyphens, underscores.
                                </div>
                            </div>

                            <div className="col-12 col-md-6">
                                <label htmlFor="expiry-at" className="form-label fw-medium">
                                    Expiration date &amp; time <span className="small" style={{ color: 'var(--text-muted)' }}>(optional)</span>
                                </label>
                                <input
                                    id="expiry-at"
                                    type="datetime-local"
                                    className="short-input"
                                    value={expiresAt}
                                    onChange={(e) => setExpiresAt(e.target.value)}
                                />
                                <div className="form-text" style={{ color: 'var(--text-muted)' }}>
                                    Must be a future date and time. Rate limit: 10 links / min.
                                </div>
                            </div>
                        </div>

                        {error && (
                            <div className="alert alert-danger py-2 px-3 mb-0" role="alert">
                                {error}
                            </div>
                        )}

                        <div className="d-flex justify-content-end">
                            <button type="submit" className="short-btn-primary w-100 w-sm-auto" disabled={loading}>
                                <span>{loading ? 'Shortening...' : 'Shorten URL'}</span>
                                <span className="material-symbols-outlined" style={{ fontSize: '18px' }}>arrow_forward</span>
                            </button>
                        </div>
                    </form>
                </section>

                {latest && (
                    <section className="short-card mb-5">
                        <div className="d-flex flex-column flex-sm-row align-items-sm-center justify-content-between gap-3 pb-4 border-bottom" style={{ borderColor: 'var(--outline-variant)' }}>
                            <div>
                                <div className="d-flex align-items-center gap-2 mb-1">
                                    <span className="short-pill">READY</span>
                                    <span className="small" style={{ color: 'var(--text-muted)' }}>Generated short URL</span>
                                </div>
                                <div className="font-mono-code fw-semibold fs-5 text-break" style={{ color: 'var(--primary)' }}>
                                    {latest.shortUrl}
                                </div>
                            </div>
                            <div className="d-flex align-items-center gap-2">
                                <button type="button" onClick={() => onCopy(latest.shortUrl)} className="short-btn-primary">
                                    <span className="material-symbols-outlined" style={{ fontSize: '18px' }}>content_copy</span>
                                    <span>Copy</span>
                                </button>
                                <a href={latest.shortUrl} target="_blank" rel="noopener noreferrer" className="short-btn-outline px-2" aria-label="Open short link">
                                    <span className="material-symbols-outlined">open_in_new</span>
                                </a>
                            </div>
                        </div>

                        <div className="row g-3 pt-4 align-items-center">
                            <div className="col-12 col-sm-4">
                                <div className="small text-uppercase fw-semibold" style={{ color: 'var(--text-muted)' }}>Created</div>
                                <div>{formatDateTime(latest.createdAt)}</div>
                            </div>
                            <div className="col-12 col-sm-4">
                                <div className="small text-uppercase fw-semibold" style={{ color: 'var(--text-muted)' }}>Expires</div>
                                <div>{formatDateTime(latest.expiresAt)}</div>
                            </div>
                            <div className="col-12 col-sm-4 text-sm-end">
                                <Link to={`/analytics/${encodeURIComponent(latest.shortCode)}`} className="text-decoration-none fw-medium" style={{ color: 'var(--primary)' }}>
                                    View analytics →
                                </Link>
                            </div>
                        </div>
                    </section>
                )}

                <section>
                    <div className="d-flex align-items-center justify-content-between mb-3">
                        <div>
                            <h2 className="h5 fw-semibold mb-1">
                                {user ? `Recent links for ${user}` : 'Recent links on this device'}
                            </h2>
                            <p className="mb-0" style={{ color: 'var(--text-muted)' }}>
                                Quick access to your recently shortened URLs.
                            </p>
                        </div>
                        <span className="small" style={{ color: 'var(--text-muted)' }}>
                            Showing {links.length} links
                        </span>
                    </div>

                    {links.length === 0 ? (
                        <div className="short-card text-center" style={{ color: 'var(--text-muted)' }}>
                            No links created on this device yet.
                        </div>
                    ) : (
                        <div className="short-table-wrap">
                            <table className="short-table">
                                <thead>
                                    <tr>
                                        <th>Short Code</th>
                                        <th>Original URL</th>
                                        <th className="text-end">Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {links.map((item) => {
                                        const href = item.shortUrl || `${REDIRECT_BASE_URL}${item.shortCode}`;
                                        return (
                                            <tr key={item.shortCode}>
                                                <td className="text-nowrap">
                                                    <a href={href} target="_blank" rel="noopener noreferrer" className="font-mono-code text-decoration-none" style={{ color: 'var(--primary)' }}>
                                                        {SHORT_PREFIX_LABEL}{item.shortCode}
                                                    </a>
                                                </td>
                                                <td style={{ maxWidth: '340px' }}>
                                                    <div className="text-truncate" title={item.originalUrl} style={{ color: 'var(--text-muted)' }}>
                                                        {item.originalUrl}
                                                    </div>
                                                </td>
                                                <td className="text-end text-nowrap">
                                                    <button type="button" onClick={() => onCopy(href)} className="short-btn-outline px-2 me-2" aria-label={`Copy ${item.shortCode}`}>
                                                        <span className="material-symbols-outlined" style={{ fontSize: '18px' }}>content_copy</span>
                                                    </button>
                                                    <Link to={`/analytics/${encodeURIComponent(item.shortCode)}`} className="short-btn-outline px-2" aria-label={`Analytics for ${item.shortCode}`}>
                                                        <span className="material-symbols-outlined" style={{ fontSize: '18px' }}>bar_chart</span>
                                                    </Link>
                                                </td>
                                            </tr>
                                        );
                                    })}
                                </tbody>
                            </table>
                        </div>
                    )}
                </section>
            </div>
        </main>
    );
}