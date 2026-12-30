import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { loginUser, registerUser } from '../api/auth';
import { setAuthSession } from '../api/client';

export default function Auth({ initialMode = 'login', onAuthChange, onToast }) {
    const [mode, setMode] = useState(initialMode);
    const [username, setUsername] = useState('');
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);
    const navigate = useNavigate();

    useEffect(() => {
        setMode(initialMode);
        setError('');
    }, [initialMode]);

    async function handleSubmit(e) {
        e.preventDefault();
        setError('');
        setLoading(true);
        try {
            const res =
                mode === 'register'
                    ? await registerUser({ username: username.trim(), email: email.trim(), password })
                    : await loginUser({ username: username.trim(), password });

            setAuthSession(res.token, res.username || username.trim());
            onAuthChange(res.username || username.trim());
            onToast(mode === 'register' ? 'Account created!' : 'Signed in successfully');
            navigate('/');
        } catch (err) {
            setError(err.message || 'Authentication failed.');
        } finally {
            setLoading(false);
        }
    }

    return (
        <main className="short-main d-flex align-items-center justify-content-center">
            <div className="w-100" style={{ maxWidth: '480px' }}>
                <div className="mb-4">
                    <div className="short-pill mb-2">Developer Workspace Access</div>
                    <h1 className="h3 fw-bold mb-1">
                        {mode === 'register' ? 'Create your account' : 'Welcome back'}
                    </h1>
                    <p className="mb-0" style={{ color: 'var(--text-muted)' }}>
                        Authenticate to manage and delete shortened links.
                    </p>
                </div>

                <section className="short-card">
                    <div className="btn-group w-100 mb-4" role="tablist">
                        <button
                            type="button"
                            role="tab"
                            className={`btn ${mode === 'login' ? 'btn-primary' : 'btn-outline-secondary'}`}
                            onClick={() => setMode('login')}
                        >
                            Login
                        </button>
                        <button
                            type="button"
                            role="tab"
                            className={`btn ${mode === 'register' ? 'btn-primary' : 'btn-outline-secondary'}`}
                            onClick={() => setMode('register')}
                        >
                            Register
                        </button>
                    </div>

                    <form onSubmit={handleSubmit} className="d-flex flex-column gap-3">
                        <div>
                            <label htmlFor="auth-username" className="form-label fw-medium">Username</label>
                            <input
                                id="auth-username"
                                type="text"
                                className="short-input font-mono-code"
                                placeholder="alex_dev"
                                value={username}
                                onChange={(e) => setUsername(e.target.value)}
                                required
                            />
                        </div>

                        {mode === 'register' && (
                            <div>
                                <label htmlFor="auth-email" className="form-label fw-medium">Email</label>
                                <input
                                    id="auth-email"
                                    type="email"
                                    className="short-input"
                                    placeholder="alex@company.dev"
                                    value={email}
                                    onChange={(e) => setEmail(e.target.value)}
                                    required
                                />
                            </div>
                        )}

                        <div>
                            <label htmlFor="auth-password" className="form-label fw-medium">Password</label>
                            <input
                                id="auth-password"
                                type="password"
                                className="short-input"
                                placeholder="••••••••••••"
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                required
                            />
                        </div>

                        {error && (
                            <div className="alert alert-danger py-2 px-3 mb-0" role="alert">
                                {error}
                            </div>
                        )}

                        <button type="submit" className="short-btn-primary w-100 mt-2" disabled={loading}>
                            {loading ? 'Submitting...' : mode === 'register' ? 'Create account' : 'Sign in'}
                        </button>
                    </form>
                </section>
            </div>
        </main>
    );
}