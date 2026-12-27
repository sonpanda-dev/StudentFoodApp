import React, { useEffect, useId, useRef, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { Loader2, MessageSquareReply, Send, Star } from 'lucide-react';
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
  useToast,
} from '../../components/UiPrimitives';

const FILTER_OPTIONS = [
  { value: 'ALL', label: 'Tất cả' },
  { value: 'UNREPLIED', label: 'Chưa phản hồi' },
  { value: 'REPLIED', label: 'Đã phản hồi' },
];

export const OwnerReviewsPage: React.FC = () => {
  const { showSuccess, showError } = useToast();
  const [searchParams, setSearchParams] = useSearchParams();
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
  const [replyError, setReplyError] = useState('');
  const [sending, setSending] = useState(false);

  const replyTextareaRef = useRef<HTMLTextAreaElement | null>(null);
  const handledDeepLinkRef = useRef<string | null>(null);
  const replyInputBaseId = useId();
  const replyErrorBaseId = useId();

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

  // Support deep-link /owner/reviews?reply=<reviewId> from OwnerDashboardPage
  const replyParam = searchParams.get('reply');
  useEffect(() => {
    if (!replyParam || loading || handledDeepLinkRef.current === replyParam) return;
    const match = items.find((r) => String(r.reviewId) === replyParam);
    if (match) {
      handledDeepLinkRef.current = replyParam;
      setReplyingId(match.reviewId);
      setReplyText(match.ownerReply || '');
      setReplyError('');
      // Clean query param so refreshing or closing editor won't unexpectedly re-open it
      const nextParams = new URLSearchParams(searchParams);
      nextParams.delete('reply');
      setSearchParams(nextParams, { replace: true });
    }
  }, [replyParam, items, loading, searchParams, setSearchParams]);

  // Auto-focus reply textarea when opening editor
  useEffect(() => {
    if (!replyingId) return;
    const frame = window.requestAnimationFrame(() => {
      replyTextareaRef.current?.focus();
    });
    return () => window.cancelAnimationFrame(frame);
  }, [replyingId]);

  const startReply = (rev: OwnerReview) => {
    setReplyingId(rev.reviewId);
    setReplyText(rev.ownerReply || '');
    setReplyError('');
  };

  const cancelReply = () => {
    setReplyingId(null);
    setReplyText('');
    setReplyError('');
  };

  const submitReply = async (e: React.FormEvent, reviewId: string) => {
    e.preventDefault();
    if (!replyText.trim()) {
      setReplyError('Vui lòng nhập nội dung phản hồi trước khi gửi.');
      replyTextareaRef.current?.focus();
      return;
    }
    setSending(true);
    setReplyError('');
    try {
      await ownerApi.replyToReview(reviewId, replyText.trim());
      setReplyingId(null);
      setReplyText('');
      showSuccess('Đã gửi phản hồi của chủ quán thành công.');
      await load();
    } catch (err) {
      const msg = extractErrorMessage(err);
      setReplyError(msg);
      showError(msg);
    } finally {
      setSending(false);
    }
  };

  if (noPlace) {
    return (
      <AdminCard className="p-8 text-center space-y-3">
        <h1 className="text-lg font-bold text-sf-on-surface">Chưa có quán ăn được liên kết</h1>
        <p className="text-xs text-sf-on-surface-variant">
          Gửi hồ sơ nhận quyền quán ăn để xem và phản hồi đánh giá của sinh viên.
        </p>
        <Link
          to="/owner/claims"
          className="inline-flex px-5 py-2.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 transition"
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
        ariaLabel="Lọc đánh giá theo trạng thái phản hồi"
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
              const reviewerName = rev.userName || 'Sinh viên';
              const textareaId = `${replyInputBaseId}-${rev.reviewId}`;
              const errId = `${replyErrorBaseId}-${rev.reviewId}`;

              return (
                <div key={rev.reviewId} className="p-5 space-y-3">
                  <div className="flex flex-wrap items-start justify-between gap-3">
                    <div className="flex items-center gap-3">
                      {rev.userAvatar ? (
                        <img
                          src={rev.userAvatar}
                          alt={`Ảnh đại diện của ${reviewerName}`}
                          loading="lazy"
                          className="w-10 h-10 rounded-full object-cover border border-sf-card-border shrink-0"
                        />
                      ) : (
                        <div
                          aria-hidden="true"
                          className="w-10 h-10 rounded-full bg-sf-primary-container text-sf-on-primary-container font-bold text-xs flex items-center justify-center shrink-0"
                        >
                          {reviewerName.charAt(0).toUpperCase()}
                        </div>
                      )}
                      <div>
                        <p className="text-sm font-bold text-sf-on-surface">{reviewerName}</p>
                        <div className="flex items-center gap-2 mt-0.5">
                          <span className="inline-flex items-center gap-0.5 text-xs font-bold text-amber-700 dark:text-amber-400 tabular-nums">
                            {Array.from({ length: 5 }).map((_, i) => (
                              <Star
                                key={i}
                                aria-hidden="true"
                                className={`w-3.5 h-3.5 ${
                                  i < Math.round(Number(rev.rating || 0))
                                    ? 'fill-amber-400 text-amber-500'
                                    : 'text-sf-outline-variant'
                                }`}
                              />
                            ))}
                            <span className="ml-1">{rev.rating}/5</span>
                            <span className="sr-only"> sao</span>
                          </span>
                          <span className="text-[11px] text-sf-on-surface-variant tabular-nums">
                            {formatDateTime(rev.createdAt)}
                          </span>
                        </div>
                      </div>
                    </div>

                    <div className="flex items-center gap-2">
                      <span
                        className="inline-flex items-center px-2.5 py-0.5 rounded-full text-[11px] font-bold"
                        style={
                          hasReplied
                            ? {
                                backgroundColor: 'var(--sf-status-open-container)',
                                color: 'var(--sf-status-open)',
                              }
                            : {
                                backgroundColor: 'var(--sf-status-pending-container)',
                                color: 'var(--sf-status-pending)',
                              }
                        }
                      >
                        {hasReplied ? 'Đã phản hồi' : 'Chưa phản hồi'}
                      </span>
                      {!isEditing && (
                        <button
                          type="button"
                          onClick={() => startReply(rev)}
                          className="inline-flex items-center gap-1 px-3 py-1.5 rounded-full bg-sf-soft border border-sf-card-border text-sf-primary text-xs font-bold hover:opacity-85 transition"
                        >
                          <MessageSquareReply aria-hidden="true" className="w-3.5 h-3.5" />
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
                        <a
                          key={idx}
                          href={url}
                          target="_blank"
                          rel="noreferrer"
                          className="rounded-xl overflow-hidden block focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary"
                        >
                          <img
                            src={url}
                            alt={`Ảnh đánh giá ${idx + 1} của ${reviewerName}`}
                            loading="lazy"
                            className="w-20 h-20 rounded-xl object-cover border border-sf-outline-variant hover:opacity-90 transition"
                          />
                          <span className="sr-only"> (mở ảnh kích thước đầy đủ trong tab mới)</span>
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
                          <span className="text-[11px] text-sf-on-surface-variant tabular-nums">
                            {formatDateTime(rev.ownerReplyAt)}
                          </span>
                        )}
                      </div>
                      <p className="text-sf-on-surface">{rev.ownerReply}</p>
                    </div>
                  )}

                  {/* Reply editor */}
                  {isEditing && (
                    <form
                      onSubmit={(e) => submitReply(e, rev.reviewId)}
                      className="rounded-2xl bg-sf-surface-variant/45 border border-sf-primary/40 p-3.5 space-y-2.5"
                    >
                      <label
                        htmlFor={textareaId}
                        className="block text-xs font-semibold text-sf-on-surface-variant"
                      >
                        Nội dung phản hồi tới {reviewerName} <span aria-hidden="true">*</span>
                      </label>
                      <textarea
                        ref={replyTextareaRef}
                        id={textareaId}
                        rows={2}
                        value={replyText}
                        aria-invalid={Boolean(replyError)}
                        aria-describedby={replyError ? errId : undefined}
                        onChange={(e) => {
                          setReplyText(e.target.value);
                          if (replyError) setReplyError('');
                        }}
                        placeholder="Cảm ơn bạn đã ủng hộ quán..."
                        className="w-full px-3 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
                      />
                      {replyError && (
                        <p
                          id={errId}
                          role="alert"
                          className="text-xs font-medium"
                          style={{ color: 'var(--sf-status-closed)' }}
                        >
                          {replyError}
                        </p>
                      )}
                      <div className="flex justify-end gap-2">
                        <button
                          type="button"
                          disabled={sending}
                          onClick={cancelReply}
                          className="px-3.5 py-1.5 rounded-full bg-sf-surface text-sf-on-surface-variant text-xs font-semibold border border-sf-outline-variant hover:opacity-90 disabled:opacity-50 transition"
                        >
                          Hủy
                        </button>
                        <button
                          type="submit"
                          disabled={sending}
                          className="inline-flex items-center gap-1.5 px-4 py-1.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 disabled:opacity-50 transition"
                        >
                          {sending ? (
                            <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                          ) : (
                            <Send aria-hidden="true" className="w-3.5 h-3.5" />
                          )}
                          {sending ? 'Đang gửi...' : 'Gửi phản hồi'}
                        </button>
                      </div>
                    </form>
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
