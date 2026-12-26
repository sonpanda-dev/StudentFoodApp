import React, { useEffect, useState } from 'react';
import { NavLink, Outlet, useLocation } from 'react-router-dom';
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
  Star,
  Store,
  Sun,
  Users,
  X,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { adminApi } from '../api/adminApi';
import {
  DEFAULT_LOCAL_URL,
  DEFAULT_RENDER_URL,
  getApiBaseUrl,
  setApiBaseUrl,
} from '../api/client';
import { StudentBrandLogo } from './BrandLogo';

const NAV_GROUPS: Array<{
  title: string;
  items: Array<{
    to: string;
    label: string;
    icon: React.ComponentType<{ className?: string }>;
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

export const AdminLayout: React.FC = () => {
  const { user, logout } = useAuth();
  const { preset, isDark, toggleDark, openPicker } = useTheme();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [health, setHealth] = useState<'up' | 'down' | 'checking'>('checking');
  const [apiUrl, setApiUrl] = useState(getApiBaseUrl());
  const location = useLocation();

  useEffect(() => {
    setSidebarOpen(false);
  }, [location.pathname]);

  const checkHealth = () => {
    setHealth('checking');
    adminApi
      .checkHealth()
      .then((res) => setHealth(res?.status === 'UP' ? 'up' : 'down'))
      .catch(() => setHealth('down'));
  };

  useEffect(() => {
    checkHealth();
  }, [apiUrl]);

  const toggleBackendTarget = () => {
    const next = apiUrl === DEFAULT_RENDER_URL ? DEFAULT_LOCAL_URL : DEFAULT_RENDER_URL;
    setApiBaseUrl(next);
    setApiUrl(next);
    window.location.reload();
  };

  const SidebarContent = (
    <div className="flex flex-col h-full bg-sf-surface border-r border-sf-outline-variant/80 sf-theme-transition">
      {/* Brand header matching mobile Home topbar */}
      <div className="h-16 px-5 flex items-center justify-between border-b border-sf-outline-variant/60">
        <div className="flex items-center gap-2.5">
          <StudentBrandLogo size="md" />
          <span className="px-2 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[10px] font-bold tracking-wide">
            ADMIN
          </span>
        </div>
        <button
          onClick={() => setSidebarOpen(false)}
          className="lg:hidden p-1.5 rounded-full text-sf-on-surface-variant hover:bg-sf-surface-variant"
        >
          <X className="w-5 h-5" />
        </button>
      </div>

      {/* Navigation */}
      <nav className="flex-1 overflow-y-auto px-3 py-4 space-y-5">
        {NAV_GROUPS.map((group) => (
          <div key={group.title}>
            <div className="px-3 mb-2 flex items-center gap-1.5">
              <span className="w-[3px] h-3 rounded-full bg-sf-primary/70" />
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
                      `flex items-center gap-3 px-3.5 py-2.5 rounded-full text-[13px] transition sf-theme-transition ${
                        isActive
                          ? 'bg-sf-primary-container text-sf-on-primary-container font-bold'
                          : 'text-sf-on-surface-variant hover:bg-sf-surface-variant hover:text-sf-on-surface font-medium'
                      }`
                    }
                  >
                    {({ isActive }) => (
                      <>
                        <Icon
                          className={`w-[18px] h-[18px] shrink-0 ${
                            isActive ? 'text-sf-primary' : 'text-sf-on-surface-variant'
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
      </nav>

      {/* Bottom profile card matching mobile Profile card */}
      <div className="p-3 border-t border-sf-outline-variant/60">
        <div className="flex items-center gap-2.5 px-3 py-2.5 rounded-2xl bg-sf-soft/80 border border-sf-card-border">
          <div className="w-9 h-9 rounded-full bg-sf-primary text-sf-on-primary font-bold text-xs flex items-center justify-center shrink-0">
            {(user?.fullName || user?.email || 'A').charAt(0).toUpperCase()}
          </div>
          <div className="min-w-0 flex-1">
            <p className="text-xs font-bold text-sf-on-surface truncate">
              {user?.fullName || 'Administrator'}
            </p>
            <p className="text-[11px] text-sf-on-surface-variant truncate">{user?.email}</p>
          </div>
          <button
            onClick={logout}
            title="Đăng xuất"
            className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-rose-600 hover:bg-sf-surface transition"
          >
            <LogOut className="w-4 h-4" />
          </button>
        </div>
      </div>
    </div>
  );

  return (
    <div className="min-h-screen flex bg-sf-bg sf-theme-transition">
      {/* Desktop sidebar */}
      <aside className="hidden lg:block w-64 shrink-0 sticky top-0 h-screen">{SidebarContent}</aside>

      {/* Mobile drawer */}
      {sidebarOpen && (
        <div className="fixed inset-0 z-50 lg:hidden flex">
          <div
            className="fixed inset-0 bg-black/45 backdrop-blur-[2px]"
            onClick={() => setSidebarOpen(false)}
          />
          <aside className="relative w-64 max-w-[82vw] h-full z-10">{SidebarContent}</aside>
        </div>
      )}

      {/* Main area with StudentAmbientBackground */}
      <div className="flex-1 flex flex-col min-w-0 sf-ambient-bg sf-theme-transition">
        <header className="sticky top-0 z-30 h-16 bg-sf-surface/85 backdrop-blur-md border-b border-sf-outline-variant/60 px-4 lg:px-8 flex items-center justify-between gap-3 sf-theme-transition">
          <div className="flex items-center gap-3 min-w-0">
            <button
              onClick={() => setSidebarOpen(true)}
              className="lg:hidden p-2 rounded-full text-sf-on-surface hover:bg-sf-surface-variant"
            >
              <Menu className="w-5 h-5" />
            </button>
            <div className="lg:hidden">
              <StudentBrandLogo size="sm" />
            </div>
            <div className="hidden md:flex items-center gap-2 text-xs text-sf-on-surface-variant min-w-0">
              <span className="font-semibold text-sf-on-surface">Server:</span>
              <button
                type="button"
                onClick={toggleBackendTarget}
                title="Bấm để chuyển đổi giữa Render Cloud và Local (:8888)"
                className="px-2.5 py-1 rounded-full bg-sf-surface-variant hover:bg-sf-primary-container hover:text-sf-on-primary-container text-sf-on-surface-variant text-[11px] font-medium truncate max-w-[260px] transition"
              >
                {apiUrl === DEFAULT_RENDER_URL
                  ? import.meta.env.DEV
                    ? 'Render Cloud (Proxy)'
                    : 'Render Cloud'
                  : apiUrl}
              </button>
            </div>
          </div>

          <div className="flex items-center gap-2">
            {/* Theme Color Picker Trigger (matching mobile ThemeColorPickerSheet) */}
            <button
              type="button"
              onClick={openPicker}
              className="inline-flex items-center gap-2 px-3 py-1.5 rounded-full bg-sf-soft border border-sf-card-border text-xs font-semibold text-sf-on-surface hover:opacity-90 transition"
              title="Đổi chủ đề màu sắc (8 bảng màu đồng bộ bản mobile)"
            >
              <span
                className="w-3.5 h-3.5 rounded-full shrink-0"
                style={{
                  background: `linear-gradient(135deg, ${preset.swatchStart}, ${preset.swatchEnd})`,
                }}
              />
              <Palette className="w-3.5 h-3.5 text-sf-primary hidden sm:block" />
              <span className="hidden sm:inline">{preset.displayName}</span>
            </button>

            {/* Dark / Light Mode Toggle */}
            <button
              type="button"
              onClick={toggleDark}
              title={isDark ? 'Chuyển sang chế độ Sáng' : 'Chuyển sang chế độ Tối'}
              className="p-2 rounded-full bg-sf-surface border border-sf-outline-variant text-sf-on-surface hover:bg-sf-surface-variant transition"
            >
              {isDark ? (
                <Sun className="w-4 h-4 text-amber-400" />
              ) : (
                <Moon className="w-4 h-4 text-sf-on-surface-variant" />
              )}
            </button>

            {/* Backend status pill */}
            <button
              type="button"
              onClick={checkHealth}
              title="Bấm để kiểm tra lại kết nối Backend"
              className="hidden sm:flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-surface border border-sf-outline-variant hover:bg-sf-surface-variant text-xs font-semibold transition"
            >
              <span
                className={`w-2 h-2 rounded-full ${
                  health === 'up'
                    ? 'bg-emerald-500'
                    : health === 'checking'
                    ? 'bg-amber-400 animate-pulse'
                    : 'bg-rose-500'
                }`}
              />
              <span className="text-sf-on-surface">
                {health === 'up' ? 'Online' : health === 'checking' ? 'Đang kết nối...' : 'Offline'}
              </span>
            </button>
          </div>
        </header>

        <main className="flex-1 p-4 lg:p-7 max-w-[1400px] w-full mx-auto">
          <Outlet />
        </main>
      </div>
    </div>
  );
};
