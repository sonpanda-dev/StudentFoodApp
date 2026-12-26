import React, { useEffect, useState } from 'react';
import { Eye, EyeOff, Heart, MessageCircle, Search, Trash2 } from 'lucide-react';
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
  { value: 'ALL', label: 'Tất cả' },
  { value: 'ACTIVE', label: 'Đang hiển thị' },
  { value: 'HIDDEN', label: 'Đã ẩn' },
];

export const CommunityPage: React.FC = () => {
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState('ALL');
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
      const data = await adminApi.getCommunityPosts(search, status, page, 15);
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

  const toggleStatus = async (post: GenericRecord) => {
    const id = String(post.postId || post.id);
    const isHidden =
      post.isActive === false ||
      post.active === false ||
      String(post.status || '').toUpperCase() === 'HIDDEN';
    try {
      await adminApi.updateCommunityPostStatus(id, isHidden);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    }
  };

  const handleDelete = async (id: string) => {
    if (!window.confirm('Xóa bài viết cộng đồng này?')) return;
    try {
      await adminApi.deleteCommunityPost(id);
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    }
  };

  return (
    <div className="space-y-5">
      <PageHeader
        title="Quản trị cộng đồng"
        subtitle="Kiểm duyệt bài viết, video ngắn và tương tác trên bảng tin sinh viên"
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
            placeholder="Tìm nội dung bài viết..."
            className="pl-9 pr-4 py-2 text-xs rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface w-64 focus:outline-none focus:border-sf-primary"
          />
        </form>
      </div>

      {error && <AdminErrorBanner message={error} onRetry={load} />}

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
                  const isHidden = String(p.status || '').toUpperCase() === 'HIDDEN';
                  return (
                    <tr key={id} className="hover:bg-sf-soft/40 transition">
                      <td className="py-3.5 px-4 text-xs">
                        <p className="font-bold text-sf-on-surface">
                          {String(p.authorName || p.userName || 'Sinh viên')}
                        </p>
                        <p className="text-[11px] text-sf-on-surface-variant/75">
                          {formatDateTime(p.createdAt)}
                        </p>
                      </td>
                      <td className="py-3.5 px-4 max-w-[340px] text-xs">
                        {Boolean(p.title) && (
                          <p className="font-bold text-sf-on-surface">{String(p.title)}</p>
                        )}
                        <p className="text-sf-on-surface-variant line-clamp-2">
                          {String(p.content || '—')}
                        </p>
                      </td>
                      <td className="py-3.5 px-4 text-xs text-sf-on-surface-variant">
                        <div className="inline-flex items-center gap-3">
                          <span className="inline-flex items-center gap-1">
                            <Heart className="w-3.5 h-3.5 text-rose-500" />
                            {String(p.likeCount ?? p.likesCount ?? 0)}
                          </span>
                          <span className="inline-flex items-center gap-1">
                            <MessageCircle className="w-3.5 h-3.5 text-sf-primary" />
                            {String(p.commentCount ?? p.commentsCount ?? 0)}
                          </span>
                        </div>
                      </td>
                      <td className="py-3.5 px-4">
                        <StatusBadge value={String(p.status || 'PUBLISHED')} />
                      </td>
                      <td className="py-3.5 px-4 text-right">
                        <div className="inline-flex items-center gap-1.5">
                          <button
                            onClick={() => toggleStatus(p)}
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
