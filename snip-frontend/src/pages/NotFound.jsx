import { Link } from 'react-router-dom';

export default function NotFound() {
  return (
    <main className="short-main d-flex align-items-center justify-content-center">
      <section className="short-card text-center" style={{ maxWidth: '512px' }}>
        <div className="short-endpoint-badge mb-3">404</div>
        <h1 className="h4 fw-bold mb-2">Link or page not found</h1>
        <p className="mb-4" style={{ color: 'var(--text-muted)' }}>
          The short link you followed may have expired, been removed, or does not exist.
        </p>
        <div className="d-flex flex-column flex-sm-row justify-content-center gap-2">
          <Link to="/" className="short-btn-primary">Back to Home</Link>
          <Link to="/analytics" className="short-btn-outline">Search Analytics</Link>
        </div>
      </section>
    </main>
  );
}