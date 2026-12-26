import React, { useEffect, useState } from 'react';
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

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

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
    <div className="min-h-screen sf-auth-bg relative flex items-center justify-center p-4 overflow-hidden sf-theme-transition">
      {/* Decorative floating food orbs matching mobile SplashScreen */}
      <div className="pointer-events-none hidden md:flex fixed top-12 left-14 w-14 h-14 rounded-full bg-sf-surface/90 border border-sf-card-border items-center justify-center text-sf-primary/80 shadow-xs -rotate-12">
        <Soup className="w-6 h-6" />
      </div>
      <div className="pointer-events-none hidden md:flex fixed top-20 right-16 w-12 h-12 rounded-full bg-sf-surface/90 border border-sf-card-border items-center justify-center text-sf-primary/80 shadow-xs rotate-12">
        <Coffee className="w-5 h-5" />
      </div>
      <div className="pointer-events-none hidden md:flex fixed bottom-16 right-24 w-12 h-12 rounded-full bg-sf-surface/85 border border-sf-card-border items-center justify-center text-sf-primary/70 shadow-xs -rotate-6">
        <UtensilsCrossed className="w-5 h-5" />
      </div>

      {/* Top-right Theme & Dark mode controls */}
      <div className="fixed top-4 right-4 z-20 flex items-center gap-2">
        <button
          type="button"
          onClick={openPicker}
          className="inline-flex items-center gap-2 px-3.5 py-2 rounded-full bg-sf-surface/90 backdrop-blur border border-sf-card-border text-xs font-semibold text-sf-on-surface hover:bg-sf-soft transition"
        >
          <span
            className="w-3.5 h-3.5 rounded-full shrink-0"
            style={{
              background: `linear-gradient(135deg, ${preset.swatchStart}, ${preset.swatchEnd})`,
            }}
          />
          <Palette className="w-3.5 h-3.5 text-sf-primary" />
          <span className="hidden sm:inline">{preset.displayName}</span>
        </button>
        <button
          type="button"
          onClick={toggleDark}
          title={isDark ? 'Chuyển sang giao diện Sáng' : 'Chuyển sang giao diện Tối'}
          className="p-2 rounded-full bg-sf-surface/90 backdrop-blur border border-sf-card-border text-sf-on-surface hover:bg-sf-soft transition"
        >
          {isDark ? (
            <Sun className="w-4 h-4 text-amber-400" />
          ) : (
            <Moon className="w-4 h-4 text-sf-on-surface-variant" />
          )}
        </button>
      </div>

      {/* StudentFloatingCard (28dp rounded, 1px brandCardBorder, 0dp elevation) */}
      <div className="w-full max-w-[440px] relative z-10">
        <div className="rounded-[28px] bg-sf-surface border border-sf-card-border px-7 sm:px-9 pt-9 pb-8 sf-theme-transition">
          {/* Brand Logo + Swoosh */}
          <div className="flex flex-col items-center text-center mb-7">
            <StudentBrandLogo size="xl" />
            <StudentBrandSwoosh width={114} className="mt-1.5" />
            <div className="mt-3 inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[11px] font-bold">
              Cổng Quản Trị & Chủ Quán
            </div>
          </div>

          {error && (
            <div
              className="mb-4 flex items-start gap-2.5 rounded-2xl p-3.5 text-xs font-medium"
              style={{
                backgroundColor: 'var(--sf-status-closed-container)',
                color: 'var(--sf-status-closed)',
              }}
            >
              <AlertCircle className="w-4 h-4 shrink-0 mt-0.5" />
              <span>{error}</span>
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5 ml-1">
                Email tài khoản
              </label>
              <div className="relative">
                <Mail className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2" />
                <input
                  type="email"
                  required
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="owner@sfood.vn hoặc admin@sfood.vn"
                  className="w-full pl-10 pr-4 py-3 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface placeholder:text-sf-on-surface-variant/60 focus:outline-none focus:border-sf-primary focus:ring-2 focus:ring-sf-primary/20 transition"
                />
              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5 ml-1">
                Mật khẩu
              </label>
              <div className="relative">
                <Lock className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2" />
                <input
                  type={showPassword ? 'text' : 'password'}
                  required
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  placeholder="Nhập mật khẩu..."
                  className="w-full pl-10 pr-10 py-3 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface placeholder:text-sf-on-surface-variant/60 focus:outline-none focus:border-sf-primary focus:ring-2 focus:ring-sf-primary/20 transition"
                />
                <button
                  type="button"
                  onClick={() => setShowPassword((v) => !v)}
                  className="absolute right-3.5 top-1/2 -translate-y-1/2 text-sf-on-surface-variant hover:text-sf-on-surface"
                >
                  {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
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
                    <Loader2 className="w-5 h-5 animate-spin" />
                    Đang đăng nhập...
                  </span>
                ) : (
                  <>
                    <span>Đăng nhập</span>
                    <ChevronRight className="w-5 h-5 absolute right-5" />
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
      </div>
    </div>
  );
};
