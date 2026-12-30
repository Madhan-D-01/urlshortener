import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { deleteUrl } from '../api/urls';
import { REDIRECT_BASE_URL, SHORT_PREFIX_LABEL } from '../config';
import { formatDateTime } from '../utils/formatDate';
import { getRecentLinks, removeRecentLink } from '../utils/recentLinks';

export default function Profile({ user = '', onCopy, onToast, onLogout }) {
    const navigate = useNavigate();
    const [links, setLinks] = useState(() => getRecentLinks(user));
    const [targetCode, setTargetCode] = useState('');
    const [deleting, setDeleting] = useState(false);
    const [error, setError] = useState('');

    useEffect(() => {
        setLinks(getRecentLinks(user));
    }, [user]);

    if (!user) {
        return (
            <main className="short-main d-flex align-items-center justify-content-center">
                <section className="short-card text-center" style={{ maxWidth: '480px' }}>
                    <div className="short-endpoint-badge mb-3">
                        <span className="material-symbols-outlined" style={{ fontSize: '16px' }}>person_off</span>
                        <span>Not signed in</span>
                    </div>
                    <h1 className="h4 fw-bold mb-2">Sign in to view your profile</h1>
                    <p className="mb-4" style={{ color: 'var(--text-muted)' }}>
                        Access your saved short links, manage expiration windows, and inspect link analytics.
                    </p>
                    <div className="d-flex flex-column flex-sm-row justify-content-center gap-2">
                        <Link to="/login" className="short-btn-primary">Login</Link>
                        <Link to="/register" className="short-btn-outline">Register</Link>
                    </div>
                </section>
            </main>
        );
    }

    const totalClicks = links.reduce((sum, item) => sum + Number(item.clicks ?? 0), 0);
    const initials = user
        .trim()
        .split(/\s+/)
        .map((part) => part[0]?.toUpperCase() || '')
        .slice(0, 2)
        .join('');

    async function handleConfirmDelete() {
        if (!targetCode) return;
        setDeleting(true);
        setError('');
        try {
            await deleteUrl(targetCode);
            removeRecentLink(targetCode, user);
            setLinks(getRecentLinks(user));
            onToast(`Deleted ${SHORT_PREFIX_LABEL}${targetCode}`);
            setTargetCode('');
        } catch (err) {
            setError(err.message || 'Failed to delete link.');
            setTargetCode('');
        } finally {
            setDeleting(false);
        }
    }

    return (
        <main className="short-main">
            <div className="mx-auto" style={{ maxWidth: '960px' }}>
                {/* Profile Header Card */}
                <section className="short-card mb-4">
                    <div className="d-flex flex-column flex-sm-row align-items-sm-center justify-content-between gap-3">
                        <div className="d-flex align-items-center gap-3">
                            <div
                                className="d-flex align-items-center justify-content-center fw-bold flex-shrink-0"
                                style={{
                                    width: '56px',
                                    height: '56px',
                                    borderRadius: 'var(--radius-xl)',
                                    background: 'var(--primary-container)',
                                    color: 'var(--on-primary)',
                                    fontSize: '20px',
                                }}
                            >
                                {initials || 'U'}
                            </div>
                            <div>
                                <div className="d-flex align-items-center gap-2">
                                    <h1 className="h4 fw-bold mb-0">{user}</h1>
                                    <span className="short-pill">ACTIVE</span>
                                </div>
                                <p className="mb-0 small" style={{ color: 'var(--text-muted)' }}>
                                    Snip Developer Workspace · Signed in
                                </p>
                            </div>
                        </div>

                        <div className="d-flex align-items-center gap-2">
                            <Link to="/" className="short-btn-primary">
                                <span className="material-symbols-outlined" style={{ fontSize: '18px' }}>add_link</span>
                                <span>New link</span>
                            </Link>
                            <button
                                type="button"
                                onClick={() => {
                                    onLogout();
                                    navigate('/');
                                }}
                                className="short-btn-outline"
                            >
                                <span className="material-symbols-outlined" style={{ fontSize: '18px' }}>logout</span>
                                <span>Logout</span>
                            </button>
                        </div>
                    </div>
                </section>

                {/* Summary Stats */}
                <section className="row g-3 mb-4">
                    <div className="col-12 col-sm-6">
                        <div className="short-card h-100">
                            <div className="small fw-medium mb-1" style={{ color: 'var(--text-muted)' }}>
                                Saved Links (This Device)
                            </div>
                            <div className="fw-bold font-mono-code" style={{ fontSize: '28px' }}>
                                {links.length}
                            </div>
                        </div>
                    </div>
                    <div className="col-12 col-sm-6">
                        <div className="short-card h-100">
                            <div className="small fw-medium mb-1" style={{ color: 'var(--text-muted)' }}>
                                Tracked Clicks (Cached)
                            </div>
                            <div className="fw-bold font-mono-code" style={{ fontSize: '28px' }}>
                                {totalClicks.toLocaleString()}
                            </div>
                        </div>
                    </div>
                </section>

                {error && (
                    <div className="alert alert-danger py-2 px-3 mb-4" role="alert">
                        {error}
                    </div>
                )}

                {/* User's Links Table */}
                <section>
                    <div className="d-flex align-items-center justify-content-between mb-3">
                        <div>
                            <h2 className="h5 fw-semibold mb-1">Your shortened links</h2>
                            <p className="mb-0" style={{ color: 'var(--text-muted)' }}>
                                Links created while signed in as <strong>{user}</strong>.
                            </p>
                        </div>
                        <span className="small" style={{ color: 'var(--text-muted)' }}>
                            {links.length} total
                        </span>
                    </div>

                    {links.length === 0 ? (
                        <div className="short-card text-center py-5" style={{ color: 'var(--text-muted)' }}>
                            <p className="mb-3">You haven't created any links while signed in yet.</p>
                            <Link to="/" className="short-btn-primary">Create your first link</Link>
                        </div>
                    ) : (
                        <div className="short-table-wrap">
                            <table className="short-table">
                                <thead>
                                    <tr>
                                        <th>Short Code</th>
                                        <th>Original URL</th>
                                        <th>Expires</th>
                                        <th className="text-end">Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {links.map((item) => {
                                        const href = item.shortUrl || `${REDIRECT_BASE_URL}${item.shortCode}`;
                                        return (
                                            <tr key={item.shortCode}>
                                                <td className="text-nowrap">
                                                    <a
                                                        href={href}
                                                        target="_blank"
                                                        rel="noopener noreferrer"
                                                        className="font-mono-code text-decoration-none"
                                                        style={{ color: 'var(--primary)' }}
                                                    >
                                                        {SHORT_PREFIX_LABEL}
                                                        {item.shortCode}
                                                    </a>
                                                </td>
                                                <td style={{ maxWidth: '300px' }}>
                                                    <div className="text-truncate" title={item.originalUrl} style={{ color: 'var(--text-muted)' }}>
                                                        {item.originalUrl}
                                                    </div>
                                                </td>
                                                <td className="text-nowrap small" style={{ color: 'var(--text-muted)' }}>
                                                    {formatDateTime(item.expiresAt)}
                                                </td>
                                                <td className="text-end text-nowrap">
                                                    <button
                                                        type="button"
                                                        onClick={() => onCopy(href)}
                                                        className="short-btn-outline px-2 me-2"
                                                        aria-label={`Copy ${item.shortCode}`}
                                                    >
                                                        <span className="material-symbols-outlined" style={{ fontSize: '18px' }}>content_copy</span>
                                                    </button>
                                                    <Link
                                                        to={`/analytics/${encodeURIComponent(item.shortCode)}`}
                                                        className="short-btn-outline px-2 me-2"
                                                        aria-label={`Analytics for ${item.shortCode}`}
                                                    >
                                                        <span className="material-symbols-outlined" style={{ fontSize: '18px' }}>bar_chart</span>
                                                    </Link>
                                                    <button
                                                        type="button"
                                                        onClick={() => setTargetCode(item.shortCode)}
                                                        className="short-btn-danger-soft px-2"
                                                        aria-label={`Delete ${item.shortCode}`}
                                                    >
                                                        <span className="material-symbols-outlined" style={{ fontSize: '18px' }}>delete</span>
                                                    </button>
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

            {/* Delete Confirmation Modal */}
            {targetCode && (
                <div className="short-backdrop" role="dialog" aria-modal="true" onClick={() => setTargetCode('')}>
                    <div className="short-modal" onClick={(e) => e.stopPropagation()}>
                        <h2 className="h5 fw-semibold mb-1">Delete short link?</h2>
                        <p className="mt-2" style={{ color: 'var(--text-muted)' }}>
                            Deleting <span className="font-mono-code">{SHORT_PREFIX_LABEL}{targetCode}</span> immediately disables redirects and removes analytics history.
                        </p>
                        <div className="d-flex justify-content-end gap-2 mt-4 pt-3 border-top" style={{ borderColor: 'var(--outline-variant)' }}>
                            <button type="button" onClick={() => setTargetCode('')} className="short-btn-outline">
                                Cancel
                            </button>
                            <button type="button" onClick={handleConfirmDelete} className="short-btn-danger-soft" disabled={deleting}>
                                {deleting ? 'Deleting...' : 'Delete link'}
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </main>
    );
}