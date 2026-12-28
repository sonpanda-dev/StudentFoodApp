import React, { useEffect, useId, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import {
  AlertCircle,
  ArrowLeft,
  CheckCircle2,
  ChevronRight,
  Coffee,
  Compass,
  Eye,
  EyeOff,
  GraduationCap,
  KeyRound,
  Loader2,
  Lock,
  Mail,
  Moon,
  Palette,
  Soup,
  Sun,
  User,
  UtensilsCrossed,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { adminApi } from '../api/adminApi';
import { studentApi } from '../api/studentApi';
import { extractErrorMessage } from '../api/client';
import type { UniversityItem } from '../types/student';
import { StudentBrandLogo, StudentBrandSwoosh } from '../components/BrandLogo';
import {
  requestFacebookAccessToken,
  requestGoogleAccessToken,
} from '../utils/socialAuth';

const GoogleBrandIcon: React.FC<{ className?: string }> = ({ className = 'w-[18px] h-[18px]' }) => (
  <svg viewBox="0 0 24 24" aria-hidden="true" className={className}>
    <path
      fill="#4285F4"
      d="M23.49 12.27c0-.79-.07-1.54-.19-2.27H12v4.51h6.47c-.29 1.48-1.14 2.73-2.4 3.58v3h3.86c2.26-2.09 3.56-5.17 3.56-8.82z"
    />
    <path
      fill="#34A853"
      d="M12 24c3.24 0 5.95-1.08 7.93-2.91l-3.86-3c-1.08.72-2.45 1.16-4.07 1.16-3.13 0-5.78-2.11-6.73-4.96H1.29v3.09C3.26 21.3 7.31 24 12 24z"
    />
    <path
      fill="#FBBC05"
      d="M5.27 14.29c-.25-.72-.38-1.49-.38-2.29s.14-1.57.38-2.29V6.62H1.29C.47 8.24 0 10.06 0 12s.47 3.76 1.29 5.38l3.98-3.09z"
    />
    <path
      fill="#EA4335"
      d="M12 4.75c1.77 0 3.35.61 4.6 1.8l3.42-3.42C17.95 1.19 15.24 0 12 0 7.31 0 3.26 2.7 1.29 6.62l3.98 3.09c.95-2.85 3.6-4.96 6.73-4.96z"
    />
  </svg>
);

const FacebookBrandIcon: React.FC<{ className?: string }> = ({
  className = 'w-[18px] h-[18px]',
}) => (
  <svg viewBox="0 0 24 24" aria-hidden="true" className={className}>
    <path
      fill="#1877F2"
      d="M24 12.073C24 5.405 18.627 0 12 0S0 5.405 0 12.073C0 18.1 4.388 23.094 10.125 24v-8.437H7.078v-3.49h3.047V9.41c0-3.025 1.792-4.697 4.533-4.697 1.312 0 2.686.236 2.686.236v2.971H15.83c-1.491 0-1.956.93-1.956 1.886v2.267h3.328l-.532 3.49h-2.796V24C19.612 23.094 24 18.1 24 12.073z"
    />
  </svg>
);

type AuthMode = 'login' | 'register' | 'forgot';
type RegisterStep = 'email' | 'otp' | 'details';
type ForgotStep = 'email' | 'reset';

export const LoginPage: React.FC = () => {
  const { login, loginWithGoogle, loginWithFacebook, isAuthenticated, isAdmin, isOwner } = useAuth();
  const { preset, isDark, toggleDark, openPicker } = useTheme();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  const initialMode = (searchParams.get('mode') as AuthMode) || 'login';
  const redirectPath = searchParams.get('redirect') || '';

  const [mode, setMode] = useState<AuthMode>(
    initialMode === 'register' || initialMode === 'forgot' ? initialMode : 'login'
  );

  // Login state
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);

  // Register state (3 steps: email -> 6-digit OTP -> personal info + university)
  const [regStep, setRegStep] = useState<RegisterStep>('email');
  const [regEmail, setRegEmail] = useState('');
  const [regOtp, setRegOtp] = useState('');
  const [verificationToken, setVerificationToken] = useState('');
  const [regFullName, setRegFullName] = useState('');
  const [regUsername, setRegUsername] = useState('');
  const [regPassword, setRegPassword] = useState('');
  const [regConfirmPassword, setRegConfirmPassword] = useState('');
  const [regRole, setRegRole] = useState<'STUDENT' | 'OWNER'>('STUDENT');
  const [regUniversityId, setRegUniversityId] = useState('');
  const [universities, setUniversities] = useState<UniversityItem[]>([]);
  const [resendCooldown, setResendCooldown] = useState(0);

  // Forgot password state
  const [forgotStep, setForgotStep] = useState<ForgotStep>('email');
  const [forgotEmail, setForgotEmail] = useState('');
  const [forgotOtp, setForgotOtp] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmNewPassword, setConfirmNewPassword] = useState('');

  const [submitting, setSubmitting] = useState(false);
  const [socialLoading, setSocialLoading] = useState<'google' | 'facebook' | null>(null);
  const [error, setError] = useState('');
  const [infoMsg, setInfoMsg] = useState('');

  const emailId = useId();
  const passwordId = useId();
  const regEmailId = useId();
  const regOtpId = useId();
  const regFullNameId = useId();
  const regUsernameId = useId();
  const regPasswordId = useId();
  const regConfirmId = useId();
  const regUniId = useId();
  const forgotEmailId = useId();
  const forgotOtpId = useId();
  const newPassId = useId();
  const confirmNewPassId = useId();

  useEffect(() => {
    document.title =
      mode === 'register'
        ? 'Đăng ký tài khoản — SFood'
        : mode === 'forgot'
        ? 'Khôi phục mật khẩu — SFood'
        : 'Đăng nhập — SFood';
  }, [mode]);

  const resolvePostLoginPath = (userRole?: string): string => {
    const role = (userRole || '').toUpperCase();
    const safeRedirect =
      redirectPath && redirectPath.startsWith('/') && !redirectPath.startsWith('//')
        ? redirectPath
        : '';

    if (role === 'ADMIN') {
      if (safeRedirect && !safeRedirect.startsWith('/student')) return safeRedirect;
      return '/';
    }
    if (role === 'OWNER') {
      if (safeRedirect && safeRedirect.startsWith('/owner')) return safeRedirect;
      return '/owner';
    }
    if (safeRedirect && safeRedirect.startsWith('/student')) return safeRedirect;
    return '/student';
  };

  useEffect(() => {
    if (isAuthenticated) {
      const currentRole = isAdmin ? 'ADMIN' : isOwner ? 'OWNER' : 'STUDENT';
      navigate(resolvePostLoginPath(currentRole), { replace: true });
    }
  }, [isAuthenticated, isAdmin, isOwner, navigate, redirectPath]);

  // Wake up Render server silently
  useEffect(() => {
    adminApi.checkHealth().catch(() => {});
  }, []);

  // Load universities when entering register details
  useEffect(() => {
    if (mode === 'register' && universities.length === 0) {
      studentApi
        .getUniversities()
        .then(setUniversities)
        .catch(() => {});
    }
  }, [mode, universities.length]);

  // Countdown timer for OTP resend
  useEffect(() => {
    if (resendCooldown <= 0) return;
    const t = window.setInterval(() => {
      setResendCooldown((prev) => (prev <= 1 ? 0 : prev - 1));
    }, 1000);
    return () => window.clearInterval(t);
  }, [resendCooldown]);

  const switchMode = (next: AuthMode) => {
    setMode(next);
    setError('');
    setInfoMsg('');
  };

  const redirectAfterAuth = (userRole?: string) => {
    navigate(resolvePostLoginPath(userRole), { replace: true });
  };

  const handleLoginSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setInfoMsg('');
    setSubmitting(true);
    try {
      const loggedIn = await login(email.trim(), password);
      redirectAfterAuth(loggedIn.role);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Đăng nhập thất bại.');
    } finally {
      setSubmitting(false);
    }
  };

  const handleGoogleLogin = async () => {
    if (submitting || socialLoading) return;
    setError('');
    setInfoMsg('');
    setSocialLoading('google');
    try {
      const accessToken = await requestGoogleAccessToken();
      const loggedIn = await loginWithGoogle({
        accessToken,
        role: mode === 'register' ? regRole : 'STUDENT',
      });
      redirectAfterAuth(loggedIn.role);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Đăng nhập Google thất bại.');
    } finally {
      setSocialLoading(null);
    }
  };

  const handleFacebookLogin = async () => {
    if (submitting || socialLoading) return;
    setError('');
    setInfoMsg('');
    setSocialLoading('facebook');
    try {
      const accessToken = await requestFacebookAccessToken();
      const loggedIn = await loginWithFacebook({
        accessToken,
        role: mode === 'register' ? regRole : 'STUDENT',
      });
      redirectAfterAuth(loggedIn.role);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Đăng nhập Facebook thất bại.');
    } finally {
      setSocialLoading(null);
    }
  };

  // Register Step 1: check email & send OTP
  const handleSendRegOtp = async (e: React.FormEvent) => {
    e.preventDefault();
    const cleaned = regEmail.trim();
    if (!cleaned) return;
    setError('');
    setInfoMsg('');
    setSubmitting(true);
    try {
      const check = await studentApi.checkEmail(cleaned);
      if (check?.isExists) {
        setError('Email này đã được đăng ký. Vui lòng chuyển sang tab Đăng nhập.');
        return;
      }
      const otpRes = await studentApi.sendRegisterOtp(cleaned);
      setResendCooldown(otpRes?.resendAfterSeconds || 60);
      setRegStep('otp');
      setInfoMsg(`Đã gửi mã OTP 6 chữ số đến ${cleaned}. Vui lòng kiểm tra hộp thư.`);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  // Register Step 2: verify 6-digit OTP
  const handleVerifyRegOtp = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setInfoMsg('');
    if (regOtp.trim().length < 6) {
      setError('Vui lòng nhập đủ 6 chữ số OTP.');
      return;
    }
    setSubmitting(true);
    try {
      const res = await studentApi.verifyOtp(regEmail.trim(), regOtp.trim());
      if (!res?.verificationToken) throw new Error('Mã xác thực không hợp lệ.');
      setVerificationToken(res.verificationToken);
      setRegStep('details');
      setInfoMsg('Xác thực email thành công! Hãy hoàn tất thông tin tài khoản.');
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  // Register Step 3: submit full registration + auto-login
  const handleCompleteRegister = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setInfoMsg('');
    if (regPassword.length < 6) {
      setError('Mật khẩu cần tối thiểu 6 ký tự.');
      return;
    }
    if (regPassword !== regConfirmPassword) {
      setError('Mật khẩu xác nhận không khớp.');
      return;
    }
    setSubmitting(true);
    try {
      await studentApi.register({
        verificationToken,
        email: regEmail.trim(),
        password: regPassword,
        confirmPassword: regConfirmPassword,
        fullName: regFullName.trim(),
        username: regUsername.trim() || undefined,
        role: regRole,
        universityId: regRole === 'STUDENT' && regUniversityId ? regUniversityId : undefined,
      });
      // Auto login right after registration
      const loggedIn = await login(regEmail.trim(), regPassword);
      const role = (loggedIn.role || '').toUpperCase();
      if (role === 'OWNER') navigate('/owner/claims', { replace: true });
      else navigate('/student', { replace: true });
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  // Forgot Step 1: send OTP
  const handleForgotSendOtp = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setInfoMsg('');
    setSubmitting(true);
    try {
      const res = await studentApi.forgotPassword(forgotEmail.trim());
      setResendCooldown(res?.resendAfterSeconds || 60);
      setForgotStep('reset');
      setInfoMsg(`Đã gửi mã OTP khôi phục mật khẩu tới ${forgotEmail.trim()}.`);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  // Forgot Step 2: reset password
  const handleResetPassword = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setInfoMsg('');
    if (newPassword.length < 6) {
      setError('Mật khẩu mới cần tối thiểu 6 ký tự.');
      return;
    }
    if (newPassword !== confirmNewPassword) {
      setError('Mật khẩu xác nhận không khớp.');
      return;
    }
    setSubmitting(true);
    try {
      await studentApi.resetPassword({
        email: forgotEmail.trim(),
        otp: forgotOtp.trim(),
        newPassword,
        confirmNewPassword,
      });
      setEmail(forgotEmail.trim());
      setPassword('');
      setForgotStep('email');
      setMode('login');
      setInfoMsg('Đặt lại mật khẩu thành công! Bạn có thể đăng nhập bằng mật khẩu mới.');
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  const inputClass =
    'w-full pl-10 pr-4 py-3 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface placeholder:text-sf-on-surface-variant/60 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition';

  return (
    <div className="min-h-dvh sf-auth-bg relative flex items-center justify-center px-4 pt-16 pb-8 sm:py-8 overflow-x-hidden sf-theme-transition">
      {/* Decorative floating food orbs */}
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

      {/* Top controls */}
      <div className="fixed top-4 left-4 right-4 z-sticky flex items-center justify-between pointer-events-none">
        <Link
          to="/student"
          className="pointer-events-auto inline-flex items-center gap-1.5 px-3.5 py-2 min-h-[36px] rounded-full bg-sf-surface/90 backdrop-blur border border-sf-card-border text-xs font-bold text-sf-on-surface hover:bg-sf-soft transition"
        >
          <Compass aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
          <span>Khám phá SFood</span>
        </Link>

        <div className="pointer-events-auto flex items-center gap-2">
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
      </div>

      {/* Main Card */}
      <main className="w-full max-w-[460px] relative z-10">
        <div className="rounded-[28px] bg-sf-surface border border-sf-card-border px-6 sm:px-9 pt-8 pb-7 sf-theme-transition">
          <div className="flex flex-col items-center text-center mb-6">
            <StudentBrandLogo size="xl" />
            <StudentBrandSwoosh width={114} className="mt-1.5" />
            <h1 className="mt-3 text-sm font-bold text-sf-on-surface-variant">
              {mode === 'login'
                ? 'Đăng nhập SFood — Sinh viên, Chủ quán & Quản trị'
                : mode === 'register'
                ? 'Tạo tài khoản SFood mới'
                : 'Khôi phục mật khẩu tài khoản'}
            </h1>
          </div>

          {/* Login / Register Toggle */}
          {mode !== 'forgot' && (
            <div
              role="tablist"
              aria-label="Chế độ tài khoản"
              className="grid grid-cols-2 p-1 rounded-full bg-sf-surface-variant/70 mb-5"
            >
              <button
                type="button"
                role="tab"
                aria-selected={mode === 'login'}
                onClick={() => switchMode('login')}
                className={`py-2 rounded-full text-xs font-bold transition ${
                  mode === 'login'
                    ? 'bg-sf-surface text-sf-primary shadow-sm'
                    : 'text-sf-on-surface-variant hover:text-sf-on-surface'
                }`}
              >
                Đăng nhập
              </button>
              <button
                type="button"
                role="tab"
                aria-selected={mode === 'register'}
                onClick={() => switchMode('register')}
                className={`py-2 rounded-full text-xs font-bold transition ${
                  mode === 'register'
                    ? 'bg-sf-surface text-sf-primary shadow-sm'
                    : 'text-sf-on-surface-variant hover:text-sf-on-surface'
                }`}
              >
                Đăng ký mới
              </button>
            </div>
          )}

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

          {infoMsg && (
            <div
              role="status"
              aria-live="polite"
              className="mb-4 flex items-start gap-2.5 rounded-2xl p-3.5 text-xs font-semibold"
              style={{
                backgroundColor: 'var(--sf-status-open-container)',
                color: 'var(--sf-status-open)',
              }}
            >
              <CheckCircle2 aria-hidden="true" className="w-4 h-4 shrink-0 mt-0.5" />
              <span>{infoMsg}</span>
            </div>
          )}

          {/* ===== LOGIN FORM ===== */}
          {mode === 'login' && (
            <form onSubmit={handleLoginSubmit} className="space-y-4">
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
                    placeholder="sinhvien@sfood.vn"
                    className={inputClass}
                  />
                </div>
              </div>

              <div>
                <div className="flex items-center justify-between mb-1.5 px-1">
                  <label
                    htmlFor={passwordId}
                    className="block text-xs font-semibold text-sf-on-surface-variant"
                  >
                    Mật khẩu
                  </label>
                  <button
                    type="button"
                    onClick={() => {
                      setForgotEmail(email);
                      setForgotStep('email');
                      switchMode('forgot');
                    }}
                    className="text-[11px] font-bold text-sf-primary hover:underline"
                  >
                    Quên mật khẩu?
                  </button>
                </div>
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
                    className={`${inputClass} pr-11`}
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

              <div className="pt-1 space-y-3.5">
                <button
                  type="submit"
                  disabled={submitting || socialLoading !== null}
                  className="w-full h-[50px] rounded-full sf-gradient-btn text-white font-bold text-[15px] relative flex items-center justify-center transition disabled:opacity-65"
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

                {/* Divider "Hoặc" matching Android LoginScreen */}
                <div className="flex items-center gap-3 py-0.5">
                  <span aria-hidden="true" className="flex-1 h-px bg-sf-outline-variant/80" />
                  <span className="text-xs font-medium text-sf-on-surface-variant">Hoặc</span>
                  <span aria-hidden="true" className="flex-1 h-px bg-sf-outline-variant/80" />
                </div>

                {/* Social Login Buttons (Google + Facebook matching Android SocialLoginButton) */}
                <div className="grid grid-cols-2 gap-3">
                  <button
                    type="button"
                    onClick={handleGoogleLogin}
                    disabled={submitting || socialLoading !== null}
                    aria-label="Đăng nhập bằng Google"
                    className="h-[46px] px-4 rounded-full border border-sf-outline-variant bg-sf-surface hover:bg-sf-surface-variant/70 hover:border-sf-primary/40 text-sf-on-surface text-xs font-bold inline-flex items-center justify-center gap-2 transition disabled:opacity-60"
                  >
                    {socialLoading === 'google' ? (
                      <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin text-sf-primary" />
                    ) : (
                      <GoogleBrandIcon />
                    )}
                    <span>Google</span>
                  </button>

                  <button
                    type="button"
                    onClick={handleFacebookLogin}
                    disabled={submitting || socialLoading !== null}
                    aria-label="Đăng nhập bằng Facebook"
                    className="h-[46px] px-4 rounded-full border border-sf-outline-variant bg-sf-surface hover:bg-sf-surface-variant/70 hover:border-sf-primary/40 text-sf-on-surface text-xs font-bold inline-flex items-center justify-center gap-2 transition disabled:opacity-60"
                  >
                    {socialLoading === 'facebook' ? (
                      <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin text-[#1877F2]" />
                    ) : (
                      <FacebookBrandIcon />
                    )}
                    <span>Facebook</span>
                  </button>
                </div>

                <Link
                  to="/student"
                  className="w-full h-[44px] rounded-full border border-sf-card-border bg-sf-soft/60 text-sf-on-surface font-bold text-xs flex items-center justify-center gap-2 hover:bg-sf-soft transition"
                >
                  <Compass aria-hidden="true" className="w-4 h-4 text-sf-primary" />
                  Vào khám phá ngay với tư cách Khách
                </Link>
              </div>
            </form>
          )}

          {/* ===== REGISTER FLOW (3 STEPS) ===== */}
          {mode === 'register' && regStep === 'email' && (
            <form onSubmit={handleSendRegOtp} className="space-y-4">
              <p className="text-xs text-sf-on-surface-variant leading-relaxed">
                Bước 1/3: Nhập email của bạn để nhận mã OTP 6 chữ số xác thực tài khoản.
              </p>
              <div>
                <label
                  htmlFor={regEmailId}
                  className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5 ml-1"
                >
                  Email đăng ký <span aria-hidden="true">*</span>
                </label>
                <div className="relative">
                  <Mail
                    aria-hidden="true"
                    className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
                  />
                  <input
                    id={regEmailId}
                    type="email"
                    autoComplete="email"
                    required
                    value={regEmail}
                    onChange={(e) => setRegEmail(e.target.value)}
                    placeholder="example@gmail.com"
                    className={inputClass}
                  />
                </div>
              </div>
              <button
                type="submit"
                disabled={submitting || socialLoading !== null}
                className="w-full h-[50px] rounded-full sf-gradient-btn text-white font-bold text-sm flex items-center justify-center gap-2 disabled:opacity-65 transition"
              >
                {submitting && <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />}
                {submitting ? 'Đang gửi mã OTP...' : 'Gửi mã xác thực OTP'}
              </button>

              {/* Divider "Hoặc" + Social Quick Register */}
              <div className="flex items-center gap-3 py-0.5">
                <span aria-hidden="true" className="flex-1 h-px bg-sf-outline-variant/80" />
                <span className="text-xs font-medium text-sf-on-surface-variant">Hoặc đăng ký nhanh</span>
                <span aria-hidden="true" className="flex-1 h-px bg-sf-outline-variant/80" />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <button
                  type="button"
                  onClick={handleGoogleLogin}
                  disabled={submitting || socialLoading !== null}
                  aria-label="Đăng ký nhanh bằng Google"
                  className="h-[46px] px-4 rounded-full border border-sf-outline-variant bg-sf-surface hover:bg-sf-surface-variant/70 hover:border-sf-primary/40 text-sf-on-surface text-xs font-bold inline-flex items-center justify-center gap-2 transition disabled:opacity-60"
                >
                  {socialLoading === 'google' ? (
                    <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin text-sf-primary" />
                  ) : (
                    <GoogleBrandIcon />
                  )}
                  <span>Google</span>
                </button>

                <button
                  type="button"
                  onClick={handleFacebookLogin}
                  disabled={submitting || socialLoading !== null}
                  aria-label="Đăng ký nhanh bằng Facebook"
                  className="h-[46px] px-4 rounded-full border border-sf-outline-variant bg-sf-surface hover:bg-sf-surface-variant/70 hover:border-sf-primary/40 text-sf-on-surface text-xs font-bold inline-flex items-center justify-center gap-2 transition disabled:opacity-60"
                >
                  {socialLoading === 'facebook' ? (
                    <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin text-[#1877F2]" />
                  ) : (
                    <FacebookBrandIcon />
                  )}
                  <span>Facebook</span>
                </button>
              </div>
            </form>
          )}

          {mode === 'register' && regStep === 'otp' && (
            <form onSubmit={handleVerifyRegOtp} className="space-y-4">
              <p className="text-xs text-sf-on-surface-variant leading-relaxed">
                Bước 2/3: Nhập mã OTP 6 chữ số đã được gửi tới{' '}
                <strong className="text-sf-on-surface">{regEmail}</strong>.
              </p>
              <div>
                <label
                  htmlFor={regOtpId}
                  className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5 ml-1"
                >
                  Mã OTP (6 chữ số) <span aria-hidden="true">*</span>
                </label>
                <div className="relative">
                  <KeyRound
                    aria-hidden="true"
                    className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
                  />
                  <input
                    id={regOtpId}
                    type="text"
                    inputMode="numeric"
                    autoComplete="one-time-code"
                    maxLength={6}
                    required
                    value={regOtp}
                    onChange={(e) => setRegOtp(e.target.value.replace(/\D/g, '').slice(0, 6))}
                    placeholder="Nhập 6 chữ số..."
                    className={`${inputClass} tracking-[0.25em] font-bold tabular-nums`}
                  />
                </div>
              </div>
              <div className="flex items-center justify-between text-xs">
                <button
                  type="button"
                  onClick={() => {
                    setRegStep('email');
                    setError('');
                  }}
                  className="text-sf-on-surface-variant hover:text-sf-on-surface font-semibold"
                >
                  Đổi email khác
                </button>
                <button
                  type="button"
                  disabled={resendCooldown > 0 || submitting}
                  onClick={handleSendRegOtp}
                  className="text-sf-primary font-bold disabled:opacity-50 tabular-nums"
                >
                  {resendCooldown > 0 ? `Gửi lại sau ${resendCooldown}s` : 'Gửi lại mã OTP'}
                </button>
              </div>
              <button
                type="submit"
                disabled={submitting}
                className="w-full h-[50px] rounded-full sf-gradient-btn text-white font-bold text-sm flex items-center justify-center gap-2 disabled:opacity-65 transition"
              >
                {submitting && <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />}
                {submitting ? 'Đang xác thực...' : 'Xác nhận OTP'}
              </button>
            </form>
          )}

          {mode === 'register' && regStep === 'details' && (
            <form onSubmit={handleCompleteRegister} className="space-y-3.5">
              <p className="text-xs text-sf-on-surface-variant">
                Bước 3/3: Hoàn tất hồ sơ cho <strong className="text-sf-on-surface">{regEmail}</strong>
              </p>

              {/* Role picker */}
              <div className="grid grid-cols-2 gap-2">
                <button
                  type="button"
                  onClick={() => setRegRole('STUDENT')}
                  className={`py-2.5 px-3 rounded-xl border text-xs font-bold transition ${
                    regRole === 'STUDENT'
                      ? 'border-sf-primary bg-sf-primary-container text-sf-on-primary-container'
                      : 'border-sf-outline-variant bg-sf-surface text-sf-on-surface-variant'
                  }`}
                >
                  Sinh viên
                </button>
                <button
                  type="button"
                  onClick={() => setRegRole('OWNER')}
                  className={`py-2.5 px-3 rounded-xl border text-xs font-bold transition ${
                    regRole === 'OWNER'
                      ? 'border-sf-primary bg-sf-primary-container text-sf-on-primary-container'
                      : 'border-sf-outline-variant bg-sf-surface text-sf-on-surface-variant'
                  }`}
                >
                  Chủ quán ăn
                </button>
              </div>

              <div>
                <label
                  htmlFor={regFullNameId}
                  className="block text-xs font-semibold text-sf-on-surface-variant mb-1 ml-1"
                >
                  Họ và tên <span aria-hidden="true">*</span>
                </label>
                <div className="relative">
                  <User
                    aria-hidden="true"
                    className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
                  />
                  <input
                    id={regFullNameId}
                    required
                    value={regFullName}
                    onChange={(e) => setRegFullName(e.target.value)}
                    placeholder="Nguyễn Văn A"
                    className={inputClass}
                  />
                </div>
              </div>

              <div>
                <label
                  htmlFor={regUsernameId}
                  className="block text-xs font-semibold text-sf-on-surface-variant mb-1 ml-1"
                >
                  Tên người dùng (tùy chọn)
                </label>
                <input
                  id={regUsernameId}
                  value={regUsername}
                  onChange={(e) => setRegUsername(e.target.value)}
                  placeholder="nguyenvana"
                  className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
                />
              </div>

              {regRole === 'STUDENT' && (
                <div>
                  <label
                    htmlFor={regUniId}
                    className="block text-xs font-semibold text-sf-on-surface-variant mb-1 ml-1"
                  >
                    Trường đại học
                  </label>
                  <div className="relative">
                    <GraduationCap
                      aria-hidden="true"
                      className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
                    />
                    <select
                      id={regUniId}
                      value={regUniversityId}
                      onChange={(e) => setRegUniversityId(e.target.value)}
                      className={inputClass}
                    >
                      <option value="">-- Chọn trường đại học --</option>
                      {universities.map((u) => (
                        <option key={u.id} value={u.id}>
                          {u.shortName ? `${u.shortName} — ` : ''}
                          {u.name}
                        </option>
                      ))}
                    </select>
                  </div>
                </div>
              )}

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                  <label
                    htmlFor={regPasswordId}
                    className="block text-xs font-semibold text-sf-on-surface-variant mb-1 ml-1"
                  >
                    Mật khẩu <span aria-hidden="true">*</span>
                  </label>
                  <input
                    id={regPasswordId}
                    type="password"
                    autoComplete="new-password"
                    required
                    minLength={6}
                    value={regPassword}
                    onChange={(e) => setRegPassword(e.target.value)}
                    placeholder="Tối thiểu 6 ký tự"
                    className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
                  />
                </div>
                <div>
                  <label
                    htmlFor={regConfirmId}
                    className="block text-xs font-semibold text-sf-on-surface-variant mb-1 ml-1"
                  >
                    Nhập lại mật khẩu <span aria-hidden="true">*</span>
                  </label>
                  <input
                    id={regConfirmId}
                    type="password"
                    autoComplete="new-password"
                    required
                    minLength={6}
                    value={regConfirmPassword}
                    onChange={(e) => setRegConfirmPassword(e.target.value)}
                    placeholder="Xác nhận mật khẩu"
                    className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
                  />
                </div>
              </div>

              <button
                type="submit"
                disabled={submitting}
                className="w-full h-[50px] rounded-full sf-gradient-btn text-white font-bold text-sm flex items-center justify-center gap-2 disabled:opacity-65 transition"
              >
                {submitting && <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />}
                {submitting ? 'Đang tạo tài khoản...' : 'Hoàn tất đăng ký'}
              </button>
            </form>
          )}

          {/* ===== FORGOT PASSWORD FLOW ===== */}
          {mode === 'forgot' && (
            <div className="space-y-4">
              <button
                type="button"
                onClick={() => switchMode('login')}
                className="inline-flex items-center gap-1.5 text-xs font-bold text-sf-primary hover:underline"
              >
                <ArrowLeft aria-hidden="true" className="w-3.5 h-3.5" /> Quay lại đăng nhập
              </button>

              {forgotStep === 'email' ? (
                <form onSubmit={handleForgotSendOtp} className="space-y-4">
                  <p className="text-xs text-sf-on-surface-variant leading-relaxed">
                    Nhập email tài khoản SFood để nhận mã OTP 6 chữ số đặt lại mật khẩu.
                  </p>
                  <div>
                    <label
                      htmlFor={forgotEmailId}
                      className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5 ml-1"
                    >
                      Email tài khoản <span aria-hidden="true">*</span>
                    </label>
                    <div className="relative">
                      <Mail
                        aria-hidden="true"
                        className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
                      />
                      <input
                        id={forgotEmailId}
                        type="email"
                        required
                        value={forgotEmail}
                        onChange={(e) => setForgotEmail(e.target.value)}
                        placeholder="sinhvien@sfood.vn"
                        className={inputClass}
                      />
                    </div>
                  </div>
                  <button
                    type="submit"
                    disabled={submitting}
                    className="w-full h-[50px] rounded-full sf-gradient-btn text-white font-bold text-sm flex items-center justify-center gap-2 disabled:opacity-65 transition"
                  >
                    {submitting && <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />}
                    {submitting ? 'Đang gửi mã...' : 'Gửi mã OTP khôi phục'}
                  </button>
                </form>
              ) : (
                <form onSubmit={handleResetPassword} className="space-y-3.5">
                  <div>
                    <label
                      htmlFor={forgotOtpId}
                      className="block text-xs font-semibold text-sf-on-surface-variant mb-1 ml-1"
                    >
                      Mã OTP <span aria-hidden="true">*</span>
                    </label>
                    <input
                      id={forgotOtpId}
                      type="text"
                      inputMode="numeric"
                      maxLength={6}
                      required
                      value={forgotOtp}
                      onChange={(e) => setForgotOtp(e.target.value.replace(/\D/g, '').slice(0, 6))}
                      placeholder="Nhập 6 chữ số OTP"
                      className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface tracking-[0.2em] font-bold tabular-nums focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
                    />
                  </div>
                  <div>
                    <label
                      htmlFor={newPassId}
                      className="block text-xs font-semibold text-sf-on-surface-variant mb-1 ml-1"
                    >
                      Mật khẩu mới <span aria-hidden="true">*</span>
                    </label>
                    <input
                      id={newPassId}
                      type="password"
                      autoComplete="new-password"
                      required
                      minLength={6}
                      value={newPassword}
                      onChange={(e) => setNewPassword(e.target.value)}
                      placeholder="Tối thiểu 6 ký tự"
                      className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
                    />
                  </div>
                  <div>
                    <label
                      htmlFor={confirmNewPassId}
                      className="block text-xs font-semibold text-sf-on-surface-variant mb-1 ml-1"
                    >
                      Xác nhận mật khẩu mới <span aria-hidden="true">*</span>
                    </label>
                    <input
                      id={confirmNewPassId}
                      type="password"
                      autoComplete="new-password"
                      required
                      minLength={6}
                      value={confirmNewPassword}
                      onChange={(e) => setConfirmNewPassword(e.target.value)}
                      placeholder="Nhập lại mật khẩu mới"
                      className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
                    />
                  </div>
                  <button
                    type="submit"
                    disabled={submitting}
                    className="w-full h-[50px] rounded-full sf-gradient-btn text-white font-bold text-sm flex items-center justify-center gap-2 disabled:opacity-65 transition"
                  >
                    {submitting && <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />}
                    {submitting ? 'Đang cập nhật...' : 'Đặt lại mật khẩu'}
                  </button>
                </form>
              )}
            </div>
          )}
        </div>

        <p className="text-center text-xs text-sf-on-surface-variant mt-5">
          Hệ thống tự động mở <span className="font-bold text-sf-primary">SFood Sinh viên</span>,{' '}
          <span className="font-bold text-sf-primary">Cổng Chủ quán</span> hoặc{' '}
          <span className="font-bold text-sf-primary">Cổng Admin</span> theo quyền tài khoản.
        </p>
      </main>
    </div>
  );
};
