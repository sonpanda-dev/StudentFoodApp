import React, { useEffect, useState } from 'react';
import { Check, Loader2, Search, Trash2, X } from 'lucide-react';
import { adminApi } from '../api/adminApi';
import { extractErrorMessage } from '../api/client';
import type { GenericRecord } from '../types/api';
import {
  AdminCard,
  AdminErrorBanner,
  AdminFilterChips,
  ConfirmDialog,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  PageHeader,
  Pagination,
  PromptDialog,
  StatusBadge,
  useToast,
} from '../components/UiPrimitives';

const STATUS_OPTIONS = [
  { value: 'PENDING', label: 'Chờ duyệt' },
  { value: 'APPROVED', label: 'Đã duyệt' },
  { value: 'REJECTED', label: 'Từ chối' },
  { value: 'ALL', label: 'Tất cả' },
];

function formatDiscount(discountType: unknown, discountValue: unknown): string | null {
  const type = String(discountType || '').toUpperCase();
  if (type === 'FREEBIE') return 'Tặng kèm món / nước';
  if (type === 'COMBO') return 'Combo giá sinh viên';
  if (type === 'INFO') return 'Thông báo ưu đãi';
  if (discountValue == null || discountValue === '') return null;
  const num = Number(discountValue);
  if (Number.isNaN(num)) return String(discountValue);
  if (type === 'PERCENT' || type === 'PERCENTAGE') {
    return `Giảm ${num}%`;
  }
  return `Giảm ${num.toLocaleString('vi-VN')}đ`;
}

