import React, { useEffect, useRef, useState } from 'react';
import { Link, NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import {
  Bell,
  Bookmark,
  ChevronDown,
  Compass,
  GraduationCap,
  HeartHandshake,
  Home,
  LogIn,
  LogOut,
  MapPin,
  MessageCircle,
  Moon,
  Palette,
  PlusCircle,
  Search,
  Shield,
  Sparkles,
  Sun,
  User,
  WifiOff,
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { useTheme } from '../../context/ThemeContext';
import { useStudent } from '../../context/StudentContext';
import { StudentBrandLogo } from '../BrandLogo';
import { ConfirmDialog } from '../UiPrimitives';
import { AiAssistantModal } from './AiAssistantModal';
import { UniversityPickerModal } from './UniversityPickerModal';
import { UserLocationPickerModal } from './UserLocationPickerModal';

// Exact 5 Android bottom nav tabs (home.png, nearby.png, feed.png, saved.png, profile.png)
const STUDENT_TABS = [
  { to: '/student', label: 'Trang chủ', icon: Home, end: true },
  { to: '/student/nearby', label: 'Gần đây', icon: Compass, end: false },
  { to: '/student/community', label: 'Cộng đồng', icon: HeartHandshake, end: false },
  { to: '/student/saved', label: 'Đã lưu', icon: Bookmark, end: false },
  { to: '/student/profile', label: 'Hồ sơ', icon: User, end: false },
];

// Desktop top nav keeps 4 primary destinations; Hồ sơ lives cleanly in the right Account Menu
const DESKTOP_NAV_TABS = STUDENT_TABS.slice(0, 4);

const ROUTE_TITLES: Array<{ match: (p: string) => boolean; title: string }> = [
  { match: (p) => p === '/student', title: 'SFood — Khám phá Ẩm thực Sinh viên' },
  { match: (p) => p.startsWith('/student/explore'), title: 'Tìm kiếm & Lọc quán — SFood' },
  { match: (p) => p.startsWith('/student/compare'), title: 'So sánh giá & khẩu phần — SFood' },
  { match: (p) => p.startsWith('/student/nearby'), title: 'Gần đây — Bản đồ SFood' },
  { match: (p) => p.startsWith('/student/place/'), title: 'Chi tiết quán ăn — SFood' },
  { match: (p) => p.startsWith('/student/weather'), title: 'Gợi ý món theo thời tiết — SFood' },
  { match: (p) => p.startsWith('/student/leaderboard'), title: 'Bảng xếp hạng tuần — SFood' },
  { match: (p) => p.startsWith('/student/community'), title: 'Cộng đồng — SFood' },
  { match: (p) => p.startsWith('/student/chat'), title: 'Tin nhắn — SFood' },
  { match: (p) => p.startsWith('/student/saved'), title: 'Đã lưu — SFood' },
  { match: (p) => p.startsWith('/student/notifications'), title: 'Thông báo — SFood' },
  { match: (p) => p.startsWith('/student/suggest-place'), title: 'Đề xuất quán ăn mới — SFood' },
  { match: (p) => p.startsWith('/student/user/'), title: 'Hồ sơ sinh viên — SFood' },
  { match: (p) => p.startsWith('/student/profile'), title: 'Hồ sơ — SFood' },
];

const GeminiSparkleIcon: React.FC<{ className?: string }> = ({ className = 'w-6 h-6' }) => (
  <svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true" className={className}>
    <path d="M12 2C12.9 7.2 16.8 11.1 22 12C16.8 12.9 12.9 16.8 12 22C11.1 16.8 7.2 12.9 2 12C7.2 11.1 11.1 7.2 12 2Z" />
  </svg>
);

export const StudentLayout: React.FC = () => {
  const { user, isAuthenticated, isAdmin, logout } = useAuth();
  const { isDark, toggleDark, openPicker, preset } = useTheme();
  const {
    selectedUniversity,
    location: studentLoc,
    openUniPicker,
    openLocationPicker,
    unreadNotifications,
    isOnline,
    aiOpen,
    openAi,
    closeAi,
  } = useStudent();

  const routerLocation = useLocation();
  const navigate = useNavigate();
  const mainRef = useRef<HTMLElement | null>(null);
  const accountMenuRef = useRef<HTMLDivElement | null>(null);
  const accountBtnRef = useRef<HTMLButtonElement | null>(null);
  const [accountMenuOpen, setAccountMenuOpen] = useState(false);
  const [confirmLogout, setConfirmLogout] = useState(false);
  const pathname = routerLocation.pathname;

  const isHomeRoute = pathname === '/student' || pathname === '/student/';
  const isNearbyRoute = pathname.startsWith('/student/nearby');
  const isChatRoute = pathname.startsWith('/student/chat');
  const isNotificationsRoute = pathname.startsWith('/student/notifications');
  const isProfileRoute = pathname.startsWith('/student/profile');
  const isNativeHeaderMobileRoute =
    isHomeRoute ||
    isNearbyRoute ||
    pathname.startsWith('/student/community') ||
    pathname.startsWith('/student/saved') ||
    isProfileRoute ||
    pathname.startsWith('/student/explore');

  useEffect(() => {
    const matched = ROUTE_TITLES.find((r) => r.match(pathname));
    document.title = matched ? matched.title : 'SFood — Ẩm thực Sinh viên';
    setAccountMenuOpen(false);
    window.scrollTo({ top: 0, behavior: 'instant' as ScrollBehavior });
  }, [pathname]);

  useEffect(() => {
    if (!accountMenuOpen) return;
    const handleClickOutside = (e: MouseEvent) => {
      if (accountMenuRef.current && !accountMenuRef.current.contains(e.target as Node)) {
        setAccountMenuOpen(false);
      }
    };
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        e.preventDefault();
        setAccountMenuOpen(false);
        accountBtnRef.current?.focus();
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    document.addEventListener('keydown', handleKeyDown);
    return () => {
      document.removeEventListener('mousedown', handleClickOutside);
      document.removeEventListener('keydown', handleKeyDown);
    };
  }, [accountMenuOpen]);

  const userAddressLabel = studentLoc.label;
  const universityLabel = selectedUniversity
    ? selectedUniversity.shortName || selectedUniversity.name
    : 'Tất cả trường';

  return (
    <div className="min-h-dvh flex flex-col bg-sf-bg text-sf-on-surface sf-theme-transition">
      {/* Skip link */}
      <a
        href="#student-main-content"
        className="sr-only focus:not-sr-only focus:fixed focus:top-3 focus:left-3 focus:z-toast focus:px-4 focus:py-2 focus:rounded-full focus:bg-sf-primary focus:text-sf-on-primary focus:text-xs focus:font-bold"
      >
        Bỏ qua điều hướng đến nội dung chính
      </a>

      {/* Offline Banner */}
      {!isOnline && (
        <div
          role="status"
          aria-live="polite"
          className="px-4 py-1.5 text-center text-xs font-bold flex items-center justify-center gap-2 z-drawer"
          style={{
            backgroundColor: 'var(--sf-status-pending-container)',
            color: 'var(--sf-status-pending)',
          }}
        >
          <WifiOff aria-hidden="true" className="w-3.5 h-3.5" />
          Đang xem dữ liệu ngoại tuyến — Vui lòng kiểm tra kết nối mạng.
        </div>
      )}

      {/* Full-Width Sticky Glass Header (never squished by AI sidebar, zero overlap/wrapping) */}
      <header
        className={`${
          isNativeHeaderMobileRoute ? 'hidden lg:block' : 'block'
        } sticky top-0 z-drawer bg-sf-surface/92 backdrop-blur-xl border-b border-sf-outline-variant/60 sf-theme-transition`}
      >
        <div className="max-w-[1360px] mx-auto px-4 lg:px-8 h-16 lg:h-[72px] flex items-center justify-between gap-3 xl:gap-6">
          {/* Left Zone: Brand + Truncating Campus/Location Pill */}
          <div className="flex items-center gap-2.5 xl:gap-3 min-w-0 shrink">
            <Link to="/student" className="shrink-0 flex items-center" aria-label="Trang chủ SFood">
              <StudentBrandLogo size="md" />
            </Link>

            <span
              aria-hidden="true"
              className="hidden xl:block h-5 w-px bg-sf-outline-variant/70 shrink-0"
            />

            <button
              type="button"
              onClick={openLocationPicker}
              className="flex items-center gap-1.5 min-w-0 max-w-[175px] sm:max-w-[215px] xl:max-w-[255px] h-9 px-3 rounded-full bg-sf-surface-variant/70 hover:bg-sf-soft border border-transparent hover:border-sf-card-border text-xs font-semibold text-sf-on-surface transition overflow-hidden"
              title={`Địa chỉ của bạn: ${userAddressLabel}. Bấm để mở bản đồ chọn địa chỉ khác`}
              aria-label={`Địa chỉ hiện tại: ${userAddressLabel}. Bấm để mở bản đồ chọn địa chỉ khác`}
            >
              <MapPin aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary shrink-0" />
              <span className="truncate whitespace-nowrap">{userAddressLabel}</span>
              <ChevronDown
                aria-hidden="true"
                className="w-3.5 h-3.5 text-sf-on-surface-variant shrink-0"
              />
            </button>
          </div>

          {/* Center Zone: Crisp Single-Row Desktop Navigation Pill */}
          <nav
            aria-label="Điều hướng chính SFood Sinh viên"
            className="hidden lg:flex items-center gap-0.5 bg-sf-surface-variant/55 p-1 rounded-full border border-sf-outline-variant/50 shrink-0"
          >
            {DESKTOP_NAV_TABS.map((item) => {
              const Icon = item.icon;
              return (
                <NavLink
                  key={item.to}
                  to={item.to}
                  end={item.end}
                  className={({ isActive }) =>
                    `inline-flex items-center gap-1.5 px-3 xl:px-4 h-8 rounded-full text-xs font-bold whitespace-nowrap shrink-0 transition ${
                      isActive
                        ? 'bg-sf-surface text-sf-primary shadow-sm'
                        : 'text-sf-on-surface-variant hover:text-sf-on-surface'
                    }`
                  }
                >
                  <Icon aria-hidden="true" className="w-3.5 h-3.5 shrink-0" />
                  <span>{item.label}</span>
                </NavLink>
              );
            })}
          </nav>

          {/* Right Zone: Chat AI (right after nav) + Utility Actions + Account Menu */}
          <div className="flex items-center gap-1.5 shrink-0">
            <button
              type="button"
              onClick={() => (aiOpen ? closeAi() : openAi())}
              aria-pressed={aiOpen}
              aria-label={aiOpen ? 'Đóng Chat AI SFood' : 'Mở Chat AI SFood'}
              title="Trợ lý Chat AI SFood"
              className={`inline-flex items-center gap-1.5 h-9 px-3 xl:px-3.5 rounded-full text-xs font-bold whitespace-nowrap shrink-0 border transition ${
                aiOpen
                  ? 'sf-gradient-btn text-white border-transparent shadow-sm'
                  : 'bg-sf-soft hover:bg-sf-primary-container/80 text-sf-primary border-sf-card-border'
              }`}
            >
              <Sparkles aria-hidden="true" className="w-3.5 h-3.5 shrink-0" />
              <span>Chat AI</span>
            </button>

            {!isHomeRoute && (
              <Link
                to="/student/explore"
                aria-label="Tìm kiếm quán ăn"
                title="Tìm kiếm & Lọc quán"
                className="hidden lg:inline-flex items-center justify-center w-9 h-9 rounded-full text-sf-on-surface-variant hover:bg-sf-surface-variant/80 hover:text-sf-on-surface transition"
              >
                <Search aria-hidden="true" className="w-[18px] h-[18px]" />
              </Link>
            )}

            {isAuthenticated ? (
              <>
                <Link
                  to="/student/chat"
                  aria-label="Tin nhắn"
                  title="Tin nhắn & Chat nhóm"
                  className={`inline-flex items-center justify-center w-9 h-9 rounded-full transition ${
                    isChatRoute
                      ? 'bg-sf-soft text-sf-primary'
                      : 'text-sf-on-surface-variant hover:bg-sf-surface-variant/80 hover:text-sf-on-surface'
                  }`}
                >
                  <MessageCircle aria-hidden="true" className="w-[18px] h-[18px]" />
                </Link>

                <Link
                  to="/student/notifications"
                  aria-label="Thông báo"
                  title="Thông báo"
                  className={`relative inline-flex items-center justify-center w-9 h-9 rounded-full transition ${
                    isNotificationsRoute
                      ? 'bg-sf-soft text-sf-primary'
                      : 'text-sf-on-surface-variant hover:bg-sf-surface-variant/80 hover:text-sf-on-surface'
                  }`}
                >
                  <Bell aria-hidden="true" className="w-[18px] h-[18px]" />
                  {unreadNotifications > 0 && (
                    <span className="absolute top-0.5 right-0.5 min-w-[16px] h-4 px-1 rounded-full bg-sf-primary text-sf-on-primary text-[10px] font-extrabold flex items-center justify-center tabular-nums">
                      {unreadNotifications > 99 ? '99+' : unreadNotifications}
                    </span>
                  )}
                </Link>

                {/* Account & Preferences Dropdown */}
                <div ref={accountMenuRef} className="relative ml-0.5">
                  <button
                    ref={accountBtnRef}
                    type="button"
                    onClick={() => setAccountMenuOpen((prev) => !prev)}
                    aria-haspopup="menu"
                    aria-expanded={accountMenuOpen}
                    aria-controls="student-account-menu"
                    aria-label="Menu tài khoản và cài đặt giao diện"
                    className={`inline-flex items-center gap-2 h-9 pl-1 pr-2.5 rounded-full border transition whitespace-nowrap shrink-0 ${
                      accountMenuOpen || isProfileRoute
                        ? 'bg-sf-soft border-sf-primary/45 text-sf-on-surface'
                        : 'bg-sf-surface-variant/70 hover:bg-sf-surface-variant border-sf-outline-variant/60 text-sf-on-surface'
                    }`}
                  >
                    {user?.avatarUrl ? (
                      <img
                        src={user.avatarUrl}
                        alt={user.fullName}
                        className="w-7 h-7 rounded-full object-cover shrink-0"
                      />
                    ) : (
                      <span className="w-7 h-7 rounded-full bg-sf-primary text-sf-on-primary text-xs font-extrabold flex items-center justify-center shrink-0">
                        {(user?.fullName || 'S').charAt(0).toUpperCase()}
                      </span>
                    )}
                    <span className="hidden xl:inline text-xs font-bold text-sf-on-surface max-w-[105px] truncate">
                      {user?.fullName || 'Sinh viên'}
                    </span>
                    <ChevronDown
                      aria-hidden="true"
                      className={`w-3.5 h-3.5 text-sf-on-surface-variant shrink-0 transition-transform ${
                        accountMenuOpen ? 'rotate-180' : ''
                      }`}
                    />
                  </button>

                  {accountMenuOpen && (
                    <div
                      id="student-account-menu"
                      role="menu"
                      aria-label="Tài khoản và tùy chỉnh"
                      className="absolute right-0 mt-2 w-64 rounded-2xl bg-sf-surface border border-sf-outline-variant/80 shadow-xl py-1.5 z-modal sf-theme-transition"
                    >
                      <div className="px-3.5 py-2.5 border-b border-sf-outline-variant/60">
                        <p className="text-xs font-extrabold text-sf-on-surface truncate">
                          {user?.fullName || 'Sinh viên'}
                        </p>
                        <p className="text-[11px] text-sf-on-surface-variant truncate mt-0.5">
                          {user?.email}
                        </p>
                      </div>

                      <div className="py-1">
                        <Link
                          to="/student/profile"
                          role="menuitem"
                          onClick={() => setAccountMenuOpen(false)}
                          className="flex items-center gap-2.5 px-3.5 py-2 text-xs font-semibold text-sf-on-surface hover:bg-sf-soft/70 transition"
                        >
                          <User aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />
                          <span>Hồ sơ &amp; Điểm thưởng</span>
                        </Link>
                        <Link
                          to="/student/suggest-place"
                          role="menuitem"
                          onClick={() => setAccountMenuOpen(false)}
                          className="flex items-center gap-2.5 px-3.5 py-2 text-xs font-semibold text-sf-on-surface hover:bg-sf-soft/70 transition"
                        >
                          <PlusCircle
                            aria-hidden="true"
                            className="w-4 h-4 text-sf-primary shrink-0"
                          />
                          <span>Đề xuất quán mới (+20đ)</span>
                        </Link>
                        <button
                          type="button"
                          role="menuitem"
                          onClick={() => {
                            setAccountMenuOpen(false);
                            if (aiOpen) closeAi();
                            else openAi();
                          }}
                          className="lg:hidden w-full flex items-center gap-2.5 px-3.5 py-2 text-xs font-semibold text-sf-on-surface hover:bg-sf-soft/70 transition"
                        >
                          <Sparkles aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />
                          <span>{aiOpen ? 'Đóng Chat AI' : 'Chat AI SFood'}</span>
                        </button>
                        {isAdmin && (
                          <Link
                            to="/"
                            role="menuitem"
                            onClick={() => setAccountMenuOpen(false)}
                            className="flex items-center gap-2.5 px-3.5 py-2 text-xs font-semibold text-sf-primary hover:bg-sf-soft/70 transition"
                          >
                            <Shield aria-hidden="true" className="w-4 h-4 shrink-0" />
                            <span>Cổng Quản trị Admin</span>
                          </Link>
                        )}
                      </div>

                      <div className="py-1 border-t border-sf-outline-variant/60">
                        <button
                          type="button"
                          role="menuitem"
                          onClick={toggleDark}
                          className="w-full flex items-center justify-between gap-2 px-3.5 py-2 text-xs font-semibold text-sf-on-surface hover:bg-sf-soft/70 transition"
                        >
                          <span className="flex items-center gap-2.5">
                            {isDark ? (
                              <Sun aria-hidden="true" className="w-4 h-4 text-amber-400 shrink-0" />
                            ) : (
                              <Moon
                                aria-hidden="true"
                                className="w-4 h-4 text-sf-on-surface-variant shrink-0"
                              />
                            )}
                            <span>Chế độ giao diện</span>
                          </span>
                          <span className="text-[11px] font-bold text-sf-on-surface-variant">
                            {isDark ? 'Tối' : 'Sáng'}
                          </span>
                        </button>

                        <button
                          type="button"
                          role="menuitem"
                          onClick={() => {
                            setAccountMenuOpen(false);
                            openPicker();
                          }}
                          className="w-full flex items-center justify-between gap-2 px-3.5 py-2 text-xs font-semibold text-sf-on-surface hover:bg-sf-soft/70 transition"
                        >
                          <span className="flex items-center gap-2.5">
                            <Palette
                              aria-hidden="true"
                              className="w-4 h-4 text-sf-primary shrink-0"
                            />
                            <span>Chủ đề màu sắc</span>
                          </span>
                          <span className="inline-flex items-center gap-1.5 text-[11px] font-bold text-sf-on-surface-variant">
                            <span
                              aria-hidden="true"
                              className="w-2.5 h-2.5 rounded-full shrink-0"
                              style={{
                                background: `linear-gradient(135deg, ${preset.swatchStart}, ${preset.swatchEnd})`,
                              }}
                            />
                            <span className="max-w-[78px] truncate">{preset.displayName}</span>
                          </span>
                        </button>
                      </div>

                      <div className="pt-1 border-t border-sf-outline-variant/60">
                        <button
                          type="button"
                          role="menuitem"
                          onClick={() => {
                            setAccountMenuOpen(false);
                            setConfirmLogout(true);
                          }}
                          className="w-full flex items-center gap-2.5 px-3.5 py-2 text-xs font-bold text-sf-status-closed hover:bg-sf-status-closed-container/50 transition"
                        >
                          <LogOut aria-hidden="true" className="w-4 h-4 shrink-0" />
                          <span>Đăng xuất</span>
                        </button>
                      </div>
                    </div>
                  )}
                </div>
              </>
            ) : (
              <>
                <button
                  type="button"
                  onClick={openPicker}
                  aria-label={`Đổi chủ đề màu sắc (${preset.displayName})`}
                  title={`Chủ đề màu: ${preset.displayName}`}
                  className="hidden sm:inline-flex items-center justify-center w-9 h-9 rounded-full text-sf-on-surface-variant hover:bg-sf-surface-variant/80 hover:text-sf-on-surface transition"
                >
                  <Palette aria-hidden="true" className="w-[18px] h-[18px]" />
                </button>
                <button
                  type="button"
                  onClick={toggleDark}
                  aria-label={isDark ? 'Chuyển sang giao diện Sáng' : 'Chuyển sang giao diện Tối'}
                  aria-pressed={isDark}
                  className="inline-flex items-center justify-center w-9 h-9 rounded-full text-sf-on-surface-variant hover:bg-sf-surface-variant/80 transition"
                >
                  {isDark ? (
                    <Sun aria-hidden="true" className="w-[18px] h-[18px] text-amber-400" />
                  ) : (
                    <Moon aria-hidden="true" className="w-[18px] h-[18px]" />
                  )}
                </button>
                <Link
                  to="/login"
                  className="inline-flex items-center gap-1.5 h-9 px-4 rounded-full sf-gradient-btn text-white text-xs font-bold whitespace-nowrap shrink-0"
                >
                  <LogIn aria-hidden="true" className="w-3.5 h-3.5 shrink-0" />
                  <span>Đăng nhập</span>
                </Link>
              </>
            )}
          </div>
        </div>
      </header>

      {/* Body + Docked Right AI Sidebar (sits below header so header never shrinks or reflows) */}
      <div className="flex-1 flex min-w-0">
        <div className="flex-1 flex flex-col min-w-0">
          {/* Main Content — Full-bleed on Nearby Map, spacious 1360px canvas on desktop */}
          <main
            id="student-main-content"
            ref={mainRef}
            tabIndex={-1}
            className={
              isNearbyRoute
                ? 'flex-1 w-full relative overflow-hidden focus:outline-none'
                : 'flex-1 w-full max-w-[1360px] mx-auto px-3.5 sm:px-5 lg:px-8 pt-2.5 lg:pt-7 pb-24 lg:pb-14 focus:outline-none'
            }
          >
            <Outlet />
          </main>

          {/* Premium Desktop Editorial Footer (desktop only, hidden on full-bleed map) */}
      {!isNearbyRoute && (
        <footer className="hidden lg:block border-t border-sf-outline-variant/65 bg-sf-surface/80 mt-auto">
          <div className="max-w-[1360px] mx-auto px-8 py-10 grid grid-cols-12 gap-8">
            <div className="col-span-4 space-y-3">
              <StudentBrandLogo size="md" />
              <p className="text-xs text-sf-on-surface-variant leading-relaxed max-w-sm">
                Nền tảng khám phá ẩm thực dành riêng cho sinh viên Việt Nam — tìm quán ngon giá mềm quanh trường, bản đồ vỉa hè trực tiếp, ưu đãi độc quyền và cộng đồng review chân thực.
              </p>
              <button
                type="button"
                onClick={openUniPicker}
                className="inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary hover:opacity-90 transition"
              >
                <GraduationCap aria-hidden="true" className="w-3.5 h-3.5" />
                Trường: {universityLabel}
              </button>
            </div>

            <div className="col-span-3 space-y-2.5">
              <p className="text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                Khám phá
              </p>
              <ul className="space-y-2 text-xs text-sf-on-surface-variant">
                <li>
                  <Link to="/student/explore" className="hover:text-sf-primary transition">
                    Tìm kiếm &amp; Lọc quán nâng cao
                  </Link>
                </li>
                <li>
                  <Link to="/student/nearby" className="hover:text-sf-primary transition">
                    Bản đồ quán ăn &amp; Ghim vỉa hè
                  </Link>
                </li>
                <li>
                  <Link to="/student/weather" className="hover:text-sf-primary transition">
                    Gợi ý món ngon theo thời tiết
                  </Link>
                </li>
                <li>
                  <Link to="/student/leaderboard" className="hover:text-sf-primary transition">
                    Bảng xếp hạng Tuần SFood
                  </Link>
                </li>
                <li>
                  <Link to="/student/suggest-place" className="hover:text-sf-primary transition">
                    Đề xuất quán mới (+20 điểm)
                  </Link>
                </li>
              </ul>
            </div>

            <div className="col-span-3 space-y-2.5">
              <p className="text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                Cộng đồng &amp; Kết nối
              </p>
              <ul className="space-y-2 text-xs text-sf-on-surface-variant">
                <li>
                  <Link to="/student/community?tab=feed" className="hover:text-sf-primary transition">
                    Bảng tin Review sinh viên
                  </Link>
                </li>
                <li>
                  <Link to="/student/community?tab=videos" className="hover:text-sf-primary transition">
                    Video ngắn ẩm thực (Reels)
                  </Link>
                </li>
                <li>
                  <Link to="/student/community?tab=friends" className="hover:text-sf-primary transition">
                    Rủ bạn ăn cùng (Food Buddy)
                  </Link>
                </li>
                <li>
                  <Link to="/student/community?tab=friends" className="hover:text-sf-primary transition">
                    Hội nhóm ẩm thực (Foodie Squads)
                  </Link>
                </li>
                <li>
                  <Link to="/student/chat" className="hover:text-sf-primary transition">
                    Tin nhắn &amp; Chat nhóm
                  </Link>
                </li>
              </ul>
            </div>

            <div className="col-span-2 space-y-2.5">
              <p className="text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                Tài khoản &amp; Hỗ trợ
              </p>
              <ul className="space-y-2 text-xs text-sf-on-surface-variant">
                <li>
                  <Link to="/student/profile" className="hover:text-sf-primary transition">
                    Điểm thưởng &amp; Danh hiệu
                  </Link>
                </li>
                <li>
                  <Link to="/student/saved" className="hover:text-sf-primary transition">
                    Bộ sưu tập Đã lưu
                  </Link>
                </li>
                <li>
                  <button
                    type="button"
                    onClick={() => openAi()}
                    className="hover:text-sf-primary transition font-bold text-sf-primary"
                  >
                    Trợ lý AI StudentFood
                  </button>
                </li>
              </ul>
            </div>
          </div>
          <div className="border-t border-sf-outline-variant/50 py-4 px-8 max-w-[1360px] mx-auto flex items-center justify-between text-[11px] text-sf-on-surface-variant">
            <span>© {new Date().getFullYear()} SFood — StudentFood Platform. Đồng bộ Web &amp; Android.</span>
            <span>Hotline: 1900 1234 · support@studentfood.vn</span>
          </div>
        </footer>
      )}
        </div>

        {/* Desktop Right Sidebar / Mobile Bottom Sheet AI */}
        <AiAssistantModal />
      </div>

      {/* Iconic Circular Gemini AI FAB — mobile Home only (desktop has persistent "Hỏi AI" in top bar) */}
      {isHomeRoute && (
        <button
          type="button"
          onClick={() => openAi()}
          aria-label="Mở Trợ lý AI StudentFood"
          title="Trợ lý AI StudentFood"
          className="lg:hidden fixed right-4 bottom-[82px] z-sticky w-14 h-14 rounded-full bg-sf-primary text-sf-on-primary shadow-[0_10px_24px_-4px_rgba(200,30,30,0.55)] flex items-center justify-center hover:scale-105 active:scale-95 transition"
        >
          <GeminiSparkleIcon className="w-7 h-7" />
        </button>
      )}

      {/* Exact Android 5-Tab Bottom Navigation Bar (mobile only) */}
      <nav
        aria-label="Thanh điều hướng di động"
        className="lg:hidden fixed bottom-0 left-0 right-0 z-sticky bg-sf-surface border-t border-sf-outline-variant/65 pb-[env(safe-area-inset-bottom)]"
      >
        <div className="grid grid-cols-5 h-[66px] max-w-lg mx-auto px-1">
          {STUDENT_TABS.map((item) => {
            const Icon = item.icon;
            return (
              <NavLink
                key={item.to}
                to={item.to}
                end={item.end}
                className={({ isActive }) =>
                  `relative flex flex-col items-center justify-center gap-0.5 text-[11px] transition ${
                    isActive
                      ? 'text-sf-primary font-bold'
                      : 'text-sf-on-surface-variant font-medium'
                  }`
                }
              >
                {({ isActive }) => (
                  <>
                    <span
                      className={`relative w-12 h-7 rounded-full flex items-center justify-center transition ${
                        isActive ? 'bg-sf-primary-container text-sf-primary' : ''
                      }`}
                    >
                      <Icon aria-hidden="true" className="w-[20px] h-[20px]" />
                      {item.to === '/student' && unreadNotifications > 0 && (
                        <span className="absolute -top-1 right-1 min-w-[16px] h-4 px-1 rounded-full bg-sf-primary text-white text-[10px] font-extrabold flex items-center justify-center tabular-nums">
                          {unreadNotifications > 9 ? '9+' : unreadNotifications}
                        </span>
                      )}
                    </span>
                    <span className="leading-none">{item.label}</span>
                  </>
                )}
              </NavLink>
            );
          })}
        </div>
      </nav>

      <UserLocationPickerModal />
      <UniversityPickerModal />

      <ConfirmDialog
        open={confirmLogout}
        title="Đăng xuất khỏi SFood?"
        message="Bạn có thể đăng nhập lại bất cứ lúc nào để tiếp tục tích điểm và lưu quán yêu thích."
        confirmLabel="Đăng xuất"
        variant="danger"
        onConfirm={() => {
          setConfirmLogout(false);
          logout();
          navigate('/student', { replace: true });
        }}
        onCancel={() => setConfirmLogout(false)}
      />
    </div>
  );
};
