import { Link, NavLink } from 'react-router-dom';
import { APP_NAME } from '../config';

export default function Header({ isDark, onToggleDark, onOpenDrawer, user, onLogout }) {
    return (
        <header className="short-header">
            <div className="short-header-inner">
                <div className="d-flex align-items-center gap-3 gap-md-5">
                    <button
                        type="button"
                        aria-label="Open navigation menu"
                        onClick={onOpenDrawer}
                        className="short-btn-outline d-md-none px-2"
                    >
                        <span className="material-symbols-outlined">menu</span>
                    </button>

                    <Link to="/" className="short-brand">
                        <span className="short-brand-icon">
                            <span className="material-symbols-outlined">link</span>
                        </span>
                        <span>{APP_NAME}</span>
                    </Link>

                    <nav aria-label="Primary Navigation" className="short-nav">
                        <NavLink to="/" end className={({ isActive }) => `short-nav-link ${isActive ? 'active' : ''}`}>
                            Home
                        </NavLink>
                        <NavLink to="/analytics" className={({ isActive }) => `short-nav-link ${isActive ? 'active' : ''}`}>
                            Analytics
                        </NavLink>

                    </nav>
                </div>

                <div className="d-flex align-items-center gap-2">
                    <button
                        type="button"
                        aria-label="Toggle dark mode"
                        onClick={onToggleDark}
                        className="short-btn-outline px-2"
                    >
                        <span className="material-symbols-outlined">{isDark ? 'light_mode' : 'dark_mode'}</span>
                    </button>

                    {user ? (
                        <>
                            <Link
                                to="/profile"
                                className="short-endpoint-badge text-decoration-none d-none d-sm-inline-flex"
                                style={{ color: 'var(--primary)' }}
                            >
                                <span className="material-symbols-outlined" style={{ fontSize: '16px' }}>person</span>
                                <span>{user}</span>
                            </Link>
                            <button type="button" onClick={onLogout} className="short-btn-outline">
                                Logout
                            </button>
                        </>
                    ) : (
                        <>
                            <Link to="/login" className="short-nav-link d-none d-sm-inline-flex">
                                Login
                            </Link>
                            <Link to="/register" className="short-btn-primary">
                                Register
                            </Link>
                        </>
                    )}
                </div>
            </div>
        </header>
    );
}