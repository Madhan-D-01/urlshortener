import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { getAnalytics } from '../api/analytics';
import { deleteUrl } from '../api/urls';
import { REDIRECT_BASE_URL, SHORT_PREFIX_LABEL } from '../config';
import { removeRecentLink } from '../utils/recentLinks';

export default function Analytics({ user = '', onCopy, onToast }) {
  const { code: codeFromUrl } = useParams();
  const navigate = useNavigate();

  const [searchInput, setSearchInput] = useState(codeFromUrl || '');
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [deleteOpen, setDeleteOpen] = useState(false);
  const [deleting, setDeleting] = useState(false);

  async function fetchCode(shortCode) {
    setError('');
    setData(null);
    setLoading(true);
    try {
      const res = await getAnalytics(shortCode.trim());
      setData(res);
    } catch (err) {
      setError(user ? err.message : 'Please log in to view analytics for your links.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    if (codeFromUrl) {
      setSearchInput(codeFromUrl);
      fetchCode(codeFromUrl);
    } else {
      setData(null);
      setError('');
    }
  }, [codeFromUrl]);

  function handleLookup(e) {
    e.preventDefault();
    const trimmed = searchInput.trim();
    if (!trimmed) return;
    if (trimmed === codeFromUrl) {
      fetchCode(trimmed);
    } else {
      navigate(`/analytics/${encodeURIComponent(trimmed)}`);
    }
  }

  async function handleConfirmDelete() {
    if (!data?.shortCode) return;
    setDeleting(true);
    try {
      await deleteUrl(data.shortCode);
      removeRecentLink(data.shortCode, user);
      setDeleteOpen(false);
      onToast(`Deleted ${SHORT_PREFIX_LABEL}${data.shortCode}`);
      navigate('/');
    } catch (err) {
      setDeleteOpen(false);
      setError(err.message || 'Delete requires a valid JWT login token.');
    } finally {
      setDeleting(false);
    }
  }

  const total = Number(data?.totalClicks ?? 0);
  const chrome = Number(data?.chromeClicks ?? 0);
  const firefox = Number(data?.firefoxClicks ?? 0);
  const other = Math.max(0, total - chrome - firefox);
  const desktop = Number(data?.desktopClicks ?? 0);
  const mobile = Number(data?.mobileClicks ?? 0);

  const pct = (part) => (total > 0 ? ((part / total) * 100).toFixed(1) : '0.0');

  return (
    <main className="short-main">
      <div className="d-flex flex-column flex-sm-row align-items-sm-center justify-content-between gap-3 mb-4">
        <div>
          <h1 className="h3 fw-bold mb-1">Link Analytics</h1>
          <p className="mb-0" style={{ color: 'var(--text-muted)' }}>
            Inspect click performance, browser distribution, and device telemetry.
          </p>
        </div>

        <form onSubmit={handleLookup} className="d-flex align-items-center gap-2">
          <input
            type="text"
            className="short-input font-mono-code"
            style={{ width: '240px' }}
            placeholder="Search by short code..."
            value={searchInput}
            onChange={(e) => setSearchInput(e.target.value)}
            required
          />
          <button type="submit" className="short-btn-primary" disabled={loading}>
            {loading ? 'Loading...' : 'Lookup'}
          </button>
        </form>
      </div>

      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}

      {data && (
        <>
          <section className="short-card mb-4">
            <div className="d-flex flex-column flex-lg-row align-items-lg-center justify-content-between gap-3">
              <div className="flex-grow-1" style={{ minWidth: 0 }}>
                <div className="d-flex flex-wrap align-items-center gap-2 mb-2">
                  <span className="short-pill">ACTIVE</span>
                  <span className="short-endpoint-badge text-break" style={{ color: 'var(--primary)' }}>
                    {REDIRECT_BASE_URL}
                    {data.shortCode}
                  </span>
                  <button
                    type="button"
                    onClick={() => onCopy(`${REDIRECT_BASE_URL}${data.shortCode}`)}
                    className="short-btn-outline"
                    style={{ height: '32px', padding: '0 0.625rem' }}
                  >
                    <span className="material-symbols-outlined" style={{ fontSize: '16px' }}>content_copy</span>
                    <span>Copy</span>
                  </button>
                </div>
                <div className="text-truncate" title={data.originalUrl} style={{ color: 'var(--text-muted)' }}>
                  {data.originalUrl}
                </div>
              </div>

              <button type="button" onClick={() => setDeleteOpen(true)} className="short-btn-danger-soft flex-shrink-0">
                <span className="material-symbols-outlined" style={{ fontSize: '18px' }}>delete</span>
                <span>Delete link</span>
              </button>
            </div>
          </section>

          <section className="row g-4">
            <div className="col-12 col-md-4">
              <div className="short-card h-100 d-flex flex-column justify-content-between gap-3">
                <div className="d-flex align-items-center justify-content-between">
                  <span className="small fw-medium" style={{ color: 'var(--text-muted)' }}>Total Clicks</span>
                  <span className="short-pill">+LIVE</span>
                </div>
                <div className="fw-bold font-mono-code" style={{ fontSize: '32px' }}>
                  {total.toLocaleString()}
                </div>
                <div className="sparkline-row" aria-hidden="true">
                  <div className="sparkline-bar" style={{ height: '30%' }} />
                  <div className="sparkline-bar" style={{ height: '45%' }} />
                  <div className="sparkline-bar" style={{ height: '40%' }} />
                  <div className="sparkline-bar" style={{ height: '60%' }} />
                  <div className="sparkline-bar mid" style={{ height: '70%' }} />
                  <div className="sparkline-bar mid" style={{ height: '82%' }} />
                  <div className="sparkline-bar peak" style={{ height: '100%' }} />
                </div>
              </div>
            </div>

            <div className="col-12 col-md-4">
              <div className="short-card h-100 d-flex flex-column justify-content-between gap-3">
                <div className="d-flex align-items-center justify-content-between">
                  <span className="small fw-medium" style={{ color: 'var(--text-muted)' }}>Browser Split</span>
                  <span className="small text-uppercase" style={{ color: 'var(--text-muted)' }}>Tracked</span>
                </div>
                <div className="d-flex flex-column gap-3">
                  {[
                    { label: 'Chrome', count: chrome, color: 'var(--primary-container)' },
                    { label: 'Firefox', count: firefox, color: 'var(--secondary)' },
                    { label: 'Other', count: other, color: 'var(--outline)' },
                  ].map((row) => (
                    <div key={row.label}>
                      <div className="d-flex justify-content-between mb-1">
                        <span>{row.label}</span>
                        <span className="font-mono-code small">{pct(row.count)}% ({row.count})</span>
                      </div>
                      <div className="progress-track">
                        <div className="progress-fill" style={{ width: `${pct(row.count)}%`, background: row.color }} />
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            </div>

            <div className="col-12 col-md-4">
              <div className="short-card h-100 d-flex flex-column justify-content-between gap-3">
                <div className="d-flex align-items-center justify-content-between">
                  <span className="small fw-medium" style={{ color: 'var(--text-muted)' }}>Device Split</span>
                  <span className="small text-uppercase" style={{ color: 'var(--text-muted)' }}>Desktop vs Mobile</span>
                </div>
                <div className="row g-2">
                  <div className="col-6">
                    <div className="p-3 rounded border" style={{ background: 'var(--surface-low)', borderColor: 'var(--outline-variant)' }}>
                      <div className="small" style={{ color: 'var(--text-muted)' }}>Desktop</div>
                      <div className="fs-5 fw-semibold font-mono-code mt-1">{pct(desktop)}%</div>
                      <div className="small font-mono-code" style={{ color: 'var(--text-muted)' }}>{desktop} clicks</div>
                    </div>
                  </div>
                  <div className="col-6">
                    <div className="p-3 rounded border" style={{ background: 'var(--surface-low)', borderColor: 'var(--outline-variant)' }}>
                      <div className="small" style={{ color: 'var(--text-muted)' }}>Mobile</div>
                      <div className="fs-5 fw-semibold font-mono-code mt-1">{pct(mobile)}%</div>
                      <div className="small font-mono-code" style={{ color: 'var(--text-muted)' }}>{mobile} clicks</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </section>
        </>
      )}

      {deleteOpen && data && (
        <div className="short-backdrop" role="dialog" aria-modal="true" onClick={() => setDeleteOpen(false)}>
          <div className="short-modal" onClick={(e) => e.stopPropagation()}>
            <h2 className="h5 fw-semibold mb-1">Delete short link?</h2>
            <p className="mt-2" style={{ color: 'var(--text-muted)' }}>
              Deleting <span className="font-mono-code">{data.shortCode}</span> immediately disables redirects and removes analytics history.
            </p>
            <div className="d-flex justify-content-end gap-2 mt-4 pt-3 border-top" style={{ borderColor: 'var(--outline-variant)' }}>
              <button type="button" onClick={() => setDeleteOpen(false)} className="short-btn-outline">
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