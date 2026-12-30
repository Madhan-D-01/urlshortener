import { Link } from 'react-router-dom';
import CopyButton from './CopyButton';
import './RecentLinks.css';
import { formatDate } from '../utils/formatDate';
function RecentLinks({ links }) {
    if (links.length === 0) return null;

    return (
        <section className="recent">
            <h2>Recent links</h2>
            <p className="recent__hint">
                Links created on this device · {links.length} saved
            </p>

            <div className="recent__scroll">
                <table className="recent__table">
                    <thead>
                        <tr>
                            <th>Short link</th>
                            <th>Destination</th>
                            <th>Created</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        {links.map((link) => (
                            <tr key={link.shortCode}>
                                <td>
                                    <a
                                        href={link.shortUrl}
                                        target="_blank"
                                        rel="noopener noreferrer"
                                    >
                                        {link.shortUrl.replace(/^https?:\/\//, '')}
                                    </a>
                                </td>
                                <td className="recent__dest" title={link.originalUrl}>
                                    {link.originalUrl}
                                </td>
                                <td>{formatDate(link.createdAt)}</td>
                                <td className="recent__actions">
                                    <CopyButton text={link.shortUrl} />
                                    <Link to={`/analytics/${link.shortCode}`}>
                                        Analytics
                                    </Link>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>
        </section>
    );
}

export default RecentLinks;