export const PromotionsPage: React.FC = () => {
  const { showSuccess, showError } = useToast();
  const [status, setStatus] = useState('PENDING');
  const [search, setSearch] = useState('');
  const [appliedSearch, setAppliedSearch] = useState('');
  const [page, setPage] = useState(0);
  const [items, setItems] = useState<GenericRecord[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState<string | null>(null);

  const [rejectTarget, setRejectTarget] = useState<{ id: string; title: string } | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<{ id: string; title: string } | null>(null);

  const load = async (q = appliedSearch) => {
    setLoading(true);
    setError('');
    try {
      const data = await adminApi.getPromotions(status, q, page, 15);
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
    load(appliedSearch);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [status, page, appliedSearch]);

  const handleApprove = async (id: string, title: string) => {
    setBusyId(id);
    try {
      await adminApi.approvePromotion(id);
      showSuccess(`Đã phê duyệt ưu đãi "${title}".`);
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  const handleRejectConfirm = async (reason: string) => {
    if (!rejectTarget) return;
    setBusyId(rejectTarget.id);
    try {
      await adminApi.rejectPromotion(rejectTarget.id, reason);
      showSuccess(`Đã từ chối ưu đãi "${rejectTarget.title}".`);
      setRejectTarget(null);
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  const handleDeleteConfirm = async () => {
    if (!deleteTarget) return;
    setBusyId(deleteTarget.id);
    try {
      await adminApi.deletePromotion(deleteTarget.id);
      showSuccess(`Đã xóa ưu đãi "${deleteTarget.title}".`);
      setDeleteTarget(null);
      await load();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  };

  return (
    <div className="space-y-5">
      <PageHeader
        title="Duyệt ưu đãi sinh viên"
        subtitle="Phê duyệt các chương trình khuyến mãi / voucher do chủ quán đăng tải"
        onRefresh={() => load()}
      />

      <div className="flex flex-wrap items-center justify-between gap-3">
        <AdminFilterChips
          ariaLabel="Lọc trạng thái ưu đãi"
          options={STATUS_OPTIONS}
          selected={status}
          onSelect={(val) => {
            setStatus(val);
            setPage(0);
          }}
        />

        <form
          onSubmit={(e) => {
            e.preventDefault();
            setPage(0);
            setAppliedSearch(search.trim());
          }}
          className="relative flex items-center gap-1.5 w-full sm:w-auto"
        >
          <div className="relative flex-1 sm:w-64">
            <Search
              aria-hidden="true"
              className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
            />
            <input
              type="search"
              aria-label="Tìm ưu đãi hoặc mã voucher"
              value={search}
              onChange={(e) => {
                const val = e.target.value;
                setSearch(val);
                if (!val.trim() && appliedSearch) {
                  setPage(0);
                  setAppliedSearch('');
                }
              }}
              placeholder="Tìm ưu đãi, mã voucher..."
              className="w-full pl-9 pr-4 py-2 text-base sm:text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:border-sf-primary focus-visible:ring-2 focus-visible:ring-sf-primary/30"
            />
          </div>
          <button
            type="submit"
            className="px-3.5 py-2 min-h-[36px] rounded-full bg-sf-soft border border-sf-card-border text-sf-primary text-xs font-bold hover:opacity-90 transition shrink-0"
          >
            Tìm
          </button>
        </form>
      </div>

      {error && <AdminErrorBanner message={error} onRetry={() => load()} />}

      <AdminCard className="overflow-hidden">
        {loading ? (
          <LoadingSpinner />
        ) : items.length === 0 ? (
          <EmptyState title="Không có ưu đãi nào" subtitle="Chưa có dữ liệu trong mục này." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-sf-outline-variant/70 bg-sf-surface-variant/45 text-[11px] font-bold uppercase tracking-wider text-sf-on-surface-variant">
                  <th className="py-3.5 px-4">Tiêu đề ưu đãi</th>
                  <th className="py-3.5 px-4">Quán ăn</th>
                  <th className="py-3.5 px-4">Mã / Giảm giá</th>
                  <th className="py-3.5 px-4">Hiệu lực</th>
                  <th className="py-3.5 px-4">Trạng thái</th>
                  <th className="py-3.5 px-4 text-right">Thao tác</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-sf-outline-variant/50 text-sm">
                {items.map((p, idx) => {
                  const id = String(p.promoId || p.id || idx);
                  const titleText = String(p.title || 'Ưu đãi');
                  const st = String(p.approvalStatus || p.status || 'PENDING').toUpperCase();
                  const isBusy = busyId === id;
                  const discountLabel = formatDiscount(p.discountType, p.discountValue);
                  return (
                    <tr key={id} className="hover:bg-sf-soft/40 transition">
                      <td className="py-3.5 px-4">
                        <p className="font-bold text-sf-on-surface">{titleText}</p>
                        <p className="text-xs text-sf-on-surface-variant line-clamp-1 max-w-[240px]">
                          {String(p.description || '—')}
                        </p>
                      </td>
                      <td className="py-3.5 px-4 text-xs text-sf-on-surface">
                        {String(p.placeName || p.restaurantName || '—')}
                      </td>
                      <td className="py-3.5 px-4 text-xs tabular-nums">
                        {p.promoCode ? (
                          <code className="px-2.5 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container font-bold">
                            {String(p.promoCode)}
                          </code>
                        ) : (
                          '—'
                        )}
                        {discountLabel && (
                          <p className="text-sf-on-surface-variant mt-1">{discountLabel}</p>
                        )}
                      </td>
                      <td className="py-3.5 px-4 text-xs text-sf-on-surface-variant tabular-nums">
                        <div>{formatDateTime(p.startDate)}</div>
                        <div>→ {formatDateTime(p.endDate)}</div>
                      </td>
                      <td className="py-3.5 px-4">
                        <StatusBadge value={st} />
                      </td>
                      <td className="py-3.5 px-4 text-right">
                        <div className="inline-flex items-center gap-1.5">
                          {st === 'PENDING' && (
                            <>
                              <button
                                type="button"
                                disabled={isBusy}
                                onClick={() => handleApprove(id, titleText)}
                                className="inline-flex items-center gap-1 px-3 py-1.5 min-h-[32px] rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 disabled:opacity-50 transition"
                              >
                                {isBusy ? (
                                  <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                                ) : (
                                  <Check aria-hidden="true" className="w-3.5 h-3.5" />
                                )}
                                Duyệt
                              </button>
                              <button
                                type="button"
                                disabled={isBusy}
                                onClick={() => setRejectTarget({ id, title: titleText })}
                                className="inline-flex items-center gap-1 px-3 py-1.5 min-h-[32px] rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface-variant hover:text-sf-status-closed text-xs font-semibold disabled:opacity-50 transition"
                              >
                                <X aria-hidden="true" className="w-3.5 h-3.5" /> Từ chối
                              </button>
                            </>
                          )}
                          <button
                            type="button"
                            disabled={isBusy}
                            onClick={() => setDeleteTarget({ id, title: titleText })}
                            aria-label={`Xóa ưu đãi ${titleText}`}
                            title="Xóa ưu đãi"
                            className="p-2 rounded-full text-sf-on-surface-variant hover:text-sf-status-closed hover:bg-sf-status-closed-container/60 disabled:opacity-50 transition"
                          >
                            <Trash2 aria-hidden="true" className="w-4 h-4" />
                          </button>
                        </div>
                      </td>
                    </tr>
                  );
                })}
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

      <PromptDialog
        open={Boolean(rejectTarget)}
        title="Từ chối chương trình ưu đãi"
        message={
          rejectTarget
            ? `Nhập lý do từ chối ưu đãi "${rejectTarget.title}" để gửi phản hồi cho chủ quán.`
            : undefined
        }
        label="Lý do từ chối"
        initialValue="Nội dung khuyến mãi chưa hợp lệ"
        required
        confirmLabel="Xác nhận từ chối"
        variant="danger"
        loading={Boolean(rejectTarget && busyId === rejectTarget.id)}
        onConfirm={handleRejectConfirm}
        onCancel={() => setRejectTarget(null)}
      />

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Xóa vĩnh viễn ưu đãi?"
        message={
          deleteTarget
            ? `Ưu đãi "${deleteTarget.title}" sẽ bị xóa khỏi hệ thống và không thể khôi phục.`
            : ''
        }
        confirmLabel="Xóa ưu đãi"
        variant="danger"
        loading={Boolean(deleteTarget && busyId === deleteTarget.id)}
        onConfirm={handleDeleteConfirm}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
};
