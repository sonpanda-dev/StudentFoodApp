import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { MessageSquareReply, Send, Star } from 'lucide-react';
import { ownerApi } from '../../api/ownerApi';
import { extractErrorMessage } from '../../api/client';
import type { OwnerReview } from '../../types/owner';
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
} from '../../components/UiPrimitives';

const FILTER_OPTIONS = [
  { value: 'ALL', label: 'Tất cả' },
  { value: 'UNREPLIED', label: 'Chưa phản hồi' },
  { value: 'REPLIED', label: 'Đã phản hồi' },
];

export const OwnerReviewsPage: React.FC = () => {
  const [filter, setFilter] = useState('ALL');
  const [page, setPage] = useState(0);
  const [items, setItems] = useState<OwnerReview[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [noPlace, setNoPlace] = useState(false);
  const [error, setError] = useState('');

  const [replyingId, setReplyingId] = useState<string | null>(null);
  const [replyText, setReplyText] = useState('');
  const [sending, setSending] = useState(false);

  const load = async () => {
    setLoading(true);
    setError('');
    setNoPlace(false);
    try {
      const repliedParam = filter === 'ALL' ? undefined : filter === 'REPLIED';
      const data = await ownerApi.getOwnerReviews(repliedParam, page, 15);
      setItems(data?.content || []);
      setTotalPages(data?.totalPages || 0);
      setTotalElements(data?.totalElements || 0);
    } catch (err) {
      const msg = extractErrorMessage(err);
      if (msg.includes('404') || msg.includes('403') || msg.toLowerCase().includes('chưa')) {
        setNoPlace(true);
      } else {
        setError(msg);
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [filter, page]);

  const startReply = (rev: OwnerReview) => {
    setReplyingId(rev.reviewId);
    setReplyText(rev.ownerReply || '');
  };

  const submitReply = async (reviewId: string) => {
    if (!replyText.trim()) return;
    setSending(true);
    try {
      await ownerApi.replyToReview(reviewId, replyText.trim());
      setReplyingId(null);
      setReplyText('');
      await load();
    } catch (err) {
      alert(extractErrorMessage(err));
    } finally {
      setSending(false);
    }
  };

  if (noPlace) {
    return (
      <AdminCard className="p-8 text-center space-y-3">
        <p className="text-base font-bold text-sf-on-surface">Chưa có quán ăn được liên kết</p>
        <Link
          to="/owner/claims"
          className="inline-flex px-5 py-2.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold"
        >
          Đi tới Hồ sơ nhận quyền
        </Link>
      </AdminCard>
    );
  }

  return (
    <div className="space-y-5">
      <PageHeader
        title="Đánh giá khách hàng"
        subtitle="Xem nhận xét của sinh viên về quán và gửi phản hồi trực tiếp từ chủ quán"
        onRefresh={load}
      />

      <AdminFilterChips
        options={FILTER_OPTIONS}
        selected={filter}
        onSelect={(val) => {
          setFilter(val);
          setPage(0);
        }}
      />

      {error && <AdminErrorBanner message={error} onRetry={load} />}

      <AdminCard className="overflow-hidden">
        {loading ? (
          <LoadingSpinner />
        ) : items.length === 0 ? (
          <EmptyState
            title="Chưa có đánh giá nào"
            subtitle="Các đánh giá mới của sinh viên sẽ hiển thị tại đây."
          />
        ) : (
          <div className="divide-y divide-sf-outline-variant/60">
            {items.map((rev) => {
              const hasReplied = Boolean(rev.ownerReply || rev.isReplied || rev.replied);
              const isEditing = replyingId === rev.reviewId;
              return (
                <div key={rev.reviewId} className="p-5 space-y-3">
                  <div className="flex flex-wrap items-start justify-between gap-3">
                    <div className="flex items-center gap-3">
                      {rev.userAvatar ? (
                        <img
                          src={rev.userAvatar}
                          alt={rev.userName}
                          className="w-10 h-10 rounded-full object-cover border border-sf-card-border shrink-0"
                        />
                      ) : (
                        <div className="w-10 h-10 rounded-full bg-sf-primary-container text-sf-on-primary-container font-bold text-xs flex items-center justify-center shrink-0">
                          {(rev.userName || 'S').charAt(0).toUpperCase()}
                        </div>
                      )}
                      <div>
                        <p className="text-sm font-bold text-sf-on-surface">
                          {rev.userName || 'Sinh viên'}
                        </p>
                        <div className="flex items-center gap-2 mt-0.5">
                          <span className="inline-flex items-center gap-0.5 text-xs font-bold text-amber-500">
                            {Array.from({ length: 5 }).map((_, i) => (
                              <Star
                                key={i}
                                className={`w-3.5 h-3.5 ${
                                  i < Math.round(Number(rev.rating || 0))
                                    ? 'fill-amber-400 text-amber-400'
                                    : 'text-sf-outline-variant'
                                }`}
                              />
                            ))}
                            <span className="ml-1">{rev.rating}/5</span>
                          </span>
                          <span className="text-[11px] text-sf-on-surface-variant">
                            {formatDateTime(rev.createdAt)}
                          </span>
                        </div>
                      </div>
                    </div>

                    <div className="flex items-center gap-2">
                      <StatusBadge value={hasReplied ? 'RESOLVED' : 'PENDING'} />
                      {!isEditing && (
                        <button
                          type="button"
                          onClick={() => startReply(rev)}
                          className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full bg-sf-soft border border-sf-card-border text-sf-primary text-xs font-bold hover:opacity-85"
                        >
                          <MessageSquareReply className="w-3.5 h-3.5" />
                          {hasReplied ? 'Sửa phản hồi' : 'Phản hồi'}
                        </button>
                      )}
                    </div>
                  </div>

                  {rev.content && (
                    <p className="text-sm text-sf-on-surface leading-relaxed">{rev.content}</p>
                  )}

                  {rev.mediaUrls && rev.mediaUrls.length > 0 && (
                    <div className="flex flex-wrap gap-2">
                      {rev.mediaUrls.map((url, idx) => (
                        <a key={idx} href={url} target="_blank" rel="noreferrer">
                          <img
                            src={url}
                            alt=""
                            className="w-20 h-20 rounded-xl object-cover border border-sf-outline-variant hover:opacity-90"
                          />
                        </a>
                      ))}
                    </div>
                  )}

                  {/* Existing owner reply */}
                  {rev.ownerReply && !isEditing && (
                    <div className="rounded-2xl bg-sf-soft/80 border border-sf-card-border px-4 py-3 text-xs">
                      <div className="flex items-center justify-between gap-2 mb-1">
                        <span className="font-bold text-sf-primary">Phản hồi của Chủ quán</span>
                        {rev.ownerReplyAt && (
                          <span className="text-[11px] text-sf-on-surface-variant">
                            {formatDateTime(rev.ownerReplyAt)}
                          </span>
                        )}
                      </div>
                      <p className="text-sf-on-surface">{rev.ownerReply}</p>
                    </div>
                  )}

                  {/* Reply editor */}
                  {isEditing && (
                    <div className="rounded-2xl bg-sf-surface-variant/45 border border-sf-primary/40 p-3.5 space-y-2.5">
                      <textarea
                        rows={2}
                        value={replyText}
                        onChange={(e) => setReplyText(e.target.value)}
                        placeholder="Cảm ơn bạn đã ủng hộ quán..."
                        className="w-full px-3 py-2 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
                      />
                      <div className="flex justify-end gap-2">
                        <button
                          type="button"
                          onClick={() => setReplyingId(null)}
                          className="px-3.5 py-1.5 rounded-full bg-sf-surface text-sf-on-surface-variant text-xs font-semibold border border-sf-outline-variant"
                        >
                          Hủy
                        </button>
                        <button
                          type="button"
                          disabled={sending || !replyText.trim()}
                          onClick={() => submitReply(rev.reviewId)}
                          className="inline-flex items-center gap-1.5 px-4 py-1.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold disabled:opacity-50"
                        >
                          <Send className="w-3.5 h-3.5" />
                          {sending ? 'Đang gửi...' : 'Gửi phản hồi'}
                        </button>
                      </div>
                    </div>
                  )}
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
