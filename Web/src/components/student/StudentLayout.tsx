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
  MapPin,
  MessageCircle,
  Moon,
  Palette,
  Search,
  Shield,
  Sparkles,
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
  { match: (p) => p === '/student', title: 'SFood — Khám phá Ẩm thực Sinh viên' },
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
    aiOpen,
    openAi,
    closeAi,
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
    <div className="min-h-dvh flex bg-sf-bg text-sf-on-surface sf-theme-transition">
      <div className="flex-1 flex flex-col min-w-0">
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

      {/* Premium Desktop Sticky Glass Header (hidden on mobile for native Android root tabs) */}
      <header
        className={`${
          isNativeHeaderMobileRoute ? 'hidden lg:block' : 'block'
        } sticky top-0 z-sticky bg-sf-surface/90 backdrop-blur-xl border-b border-sf-outline-variant/60 sf-theme-transition`}
      >
        <div className="max-w-[1360px] mx-auto px-4 lg:px-8 h-16 lg:h-[72px] flex items-center justify-between gap-4">
          {/* Left: Brand + Campus Selector */}
          <div className="flex items-center gap-3.5 min-w-0">
            <Link to="/student" className="shrink-0 flex items-center" aria-label="Trang chủ SFood">
              <StudentBrandLogo size="md" />
            </Link>

            <button
              type="button"
              onClick={openUniPicker}
              className="inline-flex items-center gap-2 px-3.5 py-2 rounded-full bg-sf-surface-variant/70 hover:bg-sf-soft border border-transparent hover:border-sf-card-border text-xs font-bold text-sf-on-surface transition max-w-[230px]"
              title="Đổi trường đại học hoặc vị trí GPS"
            >
              <MapPin aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary shrink-0" />
              <span className="truncate">{locationLabel}</span>
            </button>
          </div>

          {/* Center: Sleek Desktop Navigation Pill Bar */}
          <nav
            aria-label="Điều hướng chính SFood Sinh viên"
            className="hidden lg:flex items-center gap-1 bg-sf-surface-variant/55 p-1 rounded-full border border-sf-outline-variant/50"
          >
            {STUDENT_TABS.map((item) => {
              const Icon = item.icon;
              return (
                <NavLink
                  key={item.to}
                  to={item.to}
                  end={item.end}
                  className={({ isActive }) =>
                    `inline-flex items-center gap-2 px-4 py-2 rounded-full text-xs font-bold transition ${
                      isActive
                        ? 'bg-sf-surface text-sf-primary shadow-sm'
                        : 'text-sf-on-surface-variant hover:text-sf-on-surface'
                    }`
                  }
                >
                  <Icon aria-hidden="true" className="w-4 h-4" />
                  <span>{item.label}</span>
                </NavLink>
              );
            })}
          </nav>

          {/* Right: Action Cluster */}
          <div className="flex items-center gap-1.5 lg:gap-2 shrink-0">
            {/* Desktop Quick AI Right Sidebar Toggle */}
            <button
              type="button"
              onClick={() => (aiOpen ? closeAi() : openAi())}
              aria-pressed={aiOpen}
              aria-label={aiOpen ? 'Đóng thanh Trợ lý AI bên phải' : 'Mở thanh Trợ lý AI bên phải'}
              className={`hidden lg:inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full text-xs font-extrabold transition sf-theme-transition ${
                aiOpen
                  ? 'bg-sf-primary text-white shadow-sm'
                  : 'bg-sf-soft border border-sf-card-border text-sf-primary hover:bg-sf-primary-container'
              }`}
            >
              <Sparkles aria-hidden="true" className="w-3.5 h-3.5" />
              Hỏi AI
            </button>

            {!isHomeRoute && (
              <Link
                to="/student/explore"
                aria-label="Tìm kiếm quán ăn"
                title="Tìm kiếm & Lọc quán"
                className="hidden lg:inline-flex p-2.5 rounded-full text-sf-on-surface-variant hover:bg-sf-soft hover:text-sf-primary transition"
              >
                <Search aria-hidden="true" className="w-[18px] h-[18px]" />
              </Link>
            )}

            {isAdmin && (
              <Link
                to="/"
                title="Chuyển sang Cổng Quản trị Admin"
                className="hidden 2xl:inline-flex items-center gap-1 px-3 py-1.5 rounded-full bg-sf-soft text-sf-primary text-xs font-bold"
              >
                <Shield aria-hidden="true" className="w-3.5 h-3.5" /> Admin
              </Link>
            )}
            {isOwner && (
              <Link
                to="/owner"
                title="Chuyển sang Cổng Chủ quán"
                className="hidden 2xl:inline-flex items-center gap-1 px-3 py-1.5 rounded-full bg-sf-soft text-sf-primary text-xs font-bold"
              >
                <Store aria-hidden="true" className="w-3.5 h-3.5" /> Chủ quán
              </Link>
            )}

            {isAuthenticated && (
              <>
                <Link
                  to="/student/chat"
                  aria-label="Tin nhắn"
                  title="Tin nhắn & Chat nhóm"
                  className="p-2.5 rounded-full text-sf-on-surface-variant hover:bg-sf-soft hover:text-sf-primary transition"
                >
                  <MessageCircle aria-hidden="true" className="w-[18px] h-[18px]" />
                </Link>
                <Link
                  to="/student/notifications"
                  aria-label="Thông báo"
                  title="Thông báo"
                  className="relative p-2.5 rounded-full text-sf-on-surface-variant hover:bg-sf-soft hover:text-sf-primary transition"
                >
                  <Bell aria-hidden="true" className="w-[18px] h-[18px]" />
                  {unreadNotifications > 0 && (
                    <span className="absolute top-1 right-1 min-w-[16px] h-4 px-1 rounded-full bg-sf-primary text-white text-[10px] font-extrabold flex items-center justify-center tabular-nums">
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
              title={`Chủ đề màu: ${preset.displayName}`}
              className="hidden sm:inline-flex p-2.5 rounded-full text-sf-on-surface-variant hover:bg-sf-soft hover:text-sf-primary transition"
            >
              <Palette aria-hidden="true" className="w-[18px] h-[18px]" />
            </button>
            <button
              type="button"
              onClick={toggleDark}
              aria-label={isDark ? 'Chuyển sang giao diện Sáng' : 'Chuyển sang giao diện Tối'}
              aria-pressed={isDark}
              className="p-2.5 rounded-full text-sf-on-surface-variant hover:bg-sf-soft transition"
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
                className="hidden sm:inline-flex items-center gap-2 pl-1.5 pr-3.5 py-1.5 rounded-full bg-sf-soft border border-sf-card-border hover:border-sf-primary/50 transition"
              >
                {user?.avatarUrl ? (
                  <img
                    src={user.avatarUrl}
                    alt={user.fullName}
                    className="w-7 h-7 rounded-full object-cover"
                  />
                ) : (
                  <span className="w-7 h-7 rounded-full bg-sf-primary text-white text-xs font-extrabold flex items-center justify-center">
                    {(user?.fullName || 'S').charAt(0).toUpperCase()}
                  </span>
                )}
                <span className="text-xs font-bold text-sf-on-surface max-w-[110px] truncate">
                  {user?.fullName || 'Sinh viên'}
                </span>
              </Link>
            ) : (
              <Link
                to="/login?redirect=/student"
                className="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-full sf-gradient-btn text-white text-xs font-extrabold"
              >
                <LogIn aria-hidden="true" className="w-3.5 h-3.5" /> Đăng nhập
              </Link>
            )}
          </div>
        </div>
      </header>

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
                Khu vực: {locationLabel}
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
                Tài khoản &amp; Đối tác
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
                  <Link to="/owner/claims" className="hover:text-sf-primary transition">
                    Đăng ký Chủ quán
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

      {/* Iconic Circular Red Gemini AI FAB — mobile Home (home.png) + desktop floating pill (ẩn trên desktop khi Right Sidebar AI đang mở) */}
      {isHomeRoute && (
        <button
          type="button"
          onClick={() => openAi()}
          aria-label="Mở Trợ lý AI StudentFood"
          title="Trợ lý AI StudentFood"
          className={`fixed right-4 bottom-[82px] lg:bottom-7 lg:right-7 z-sticky w-14 h-14 lg:w-auto lg:h-12 lg:px-5 rounded-full bg-sf-primary text-white shadow-[0_10px_24px_-4px_rgba(200,30,30,0.55)] items-center justify-center gap-2 hover:scale-105 active:scale-95 transition ${
            aiOpen ? 'flex lg:hidden' : 'flex'
          }`}
        >
          <GeminiSparkleIcon className="w-7 h-7 lg:w-5 lg:h-5" />
          <span className="hidden lg:inline text-xs font-extrabold">Hỏi AI ăn gì?</span>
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

      </div>

      {/* Desktop Right Sidebar / Mobile Bottom Sheet AI */}
      <AiAssistantModal />
      <UniversityPickerModal />
    </div>
  );
};
