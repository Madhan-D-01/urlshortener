import { NavLink } from 'react-router-dom';
import { APP_NAME } from '../config';

export default function MobileDrawer({ isOpen, onClose, user, onLogout }) {
    if (!isOpen) return null;

    const linkClass = ({ isActive }) =>
        `d-flex align-items-center gap-3 px-3 py-2 rounded text-decoration-none fw-medium ${isActive ? 'bg-primary text-white' : 'text-reset'
        }`;

    return (
        <div className="short-backdrop d-md-none justify-content-start p-0" onClick={onClose}>
            <aside className="short-drawer" onClick={(e) => e.stopPropagation()} aria-label="Main navigation">
                <div className="d-flex align-items-center justify-content-between mb-3">
                    <span className="fw-bold fs-5">{APP_NAME}</span>
                    <button type="button" onClick={onClose} className="short-btn-outline px-2" aria-label="Close menu">
                        <span className="material-symbols-outlined">close</span>
                    </button>
                </div>

                <NavLink to="/" end onClick={onClose} className={linkClass}>
                    <span className="material-symbols-outlined">link</span>
                    <span>Links</span>
                </NavLink>
                <NavLink to="/analytics" onClick={onClose} className={linkClass}>
                    <span className="material-symbols-outlined">analytics</span>
                    <span>Analytics</span>
                </NavLink>


                <hr className="my-2 opacity-25" />

                {user ? (
                    <>
                        <NavLink to="/profile" onClick={onClose} className={linkClass}>
                            <span className="material-symbols-outlined">person</span>
                            <span>Profile ({user})</span>
                        </NavLink>
                        <button
                            type="button"
                            onClick={() => {
                                onLogout();
                                onClose();
                            }}
                            className="short-btn-outline justify-content-start"
                        >
                            <span className="material-symbols-outlined">logout</span>
                            <span>Logout</span>
                        </button>
                    </>
                ) : (
                    <>
                        <NavLink to="/login" onClick={onClose} className={linkClass}>
                            <span className="material-symbols-outlined">login</span>
                            <span>Login</span>
                        </NavLink>
                        <NavLink to="/register" onClick={onClose} className={linkClass}>
                            <span className="material-symbols-outlined">person_add</span>
                            <span>Register</span>
                        </NavLink>
                    </>
                )}
            </aside>
        </div>
    );
}