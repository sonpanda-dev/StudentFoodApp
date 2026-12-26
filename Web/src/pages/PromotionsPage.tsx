import React, { useEffect, useState } from 'react';
import { Check, Search, Trash2, X } from 'lucide-react';
import { adminApi } from '../api/adminApi';
import { extractErrorMessage } from '../api/client';
import type { GenericRecord } from '../types/api';
import {
  AdminCard,
  AdminErrorBanner,
  AdminFilterChips,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  PageHeader,
  Pagination,
  StatusBadge,
} from '../components/UiPrimitives';

const STATUS_OPTIONS = [
  { value: 'PENDING', label: 'Chờ duyệt' },
  { value: 'APPROVED', label: 'Đã duyệt' },
  { value: 'REJECTED', label: 'Từ chối' },
  { value: 'ALL', label: 'Tất cả' },
];

export const PromotionsPage: React.FC = () => {
  const [status, setStatus] = useState('PENDING');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [items, setItems] = useState<GenericRecord[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await adminApi.getPromotions(status, search, page, 15);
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
  }, [status, page]);

  const handleApprove = async (id: string) => {
    try {
      await adminApi.approvePromotion(id);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    }
  };

  const handleReject = async (id: string) => {
    const reason = window.prompt('Lý do từ chối ưu đãi:', 'Nội dung khuyến mãi chưa hợp lệ');
    if (reason === null) return;
    try {
      await adminApi.rejectPromotion(id, reason);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    }
  };

  const handleDelete = async (id: string) => {
    if (!window.confirm('Xóa vĩnh viễn ưu đãi này?')) return;
    try {
      await adminApi.deletePromotion(id);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    }
  };

  return (
    <div className="space-y-5">
      <PageHeader
        title="Duyệt ưu đãi sinh viên"
        subtitle="Phê duyệt các chương trình khuyến mãi / voucher do chủ quán đăng tải"
        onRefresh={load}
      />

      <div className="flex flex-wrap items-center justify-between gap-3">
        <AdminFilterChips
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
            load();
          }}
          className="relative"
        >
          <Search className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2" />
          <input
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Tìm ưu đãi, mã voucher..."
            className="pl-9 pr-4 py-2 text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface w-64 focus:outline-none focus:border-sf-primary"
          />
        </form>
      </div>

      {error && <AdminErrorBanner message={error} onRetry={load} />}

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
                  const st = String(p.approvalStatus || p.status || 'PENDING');
                  return (
                    <tr key={id} className="hover:bg-sf-soft/40 transition">
                      <td className="py-3.5 px-4">
                        <p className="font-bold text-sf-on-surface">{String(p.title || 'Ưu đãi')}</p>
                        <p className="text-xs text-sf-on-surface-variant line-clamp-1 max-w-[240px]">
                          {String(p.description || '—')}
                        </p>
                      </td>
                      <td className="py-3.5 px-4 text-xs text-sf-on-surface">
                        {String(p.placeName || p.restaurantName || '—')}
                      </td>
                      <td className="py-3.5 px-4 text-xs">
                        {p.promoCode ? (
                          <code className="px-2.5 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container font-bold">
                            {String(p.promoCode)}
                          </code>
                        ) : (
                          '—'
                        )}
                        {p.discountValue != null && (
                          <p className="text-sf-on-surface-variant mt-1">
                            Giảm: {String(p.discountValue)}{' '}
                            {p.discountType === 'PERCENTAGE' ? '%' : 'đ'}
                          </p>
                        )}
                      </td>
                      <td className="py-3.5 px-4 text-xs text-sf-on-surface-variant">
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
                                onClick={() => handleApprove(id)}
                                className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90"
                              >
                                <Check className="w-3.5 h-3.5" /> Duyệt
                              </button>
                              <button
                                onClick={() => handleReject(id)}
                                className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface-variant hover:text-rose-600 text-xs font-semibold"
                              >
                                <X className="w-3.5 h-3.5" /> Từ chối
                              </button>
                            </>
                          )}
                          <button
                            onClick={() => handleDelete(id)}
                            title="Xóa"
                            className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-rose-600 hover:bg-rose-500/10"
                          >
                            <Trash2 className="w-4 h-4" />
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
    </div>
  );
};
