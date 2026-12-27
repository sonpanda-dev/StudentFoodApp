import React, { useEffect, useRef, useState } from 'react';
import { Link, NavLink, Outlet, useLocation } from 'react-router-dom';
import {
  BadgePercent,
  BellRing,
  Database,
  Flag,
  LayoutDashboard,
  LogOut,
  MapPinPlus,
  Menu,
  MessageSquareText,
  Moon,
  Palette,
  ShieldCheck,
  Sparkles,
  Star,
  Store,
  Sun,
  Users,
  X,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { adminApi } from '../api/adminApi';
import { StudentBrandLogo } from './BrandLogo';
import { ConfirmDialog } from './UiPrimitives';
import { AiRightSidebar } from './AiRightSidebar';

const NAV_GROUPS: Array<{
  title: string;
  items: Array<{
    to: string;
    label: string;
    icon: React.ComponentType<{
      className?: string;
      'aria-hidden'?: React.AriaAttributes['aria-hidden'];
    }>;
    end?: boolean;
  }>;
}> = [
  {
    title: 'Tổng quan',
    items: [{ to: '/', label: 'Dashboard', icon: LayoutDashboard, end: true }],
  },
  {
    title: 'Kiểm duyệt',
    items: [
      { to: '/suggestions', label: 'Đề xuất quán mới', icon: MapPinPlus },
      { to: '/claims', label: 'Duyệt chủ quán', icon: ShieldCheck },
      { to: '/reports', label: 'Báo cáo vi phạm', icon: Flag },
      { to: '/promotions', label: 'Duyệt ưu đãi', icon: BadgePercent },
    ],
  },
  {
    title: 'Quản trị dữ liệu',
    items: [
      { to: '/users', label: 'Người dùng', icon: Users },
      { to: '/places', label: 'Quán ăn', icon: Store },
      { to: '/reviews', label: 'Đánh giá', icon: Star },
      { to: '/community', label: 'Cộng đồng', icon: MessageSquareText },
      { to: '/master-data', label: 'Danh mục & Trường', icon: Database },
      { to: '/notifications', label: 'Thông báo hệ thống', icon: BellRing },
    ],
  },
];

const ROUTE_TITLES: Record<string, string> = {
  '/': 'Dashboard — SFood Admin',
  '/suggestions': 'Đề xuất quán mới — SFood Admin',
  '/claims': 'Duyệt chủ quán — SFood Admin',
  '/reports': 'Báo cáo vi phạm — SFood Admin',
  '/promotions': 'Duyệt ưu đãi — SFood Admin',
  '/users': 'Người dùng — SFood Admin',
  '/places': 'Quán ăn — SFood Admin',
  '/reviews': 'Đánh giá — SFood Admin',
  '/community': 'Cộng đồng — SFood Admin',
  '/master-data': 'Danh mục & Trường — SFood Admin',
  '/notifications': 'Thông báo hệ thống — SFood Admin',
};

export const AdminLayout: React.FC = () => {
  const { user, logout } = useAuth();
  const { preset, isDark, toggleDark, openPicker } = useTheme();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [confirmLogout, setConfirmLogout] = useState(false);
  const [aiOpen, setAiOpen] = useState(false);
  const [health, setHealth] = useState<'up' | 'down' | 'checking'>('checking');
  const location = useLocation();
  const mainRef = useRef<HTMLElement | null>(null);
  const menuBtnRef = useRef<HTMLButtonElement | null>(null);
  const drawerCloseRef = useRef<HTMLButtonElement | null>(null);
  const isFirstMount = useRef(true);

  useEffect(() => {
    setSidebarOpen(false);
    document.title = ROUTE_TITLES[location.pathname] || 'Cổng Quản Trị — SFood';

    if (isFirstMount.current) {
      isFirstMount.current = false;
      return;
    }
    mainRef.current?.focus({ preventScroll: false });
  }, [location.pathname]);

  // Accessible mobile drawer: Escape to close, body scroll lock, focus management
  useEffect(() => {
    if (!sidebarOpen) return;
    const prevOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    const raf = window.requestAnimationFrame(() => drawerCloseRef.current?.focus());

    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        e.preventDefault();
        setSidebarOpen(false);
      }
    };
    document.addEventListener('keydown', onKeyDown);
    return () => {
      window.cancelAnimationFrame(raf);
      document.removeEventListener('keydown', onKeyDown);
      document.body.style.overflow = prevOverflow;
      menuBtnRef.current?.focus();
    };
  }, [sidebarOpen]);

  const checkHealth = () => {
    setHealth('checking');
    adminApi
      .checkHealth()
      .then((res) => setHealth(res?.status === 'UP' ? 'up' : 'down'))
      .catch(() => setHealth('down'));
  };

  useEffect(() => {
    checkHealth();
  }, []);

  const healthLabel =
    health === 'up'
      ? 'Máy chủ đang trực tuyến (Online)'
      : health === 'checking'
      ? 'Đang kiểm tra kết nối máy chủ'
      : 'Máy chủ đang ngoại tuyến (Offline)';

  const renderSidebarContent = (isDrawer: boolean) => (
    <div className="flex flex-col h-full bg-sf-surface border-r border-sf-outline-variant/80 sf-theme-transition">
      {/* Brand header matching mobile Home topbar */}
      <div className="h-16 px-5 flex items-center justify-between border-b border-sf-outline-variant/60">
        <div className="flex items-center gap-2.5">
          <StudentBrandLogo size="md" />
          <span className="px-2 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[10px] font-bold tracking-wide">
            ADMIN
          </span>
        </div>
        {isDrawer && (
          <button
            ref={drawerCloseRef}
            type="button"
            onClick={() => setSidebarOpen(false)}
            aria-label="Đóng menu điều hướng"
            className="lg:hidden p-2 rounded-full text-sf-on-surface-variant hover:bg-sf-surface-variant transition"
          >
            <X aria-hidden="true" className="w-5 h-5" />
          </button>
        )}
      </div>

      {/* Navigation */}
      <nav aria-label="Điều hướng quản trị" className="flex-1 overflow-y-auto px-3 py-4 space-y-5">
        {NAV_GROUPS.map((group) => (
          <div key={group.title}>
            <div className="px-3 mb-2 flex items-center gap-1.5">
              <span aria-hidden="true" className="w-[3px] h-3 rounded-full bg-sf-primary/70" />
              <span className="text-[11px] font-bold uppercase tracking-wider text-sf-on-surface-variant">
                {group.title}
              </span>
            </div>
            <div className="space-y-1">
              {group.items.map((item) => {
                const Icon = item.icon;
                return (
                  <NavLink
                    key={item.to}
                    to={item.to}
                    end={item.end}
                    className={({ isActive }) =>
                      `flex items-center gap-3 px-3.5 py-2.5 min-h-[40px] rounded-full text-[13px] transition sf-theme-transition ${
                        isActive
                          ? 'bg-sf-primary-container text-sf-on-primary-container font-bold'
                          : 'text-sf-on-surface-variant hover:bg-sf-surface-variant hover:text-sf-on-surface font-medium'
                      }`
                    }
                  >
                    {({ isActive }) => (
                      <>
                        <Icon
                          aria-hidden={true}
                          className={`w-[18px] h-[18px] shrink-0 ${
                            isActive ? 'text-sf-on-primary-container' : 'text-sf-on-surface-variant'
                          }`}
                        />
                        <span className="truncate">{item.label}</span>
                      </>
                    )}
                  </NavLink>
                );
              })}
            </div>
          </div>
        ))}

        <div className="pt-2 border-t border-sf-outline-variant/60">
          <Link
            to="/owner"
            className="flex items-center gap-3 px-3.5 py-2.5 min-h-[40px] rounded-full text-[13px] font-semibold text-sf-primary hover:bg-sf-soft transition"
          >
            <Store aria-hidden="true" className="w-[18px] h-[18px] shrink-0" />
            <span>Mở Cổng Chủ quán</span>
          </Link>
        </div>
      </nav>

      {/* Bottom profile card matching mobile Profile card */}
      <div className="p-3 border-t border-sf-outline-variant/60 space-y-2">
        <div className="flex items-center gap-2.5 px-3 py-2.5 rounded-2xl bg-sf-soft/80 border border-sf-card-border">
          <div
            aria-hidden="true"
            className="w-9 h-9 rounded-full bg-sf-primary text-sf-on-primary font-bold text-xs flex items-center justify-center shrink-0"
          >
            {(user?.fullName || user?.email || 'A').charAt(0).toUpperCase()}
          </div>
          <div className="min-w-0 flex-1">
            <p className="text-xs font-bold text-sf-on-surface truncate">
              {user?.fullName || 'Administrator'}
            </p>
            <p className="text-[11px] text-sf-on-surface-variant truncate">{user?.email}</p>
          </div>
        </div>
        <button
          type="button"
          onClick={() => setConfirmLogout(true)}
          className="w-full inline-flex items-center justify-center gap-2 px-3 py-2 min-h-[38px] rounded-xl text-xs font-semibold text-sf-on-surface-variant hover:text-sf-status-closed hover:bg-sf-status-closed-container/60 transition"
        >
          <LogOut aria-hidden="true" className="w-4 h-4" />
          Đăng xuất
        </button>
      </div>
    </div>
  );

  return (
    <div className="min-h-dvh flex bg-sf-bg sf-theme-transition">
      <a
        href="#main-content"
        className="sr-only focus:not-sr-only focus:fixed focus:top-3 focus:left-3 focus:z-toast focus:px-4 focus:py-2 focus:rounded-full focus:bg-sf-primary focus:text-sf-on-primary focus:text-xs focus:font-bold focus:shadow-lg"
      >
        Bỏ qua đến nội dung chính
      </a>

      {/* Desktop sidebar */}
      <aside className="hidden lg:block w-64 shrink-0 sticky top-0 h-dvh">
        {renderSidebarContent(false)}
      </aside>

      {/* Mobile drawer */}
      {sidebarOpen && (
        <div className="fixed inset-0 z-drawer lg:hidden flex">
          <div
            aria-hidden="true"
            className="fixed inset-0 bg-black/45 backdrop-blur-[2px]"
            onClick={() => setSidebarOpen(false)}
          />
          <aside
            role="dialog"
            aria-modal="true"
            aria-label="Menu điều hướng quản trị"
            className="relative w-64 max-w-[82vw] h-full z-10"
          >
            {renderSidebarContent(true)}
          </aside>
        </div>
      )}

      {/* Main area with StudentAmbientBackground */}
      <div className="flex-1 flex flex-col min-w-0 sf-ambient-bg sf-theme-transition">
        <header className="sticky top-0 z-sticky h-16 bg-sf-surface/85 backdrop-blur-md border-b border-sf-outline-variant/60 px-4 lg:px-8 flex items-center justify-between gap-3 sf-theme-transition">
          <div className="flex items-center gap-3 min-w-0">
            <button
              ref={menuBtnRef}
              type="button"
              onClick={() => setSidebarOpen(true)}
              aria-label="Mở menu điều hướng"
              aria-expanded={sidebarOpen}
              className="lg:hidden p-2 rounded-full text-sf-on-surface hover:bg-sf-surface-variant transition"
            >
              <Menu aria-hidden="true" className="w-5 h-5" />
            </button>
            <div className="lg:hidden">
              <StudentBrandLogo size="sm" />
            </div>
            <div className="hidden lg:flex items-center gap-2 text-xs text-sf-on-surface-variant">
              <span className="font-semibold text-sf-on-surface">Cổng Quản Trị SFood</span>
            </div>
          </div>

          <div className="flex items-center gap-2">
            {/* Panda AI Right Sidebar Toggle */}
            <button
              type="button"
              onClick={() => setAiOpen((prev) => !prev)}
              aria-pressed={aiOpen}
              aria-label={aiOpen ? 'Đóng Trợ lý Panda AI' : 'Mở Trợ lý Panda AI ở thanh bên phải'}
              className={`inline-flex items-center gap-1.5 px-3 py-2 min-h-[36px] rounded-full text-xs font-semibold transition sf-theme-transition ${
                aiOpen
                  ? 'bg-sf-primary text-sf-on-primary shadow-sm'
                  : 'bg-sf-soft border border-sf-card-border text-sf-primary hover:bg-sf-primary-container/70'
              }`}
              title={aiOpen ? 'Đóng Trợ lý Panda AI' : 'Mở Trợ lý Panda AI ở thanh bên phải'}
            >
              <Sparkles aria-hidden="true" className="w-3.5 h-3.5 shrink-0" />
              <span className="hidden sm:inline">Panda AI</span>
            </button>

            {/* Theme Color Picker Trigger */}
            <button
              type="button"
              onClick={openPicker}
              aria-label={`Đổi chủ đề màu sắc, hiện tại: ${preset.displayName}`}
              className="inline-flex items-center gap-2 px-3 py-2 min-h-[36px] rounded-full bg-sf-soft border border-sf-card-border text-xs font-semibold text-sf-on-surface hover:opacity-90 transition"
              title="Đổi chủ đề màu sắc (8 bảng màu đồng bộ bản mobile)"
            >
              <span
                aria-hidden="true"
                className="w-3.5 h-3.5 rounded-full shrink-0"
                style={{
                  background: `linear-gradient(135deg, ${preset.swatchStart}, ${preset.swatchEnd})`,
                }}
              />
              <Palette aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary hidden sm:block" />
              <span className="hidden sm:inline">{preset.displayName}</span>
            </button>

            {/* Dark / Light Mode Toggle */}
            <button
              type="button"
              onClick={toggleDark}
              aria-label={isDark ? 'Chuyển sang chế độ Sáng' : 'Chuyển sang chế độ Tối'}
              aria-pressed={isDark}
              title={isDark ? 'Chuyển sang chế độ Sáng' : 'Chuyển sang chế độ Tối'}
              className="p-2 min-w-[36px] min-h-[36px] inline-flex items-center justify-center rounded-full bg-sf-surface border border-sf-outline-variant text-sf-on-surface hover:bg-sf-surface-variant transition"
            >
              {isDark ? (
                <Sun aria-hidden="true" className="w-4 h-4 text-amber-400" />
              ) : (
                <Moon aria-hidden="true" className="w-4 h-4 text-sf-on-surface-variant" />
              )}
            </button>

            {/* Backend status pill (compact dot on mobile, pill on sm+) */}
            <button
              type="button"
              onClick={checkHealth}
              aria-label={`${healthLabel}. Nhấn để kiểm tra lại`}
              title="Bấm để kiểm tra lại kết nối Backend"
              className="inline-flex items-center justify-center gap-1.5 px-2.5 sm:px-3 py-2 min-w-[36px] min-h-[36px] rounded-full bg-sf-surface border border-sf-outline-variant hover:bg-sf-surface-variant text-xs font-semibold transition"
            >
              <span
                aria-hidden="true"
                className={`w-2 h-2 rounded-full ${
                  health === 'up'
                    ? 'bg-emerald-600 dark:bg-emerald-400'
                    : health === 'checking'
                    ? 'bg-amber-500 animate-pulse motion-reduce:animate-none'
                    : 'bg-red-600 dark:bg-red-400'
                }`}
              />
              <span className="hidden sm:inline text-sf-on-surface">
                {health === 'up' ? 'Online' : health === 'checking' ? 'Đang kết nối...' : 'Offline'}
              </span>
            </button>
          </div>
        </header>

        <main
          id="main-content"
          ref={mainRef}
          tabIndex={-1}
          className="flex-1 p-4 lg:p-7 max-w-[1400px] w-full mx-auto focus:outline-none"
        >
          <Outlet />
        </main>
      </div>

      {/* Right Sidebar Trợ lý Panda AI */}
      <AiRightSidebar open={aiOpen} onClose={() => setAiOpen(false)} portal="admin" />

      <ConfirmDialog
        open={confirmLogout}
        title="Đăng xuất khỏi Cổng Quản Trị?"
        message="Bạn sẽ cần đăng nhập lại để tiếp tục quản lý hệ thống SFood."
        confirmLabel="Đăng xuất"
        variant="danger"
        onConfirm={() => {
          setConfirmLogout(false);
          logout();
        }}
        onCancel={() => setConfirmLogout(false)}
      />
    </div>
  );
};
