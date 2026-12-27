import React, { useEffect, useState } from 'react';
import { Eye, EyeOff, Heart, Loader2, MessageCircle, Search, Trash2 } from 'lucide-react';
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
  StatusBadge,
  useToast,
} from '../components/UiPrimitives';

const STATUS_OPTIONS = [
  { value: 'ALL', label: 'Tất cả' },
  { value: 'ACTIVE', label: 'Đang hiển thị' },
  { value: 'HIDDEN', label: 'Đã ẩn' },
];

function isPostHidden(post: GenericRecord): boolean {
  return (
    post.isActive === false ||
    post.active === false ||
    String(post.status || '').toUpperCase() === 'HIDDEN'
  );
}

export const CommunityPage: React.FC = () => {
  const { showSuccess, showError } = useToast();
  const [search, setSearch] = useState('');
  const [appliedSearch, setAppliedSearch] = useState('');
  const [status, setStatus] = useState('ALL');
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
      const data = await adminApi.getCommunityPosts(q, status, page, 15);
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

  const toggleStatus = async (post: GenericRecord) => {
    const id = String(post.postId || post.id);
    const hidden = isPostHidden(post);
    setBusyId(id);
    try {
      await adminApi.updateCommunityPostStatus(id, hidden);
      showSuccess(hidden ? 'Đã khôi phục hiển thị bài viết.' : 'Đã ẩn bài viết khỏi bảng tin.');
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
      await adminApi.deleteCommunityPost(deleteTarget.id);
      showSuccess('Đã xóa bài viết cộng đồng.');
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
        title="Quản trị cộng đồng"
        subtitle="Kiểm duyệt bài viết, video ngắn và tương tác trên bảng tin sinh viên"
        onRefresh={() => load()}
      />

      <div className="flex flex-wrap items-center justify-between gap-3">
        <AdminFilterChips
          ariaLabel="Lọc trạng thái bài viết cộng đồng"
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
              aria-label="Tìm nội dung bài viết cộng đồng"
              value={search}
              onChange={(e) => {
                const val = e.target.value;
                setSearch(val);
                if (!val.trim() && appliedSearch) {
                  setPage(0);
                  setAppliedSearch('');
                }
              }}
              placeholder="Tìm nội dung bài viết..."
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
          <EmptyState title="Không có bài viết nào" />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-sf-outline-variant/70 bg-sf-surface-variant/45 text-[11px] font-bold uppercase tracking-wider text-sf-on-surface-variant">
                  <th className="py-3.5 px-4">Tác giả</th>
                  <th className="py-3.5 px-4">Nội dung</th>
                  <th className="py-3.5 px-4">Tương tác</th>
                  <th className="py-3.5 px-4">Trạng thái</th>
                  <th className="py-3.5 px-4 text-right">Thao tác</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-sf-outline-variant/50 text-sm">
                {items.map((p, idx) => {
                  const id = String(p.postId || p.id || idx);
                  const hidden = isPostHidden(p);
                  const author = String(p.authorName || p.userName || 'Sinh viên');
                  const isBusy = busyId === id;
                  const likes = Number(p.likeCount ?? p.likesCount ?? 0);
                  const comments = Number(p.commentCount ?? p.commentsCount ?? 0);
                  const contentText = String(p.content || '—');
                  return (
                    <tr key={id} className="hover:bg-sf-soft/40 transition">
                      <td className="py-3.5 px-4 text-xs">
                        <p className="font-bold text-sf-on-surface">{author}</p>
                        <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                          {formatDateTime(p.createdAt)}
                        </p>
                      </td>
                      <td className="py-3.5 px-4 max-w-[340px] text-xs">
                        {Boolean(p.title) && (
                          <p className="font-bold text-sf-on-surface">{String(p.title)}</p>
                        )}
                        <p
                          title={contentText}
                          className="text-sf-on-surface-variant line-clamp-2"
                        >
                          {contentText}
                        </p>
                      </td>
                      <td className="py-3.5 px-4 text-xs text-sf-on-surface-variant tabular-nums">
                        <div className="inline-flex items-center gap-3">
                          <span className="inline-flex items-center gap-1">
                            <Heart aria-hidden="true" className="w-3.5 h-3.5 text-rose-600 dark:text-rose-400" />
                            <span>{likes}</span>
                            <span className="sr-only">lượt thích</span>
                          </span>
                          <span className="inline-flex items-center gap-1">
                            <MessageCircle aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                            <span>{comments}</span>
                            <span className="sr-only">bình luận</span>
                          </span>
                        </div>
                      </td>
                      <td className="py-3.5 px-4">
                        <StatusBadge value={hidden ? 'HIDDEN' : String(p.status || 'PUBLISHED')} />
                      </td>
                      <td className="py-3.5 px-4 text-right">
                        <div className="inline-flex items-center gap-1.5">
                          <button
                            type="button"
                            disabled={isBusy}
                            onClick={() => toggleStatus(p)}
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
                            aria-label={`Xóa bài viết của ${author}`}
                            title="Xóa bài viết"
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
        title="Xóa bài viết cộng đồng?"
        message={
          deleteTarget
            ? `Bài viết của "${deleteTarget.author}" sẽ bị xóa khỏi bảng tin và không thể khôi phục.`
            : ''
        }
        confirmLabel="Xóa bài viết"
        variant="danger"
        loading={Boolean(deleteTarget && busyId === deleteTarget.id)}
        onConfirm={handleDeleteConfirm}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
};
