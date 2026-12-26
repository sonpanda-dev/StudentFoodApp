import React from 'react';
import { AlertCircle, RefreshCw } from 'lucide-react';

/**
 * Tiêu đề phân mục có vạch dọc thương hiệu phía trước — đặc trưng của giao diện SFood Mobile.
 */
export const SectionTitle: React.FC<{
  title: string;
  subtitle?: string;
  action?: React.ReactNode;
}> = ({ title, subtitle, action }) => (
  <div className="flex flex-wrap items-center justify-between gap-3">
    <div className="flex items-start gap-2.5">
      <span className="w-[3.5px] h-5 rounded-full bg-sf-primary mt-0.5 shrink-0 sf-theme-transition" />
      <div>
        <h2 className="text-base font-bold text-sf-on-surface leading-snug">{title}</h2>
        {subtitle && <p className="text-xs text-sf-on-surface-variant mt-0.5">{subtitle}</p>}
      </div>
    </div>
    {action}
  </div>
);

/**
 * Tiêu đề trang quản trị đồng bộ mobile StudentTopBar / AdminDashboardScreen.
 */
export const PageHeader: React.FC<{
  title: string;
  subtitle?: string;
  onRefresh?: () => void;
  extra?: React.ReactNode;
}> = ({ title, subtitle, onRefresh, extra }) => (
  <div className="flex flex-wrap items-center justify-between gap-4">
    <div className="flex items-start gap-3">
      <span className="w-1 h-7 rounded-full bg-sf-primary mt-0.5 shrink-0 sf-theme-transition" />
      <div>
        <h1 className="text-xl sm:text-2xl font-bold text-sf-on-surface tracking-tight">{title}</h1>
        {subtitle && <p className="text-xs sm:text-sm text-sf-on-surface-variant mt-0.5">{subtitle}</p>}
      </div>
    </div>
    <div className="flex items-center gap-2">
      {extra}
      {onRefresh && (
        <button
          type="button"
          onClick={onRefresh}
          className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-surface border border-sf-outline-variant text-xs font-semibold text-sf-on-surface hover:bg-sf-surface-variant transition"
        >
          <RefreshCw className="w-3.5 h-3.5 text-sf-primary" />
          Làm mới
        </button>
      )}
    </div>
  </div>
);

/**
 * Card chuẩn AdminCard từ AdminComponents.kt (bo 16px, phẳng 0dp elevation, viền outlineVariant 1px).
 */
export const AdminCard: React.FC<{
  children: React.ReactNode;
  className?: string;
}> = ({ children, className = '' }) => (
  <div
    className={`rounded-2xl bg-sf-surface border border-sf-outline-variant/80 sf-theme-transition ${className}`}
  >
    {children}
  </div>
);

/**
 * Dải chip lọc dạng pill (CircleShape) đồng bộ AdminFilterChipsRow của bản mobile.
 */
export const AdminFilterChips: React.FC<{
  options: Array<{ value: string; label: string }>;
  selected: string;
  onSelect: (value: string) => void;
}> = ({ options, selected, onSelect }) => (
  <div className="flex flex-wrap items-center gap-2">
    {options.map((opt) => {
      const active = opt.value === selected;
      return (
        <button
          key={opt.value}
          type="button"
          onClick={() => onSelect(opt.value)}
          className={`px-4 py-1.5 rounded-full text-xs transition border sf-theme-transition ${
            active
              ? 'bg-sf-primary-container text-sf-on-primary-container border-sf-primary font-bold'
              : 'bg-sf-surface text-sf-on-surface-variant border-sf-outline-variant hover:bg-sf-surface-variant font-medium'
          }`}
        >
          {opt.label}
        </button>
      );
    })}
  </div>
);

/**
 * Switch compact 40x22px đồng bộ StudentSwitch trong Component.kt.
 */
export const StudentSwitch: React.FC<{
  checked: boolean;
  onChange: () => void;
  disabled?: boolean;
}> = ({ checked, onChange, disabled }) => (
  <button
    type="button"
    role="switch"
    aria-checked={checked}
    disabled={disabled}
    onClick={onChange}
    className={`relative inline-flex h-[22px] w-[40px] shrink-0 items-center rounded-full p-[2px] transition-colors duration-150 disabled:opacity-50 ${
      checked ? 'bg-sf-primary' : 'bg-sf-outline-variant'
    }`}
  >
    <span
      className={`inline-block h-[18px] w-[18px] rounded-full bg-white transition-transform duration-150 ${
        checked ? 'translate-x-[18px]' : 'translate-x-0'
      }`}
    />
  </button>
);

/**
 * Badge trạng thái đồng bộ AdminStatusPill (AdminComponents.kt) & semantic colors (Color.kt).
 */
