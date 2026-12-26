import React, { useEffect, useState } from 'react';
import { BellRing, Send, Trash2 } from 'lucide-react';
import { adminApi } from '../api/adminApi';
import { extractErrorMessage } from '../api/client';
import type { GenericRecord } from '../types/api';
import {
  AdminCard,
  AdminErrorBanner,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  PageHeader,
  Pagination,
  SectionTitle,
} from '../components/UiPrimitives';

export const NotificationsPage: React.FC = () => {
  const [page, setPage] = useState(0);
  const [items, setItems] = useState<GenericRecord[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [targetRole, setTargetRole] = useState('ALL');
  const [sending, setSending] = useState(false);
  const [successMsg, setSuccessMsg] = useState('');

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

  const handleBroadcast = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim() || !content.trim()) return;
    setSending(true);
    setError('');
    setSuccessMsg('');
    try {
      const res = await adminApi.broadcastNotification({
        title: title.trim(),
        content: content.trim(),
        targetRole,
      });
      const sentCount = res.data?.sentCount;
      setTitle('');
      setContent('');
      await load();
      setSuccessMsg(
        sentCount != null
          ? `Đã phát thông báo thành công tới ${sentCount} người dùng!`
          : 'Đã phát thông báo hệ thống thành công!'
      );
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSending(false);
    }
  };

  const handleDelete = async (id: string) => {
    if (!window.confirm('Xóa thông báo này?')) return;
    try {
      await adminApi.deleteNotification(id);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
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
        <form onSubmit={handleBroadcast} className="space-y-4">
          <SectionTitle title="Phát thông báo mới" />
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div className="md:col-span-2">
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
                Tiêu đề *
              </label>
              <input
                required
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder="VD: Chào mừng tuần lễ ẩm thực sinh viên!"
                className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
                Đối tượng nhận
              </label>
              <select
                value={targetRole}
                onChange={(e) => setTargetRole(e.target.value)}
                className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              >
                <option value="ALL">Tất cả người dùng</option>
                <option value="STUDENT">Chỉ Sinh viên</option>
                <option value="OWNER">Chỉ Chủ quán</option>
              </select>
            </div>
          </div>
          <div>
            <label className="block text-xs font-semibold text-sf-on-surface-variant mb-1.5">
              Nội dung *
            </label>
            <textarea
              required
              rows={3}
              value={content}
              onChange={(e) => setContent(e.target.value)}
              placeholder="Nhập nội dung thông báo gửi tới người dùng..."
              className="w-full px-3.5 py-2.5 text-sm rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
            />
          </div>
          {successMsg && (
            <div
              className="rounded-xl px-4 py-2.5 text-xs font-semibold"
              style={{
                backgroundColor: 'var(--sf-status-open-container)',
                color: 'var(--sf-status-open)',
              }}
            >
              {successMsg}
            </div>
          )}
          <div className="flex justify-end">
            <button
              type="submit"
              disabled={sending}
              className="inline-flex items-center gap-2 px-6 py-2.5 rounded-full sf-gradient-btn text-white text-xs font-bold transition disabled:opacity-55"
            >
              <Send className="w-3.5 h-3.5" />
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
              return (
                <div
                  key={id}
                  className="p-4 flex items-start justify-between gap-4 hover:bg-sf-soft/40 transition"
                >
                  <div className="flex items-start gap-3 min-w-0">
                    <div className="w-9 h-9 rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center shrink-0 mt-0.5">
                      <BellRing className="w-4 h-4" />
                    </div>
                    <div className="min-w-0">
                      <p className="text-sm font-bold text-sf-on-surface">
                        {String(n.title || 'Thông báo')}
                      </p>
                      <p className="text-xs text-sf-on-surface-variant mt-0.5">
                        {String(n.message || n.content || '—')}
                      </p>
                      <p className="text-[11px] text-sf-on-surface-variant/75 mt-1.5">
                        {formatDateTime(n.createdAt)} · {String(n.type || 'SYSTEM')}
                      </p>
                    </div>
                  </div>
                  <button
                    onClick={() => handleDelete(id)}
                    className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-rose-600 hover:bg-rose-500/10 shrink-0"
                  >
                    <Trash2 className="w-4 h-4" />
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
    </div>
  );
};
