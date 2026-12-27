import React, { useEffect, useRef } from 'react';
import { Link, NavLink, Outlet, useLocation } from 'react-router-dom';
import {
  Bell,
  Bookmark,
  Compass,
  GraduationCap,
  Home,
  LogIn,
  MapPin,
  MessageCircle,
  Moon,
  Palette,
  Shield,
  Sparkles,
  Store,
  Sun,
  User,
  Users,
  WifiOff,
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { useTheme } from '../../context/ThemeContext';
import { useStudent } from '../../context/StudentContext';
import { StudentBrandLogo } from '../BrandLogo';
import { AiAssistantModal } from './AiAssistantModal';
import { UniversityPickerModal } from './UniversityPickerModal';

const STUDENT_TABS = [
  { to: '/student', label: 'Trang chủ', icon: Home, end: true },
  { to: '/student/nearby', label: 'Lân cận', icon: MapPin, end: false },
  { to: '/student/community', label: 'Cộng đồng', icon: Users, end: false },
  { to: '/student/saved', label: 'Đã lưu', icon: Bookmark, end: false },
  { to: '/student/profile', label: 'Cá nhân', icon: User, end: false },
];

const ROUTE_TITLES: Array<{ match: (p: string) => boolean; title: string }> = [
  { match: (p) => p === '/student', title: 'SFood — Khám phá Ẩm thực Sinh viên' },
  { match: (p) => p.startsWith('/student/explore'), title: 'Tìm kiếm & Lọc quán — SFood' },
  { match: (p) => p.startsWith('/student/nearby'), title: 'Bản đồ quán Lân cận — SFood' },
  { match: (p) => p.startsWith('/student/place/'), title: 'Chi tiết quán ăn — SFood' },
  { match: (p) => p.startsWith('/student/weather'), title: 'Gợi ý món theo thời tiết — SFood' },
  { match: (p) => p.startsWith('/student/leaderboard'), title: 'Bảng xếp hạng tuần — SFood' },
  { match: (p) => p.startsWith('/student/community'), title: 'Cộng đồng Sinh viên — SFood' },
  { match: (p) => p.startsWith('/student/chat'), title: 'Tin nhắn & Chat nhóm — SFood' },
  { match: (p) => p.startsWith('/student/saved'), title: 'Đã lưu — SFood' },
  { match: (p) => p.startsWith('/student/notifications'), title: 'Thông báo — SFood' },
  { match: (p) => p.startsWith('/student/suggest-place'), title: 'Đề xuất quán ăn mới — SFood' },
  { match: (p) => p.startsWith('/student/user/'), title: 'Hồ sơ sinh viên — SFood' },
  { match: (p) => p.startsWith('/student/profile'), title: 'Cá nhân & Điểm thưởng — SFood' },
];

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

  useEffect(() => {
    const matched = ROUTE_TITLES.find((r) => r.match(routerLocation.pathname));
    document.title = matched ? matched.title : 'SFood — Ẩm thực Sinh viên';
    window.scrollTo({ top: 0, behavior: 'instant' as ScrollBehavior });
  }, [routerLocation.pathname]);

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
          className="px-4 py-2 text-center text-xs font-bold flex items-center justify-center gap-2"
          style={{
            backgroundColor: 'var(--sf-status-pending-container)',
            color: 'var(--sf-status-pending)',
          }}
        >
          <WifiOff aria-hidden="true" className="w-3.5 h-3.5" />
          Đang mất kết nối mạng — Một số dữ liệu trực tiếp có thể không tải được.
        </div>
      )}

      {/* Top Sticky Header */}
      <header className="sticky top-0 z-sticky bg-sf-surface/92 backdrop-blur-md border-b border-sf-outline-variant/65 sf-theme-transition">
        <div className="max-w-[1280px] mx-auto px-3 sm:px-5 h-16 flex items-center justify-between gap-2.5">
          {/* Brand + University/Location trigger */}
          <div className="flex items-center gap-2.5 sm:gap-3.5 min-w-0">
            <Link to="/student" className="shrink-0 flex items-center" aria-label="Trang chủ SFood">
              <StudentBrandLogo size="sm" />
            </Link>

            <button
              type="button"
              onClick={openUniPicker}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-on-surface hover:border-sf-primary/50 transition max-w-[175px] sm:max-w-[240px]"
              title="Đổi trường đại học hoặc vị trí GPS"
            >
              <GraduationCap aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary shrink-0" />
              <span className="truncate">{locationLabel}</span>
            </button>
          </div>

          {/* Desktop Center Navigation */}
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
                        ? 'bg-sf-primary-container text-sf-on-primary-container'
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

          {/* Right Quick Actions */}
          <div className="flex items-center gap-1.5 sm:gap-2 shrink-0">
            {/* Role quick jump for Admin / Owner */}
            {isAdmin && (
              <Link
                to="/"
                title="Quay lại Cổng Quản trị Admin"
                className="hidden xl:inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-primary/10 text-sf-primary text-xs font-bold hover:bg-sf-primary/20 transition"
              >
                <Shield aria-hidden="true" className="w-3.5 h-3.5" /> Admin
              </Link>
            )}
            {isOwner && (
              <Link
                to="/owner"
                title="Quay lại Cổng Chủ quán"
                className="hidden xl:inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-primary/10 text-sf-primary text-xs font-bold hover:bg-sf-primary/20 transition"
              >
                <Store aria-hidden="true" className="w-3.5 h-3.5" /> Chủ quán
              </Link>
            )}

            <Link
              to="/student/explore"
              aria-label="Tìm kiếm và lọc quán ăn"
              title="Tìm kiếm & Lọc quán"
              className="p-2 min-w-[36px] min-h-[36px] inline-flex items-center justify-center rounded-full text-sf-on-surface-variant hover:bg-sf-soft hover:text-sf-primary transition"
            >
              <Compass aria-hidden="true" className="w-[18px] h-[18px]" />
            </Link>

            {isAuthenticated && (
              <>
                <Link
                  to="/student/chat"
                  aria-label="Tin nhắn và chat nhóm"
                  title="Tin nhắn"
                  className="p-2 min-w-[36px] min-h-[36px] inline-flex items-center justify-center rounded-full text-sf-on-surface-variant hover:bg-sf-soft hover:text-sf-primary transition"
                >
                  <MessageCircle aria-hidden="true" className="w-[18px] h-[18px]" />
                </Link>
                <Link
                  to="/student/notifications"
                  aria-label={
                    unreadNotifications > 0
                      ? `Thông báo (${unreadNotifications} chưa đọc)`
                      : 'Thông báo'
                  }
                  title="Thông báo"
                  className="relative p-2 min-w-[36px] min-h-[36px] inline-flex items-center justify-center rounded-full text-sf-on-surface-variant hover:bg-sf-soft hover:text-sf-primary transition"
                >
                  <Bell aria-hidden="true" className="w-[18px] h-[18px]" />
                  {unreadNotifications > 0 && (
                    <span className="absolute top-1 right-1 min-w-[16px] h-4 px-1 rounded-full bg-red-600 text-white text-[10px] font-bold flex items-center justify-center tabular-nums">
                      {unreadNotifications > 99 ? '99+' : unreadNotifications}
                    </span>
                  )}
                </Link>
              </>
            )}

            <button
              type="button"
              onClick={openPicker}
              aria-label={`Đổi màu chủ đề, hiện tại: ${preset.displayName}`}
              title={`Chủ đề: ${preset.displayName}`}
              className="hidden sm:inline-flex p-2 min-w-[36px] min-h-[36px] items-center justify-center rounded-full text-sf-on-surface-variant hover:bg-sf-soft hover:text-sf-primary transition"
            >
              <Palette aria-hidden="true" className="w-[18px] h-[18px]" />
            </button>

            <button
              type="button"
              onClick={toggleDark}
              aria-label={isDark ? 'Chuyển sang giao diện Sáng' : 'Chuyển sang giao diện Tối'}
              aria-pressed={isDark}
              className="p-2 min-w-[36px] min-h-[36px] inline-flex items-center justify-center rounded-full text-sf-on-surface-variant hover:bg-sf-soft transition"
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
                className="hidden sm:inline-flex items-center gap-2 pl-1 pr-3 py-1 rounded-full bg-sf-soft border border-sf-card-border hover:border-sf-primary/50 transition"
              >
                {user?.avatarUrl ? (
                  <img
                    src={user.avatarUrl}
                    alt={user.fullName}
                    className="w-7 h-7 rounded-full object-cover"
                  />
                ) : (
                  <span className="w-7 h-7 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold flex items-center justify-center">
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
                className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full sf-gradient-btn text-white text-xs font-bold transition"
              >
                <LogIn aria-hidden="true" className="w-3.5 h-3.5" />
                <span>Đăng nhập</span>
              </Link>
            )}
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main
        id="student-main-content"
        ref={mainRef}
        tabIndex={-1}
        className="flex-1 w-full max-w-[1280px] mx-auto px-3.5 sm:px-5 pt-4 sm:pt-6 pb-24 lg:pb-10 focus:outline-none"
      >
        <Outlet />
      </main>

      {/* Floating AI Assistant FAB */}
      <button
        type="button"
        onClick={() => openAi()}
        aria-label="Mở Trợ lý Ẩm thực AI SFood"
        title="Trợ lý Ẩm thực AI"
        className="fixed right-4 bottom-[78px] lg:bottom-6 lg:right-6 z-sticky inline-flex items-center gap-2 h-12 px-4 rounded-full sf-gradient-btn text-white text-xs font-bold shadow-lg hover:scale-[1.03] active:scale-[0.98] transition"
      >
        <Sparkles aria-hidden="true" className="w-4 h-4" />
        <span className="hidden sm:inline">Hỏi AI ăn gì?</span>
      </button>

      {/* Mobile 5-Tab Bottom Navigation Bar */}
      <nav
        aria-label="Thanh điều hướng di động"
        className="lg:hidden fixed bottom-0 left-0 right-0 z-sticky bg-sf-surface/95 backdrop-blur-md border-t border-sf-outline-variant/75 pb-[env(safe-area-inset-bottom)]"
      >
        <div className="grid grid-cols-5 h-16 max-w-lg mx-auto">
          {STUDENT_TABS.map((item) => {
            const Icon = item.icon;
            return (
              <NavLink
                key={item.to}
                to={item.to}
                end={item.end}
                className={({ isActive }) =>
                  `relative flex flex-col items-center justify-center gap-1 text-[10px] font-bold transition ${
                    isActive ? 'text-sf-primary' : 'text-sf-on-surface-variant'
                  }`
                }
              >
                {({ isActive }) => (
                  <>
                    <span
                      className={`px-3 py-1 rounded-full transition ${
                        isActive ? 'bg-sf-primary-container text-sf-on-primary-container' : ''
                      }`}
                    >
                      <Icon aria-hidden="true" className="w-4 h-4" />
                    </span>
                    <span>{item.label}</span>
                    {item.to === '/student' && unreadNotifications > 0 && (
                      <span
                        aria-hidden="true"
                        className="absolute top-1.5 right-[28%] w-2 h-2 rounded-full bg-red-600"
                      />
                    )}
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
