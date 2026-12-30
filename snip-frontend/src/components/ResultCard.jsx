import { Link } from 'react-router-dom';
import CopyButton from './CopyButton';
import { formatDateTime } from '../utils/formatDate';
import './ResultCard.css';

function ResultCard({ result }) {
    return (
        <section className="result-card">
            <div className="result-card__header">
                <h2>Shortened link</h2>
                <span className="result-card__badge">Ready</span>
            </div>

            <a
                className="result-card__short"
                href={result.shortUrl}
                target="_blank"
                rel="noopener noreferrer"
            >
                {result.shortUrl}
            </a>

            <p className="result-card__dest">{result.originalUrl}</p>

            <dl className="result-card__meta">
                <div>
                    <dt>Created</dt>
                    <dd>{formatDateTime(result.createdAt)}</dd>
                </div>
                <div>
                    <dt>Expires</dt>
                    <dd>
                        {result.expiresAt
                            ? formatDateTime(result.expiresAt)
                            : 'Never'}
                    </dd>
                </div>
            </dl>

            <div className="result-card__actions">
                <CopyButton text={result.shortUrl} />
                <a
                    href={result.shortUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                >
                    Open link
                </a>
                <Link to={`/analytics/${result.shortCode}`}>View analytics</Link>
            </div>
        </section>
    );
}

export default ResultCard;