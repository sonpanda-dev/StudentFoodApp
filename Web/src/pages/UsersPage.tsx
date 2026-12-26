import React, { useEffect, useState } from 'react';
import { Ban, CheckCircle2, Search } from 'lucide-react';
import { adminApi } from '../api/adminApi';
import { extractErrorMessage } from '../api/client';
import type { AdminUser } from '../types/api';
import {
  AdminCard,
  AdminErrorBanner,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  PageHeader,
  Pagination,
  StatusBadge,
} from '../components/UiPrimitives';

export const UsersPage: React.FC = () => {
  const [search, setSearch] = useState('');
  const [role, setRole] = useState('ALL');
  const [status, setStatus] = useState('ALL');
  const [page, setPage] = useState(0);
  const [items, setItems] = useState<AdminUser[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState<string | null>(null);

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await adminApi.getUsers(search, role, status, page, 20);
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
  }, [role, status, page]);

  const toggleBan = async (u: AdminUser) => {
    const nextStatus = u.status === 'BANNED' ? 'ACTIVE' : 'BANNED';
    const reason =
      nextStatus === 'BANNED'
        ? window.prompt(`Nhập lý do khóa tài khoản "${u.email}":`, 'Vi phạm quy định cộng đồng')
        : 'Mở khóa tài khoản bởi quản trị viên';
    if (reason === null) return;

    setBusyId(u.userId);
    try {
      await adminApi.updateUserStatus(u.userId, nextStatus, reason);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  return (
    <div className="space-y-5">
      <PageHeader
        title="Quản lý người dùng"
        subtitle="Tra cứu tài khoản sinh viên, chủ quán và quản trị viên; khóa hoặc mở khóa tài khoản"
        onRefresh={load}
      />

      <div className="flex flex-wrap items-center gap-3">
        <form
          onSubmit={(e) => {
            e.preventDefault();
            setPage(0);
            load();
          }}
          className="relative flex-1 min-w-[220px] max-w-sm"
        >
          <Search className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2" />
          <input
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Tìm theo tên, email, username..."
            className="w-full pl-9 pr-4 py-2 text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
          />
        </form>

        <select
          value={role}
          onChange={(e) => {
            setRole(e.target.value);
            setPage(0);
          }}
          className="px-3.5 py-2 rounded-full bg-sf-surface border border-sf-outline-variant text-xs font-semibold text-sf-on-surface focus:outline-none focus:border-sf-primary"
        >
          <option value="ALL">Mọi vai trò</option>
          <option value="STUDENT">Sinh viên (STUDENT)</option>
          <option value="OWNER">Chủ quán (OWNER)</option>
          <option value="ADMIN">Quản trị viên (ADMIN)</option>
        </select>

        <select
          value={status}
          onChange={(e) => {
            setStatus(e.target.value);
            setPage(0);
          }}
          className="px-3.5 py-2 rounded-full bg-sf-surface border border-sf-outline-variant text-xs font-semibold text-sf-on-surface focus:outline-none focus:border-sf-primary"
        >
          <option value="ALL">Mọi trạng thái</option>
          <option value="ACTIVE">Đang hoạt động</option>
          <option value="BANNED">Đã khóa</option>
        </select>
      </div>

      {error && <AdminErrorBanner message={error} onRetry={load} />}

      <AdminCard className="overflow-hidden">
        {loading ? (
          <LoadingSpinner />
        ) : items.length === 0 ? (
          <EmptyState title="Không tìm thấy người dùng" subtitle="Thử thay đổi bộ lọc tìm kiếm." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-sf-outline-variant/70 bg-sf-surface-variant/45 text-[11px] font-bold uppercase tracking-wider text-sf-on-surface-variant">
                  <th className="py-3.5 px-4">Người dùng</th>
                  <th className="py-3.5 px-4">Vai trò</th>
                  <th className="py-3.5 px-4">Trường đại học</th>
                  <th className="py-3.5 px-4">Trạng thái</th>
                  <th className="py-3.5 px-4">Ngày tạo</th>
                  <th className="py-3.5 px-4 text-right">Thao tác</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-sf-outline-variant/50 text-sm">
                {items.map((u) => (
                  <tr key={u.userId} className="hover:bg-sf-soft/40 transition">
                    <td className="py-3.5 px-4">
                      <div className="flex items-center gap-3">
                        {u.avatarUrl ? (
                          <img
                            src={u.avatarUrl}
                            alt={u.fullName}
                            className="w-9 h-9 rounded-full object-cover border border-sf-card-border shrink-0"
                          />
                        ) : (
                          <div className="w-9 h-9 rounded-full bg-sf-primary-container text-sf-on-primary-container font-bold text-xs flex items-center justify-center shrink-0">
                            {(u.fullName || u.email || 'U').charAt(0).toUpperCase()}
                          </div>
                        )}
                        <div className="min-w-0">
                          <p className="font-bold text-sf-on-surface truncate max-w-[200px]">
                            {u.fullName || u.username || 'Chưa đặt tên'}
                          </p>
                          <p className="text-xs text-sf-on-surface-variant truncate max-w-[220px]">
                            {u.email}
                          </p>
                        </div>
                      </div>
                    </td>
                    <td className="py-3.5 px-4">
                      <StatusBadge value={u.role} />
                    </td>
                    <td className="py-3.5 px-4 text-xs text-sf-on-surface-variant">
                      {u.universityName || '—'}
                    </td>
                    <td className="py-3.5 px-4">
                      <StatusBadge value={u.status} />
                    </td>
                    <td className="py-3.5 px-4 text-xs text-sf-on-surface-variant">
                      {formatDateTime(u.createdAt)}
                    </td>
                    <td className="py-3.5 px-4 text-right">
                      {u.role !== 'ADMIN' ? (
                        <button
                          disabled={busyId === u.userId}
                          onClick={() => toggleBan(u)}
                          className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full text-xs font-bold transition disabled:opacity-50"
                          style={
                            u.status === 'BANNED'
                              ? {
                                  backgroundColor: 'var(--sf-status-open-container)',
                                  color: 'var(--sf-status-open)',
                                }
                              : {
                                  backgroundColor: 'var(--sf-status-closed-container)',
                                  color: 'var(--sf-status-closed)',
                                }
                          }
                        >
                          {u.status === 'BANNED' ? (
                            <>
                              <CheckCircle2 className="w-3.5 h-3.5" /> Mở khóa
                            </>
                          ) : (
                            <>
                              <Ban className="w-3.5 h-3.5" /> Khóa
                            </>
                          )}
                        </button>
                      ) : (
                        <span className="text-xs text-sf-on-surface-variant">Quản trị</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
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
