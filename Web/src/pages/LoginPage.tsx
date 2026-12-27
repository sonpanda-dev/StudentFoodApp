import React, { useEffect, useId, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  AlertCircle,
  ChevronRight,
  Coffee,
  Eye,
  EyeOff,
  Loader2,
  Lock,
  Mail,
  Moon,
  Palette,
  Soup,
  Sun,
  UtensilsCrossed,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { adminApi } from '../api/adminApi';
import { StudentBrandLogo, StudentBrandSwoosh } from '../components/BrandLogo';

export const LoginPage: React.FC = () => {
  const { login, isAuthenticated, isAdmin, isOwner } = useAuth();
  const { preset, isDark, toggleDark, openPicker } = useTheme();
  const navigate = useNavigate();

  const emailId = useId();
  const passwordId = useId();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    document.title = 'Đăng nhập — SFood Portal';
  }, []);

  useEffect(() => {
    if (isAuthenticated) {
      if (isAdmin) navigate('/', { replace: true });
      else if (isOwner) navigate('/owner', { replace: true });
      else navigate('/owner/claims', { replace: true });
    }
  }, [isAuthenticated, isAdmin, isOwner, navigate]);

  // Đánh thức ngầm server Render trong khi người dùng nhập thông tin
  useEffect(() => {
    adminApi.checkHealth().catch(() => {});
  }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const loggedIn = await login(email.trim(), password);
      const role = (loggedIn.role || '').toUpperCase();
      if (role === 'ADMIN') navigate('/', { replace: true });
      else if (role === 'OWNER') navigate('/owner', { replace: true });
      else navigate('/owner/claims', { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Đăng nhập thất bại.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="min-h-dvh sf-auth-bg relative flex items-center justify-center px-4 pt-16 pb-6 sm:py-6 overflow-x-hidden sf-theme-transition">
      {/* Decorative floating food orbs matching mobile SplashScreen */}
      <div
        aria-hidden="true"
        className="pointer-events-none hidden md:flex fixed top-12 left-14 w-14 h-14 rounded-full bg-sf-surface/90 border border-sf-card-border items-center justify-center text-sf-primary/80 shadow-sm -rotate-12"
      >
        <Soup className="w-6 h-6" />
      </div>
      <div
        aria-hidden="true"
        className="pointer-events-none hidden md:flex fixed top-20 right-16 w-12 h-12 rounded-full bg-sf-surface/90 border border-sf-card-border items-center justify-center text-sf-primary/80 shadow-sm rotate-12"
      >
        <Coffee className="w-5 h-5" />
      </div>
      <div
        aria-hidden="true"
        className="pointer-events-none hidden md:flex fixed bottom-16 right-24 w-12 h-12 rounded-full bg-sf-surface/85 border border-sf-card-border items-center justify-center text-sf-primary/70 shadow-sm -rotate-6"
      >
        <UtensilsCrossed className="w-5 h-5" />
      </div>

      {/* Top-right Theme & Dark mode controls */}
      <div className="fixed top-4 right-4 z-sticky flex items-center gap-2">
        <button
          type="button"
          onClick={openPicker}
          aria-label={`Đổi chủ đề màu sắc, hiện tại: ${preset.displayName}`}
          className="inline-flex items-center gap-2 px-3.5 py-2 min-h-[36px] rounded-full bg-sf-surface/90 backdrop-blur border border-sf-card-border text-xs font-semibold text-sf-on-surface hover:bg-sf-soft transition"
        >
          <span
            aria-hidden="true"
            className="w-3.5 h-3.5 rounded-full shrink-0"
            style={{
              background: `linear-gradient(135deg, ${preset.swatchStart}, ${preset.swatchEnd})`,
            }}
          />
          <Palette aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
          <span className="hidden sm:inline">{preset.displayName}</span>
        </button>
        <button
          type="button"
          onClick={toggleDark}
          aria-label={isDark ? 'Chuyển sang giao diện Sáng' : 'Chuyển sang giao diện Tối'}
          aria-pressed={isDark}
          title={isDark ? 'Chuyển sang giao diện Sáng' : 'Chuyển sang giao diện Tối'}
          className="p-2 min-w-[36px] min-h-[36px] inline-flex items-center justify-center rounded-full bg-sf-surface/90 backdrop-blur border border-sf-card-border text-sf-on-surface hover:bg-sf-soft transition"
        >
          {isDark ? (
            <Sun aria-hidden="true" className="w-4 h-4 text-amber-400" />
          ) : (
            <Moon aria-hidden="true" className="w-4 h-4 text-sf-on-surface-variant" />
          )}
        </button>
      </div>

      {/* StudentFloatingCard (28dp rounded, 1px brandCardBorder, 0dp elevation) */}
      <main className="w-full max-w-[440px] relative z-10">
        <div className="rounded-[28px] bg-sf-surface border border-sf-card-border px-7 sm:px-9 pt-9 pb-8 sf-theme-transition">
          {/* Brand Logo + Swoosh */}
          <div className="flex flex-col items-center text-center mb-7">
            <StudentBrandLogo size="xl" />
            <StudentBrandSwoosh width={114} className="mt-1.5" />
            <h1 className="mt-3 inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold">
              Cổng Quản Trị &amp; Chủ Quán
            </h1>
          </div>

          {error && (
            <div
              role="alert"
              aria-live="assertive"
              className="mb-4 flex items-start gap-2.5 rounded-2xl p-3.5 text-xs font-semibold border"
              style={{
                backgroundColor: 'var(--sf-status-closed-container)',
                color: 'var(--sf-status-closed)',
                borderColor: 'color-mix(in srgb, var(--sf-status-closed) 25%, transparent)',
              }}
            >
              <AlertCircle aria-hidden="true" className="w-4 h-4 shrink-0 mt-0.5" />
              <span>{error}</span>
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label
                htmlFor={emailId}
                className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5 ml-1"
              >
                Email tài khoản
              </label>
              <div className="relative">
                <Mail
                  aria-hidden="true"
                  className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
                />
                <input
                  id={emailId}
                  type="email"
                  autoComplete="email"
                  required
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="owner@sfood.vn hoặc admin@sfood.vn"
                  className="w-full pl-10 pr-4 py-3 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface placeholder:text-sf-on-surface-variant/60 focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30 transition"
                />
              </div>
            </div>

            <div>
              <label
                htmlFor={passwordId}
                className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5 ml-1"
              >
                Mật khẩu
              </label>
              <div className="relative">
                <Lock
                  aria-hidden="true"
                  className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
                />
                <input
                  id={passwordId}
                  type={showPassword ? 'text' : 'password'}
                  autoComplete="current-password"
                  required
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  placeholder="Nhập mật khẩu..."
                  className="w-full pl-10 pr-11 py-3 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface placeholder:text-sf-on-surface-variant/60 focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30 transition"
                />
                <button
                  type="button"
                  onClick={() => setShowPassword((v) => !v)}
                  aria-label={showPassword ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'}
                  aria-pressed={showPassword}
                  className="absolute right-1.5 top-1/2 -translate-y-1/2 p-2 rounded-lg text-sf-on-surface-variant hover:text-sf-on-surface transition"
                >
                  {showPassword ? (
                    <EyeOff aria-hidden="true" className="w-4 h-4" />
                  ) : (
                    <Eye aria-hidden="true" className="w-4 h-4" />
                  )}
                </button>
              </div>
            </div>

            <div className="pt-2">
              <button
                type="submit"
                disabled={submitting}
                className="w-full h-[52px] rounded-full sf-gradient-btn text-white font-bold text-[15px] relative flex items-center justify-center transition disabled:opacity-65"
              >
                {submitting ? (
                  <span className="inline-flex items-center gap-2">
                    <Loader2 aria-hidden="true" className="w-5 h-5 animate-spin" />
                    Đang đăng nhập...
                  </span>
                ) : (
                  <>
                    <span>Đăng nhập</span>
                    <ChevronRight aria-hidden="true" className="w-5 h-5 absolute right-5" />
                  </>
                )}
              </button>
            </div>
          </form>
        </div>

        <p className="text-center text-xs text-sf-on-surface-variant mt-5">
          Hệ thống tự động mở <span className="font-bold text-sf-primary">Cổng Admin</span> hoặc{' '}
          <span className="font-bold text-sf-primary">Cổng Chủ quán</span> theo quyền tài khoản.
        </p>
      </main>
    </div>
  );
};
