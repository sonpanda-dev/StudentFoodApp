import React, { useEffect, useId, useState } from 'react';
import { BellRing, Loader2, Send, Trash2, X } from 'lucide-react';
import { adminApi } from '../api/adminApi';
import { extractErrorMessage } from '../api/client';
import type { GenericRecord } from '../types/api';
import {
  AdminCard,
  AdminErrorBanner,
  ConfirmDialog,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  PageHeader,
  Pagination,
  SectionTitle,
  useToast,
} from '../components/UiPrimitives';

const TARGET_ROLE_LABELS: Record<string, string> = {
  ALL: 'Tất cả người dùng',
  STUDENT: 'Chỉ Sinh viên',
  OWNER: 'Chỉ Chủ quán',
};

export const NotificationsPage: React.FC = () => {
  const { showSuccess, showError } = useToast();
  const [page, setPage] = useState(0);
  const [items, setItems] = useState<GenericRecord[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState<string | null>(null);

  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [targetRole, setTargetRole] = useState('ALL');
  const [formError, setFormError] = useState('');
  const [sending, setSending] = useState(false);
  const [successMsg, setSuccessMsg] = useState('');

  const [confirmBroadcast, setConfirmBroadcast] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<{ id: string; title: string } | null>(null);

  const titleId = useId();
  const roleId = useId();
  const contentId = useId();

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await adminApi.getNotifications(page, 15);
      setItems(data?.content || []);
      setTotalPages(data?.totalPages || 0);
      setTotalElements(data?.totalElements || 0);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page]);

  const handleBroadcastSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setFormError('');
    if (!title.trim() || !content.trim()) {
      setFormError('Vui lòng nhập đầy đủ tiêu đề và nội dung thông báo.');
      return;
    }
    setConfirmBroadcast(true);
  };

  const executeBroadcast = async () => {
    setSending(true);
    setError('');
    setFormError('');
    setSuccessMsg('');
    try {
      const res = await adminApi.broadcastNotification({
        title: title.trim(),
        content: content.trim(),
        targetRole,
      });
      const sentCount = res.data?.sentCount;
      const msg =
        sentCount != null
          ? `Đã phát thông báo thành công tới ${sentCount} người dùng!`
          : 'Đã phát thông báo hệ thống thành công!';
      setConfirmBroadcast(false);
      setTitle('');
      setContent('');
      setSuccessMsg(msg);
      showSuccess(msg);
      await load();
    } catch (err) {
      const msg = extractErrorMessage(err);
      setConfirmBroadcast(false);
      setError(msg);
      showError(msg);
    } finally {
      setSending(false);
    }
  };

  const confirmDelete = async () => {
    if (!deleteTarget) return;
    setBusyId(deleteTarget.id);
    try {
      await adminApi.deleteNotification(deleteTarget.id);
      setDeleteTarget(null);
      showSuccess('Đã xóa thông báo khỏi lịch sử.');
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Thông báo hệ thống"
        subtitle="Gửi thông báo broadcast đến toàn bộ sinh viên hoặc chủ quán trên app SFood"
        onRefresh={load}
      />

      <AdminCard className="p-6">
        <form onSubmit={handleBroadcastSubmit} className="space-y-4">
          <SectionTitle title="Phát thông báo mới" />
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div className="md:col-span-2">
              <label
                htmlFor={titleId}
                className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5"
              >
                Tiêu đề <span aria-hidden="true">*</span>
              </label>
              <input
                id={titleId}
                required
                value={title}
                onChange={(e) => {
                  setTitle(e.target.value);
                  if (formError) setFormError('');
                }}
                placeholder="VD: Chào mừng tuần lễ ẩm thực sinh viên!"
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
              />
            </div>
            <div>
              <label
                htmlFor={roleId}
                className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5"
              >
                Đối tượng nhận
              </label>
              <select
                id={roleId}
                value={targetRole}
                onChange={(e) => setTargetRole(e.target.value)}
                className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
              >
                <option value="ALL">Tất cả người dùng</option>
                <option value="STUDENT">Chỉ Sinh viên</option>
                <option value="OWNER">Chỉ Chủ quán</option>
              </select>
            </div>
          </div>
          <div>
            <label
              htmlFor={contentId}
              className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5"
            >
              Nội dung <span aria-hidden="true">*</span>
            </label>
            <textarea
              id={contentId}
              required
              rows={3}
              value={content}
              onChange={(e) => {
                setContent(e.target.value);
                if (formError) setFormError('');
              }}
              placeholder="Nhập nội dung thông báo gửi tới người dùng..."
              className="w-full px-3.5 py-2.5 text-base sm:text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
            />
          </div>
          {formError && <AdminErrorBanner message={formError} />}
          {successMsg && (
            <div
              role="status"
              aria-live="polite"
              className="rounded-xl px-4 py-2.5 text-xs font-semibold flex items-center justify-between gap-3"
              style={{
                backgroundColor: 'var(--sf-status-open-container)',
                color: 'var(--sf-status-open)',
              }}
            >
              <span>{successMsg}</span>
              <button
                type="button"
                aria-label="Đóng thông báo kết quả"
                onClick={() => setSuccessMsg('')}
                className="p-1 rounded-full hover:bg-black/10 transition shrink-0"
              >
                <X aria-hidden="true" className="w-3.5 h-3.5" />
              </button>
            </div>
          )}
          <div className="flex justify-end">
            <button
              type="submit"
              disabled={sending}
              className="inline-flex items-center gap-2 px-6 py-2.5 rounded-full sf-gradient-btn text-white text-xs font-bold transition disabled:opacity-55"
            >
              {sending ? (
                <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
              ) : (
                <Send aria-hidden="true" className="w-3.5 h-3.5" />
              )}
              {sending ? 'Đang gửi...' : 'Gửi thông báo ngay'}
            </button>
          </div>
        </form>
      </AdminCard>

      {error && <AdminErrorBanner message={error} onRetry={load} />}

      <AdminCard className="overflow-hidden">
        {loading ? (
          <LoadingSpinner />
        ) : items.length === 0 ? (
          <EmptyState title="Chưa có lịch sử thông báo" />
        ) : (
          <div className="divide-y divide-sf-outline-variant/50">
            {items.map((n, idx) => {
              const id = String(n.notificationId || n.id || idx);
              const notifTitle = String(n.title || 'Thông báo');
              const isBusy = busyId === id;
              return (
                <div
                  key={id}
                  className="p-4 flex items-start justify-between gap-4 hover:bg-sf-soft/40 transition"
                >
                  <div className="flex items-start gap-3 min-w-0">
                    <div className="w-9 h-9 rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center shrink-0 mt-0.5">
                      <BellRing aria-hidden="true" className="w-4 h-4" />
                    </div>
                    <div className="min-w-0">
                      <p className="text-sm font-bold text-sf-on-surface">{notifTitle}</p>
                      <p className="text-xs text-sf-on-surface-variant mt-0.5">
                        {String(n.message || n.content || '—')}
                      </p>
                      <p className="text-[11px] text-sf-on-surface-variant/80 mt-1.5 tabular-nums">
                        {formatDateTime(n.createdAt)} · {String(n.type || 'SYSTEM')}
                      </p>
                    </div>
                  </div>
                  <button
                    type="button"
                    disabled={isBusy}
                    aria-label={`Xóa thông báo ${notifTitle}`}
                    title="Xóa thông báo"
                    onClick={() => setDeleteTarget({ id, title: notifTitle })}
                    className="p-2 rounded-full text-sf-on-surface-variant hover:text-sf-status-closed hover:bg-sf-status-closed-container/60 disabled:opacity-50 shrink-0 transition"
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
        open={confirmBroadcast}
        title="Xác nhận phát thông báo toàn hệ thống?"
        message={`Gửi thông báo "${title.trim()}" đến đối tượng: ${
          TARGET_ROLE_LABELS[targetRole] || targetRole
        }?`}
        confirmLabel="Gửi ngay"
        loading={sending}
        onConfirm={executeBroadcast}
        onCancel={() => {
          if (!sending) setConfirmBroadcast(false);
        }}
      />

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Xóa thông báo?"
        message={
          deleteTarget
            ? `Bạn có chắc muốn xóa thông báo "${deleteTarget.title}" khỏi lịch sử?`
            : ''
        }
        confirmLabel="Xóa"
        variant="danger"
        loading={Boolean(deleteTarget && busyId === deleteTarget.id)}
        onConfirm={confirmDelete}
        onCancel={() => {
          if (busyId === null) setDeleteTarget(null);
        }}
      />
    </div>
  );
};
