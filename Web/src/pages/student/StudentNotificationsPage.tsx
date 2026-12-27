import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Bell, CheckCheck, Loader2, Trash2 } from 'lucide-react';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import { useStudent } from '../../context/StudentContext';
import type { StudentNotification } from '../../types/student';
import {
  AdminCard,
  AdminErrorBanner,
  ConfirmDialog,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  PageHeader,
  Pagination,
  useToast,
} from '../../components/UiPrimitives';
import { StudentGuestLoginCard } from '../../components/student/PlaceCard';

export const StudentNotificationsPage: React.FC = () => {
  const { isAuthenticated } = useAuth();
  const { refreshUnreadCount } = useStudent();
  const { showSuccess, showError } = useToast();
  const navigate = useNavigate();

  const [page, setPage] = useState(0);
  const [items, setItems] = useState<StudentNotification[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [markingAll, setMarkingAll] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<StudentNotification | null>(null);
  const [busyId, setBusyId] = useState<string | null>(null);

  const load = async () => {
    if (!isAuthenticated) {
      setLoading(false);
      return;
    }
    setLoading(true);
    setError('');
    try {
      const res = await studentApi.getNotifications(page, 20);
      setItems(res?.content || []);
      setTotalPages(res?.totalPages || 0);
      setTotalElements(res?.totalElements || 0);
      await refreshUnreadCount();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page, isAuthenticated]);

  const handleMarkAllRead = async () => {
    setMarkingAll(true);
    try {
      await studentApi.markAllNotificationsRead();
      setItems((prev) => prev.map((n) => ({ ...n, read: true })));
      await refreshUnreadCount();
      showSuccess('Đã đánh dấu toàn bộ thông báo là đã đọc.');
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setMarkingAll(false);
    }
  };

  const handleOpenNotification = async (n: StudentNotification) => {
    if (!n.read) {
      studentApi
        .markNotificationRead(n.notificationId)
        .then(() => {
          setItems((prev) =>
            prev.map((x) => (x.notificationId === n.notificationId ? { ...x, read: true } : x))
          );
          refreshUnreadCount();
        })
        .catch(() => {});
    }

    const type = (n.refType || n.type || '').toUpperCase();
    if (type.includes('PLACE') && n.refId) {
      navigate(`/student/place/${n.refId}`);
    } else if (type.includes('CHAT') || type.includes('MESSAGE')) {
      navigate('/student/chat');
    } else if (type.includes('SQUAD') || type.includes('BUDDY') || type.includes('FRIEND')) {
      navigate('/student/community?tab=friends');
    } else if (type.includes('POST')) {
      navigate('/student/community');
    } else if (type.includes('USER') && n.refId) {
      navigate(`/student/user/${n.refId}`);
    }
  };

  const confirmDelete = async () => {
    if (!deleteTarget) return;
    setBusyId(deleteTarget.notificationId);
    try {
      await studentApi.deleteNotification(deleteTarget.notificationId);
      setDeleteTarget(null);
      showSuccess('Đã xóa thông báo.');
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  if (!isAuthenticated) {
    return (
      <StudentGuestLoginCard
        title="Đăng nhập để xem thông báo của bạn"
        description="Nhận cập nhật tức thì về phản hồi đánh giá, lời mời kết bạn, kèo đi ăn cùng và điểm thưởng."
        redirect="/student/notifications"
      />
    );
  }

  return (
    <div className="space-y-5">
      <PageHeader
        title="Thông báo của bạn"
        subtitle="Cập nhật phản hồi, tương tác cộng đồng, bạn bè và điểm thưởng SFood"
        onRefresh={load}
        extra={
          items.some((n) => !n.read) ? (
            <button
              type="button"
              disabled={markingAll}
              onClick={handleMarkAllRead}
              className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 disabled:opacity-50 transition"
            >
              {markingAll ? (
                <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
              ) : (
                <CheckCheck aria-hidden="true" className="w-3.5 h-3.5" />
              )}
              Đọc tất cả
            </button>
          ) : null
        }
      />

      {error && <AdminErrorBanner message={error} onRetry={load} />}

      <AdminCard className="overflow-hidden">
        {loading ? (
          <LoadingSpinner label="Đang tải thông báo..." />
        ) : items.length === 0 ? (
          <EmptyState
            title="Chưa có thông báo nào"
            subtitle="Các hoạt động mới sẽ hiển thị tại đây."
          />
        ) : (
          <div className="divide-y divide-sf-outline-variant/50">
            {items.map((n) => {
              const isBusy = busyId === n.notificationId;
              return (
                <div
                  key={n.notificationId}
                  className={`p-4 flex items-start justify-between gap-3 transition ${
                    n.read ? 'hover:bg-sf-soft/40' : 'bg-sf-primary-container/25 hover:bg-sf-primary-container/35'
                  }`}
                >
                  <button
                    type="button"
                    onClick={() => handleOpenNotification(n)}
                    className="flex items-start gap-3 text-left min-w-0 flex-1"
                  >
                    <div className="w-10 h-10 rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center shrink-0 mt-0.5 relative">
                      <Bell aria-hidden="true" className="w-4 h-4" />
                      {!n.read && (
                        <span
                          aria-label="Chưa đọc"
                          className="absolute -top-1 -right-1 w-2.5 h-2.5 rounded-full bg-red-600"
                        />
                      )}
                    </div>
                    <div className="min-w-0">
                      <p className="text-sm font-bold text-sf-on-surface">{n.title}</p>
                      <p className="text-xs text-sf-on-surface-variant mt-0.5 leading-relaxed">
                        {n.content}
                      </p>
                      <p className="text-[11px] text-sf-on-surface-variant/80 mt-1 tabular-nums">
                        {formatDateTime(n.createdAt || n.sendDate)}
                        {n.type ? ` · ${n.type}` : ''}
                      </p>
                    </div>
                  </button>
                  <button
                    type="button"
                    disabled={isBusy}
                    aria-label={`Xóa thông báo ${n.title}`}
                    onClick={() => setDeleteTarget(n)}
                    className="p-2 rounded-full text-sf-on-surface-variant hover:text-sf-status-closed hover:bg-sf-status-closed-container/50 disabled:opacity-50 shrink-0 transition"
                  >
                    {isBusy ? (
                      <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />
                    ) : (
                      <Trash2 aria-hidden="true" className="w-4 h-4" />
                    )}
                  </button>
                </div>
              );
            })}
          </div>
        )}
        <Pagination
          page={page}
          totalPages={totalPages}
          totalElements={totalElements}
          onPageChange={setPage}
        />
      </AdminCard>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Xóa thông báo?"
        message={deleteTarget ? `Xóa thông báo "${deleteTarget.title}"?` : ''}
        confirmLabel="Xóa"
        variant="danger"
        loading={Boolean(deleteTarget && busyId === deleteTarget.notificationId)}
        onConfirm={confirmDelete}
        onCancel={() => {
          if (busyId === null) setDeleteTarget(null);
        }}
      />
    </div>
  );
};
