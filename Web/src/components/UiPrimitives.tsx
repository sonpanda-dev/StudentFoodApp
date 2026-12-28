import React, {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useId,
  useRef,
  useState,
} from 'react';
import { createPortal } from 'react-dom';
import { AlertCircle, CheckCircle2, Info, RefreshCw, X } from 'lucide-react';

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
      <span
        aria-hidden="true"
        className="w-[3.5px] h-5 rounded-full bg-sf-primary mt-0.5 shrink-0 sf-theme-transition"
      />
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
      <span
        aria-hidden="true"
        className="w-1 h-7 rounded-full bg-sf-primary mt-0.5 shrink-0 sf-theme-transition"
      />
      <div>
        <h1 className="text-xl sm:text-2xl font-bold text-sf-on-surface tracking-tight">{title}</h1>
        {subtitle && (
          <p className="text-xs sm:text-sm text-sf-on-surface-variant mt-0.5">{subtitle}</p>
        )}
      </div>
    </div>
    <div className="flex items-center gap-2">
      {extra}
      {onRefresh && (
        <button
          type="button"
          onClick={onRefresh}
          className="inline-flex items-center gap-1.5 px-3.5 py-2 min-h-[36px] rounded-full bg-sf-surface border border-sf-outline-variant text-xs font-semibold text-sf-on-surface hover:bg-sf-surface-variant focus-visible:ring-2 focus-visible:ring-sf-primary focus-visible:ring-offset-2 transition"
        >
          <RefreshCw aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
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
  ariaLabel?: string;
}> = ({ options, selected, onSelect, ariaLabel = 'Bộ lọc trạng thái' }) => (
  <div role="group" aria-label={ariaLabel} className="flex flex-wrap items-center gap-2">
    {options.map((opt) => {
      const active = opt.value === selected;
      return (
        <button
          key={opt.value}
          type="button"
          aria-pressed={active}
          onClick={() => onSelect(opt.value)}
          className={`px-4 py-2 min-h-[36px] rounded-full text-xs transition border sf-theme-transition focus-visible:ring-2 focus-visible:ring-sf-primary focus-visible:ring-offset-2 ${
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
 * Switch compact 40x22px đồng bộ StudentSwitch trong Component.kt,
 * mở rộng vùng chạm ẩn (before:-inset-2) để đạt chuẩn WCAG target size mà không làm vỡ bố cục bảng.
 */
export const StudentSwitch: React.FC<{
  checked: boolean;
  onChange: () => void;
  disabled?: boolean;
  ariaLabel?: string;
}> = ({ checked, onChange, disabled, ariaLabel = 'Bật hoặc tắt trạng thái' }) => (
  <button
    type="button"
    role="switch"
    aria-checked={checked}
    aria-label={ariaLabel}
    disabled={disabled}
    onClick={onChange}
    className={`relative inline-flex h-[24px] w-[42px] shrink-0 items-center rounded-full p-[2px] transition-colors duration-150 disabled:opacity-50 disabled:cursor-not-allowed before:content-[''] before:absolute before:-inset-2 focus-visible:ring-2 focus-visible:ring-sf-primary focus-visible:ring-offset-2 ${
      checked ? 'bg-sf-primary' : 'bg-sf-outline-variant'
    }`}
  >
    <span
      aria-hidden="true"
      className={`inline-block h-[20px] w-[20px] rounded-full bg-white shadow-sm transition-transform duration-150 ${
        checked ? 'translate-x-[18px]' : 'translate-x-0'
      }`}
    />
  </button>
);

/**
 * Badge trạng thái đồng bộ AdminStatusPill (AdminComponents.kt) & semantic colors (WCAG AA >= 4.5:1).
 * Bổ sung chấm chỉ báo trạng thái kèm nhãn chữ để không dựa hoàn toàn vào màu sắc.
 */
export const StatusBadge: React.FC<{ value?: string | boolean | null }> = ({ value }) => {
  const normalized =
    typeof value === 'boolean'
      ? value
        ? 'ACTIVE'
        : 'INACTIVE'
      : String(value || 'UNKNOWN').toUpperCase();

  let label = normalized;
  let showDot = true;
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
    showDot = false;
    style = {
      backgroundColor: 'var(--sf-primary-container)',
      color: 'var(--sf-on-primary-container)',
    };
  } else if (normalized === 'OWNER') {
    label = 'Chủ quán';
    showDot = false;
    style = {
      backgroundColor: 'var(--sf-status-closing-container)',
      color: 'var(--sf-status-closing)',
    };
  } else if (normalized === 'STUDENT') {
    label = 'Sinh viên';
    showDot = false;
    style = {
      backgroundColor: 'var(--sf-soft-container)',
      color: 'var(--sf-on-primary-container)',
    };
  }

  return (
    <span
      style={style}
      className="inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-[11px] font-semibold whitespace-nowrap sf-theme-transition"
    >
      {showDot && (
        <span
          aria-hidden="true"
          className="w-1.5 h-1.5 rounded-full shrink-0"
          style={{ backgroundColor: 'currentColor' }}
        />
      )}
      {label}
    </span>
  );
};

export const AdminErrorBanner: React.FC<{ message: string; onRetry?: () => void }> = ({
  message,
  onRetry,
}) => (
  <div
    role="alert"
    aria-live="assertive"
    className="flex items-center justify-between gap-3 rounded-2xl px-4 py-3 text-xs font-semibold border"
    style={{
      backgroundColor: 'var(--sf-status-closed-container)',
      color: 'var(--sf-status-closed)',
      borderColor: 'color-mix(in srgb, var(--sf-status-closed) 25%, transparent)',
    }}
  >
    <div className="flex items-center gap-2.5 min-w-0">
      <AlertCircle aria-hidden="true" className="w-4 h-4 shrink-0" />
      <span className="break-words">{message}</span>
    </div>
    {onRetry && (
      <button
        type="button"
        onClick={onRetry}
        className="px-3 py-1.5 min-h-[30px] rounded-full bg-white/90 dark:bg-black/35 text-xs font-bold shrink-0 hover:opacity-90 focus-visible:ring-2 focus-visible:ring-sf-primary"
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
      <div className="px-4 py-3 text-xs text-sf-on-surface-variant border-t border-sf-outline-variant/60 tabular-nums">
        Tổng cộng <span className="font-bold text-sf-on-surface">{totalElements}</span> bản ghi
      </div>
    );
  }

  return (
    <nav
      aria-label="Phân trang"
      className="flex flex-wrap items-center justify-between gap-3 px-4 py-3 border-t border-sf-outline-variant/60 bg-sf-surface-variant/35 text-sm"
    >
      <span className="text-xs text-sf-on-surface-variant tabular-nums">
        Trang <span className="font-bold text-sf-on-surface">{page + 1}</span> / {totalPages} ·{' '}
        <span className="font-bold text-sf-on-surface">{totalElements}</span> bản ghi
      </span>
      <div className="flex items-center gap-2">
        <button
          type="button"
          aria-label="Trang trước"
          disabled={page <= 0}
          onClick={() => onPageChange(page - 1)}
          className="px-3.5 py-2 min-h-[34px] text-xs font-semibold rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface hover:bg-sf-surface-variant disabled:opacity-40 disabled:cursor-not-allowed transition"
        >
          Trước
        </button>
        <button
          type="button"
          aria-label="Trang sau"
          disabled={page >= totalPages - 1}
          onClick={() => onPageChange(page + 1)}
          className="px-3.5 py-2 min-h-[34px] text-xs font-semibold rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface hover:bg-sf-surface-variant disabled:opacity-40 disabled:cursor-not-allowed transition"
        >
          Sau
        </button>
      </div>
    </nav>
  );
};

export const EmptyState: React.FC<{
  title: string;
  subtitle?: string;
  action?: React.ReactNode;
}> = ({ title, subtitle, action }) => (
  <div className="flex flex-col items-center justify-center py-14 px-4 text-center">
    <div
      aria-hidden="true"
      className="w-14 h-14 rounded-full bg-sf-soft border border-sf-card-border flex items-center justify-center mb-3"
    >
      <span className="font-logo font-extrabold text-xl text-sf-primary">S</span>
    </div>
    <p className="text-sm font-bold text-sf-on-surface">{title}</p>
    {subtitle && <p className="text-xs text-sf-on-surface-variant mt-1 max-w-sm">{subtitle}</p>}
    {action && <div className="mt-4">{action}</div>}
  </div>
);

export const LoadingSpinner: React.FC<{ label?: string }> = ({ label = 'Đang tải dữ liệu...' }) => (
  <div
    role="status"
    aria-live="polite"
    className="flex flex-col items-center justify-center py-16 gap-3 text-sf-on-surface-variant"
  >
    <div
      aria-hidden="true"
      className="w-8 h-8 rounded-full animate-spin"
      style={{
        border: '3px solid var(--sf-primary-container)',
        borderTopColor: 'var(--sf-primary)',
      }}
    />
    <span className="text-xs font-medium">{label}</span>
  </div>
);

/* ============================================================================
 * AccessibleModal — Chuẩn WAI-ARIA APG Dialog:
 * role="dialog", aria-modal="true", aria-labelledby, Esc to close,
 * khóa scroll nền, focus trap (Tab/Shift+Tab), và trả focus về nút mở khi đóng.
 * ============================================================================ */

const FOCUSABLE_SELECTOR = [
  'a[href]',
  'button:not([disabled])',
  'input:not([disabled]):not([type="hidden"])',
  'select:not([disabled])',
  'textarea:not([disabled])',
  '[tabindex]:not([tabindex="-1"])',
].join(', ');

export const AccessibleModal: React.FC<{
  open: boolean;
  onClose: () => void;
  title?: string;
  ariaLabel?: string;
  labelledById?: string;
  disableBackdropClose?: boolean;
  maxWidthClass?: string;
  panelClassName?: string;
  children: React.ReactNode;
}> = ({
  open,
  onClose,
  title,
  ariaLabel,
  labelledById,
  disableBackdropClose = false,
  maxWidthClass = 'max-w-lg',
  panelClassName = '',
  children,
}) => {
  const panelRef = useRef<HTMLDivElement | null>(null);
  const autoTitleId = useId();
  const effectiveLabelId = labelledById || (title ? autoTitleId : undefined);
  const onCloseRef = useRef(onClose);
  const disableCloseRef = useRef(disableBackdropClose);

  useEffect(() => {
    onCloseRef.current = onClose;
    disableCloseRef.current = disableBackdropClose;
  }, [onClose, disableBackdropClose]);

  useEffect(() => {
    if (!open) return;

    const previouslyFocused = document.activeElement as HTMLElement | null;
    const originalOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';

    // Focus first focusable element inside modal or panel itself
    const focusTimer = window.requestAnimationFrame(() => {
      const panel = panelRef.current;
      if (!panel) return;
      const focusables = panel.querySelectorAll<HTMLElement>(FOCUSABLE_SELECTOR);
      if (focusables.length > 0) {
        focusables[0].focus();
      } else {
        panel.focus();
      }
    });

    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        if (!disableCloseRef.current) {
          e.preventDefault();
          onCloseRef.current();
        }
        return;
      }

      if (e.key === 'Tab') {
        const panel = panelRef.current;
        if (!panel) return;
        const focusables = Array.from(panel.querySelectorAll<HTMLElement>(FOCUSABLE_SELECTOR));
        if (focusables.length === 0) {
          e.preventDefault();
          panel.focus();
          return;
        }
        const first = focusables[0];
        const last = focusables[focusables.length - 1];
        if (e.shiftKey) {
          if (document.activeElement === first || !panel.contains(document.activeElement)) {
            e.preventDefault();
            last.focus();
          }
        } else if (document.activeElement === last || !panel.contains(document.activeElement)) {
          e.preventDefault();
          first.focus();
        }
      }
    };

    document.addEventListener('keydown', handleKeyDown);
    return () => {
      window.cancelAnimationFrame(focusTimer);
      document.removeEventListener('keydown', handleKeyDown);
      document.body.style.overflow = originalOverflow;
      if (previouslyFocused && typeof previouslyFocused.focus === 'function') {
        previouslyFocused.focus();
      }
    };
  }, [open]);

  if (!open) return null;

  const modalContent = (
    <div
      className="fixed inset-0 z-modal flex items-center justify-center p-4 bg-black/50 backdrop-blur-[2px]"
      onClick={() => {
        if (!disableBackdropClose) onClose();
      }}
    >
      <div
        ref={panelRef}
        role="dialog"
        aria-modal="true"
        aria-labelledby={effectiveLabelId}
        aria-label={!effectiveLabelId ? ariaLabel || 'Hộp thoại' : undefined}
        tabIndex={-1}
        onClick={(e) => e.stopPropagation()}
        className={`w-full ${maxWidthClass} max-h-[90dvh] overflow-y-auto rounded-[26px] bg-sf-surface border border-sf-outline-variant shadow-2xl sf-theme-transition focus:outline-none ${panelClassName}`}
      >
        {title ? (
          <div className="p-6 space-y-4">
            <div className="flex items-center justify-between gap-3">
              <h2 id={effectiveLabelId} className="text-base font-bold text-sf-on-surface">
                {title}
              </h2>
              <button
                type="button"
                disabled={disableBackdropClose}
                onClick={onClose}
                aria-label="Đóng hộp thoại"
                className="p-2 rounded-full text-sf-on-surface-variant hover:bg-sf-surface-variant disabled:opacity-40 transition"
              >
                <X aria-hidden="true" className="w-4 h-4" />
              </button>
            </div>
            {children}
          </div>
        ) : (
          children
        )}
      </div>
    </div>
  );

  return typeof document !== 'undefined' ? createPortal(modalContent, document.body) : modalContent;
};

/* ============================================================================
 * ConfirmDialog & PromptDialog — Thay thế window.confirm() / window.prompt()
 * ============================================================================ */

export const ConfirmDialog: React.FC<{
  open: boolean;
  title: string;
  message: string;
  confirmLabel?: string;
  cancelLabel?: string;
  variant?: 'primary' | 'danger';
  loading?: boolean;
  onConfirm: () => void;
  onCancel: () => void;
}> = ({
  open,
  title,
  message,
  confirmLabel = 'Xác nhận',
  cancelLabel = 'Hủy',
  variant = 'primary',
  loading = false,
  onConfirm,
  onCancel,
}) => (
  <AccessibleModal
    open={open}
    onClose={onCancel}
    title={title}
    disableBackdropClose={loading}
    maxWidthClass="max-w-md"
  >
    <p className="text-sm text-sf-on-surface-variant leading-relaxed">{message}</p>
    <div className="flex items-center justify-end gap-2 pt-2">
      <button
        type="button"
        disabled={loading}
        onClick={onCancel}
        className="px-4 py-2 min-h-[38px] rounded-full bg-sf-surface-variant text-sf-on-surface text-xs font-semibold hover:opacity-90 disabled:opacity-50 transition"
      >
        {cancelLabel}
      </button>
      <button
        type="button"
        disabled={loading}
        onClick={onConfirm}
        className={`px-5 py-2 min-h-[38px] rounded-full text-xs font-bold disabled:opacity-50 transition ${
          variant === 'danger'
            ? 'bg-red-700 hover:bg-red-800 text-white'
            : 'bg-sf-primary text-sf-on-primary hover:opacity-90'
        }`}
      >
        {loading ? 'Đang xử lý...' : confirmLabel}
      </button>
    </div>
  </AccessibleModal>
);

export const PromptDialog: React.FC<{
  open: boolean;
  title: string;
  message?: string;
  label: string;
  placeholder?: string;
  initialValue?: string;
  confirmLabel?: string;
  cancelLabel?: string;
  required?: boolean;
  variant?: 'primary' | 'danger';
  loading?: boolean;
  onConfirm: (value: string) => void;
  onCancel: () => void;
}> = ({
  open,
  title,
  message,
  label,
  placeholder,
  initialValue = '',
  confirmLabel = 'Xác nhận',
  cancelLabel = 'Hủy',
  required = false,
  variant = 'primary',
  loading = false,
  onConfirm,
  onCancel,
}) => {
  const [value, setValue] = useState(initialValue);
  const [fieldError, setFieldError] = useState('');
  const inputId = useId();
  const errorId = useId();

  useEffect(() => {
    if (open) {
      setValue(initialValue);
      setFieldError('');
    }
  }, [open, initialValue]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const trimmed = value.trim();
    if (required && !trimmed) {
      setFieldError('Vui lòng nhập thông tin này.');
      return;
    }
    onConfirm(trimmed);
  };

  return (
    <AccessibleModal
      open={open}
      onClose={onCancel}
      title={title}
      disableBackdropClose={loading}
      maxWidthClass="max-w-md"
    >
      <form onSubmit={handleSubmit} className="space-y-4">
        {message && <p className="text-xs text-sf-on-surface-variant leading-relaxed">{message}</p>}
        <div>
          <label
            htmlFor={inputId}
            className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5"
          >
            {label}
            {required && <span aria-hidden="true"> *</span>}
          </label>
          <textarea
            id={inputId}
            rows={3}
            value={value}
            onChange={(e) => {
              setValue(e.target.value);
              if (fieldError) setFieldError('');
            }}
            placeholder={placeholder}
            aria-invalid={Boolean(fieldError)}
            aria-describedby={fieldError ? errorId : undefined}
            className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary"
          />
          {fieldError && (
            <p
              id={errorId}
              role="alert"
              className="mt-1.5 text-xs font-medium"
              style={{ color: 'var(--sf-status-closed)' }}
            >
              {fieldError}
            </p>
          )}
        </div>
        <div className="flex items-center justify-end gap-2">
          <button
            type="button"
            disabled={loading}
            onClick={onCancel}
            className="px-4 py-2 min-h-[38px] rounded-full bg-sf-surface-variant text-sf-on-surface text-xs font-semibold hover:opacity-90 disabled:opacity-50 transition"
          >
            {cancelLabel}
          </button>
          <button
            type="submit"
            disabled={loading}
            className={`px-5 py-2 min-h-[38px] rounded-full text-xs font-bold disabled:opacity-50 transition ${
              variant === 'danger'
                ? 'bg-red-700 hover:bg-red-800 text-white'
                : 'bg-sf-primary text-sf-on-primary hover:opacity-90'
            }`}
          >
            {loading ? 'Đang xử lý...' : confirmLabel}
          </button>
        </div>
      </form>
    </AccessibleModal>
  );
};

/* ============================================================================
 * ToastProvider & useToast — Thay thế alert() bằng thông báo aria-live="polite"
 * ============================================================================ */

export type ToastVariant = 'success' | 'error' | 'info';

interface ToastItem {
  id: number;
  message: string;
  variant: ToastVariant;
}

interface ToastContextValue {
  showToast: (message: string, variant?: ToastVariant) => void;
  showSuccess: (message: string) => void;
  showError: (message: string) => void;
}

const ToastContext = createContext<ToastContextValue | null>(null);

export const ToastProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [toasts, setToasts] = useState<ToastItem[]>([]);
  const nextIdRef = useRef(1);

  const dismiss = useCallback((id: number) => {
    setToasts((prev) => prev.filter((t) => t.id !== id));
  }, []);

  const showToast = useCallback(
    (message: string, variant: ToastVariant = 'info') => {
      const id = nextIdRef.current++;
      setToasts((prev) => [...prev.slice(-3), { id, message, variant }]);
      // Non-critical notifications auto-dismiss in 4s; error toasts stay longer (7s) or until dismissed
      const duration = variant === 'error' ? 7000 : 4000;
      window.setTimeout(() => dismiss(id), duration);
    },
    [dismiss]
  );

  const showSuccess = useCallback((message: string) => showToast(message, 'success'), [showToast]);
  const showError = useCallback((message: string) => showToast(message, 'error'), [showToast]);

  return (
    <ToastContext.Provider value={{ showToast, showSuccess, showError }}>
      {children}
      <div
        aria-live="polite"
        aria-relevant="additions"
        className="fixed bottom-4 right-4 z-toast flex flex-col gap-2 max-w-sm w-[calc(100vw-2rem)] pointer-events-none"
      >
        {toasts.map((t) => {
          const style: React.CSSProperties =
            t.variant === 'error'
              ? {
                  backgroundColor: 'var(--sf-status-closed-container)',
                  color: 'var(--sf-status-closed)',
                  borderColor: 'color-mix(in srgb, var(--sf-status-closed) 30%, transparent)',
                }
              : t.variant === 'success'
              ? {
                  backgroundColor: 'var(--sf-status-open-container)',
                  color: 'var(--sf-status-open)',
                  borderColor: 'color-mix(in srgb, var(--sf-status-open) 30%, transparent)',
                }
              : {
                  backgroundColor: 'var(--sf-surface)',
                  color: 'var(--sf-on-surface)',
                  borderColor: 'var(--sf-outline-variant)',
                };

          return (
            <div
              key={t.id}
              role={t.variant === 'error' ? 'alert' : 'status'}
              style={style}
              className="pointer-events-auto flex items-start justify-between gap-2.5 rounded-2xl border px-4 py-3 text-xs font-semibold shadow-lg"
            >
              <div className="flex items-start gap-2 min-w-0">
                {t.variant === 'error' ? (
                  <AlertCircle aria-hidden="true" className="w-4 h-4 shrink-0 mt-0.5" />
                ) : t.variant === 'success' ? (
                  <CheckCircle2 aria-hidden="true" className="w-4 h-4 shrink-0 mt-0.5" />
                ) : (
                  <Info aria-hidden="true" className="w-4 h-4 shrink-0 mt-0.5" />
                )}
                <span className="break-words leading-snug">{t.message}</span>
              </div>
              <button
                type="button"
                onClick={() => dismiss(t.id)}
                aria-label="Đóng thông báo"
                className="p-1 -m-1 rounded-full opacity-75 hover:opacity-100 shrink-0"
              >
                <X aria-hidden="true" className="w-3.5 h-3.5" />
              </button>
            </div>
          );
        })}
      </div>
    </ToastContext.Provider>
  );
};

export function useToast(): ToastContextValue {
  const ctx = useContext(ToastContext);
  if (!ctx) {
    throw new Error('useToast must be used inside ToastProvider');
  }
  return ctx;
}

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
