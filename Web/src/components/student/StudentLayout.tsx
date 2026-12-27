import React, { useEffect, useRef } from 'react';
import { Link, NavLink, Outlet, useLocation } from 'react-router-dom';
import {
  Bell,
  Bookmark,
  Compass,
  GraduationCap,
  HeartHandshake,
  Home,
  LogIn,
  MessageCircle,
  Moon,
  Palette,
  Shield,
  Store,
  Sun,
  User,
  WifiOff,
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { useTheme } from '../../context/ThemeContext';
import { useStudent } from '../../context/StudentContext';
import { StudentBrandLogo } from '../BrandLogo';
import { AiAssistantModal } from './AiAssistantModal';
import { UniversityPickerModal } from './UniversityPickerModal';

// Exact 5 Android bottom nav tabs (home.png, nearby.png, feed.png, saved.png, profile.png)
const STUDENT_TABS = [
  { to: '/student', label: 'Trang chủ', icon: Home, end: true },
  { to: '/student/nearby', label: 'Gần đây', icon: Compass, end: false },
  { to: '/student/community', label: 'Cộng đồng', icon: HeartHandshake, end: false },
  { to: '/student/saved', label: 'Đã lưu', icon: Bookmark, end: false },
  { to: '/student/profile', label: 'Hồ sơ', icon: User, end: false },
];

const ROUTE_TITLES: Array<{ match: (p: string) => boolean; title: string }> = [
  { match: (p) => p === '/student', title: 'SFood — Trang chủ Sinh viên' },
  { match: (p) => p.startsWith('/student/explore'), title: 'Tìm kiếm & Lọc quán — SFood' },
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

/**
 * 4-point Gemini Sparkle SVG matching Android Home AI FAB (home.png)
 */
const GeminiSparkleIcon: React.FC<{ className?: string }> = ({ className = 'w-6 h-6' }) => (
  <svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true" className={className}>
    <path d="M12 2C12.9 7.2 16.8 11.1 22 12C16.8 12.9 12.9 16.8 12 22C11.1 16.8 7.2 12.9 2 12C7.2 11.1 11.1 7.2 12 2Z" />
  </svg>
);

export const StudentLayout: React.FC = () => {
  const { user, isAuthenticated, isAdmin, isOwner } = useAuth();
  const { isDark, toggleDark, openPicker, preset } = useTheme();
  const {
    selectedUniversity,
    location: studentLoc,
    openUniPicker,
    unreadNotifications,
    isOnline,
    openAi,
  } = useStudent();

  const routerLocation = useLocation();
  const mainRef = useRef<HTMLElement | null>(null);
  const pathname = routerLocation.pathname;

  const isHomeRoute = pathname === '/student' || pathname === '/student/';
  const isNearbyRoute = pathname.startsWith('/student/nearby');
  const isNativeHeaderMobileRoute =
    isHomeRoute ||
    isNearbyRoute ||
    pathname.startsWith('/student/community') ||
    pathname.startsWith('/student/saved') ||
    pathname.startsWith('/student/profile') ||
    pathname.startsWith('/student/explore');

  useEffect(() => {
    const matched = ROUTE_TITLES.find((r) => r.match(pathname));
    document.title = matched ? matched.title : 'SFood — Ẩm thực Sinh viên';
    window.scrollTo({ top: 0, behavior: 'instant' as ScrollBehavior });
  }, [pathname]);

  const locationLabel = selectedUniversity
    ? selectedUniversity.shortName || selectedUniversity.name
    : studentLoc.label;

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
          className="px-4 py-1.5 text-center text-xs font-bold flex items-center justify-center gap-2 z-sticky"
          style={{
            backgroundColor: 'var(--sf-status-pending-container)',
            color: 'var(--sf-status-pending)',
          }}
        >
          <WifiOff aria-hidden="true" className="w-3.5 h-3.5" />
          Đang xem dữ liệu ngoại tuyến — Vui lòng kiểm tra kết nối mạng.
        </div>
      )}

      {/* Desktop Topbar (always shown on lg+, hidden on mobile for root tabs that have native Android headers) */}
      <header
        className={`${
          isNativeHeaderMobileRoute ? 'hidden lg:block' : 'block'
        } sticky top-0 z-sticky bg-sf-surface/95 backdrop-blur-md border-b border-sf-outline-variant/65 sf-theme-transition`}
      >
        <div className="max-w-[1240px] mx-auto px-4 h-16 flex items-center justify-between gap-3">
          <div className="flex items-center gap-3 min-w-0">
            <Link to="/student" className="shrink-0 flex items-center" aria-label="Trang chủ SFood">
              <StudentBrandLogo size="sm" />
            </Link>

            <button
              type="button"
              onClick={openUniPicker}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-surface-variant/75 text-xs font-bold text-sf-on-surface hover:bg-sf-soft transition max-w-[230px]"
              title="Đổi trường đại học hoặc vị trí GPS"
            >
              <GraduationCap aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary shrink-0" />
              <span className="truncate">{locationLabel}</span>
            </button>
          </div>

          <nav
            aria-label="Điều hướng chính SFood Sinh viên"
            className="hidden lg:flex items-center gap-1"
          >
            {STUDENT_TABS.map((item) => {
              const Icon = item.icon;
              return (
                <NavLink
                  key={item.to}
                  to={item.to}
                  end={item.end}
                  className={({ isActive }) =>
                    `inline-flex items-center gap-2 px-3.5 py-2 rounded-full text-xs font-bold transition ${
                      isActive
                        ? 'bg-sf-primary-container text-sf-primary'
                        : 'text-sf-on-surface-variant hover:bg-sf-soft hover:text-sf-on-surface'
                    }`
                  }
                >
                  <Icon aria-hidden="true" className="w-4 h-4" />
                  <span>{item.label}</span>
                </NavLink>
              );
            })}
          </nav>

          <div className="flex items-center gap-1.5 shrink-0">
            {isAdmin && (
              <Link
                to="/"
                className="hidden xl:inline-flex items-center gap-1 px-3 py-1.5 rounded-full bg-sf-soft text-sf-primary text-xs font-bold"
              >
                <Shield aria-hidden="true" className="w-3.5 h-3.5" /> Admin
              </Link>
            )}
            {isOwner && (
              <Link
                to="/owner"
                className="hidden xl:inline-flex items-center gap-1 px-3 py-1.5 rounded-full bg-sf-soft text-sf-primary text-xs font-bold"
              >
                <Store aria-hidden="true" className="w-3.5 h-3.5" /> Chủ quán
              </Link>
            )}
            {isAuthenticated && (
              <>
                <Link
                  to="/student/chat"
                  aria-label="Tin nhắn"
                  className="p-2 rounded-full text-sf-on-surface-variant hover:bg-sf-soft hover:text-sf-primary transition"
                >
                  <MessageCircle aria-hidden="true" className="w-[18px] h-[18px]" />
                </Link>
                <Link
                  to="/student/notifications"
                  aria-label="Thông báo"
                  className="relative p-2 rounded-full text-sf-on-surface-variant hover:bg-sf-soft hover:text-sf-primary transition"
                >
                  <Bell aria-hidden="true" className="w-[18px] h-[18px]" />
                  {unreadNotifications > 0 && (
                    <span className="absolute top-1 right-1 min-w-[16px] h-4 px-1 rounded-full bg-sf-primary text-white text-[10px] font-bold flex items-center justify-center tabular-nums">
                      {unreadNotifications > 99 ? '99+' : unreadNotifications}
                    </span>
                  )}
                </Link>
              </>
            )}
            <button
              type="button"
              onClick={openPicker}
              aria-label={`Đổi chủ đề màu sắc (${preset.displayName})`}
              className="hidden sm:inline-flex p-2 rounded-full text-sf-on-surface-variant hover:bg-sf-soft hover:text-sf-primary transition"
            >
              <Palette aria-hidden="true" className="w-[18px] h-[18px]" />
            </button>
            <button
              type="button"
              onClick={toggleDark}
              aria-label={isDark ? 'Chuyển sang giao diện Sáng' : 'Chuyển sang giao diện Tối'}
              aria-pressed={isDark}
              className="p-2 rounded-full text-sf-on-surface-variant hover:bg-sf-soft transition"
            >
              {isDark ? (
                <Sun aria-hidden="true" className="w-[18px] h-[18px] text-amber-400" />
              ) : (
                <Moon aria-hidden="true" className="w-[18px] h-[18px]" />
              )}
            </button>

            {isAuthenticated ? (
              <Link
                to="/student/profile"
                className="hidden sm:inline-flex items-center gap-2 pl-1 pr-3 py-1 rounded-full bg-sf-soft border border-sf-card-border"
              >
                {user?.avatarUrl ? (
                  <img
                    src={user.avatarUrl}
                    alt={user.fullName}
                    className="w-7 h-7 rounded-full object-cover"
                  />
                ) : (
                  <span className="w-7 h-7 rounded-full bg-sf-primary text-white text-xs font-bold flex items-center justify-center">
                    {(user?.fullName || 'S').charAt(0).toUpperCase()}
                  </span>
                )}
                <span className="text-xs font-bold text-sf-on-surface max-w-[100px] truncate">
                  {user?.fullName || 'Sinh viên'}
                </span>
              </Link>
            ) : (
              <Link
                to="/login?redirect=/student"
                className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full sf-gradient-btn text-white text-xs font-bold"
              >
                <LogIn aria-hidden="true" className="w-3.5 h-3.5" /> Đăng nhập
              </Link>
            )}
          </div>
        </div>
      </header>

      {/* Main Content — Full-bleed on Nearby Map, clean mobile container on other screens */}
      <main
        id="student-main-content"
        ref={mainRef}
        tabIndex={-1}
        className={
          isNearbyRoute
            ? 'flex-1 w-full relative overflow-hidden focus:outline-none'
            : 'flex-1 w-full max-w-[1120px] mx-auto px-3.5 sm:px-5 pt-2.5 lg:pt-5 pb-24 lg:pb-10 focus:outline-none'
        }
      >
        <Outlet />
      </main>

      {/* Iconic Circular Red Gemini AI FAB — shown on Home screen just like Android home.png! */}
      {isHomeRoute && (
        <button
          type="button"
          onClick={() => openAi()}
          aria-label="Mở Trợ lý AI StudentFood"
          title="Trợ lý AI StudentFood"
          className="fixed right-4 bottom-[82px] lg:bottom-7 lg:right-7 z-sticky w-14 h-14 rounded-full bg-sf-primary text-white shadow-[0_10px_24px_-4px_rgba(200,30,30,0.55)] flex items-center justify-center hover:scale-105 active:scale-95 transition"
        >
          <GeminiSparkleIcon className="w-7 h-7" />
        </button>
      )}

      {/* Exact Android 5-Tab Bottom Navigation Bar (home.png, nearby.png, feed.png, saved.png, profile.png) */}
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

      {/* Global Student Modals */}
      <AiAssistantModal />
      <UniversityPickerModal />
    </div>
  );
};