export const StatusBadge: React.FC<{ value?: string | boolean | null }> = ({ value }) => {
  const normalized =
    typeof value === 'boolean'
      ? value
        ? 'ACTIVE'
        : 'INACTIVE'
      : String(value || 'UNKNOWN').toUpperCase();

  let label = normalized;
  let style: React.CSSProperties = {
    backgroundColor: 'var(--sf-surface-variant)',
    color: 'var(--sf-on-surface-variant)',
  };

  if (normalized === 'PENDING') {
    label = 'Đang chờ';
    style = {
      backgroundColor: 'var(--sf-status-closing-container)',
      color: 'var(--sf-status-closing)',
    };
  } else if (normalized === 'REVIEWING') {
    label = 'Đang xem xét';
    style = {
      backgroundColor: 'var(--sf-secondary-container)',
      color: 'var(--sf-on-surface)',
    };
  } else if (
    normalized === 'APPROVED' ||
    normalized === 'RESOLVED' ||
    normalized === 'ACTIVE' ||
    normalized === 'VISIBLE' ||
    normalized === 'PUBLISHED'
  ) {
    label =
      normalized === 'RESOLVED'
        ? 'Đã xử lý'
        : normalized === 'ACTIVE' || normalized === 'VISIBLE'
        ? 'Hiển thị'
        : normalized === 'PUBLISHED'
        ? 'Đã đăng'
        : 'Đã duyệt';
    style = {
      backgroundColor: 'var(--sf-status-open-container)',
      color: 'var(--sf-status-open)',
    };
  } else if (normalized === 'REJECTED' || normalized === 'BANNED') {
    label = normalized === 'BANNED' ? 'Đã khóa' : 'Từ chối';
    style = {
      backgroundColor: 'var(--sf-status-closed-container)',
      color: 'var(--sf-status-closed)',
    };
  } else if (normalized === 'HIDDEN' || normalized === 'INACTIVE') {
    label = normalized === 'HIDDEN' ? 'Đã ẩn' : 'Tạm tắt';
    style = {
      backgroundColor: 'var(--sf-surface-variant)',
      color: 'var(--sf-on-surface-variant)',
    };
  } else if (normalized === 'ADMIN') {
    label = 'Quản trị viên';
    style = {
      backgroundColor: 'var(--sf-primary-container)',
      color: 'var(--sf-on-primary-container)',
    };
  } else if (normalized === 'OWNER') {
    label = 'Chủ quán';
    style = {
      backgroundColor: 'var(--sf-status-closing-container)',
      color: 'var(--sf-status-closing)',
    };
  } else if (normalized === 'STUDENT') {
    label = 'Sinh viên';
    style = {
      backgroundColor: 'var(--sf-soft-container)',
      color: 'var(--sf-primary)',
    };
  }

  return (
    <span
      style={style}
      className="inline-flex items-center rounded-full px-2.5 py-1 text-[11px] font-semibold whitespace-nowrap sf-theme-transition"
    >
      {label}
    </span>
  );
};

export const AdminErrorBanner: React.FC<{ message: string; onRetry?: () => void }> = ({
  message,
  onRetry,
}) => (
  <div
    className="flex items-center justify-between gap-3 rounded-2xl px-4 py-3 text-xs font-medium"
    style={{
      backgroundColor: 'var(--sf-status-closed-container)',
      color: 'var(--sf-status-closed)',
    }}
  >
    <div className="flex items-center gap-2.5 min-w-0">
      <AlertCircle className="w-4 h-4 shrink-0" />
      <span className="break-words">{message}</span>
    </div>
    {onRetry && (
      <button
        type="button"
        onClick={onRetry}
        className="px-3 py-1 rounded-full bg-white/80 dark:bg-black/25 text-xs font-bold shrink-0 hover:opacity-90"
      >
        Thử lại
      </button>
    )}
  </div>
);

export const Pagination: React.FC<{
  page: number;
  totalPages: number;
  totalElements: number;
  onPageChange: (nextPage: number) => void;
}> = ({ page, totalPages, totalElements, onPageChange }) => {
  if (totalPages <= 1) {
    return (
      <div className="px-4 py-3 text-xs text-sf-on-surface-variant border-t border-sf-outline-variant/60">
        Tổng cộng <span className="font-bold text-sf-on-surface">{totalElements}</span> bản ghi
      </div>
    );
  }

  return (
    <div className="flex flex-wrap items-center justify-between gap-3 px-4 py-3 border-t border-sf-outline-variant/60 bg-sf-surface-variant/35 text-sm">
      <span className="text-xs text-sf-on-surface-variant">
        Trang <span className="font-bold text-sf-on-surface">{page + 1}</span> / {totalPages} ·{' '}
        <span className="font-bold text-sf-on-surface">{totalElements}</span> bản ghi
      </span>
      <div className="flex items-center gap-2">
        <button
          disabled={page <= 0}
          onClick={() => onPageChange(page - 1)}
          className="px-3.5 py-1.5 text-xs font-semibold rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface hover:bg-sf-surface-variant disabled:opacity-40 disabled:cursor-not-allowed transition"
        >
          Trước
        </button>
        <button
          disabled={page >= totalPages - 1}
          onClick={() => onPageChange(page + 1)}
          className="px-3.5 py-1.5 text-xs font-semibold rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface hover:bg-sf-surface-variant disabled:opacity-40 disabled:cursor-not-allowed transition"
        >
          Sau
        </button>
      </div>
    </div>
  );
};

export const EmptyState: React.FC<{ title: string; subtitle?: string }> = ({ title, subtitle }) => (
  <div className="flex flex-col items-center justify-center py-14 px-4 text-center">
    <div className="w-14 h-14 rounded-full bg-sf-soft border border-sf-card-border flex items-center justify-center mb-3">
      <span className="font-logo font-extrabold text-xl text-sf-primary">S</span>
    </div>
    <p className="text-sm font-bold text-sf-on-surface">{title}</p>
    {subtitle && <p className="text-xs text-sf-on-surface-variant mt-1 max-w-sm">{subtitle}</p>}
  </div>
);

export const LoadingSpinner: React.FC<{ label?: string }> = ({ label = 'Đang tải dữ liệu...' }) => (
  <div className="flex flex-col items-center justify-center py-16 gap-3 text-sf-on-surface-variant">
    <div
      className="w-8 h-8 rounded-full animate-spin"
      style={{
        border: '3px solid var(--sf-primary-container)',
        borderTopColor: 'var(--sf-primary)',
      }}
    />
    <span className="text-xs font-medium">{label}</span>
  </div>
);

export function formatDateTime(value?: unknown): string {
  if (!value) return '—';
  const d = new Date(String(value));
  if (Number.isNaN(d.getTime())) return String(value);
  return d.toLocaleString('vi-VN', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}
