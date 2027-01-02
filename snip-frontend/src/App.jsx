import { useEffect, useState } from 'react';
import { Route, Routes } from 'react-router-dom';
import { clearAuthSession } from './api/client';
import Header from './components/Header';
import MobileDrawer from './components/MobileDrawer';
import Analytics from './pages/Analytics';
import Auth from './pages/Auth';
import Home from './pages/Home';
import NotFound from './pages/NotFound';
import Profile from './pages/Profile';

const THEME_KEY = 'short_theme';

export default function App() {
  const [isDark, setIsDark] = useState(() => {
    const attr = document.documentElement.getAttribute('data-theme');
    return attr === 'dark';
  });
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [toast, setToast] = useState('');
  const [user, setUser] = useState(() => {
    try {
      return localStorage.getItem('short_auth_user') || '';
    } catch {
      return '';
    }
  });

  useEffect(() => {
    document.documentElement.setAttribute('data-theme', isDark ? 'dark' : 'light');
    document.documentElement.classList.toggle('dark', isDark);
    try {
      localStorage.setItem(THEME_KEY, isDark ? 'dark' : 'light');
    } catch { }
  }, [isDark]);

  function showToast(message) {
    setToast(message);
    window.clearTimeout(window.__shortToastTimer);
    window.__shortToastTimer = window.setTimeout(() => setToast(''), 2500);
  }

  async function handleCopy(text) {
    try {
      await navigator.clipboard.writeText(text);
    } catch { }
    showToast(`Copied ${text}`);
  }

  function handleLogout() {
    clearAuthSession();
    setUser('');
    showToast('Signed out');
  }

  return (
    <>
      <div className="min-vh-100 d-flex flex-column">
        <Header
          isDark={isDark}
          onToggleDark={() => setIsDark((d) => !d)}
          onOpenDrawer={() => setDrawerOpen(true)}
          user={user}
          onLogout={handleLogout}
        />

        <MobileDrawer
          isOpen={drawerOpen}
          onClose={() => setDrawerOpen(false)}
          user={user}
          onLogout={handleLogout}
        />

        <Routes>
          <Route path="/profile" element={
            <Profile
              user={user}
              onCopy={handleCopy}
              onToast={showToast}
              onLogout={handleLogout}
            />
          }
          />
          <Route path="/" element={<Home user={user} onCopy={handleCopy} onToast={showToast} />} />
          <Route path="/analytics" element={<Analytics user={user} onCopy={handleCopy} onToast={showToast} />} />
          <Route path="/analytics/:code" element={<Analytics user={user} onCopy={handleCopy} onToast={showToast} />} />
          <Route path="/login" element={<Auth initialMode="login" onAuthChange={setUser} onToast={showToast} />} />
          <Route path="/register" element={<Auth initialMode="register" onAuthChange={setUser} onToast={showToast} />} />
          <Route path="*" element={<NotFound />} />
        </Routes>

        {toast && (
          <div className="short-toast" role="status" aria-live="polite">
            <span className="material-symbols-outlined" style={{ color: 'var(--primary)' }}>
              check_circle
            </span>
            <span>{toast}</span>
          </div>
        )}
      </div>
      <footer className="text-center py-3">
        <small>
          Found a harmful link?{' '}
          <a href="mailto:snipUrl@gmail.com?subject=Report%20a%20link">Report it</a>
        </small>
      </footer>
    </>
  );
}