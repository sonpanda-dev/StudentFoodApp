import React, { useEffect, useState } from 'react';
import { Eye, EyeOff, Search, Star, Trash2 } from 'lucide-react';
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
  StatusBadge,
} from '../components/UiPrimitives';

export const ReviewsPage: React.FC = () => {
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState('ALL');
  const [rating, setRating] = useState(0);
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
      const data = await adminApi.getReviews(search, status, rating, page, 20);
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
  }, [status, rating, page]);

  const toggleStatus = async (r: GenericRecord) => {
    const id = String(r.reviewId || r.id);
    const isHidden =
      r.isActive === false ||
      r.active === false ||
      String(r.status || '').toUpperCase() === 'HIDDEN';
    try {
      await adminApi.updateReviewStatus(id, isHidden);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    }
  };

  const handleDelete = async (id: string) => {
    if (!window.confirm('Xóa vĩnh viễn đánh giá này?')) return;
    try {
      await adminApi.deleteReview(id);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    }
  };

  return (
    <div className="space-y-5">
      <PageHeader
        title="Quản lý đánh giá"
        subtitle="Kiểm duyệt nội dung đánh giá quán ăn của sinh viên"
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
            placeholder="Tìm nội dung, người viết, quán..."
            className="w-full pl-9 pr-4 py-2 text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
          />
        </form>

        <select
          value={rating}
          onChange={(e) => {
            setRating(Number(e.target.value));
            setPage(0);
          }}
          className="px-3.5 py-2 rounded-full bg-sf-surface border border-sf-outline-variant text-xs font-semibold text-sf-on-surface"
        >
          <option value={0}>Mọi số sao</option>
          {[5, 4, 3, 2, 1].map((s) => (
            <option key={s} value={s}>
              {s} sao
            </option>
          ))}
        </select>

        <select
          value={status}
          onChange={(e) => {
            setStatus(e.target.value);
            setPage(0);
          }}
          className="px-3.5 py-2 rounded-full bg-sf-surface border border-sf-outline-variant text-xs font-semibold text-sf-on-surface"
        >
          <option value="ALL">Mọi trạng thái</option>
          <option value="ACTIVE">Đang hiển thị</option>
          <option value="HIDDEN">Đã ẩn</option>
        </select>
      </div>

      {error && <AdminErrorBanner message={error} onRetry={load} />}

      <AdminCard className="overflow-hidden">
        {loading ? (
          <LoadingSpinner />
        ) : items.length === 0 ? (
          <EmptyState title="Không có đánh giá nào" />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-sf-outline-variant/70 bg-sf-surface-variant/45 text-[11px] font-bold uppercase tracking-wider text-sf-on-surface-variant">
                  <th className="py-3.5 px-4">Người đánh giá</th>
                  <th className="py-3.5 px-4">Quán ăn</th>
                  <th className="py-3.5 px-4">Sao & Nội dung</th>
                  <th className="py-3.5 px-4">Trạng thái</th>
                  <th className="py-3.5 px-4 text-right">Thao tác</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-sf-outline-variant/50 text-sm">
                {items.map((r, idx) => {
                  const id = String(r.reviewId || r.id || idx);
                  const isHidden = String(r.status || '').toUpperCase() === 'HIDDEN';
                  return (
                    <tr key={id} className="hover:bg-sf-soft/40 transition">
                      <td className="py-3.5 px-4 text-xs">
                        <p className="font-bold text-sf-on-surface">
                          {String(r.userName || r.authorName || r.userId || 'Sinh viên')}
                        </p>
                        <p className="text-[11px] text-sf-on-surface-variant/75">
                          {formatDateTime(r.createdAt)}
                        </p>
                      </td>
                      <td className="py-3.5 px-4 text-xs font-semibold text-sf-on-surface max-w-[180px] truncate">
                        {String(r.placeName || r.restaurantName || r.placeId || '—')}
                      </td>
                      <td className="py-3.5 px-4 max-w-[320px] text-xs">
                        <div className="flex items-center gap-1 text-amber-500 font-bold mb-0.5">
                          <Star className="w-3.5 h-3.5 fill-amber-400" />
                          <span>{String(r.rating ?? 0)}/5</span>
                        </div>
                        <p className="text-sf-on-surface-variant line-clamp-2">
                          {String(r.comment || r.content || '—')}
                        </p>
                      </td>
                      <td className="py-3.5 px-4">
                        <StatusBadge value={String(r.status || 'VISIBLE')} />
                      </td>
                      <td className="py-3.5 px-4 text-right">
                        <div className="inline-flex items-center gap-1.5">
                          <button
                            onClick={() => toggleStatus(r)}
                            className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full bg-sf-surface-variant hover:opacity-85 text-sf-on-surface text-xs font-semibold"
                          >
                            {isHidden ? (
                              <Eye className="w-3.5 h-3.5" />
                            ) : (
                              <EyeOff className="w-3.5 h-3.5" />
                            )}
                            {isHidden ? 'Hiện' : 'Ẩn'}
                          </button>
                          <button
                            onClick={() => handleDelete(id)}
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
