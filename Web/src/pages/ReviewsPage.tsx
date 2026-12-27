import React, { useEffect, useState } from 'react';
import { Eye, EyeOff, Loader2, Search, Star, Trash2 } from 'lucide-react';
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
  StatusBadge,
  useToast,
} from '../components/UiPrimitives';

function isReviewHidden(r: GenericRecord): boolean {
  return (
    r.isActive === false ||
    r.active === false ||
    String(r.status || '').toUpperCase() === 'HIDDEN'
  );
}

export const ReviewsPage: React.FC = () => {
  const { showSuccess, showError } = useToast();
  const [search, setSearch] = useState('');
  const [appliedSearch, setAppliedSearch] = useState('');
  const [status, setStatus] = useState('ALL');
  const [rating, setRating] = useState(0);
  const [page, setPage] = useState(0);
  const [items, setItems] = useState<GenericRecord[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState<string | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<{ id: string; author: string } | null>(null);

  const load = async (q = appliedSearch) => {
    setLoading(true);
    setError('');
    try {
      const data = await adminApi.getReviews(q, status, rating, page, 20);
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
  }, [status, rating, page, appliedSearch]);

  const toggleStatus = async (r: GenericRecord) => {
    const id = String(r.reviewId || r.id);
    const hidden = isReviewHidden(r);
    setBusyId(id);
    try {
      await adminApi.updateReviewStatus(id, hidden);
      showSuccess(hidden ? 'Đã khôi phục hiển thị đánh giá.' : 'Đã ẩn đánh giá khỏi ứng dụng.');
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
      await adminApi.deleteReview(deleteTarget.id);
      showSuccess('Đã xóa vĩnh viễn đánh giá.');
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
        title="Quản lý đánh giá"
        subtitle="Kiểm duyệt nội dung đánh giá quán ăn của sinh viên"
        onRefresh={() => load()}
      />

      <div className="flex flex-wrap items-center gap-3">
        <form
          onSubmit={(e) => {
            e.preventDefault();
            setPage(0);
            setAppliedSearch(search.trim());
          }}
          className="flex items-center gap-1.5 flex-1 min-w-[220px] max-w-md"
        >
          <div className="relative flex-1">
            <Search
              aria-hidden="true"
              className="w-4 h-4 text-sf-primary absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
            />
            <input
              type="search"
              aria-label="Tìm nội dung đánh giá, người viết hoặc quán ăn"
              value={search}
              onChange={(e) => {
                const val = e.target.value;
                setSearch(val);
                if (!val.trim() && appliedSearch) {
                  setPage(0);
                  setAppliedSearch('');
                }
              }}
              placeholder="Tìm nội dung, người viết, quán..."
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

        <select
          aria-label="Lọc theo số sao"
          value={rating}
          onChange={(e) => {
            setRating(Number(e.target.value));
            setPage(0);
          }}
          className="px-3.5 py-2 min-h-[36px] rounded-full bg-sf-surface border border-sf-outline-variant text-xs font-semibold text-sf-on-surface focus:border-sf-primary"
        >
          <option value={0}>Mọi số sao</option>
          {[5, 4, 3, 2, 1].map((s) => (
            <option key={s} value={s}>
              {s} sao
            </option>
          ))}
        </select>

        <select
          aria-label="Lọc theo trạng thái hiển thị"
          value={status}
          onChange={(e) => {
            setStatus(e.target.value);
            setPage(0);
          }}
          className="px-3.5 py-2 min-h-[36px] rounded-full bg-sf-surface border border-sf-outline-variant text-xs font-semibold text-sf-on-surface focus:border-sf-primary"
        >
          <option value="ALL">Mọi trạng thái</option>
          <option value="ACTIVE">Đang hiển thị</option>
          <option value="HIDDEN">Đã ẩn</option>
        </select>
      </div>

      {error && <AdminErrorBanner message={error} onRetry={() => load()} />}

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
                  <th className="py-3.5 px-4">Sao &amp; Nội dung</th>
                  <th className="py-3.5 px-4">Trạng thái</th>
                  <th className="py-3.5 px-4 text-right">Thao tác</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-sf-outline-variant/50 text-sm">
                {items.map((r, idx) => {
                  const id = String(r.reviewId || r.id || idx);
                  const hidden = isReviewHidden(r);
                  const author = String(r.userName || r.authorName || r.userId || 'Sinh viên');
                  const isBusy = busyId === id;
                  const commentText = String(r.comment || r.content || '—');
                  return (
                    <tr key={id} className="hover:bg-sf-soft/40 transition">
                      <td className="py-3.5 px-4 text-xs">
                        <p className="font-bold text-sf-on-surface">{author}</p>
                        <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                          {formatDateTime(r.createdAt)}
                        </p>
                      </td>
                      <td className="py-3.5 px-4 text-xs font-semibold text-sf-on-surface max-w-[180px] truncate">
                        {String(r.placeName || r.restaurantName || r.placeId || '—')}
                      </td>
                      <td className="py-3.5 px-4 max-w-[320px] text-xs">
                        <div className="flex items-center gap-1 text-amber-700 dark:text-amber-400 font-bold mb-0.5 tabular-nums">
                          <Star aria-hidden="true" className="w-3.5 h-3.5 fill-amber-400 text-amber-500" />
                          <span>{String(r.rating ?? 0)}/5</span>
                        </div>
                        <p
                          title={commentText}
                          className="text-sf-on-surface-variant line-clamp-2"
                        >
                          {commentText}
                        </p>
                      </td>
                      <td className="py-3.5 px-4">
                        <StatusBadge value={hidden ? 'HIDDEN' : String(r.status || 'VISIBLE')} />
                      </td>
                      <td className="py-3.5 px-4 text-right">
                        <div className="inline-flex items-center gap-1.5">
                          <button
                            type="button"
                            disabled={isBusy}
                            onClick={() => toggleStatus(r)}
                            className="inline-flex items-center gap-1 px-3 py-1.5 min-h-[32px] rounded-full bg-sf-surface-variant hover:opacity-85 text-sf-on-surface text-xs font-semibold disabled:opacity-50 transition"
                          >
                            {isBusy ? (
                              <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                            ) : hidden ? (
                              <Eye aria-hidden="true" className="w-3.5 h-3.5" />
                            ) : (
                              <EyeOff aria-hidden="true" className="w-3.5 h-3.5" />
                            )}
                            {hidden ? 'Hiện' : 'Ẩn'}
                          </button>
                          <button
                            type="button"
                            disabled={isBusy}
                            onClick={() => setDeleteTarget({ id, author })}
                            aria-label={`Xóa đánh giá của ${author}`}
                            title="Xóa đánh giá"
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

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Xóa vĩnh viễn đánh giá?"
        message={
          deleteTarget
            ? `Đánh giá của "${deleteTarget.author}" sẽ bị xóa vĩnh viễn và không thể khôi phục.`
            : ''
        }
        confirmLabel="Xóa đánh giá"
        variant="danger"
        loading={Boolean(deleteTarget && busyId === deleteTarget.id)}
        onConfirm={handleDeleteConfirm}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
};
