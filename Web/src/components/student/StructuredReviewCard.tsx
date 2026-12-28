import React from 'react';
import { Link } from 'react-router-dom';
import {
  BadgeCheck,
  Banknote,
  Bookmark,
  Calendar,
  Camera,
  Clock,
  Edit3,
  Flag,
  GraduationCap,
  Heart,
  MessageSquare,
  ShieldCheck,
  Star,
  ThumbsUp,
  Trash2,
  Utensils,
} from 'lucide-react';
import { formatDateTime } from '../UiPrimitives';
import { formatVnd } from './PlaceCard';
import {
  formatScoreValue,
  formatVisitDate,
  getDiningModeLabel,
  getVisitTimeSlotLabel,
  REVIEW_CRITERIA,
  type CriterionKey,
  type HydratedReview,
} from '../../utils/studentReviewMeta';

interface StructuredReviewCardProps {
  review: HydratedReview;
  placeName?: string;
  isMine: boolean;
  isReportedLocally?: boolean;
  onEdit: () => void;
  onDelete: () => void;
  onReport: () => void;
  onAction: (action: 'like' | 'helpful' | 'save') => void;
  onOpenComments: () => void;
  onOpenLightbox: (url: string) => void;
}

function getScoreBarColor(score: number): string {
  if (score >= 4.0) return 'bg-emerald-500';
  if (score >= 3.0) return 'bg-amber-500';
  return 'bg-rose-500';
}

function getScoreTextColor(score: number): string {
  if (score >= 4.0) return 'text-emerald-600 dark:text-emerald-400';
  if (score >= 3.0) return 'text-amber-600 dark:text-amber-400';
  return 'text-rose-600 dark:text-rose-400';
}

export const StructuredReviewCard: React.FC<StructuredReviewCardProps> = ({
  review,
  placeName,
  isMine,
  isReportedLocally = false,
  onEdit,
  onDelete,
  onReport,
  onAction,
  onOpenComments,
  onOpenLightbox,
}) => {
  const diningLabel = getDiningModeLabel(review.resolvedDiningMode);
  const timeSlotLabel = getVisitTimeSlotLabel(review.resolvedVisitTimeSlot);
  const visitedLabel = formatVisitDate(review.resolvedVisitedAt);
  const isReported = Boolean(review.isReportedByMe || isReportedLocally);
  const hasRealPhotos = Boolean(review.mediaUrls && review.mediaUrls.length > 0);
  const isVerifiedExp =
    Boolean(review.isVerifiedCheckin) ||
    review.resolvedTrustBadges.includes('VERIFIED_EXPERIENCE');

  const criterionScores: Array<{ key: CriterionKey; label: string; score: number }> = [];
  const rawScoreMap: Record<CriterionKey, number | undefined> = {
    taste: review.tasteRating,
    portion: review.resolvedPortionRating,
    hygiene: review.resolvedHygieneRating,
    price: review.priceRating,
    service: review.serviceRating,
    space: review.spaceRating,
  };
  for (const crit of REVIEW_CRITERIA) {
    const val = rawScoreMap[crit.key];
    if (typeof val === 'number' && val > 0) {
      criterionScores.push({ key: crit.key, label: crit.shortLabel, score: val });
    }
  }

  const primaryDish =
    review.cleanDishes[0] || review.title?.trim() || placeName || 'Trải nghiệm tại quán';
  const extraDishes = review.cleanDishes.slice(1);
  const hasSnapshot =
    Boolean(review.spentAmount && review.spentAmount > 0) ||
    review.cleanDishes.length > 0 ||
    Boolean(diningLabel || timeSlotLabel || visitedLabel);

  return (
    <article className="p-5 sm:p-6 space-y-4 transition-colors hover:bg-sf-soft/20">
      {/* Row 1: Author + Trust signals + Overall rating */}
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div className="flex items-start gap-3 min-w-0">
          {review.author?.avatarUrl ? (
            <img
              src={review.author.avatarUrl}
              alt={review.author.fullName}
              loading="lazy"
              className="w-11 h-11 rounded-full object-cover border border-sf-card-border shrink-0"
            />
          ) : (
            <div className="w-11 h-11 rounded-full bg-sf-primary-container text-sf-on-primary-container font-extrabold text-sm flex items-center justify-center shrink-0">
              {(review.author?.fullName || 'S').charAt(0).toUpperCase()}
            </div>
          )}

          <div className="min-w-0 space-y-1">
            <div className="flex flex-wrap items-center gap-1.5">
              {review.author?.userId ? (
                <Link
                  to={`/student/user/${review.author.userId}`}
                  className="text-sm font-bold text-sf-on-surface hover:text-sf-primary transition truncate"
                >
                  {review.author.fullName}
                </Link>
              ) : (
                <span className="text-sm font-bold text-sf-on-surface">Sinh viên</span>
              )}

              {review.author?.reviewerBadge && (
                <span className="inline-flex items-center px-2 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[10px] font-bold">
                  {review.author.reviewerBadge}
                </span>
              )}

              {isVerifiedExp && (
                <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-emerald-500/12 text-emerald-700 dark:text-emerald-400 border border-emerald-500/25 text-[10px] font-bold">
                  <BadgeCheck aria-hidden="true" className="w-3 h-3" />
                  Đã trải nghiệm
                </span>
              )}
            </div>

            <div className="flex flex-wrap items-center gap-x-2.5 gap-y-1 text-[11px] text-sf-on-surface-variant tabular-nums">
              {review.author?.universityName && (
                <span className="inline-flex items-center gap-1 font-medium text-sf-on-surface-variant">
                  <GraduationCap aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                  {review.author.universityName}
                </span>
              )}
              <span>{formatDateTime(review.createdAt)}</span>
              {hasRealPhotos && (
                <span className="inline-flex items-center gap-1 text-sf-primary font-semibold">
                  <Camera aria-hidden="true" className="w-3 h-3" />
                  Ảnh thật ({review.mediaUrls?.length})
                </span>
              )}
            </div>
          </div>
        </div>

        {/* Right: Overall Rating Pill + Owner Actions */}
        <div className="flex items-center gap-2 shrink-0">
          <div
            className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-amber-500/12 border border-amber-500/25 tabular-nums"
            aria-label={`Đánh giá tổng ${formatScoreValue(review.rating)} trên 5 sao`}
          >
            <Star aria-hidden="true" className="w-4 h-4 fill-amber-400 text-amber-500" />
            <span className="text-sm font-extrabold text-sf-on-surface">
              {formatScoreValue(review.rating)}
            </span>
            <span className="text-[11px] font-semibold text-sf-on-surface-variant">/5</span>
          </div>

          {isMine && (
            <div className="flex items-center gap-1">
              <button
                type="button"
                onClick={onEdit}
                className="inline-flex items-center gap-1 px-2.5 py-1.5 rounded-xl bg-sf-soft border border-sf-card-border text-sf-primary text-[11px] font-bold hover:border-sf-primary/50 transition"
              >
                <Edit3 aria-hidden="true" className="w-3 h-3" />
                Sửa
              </button>
              <button
                type="button"
                onClick={onDelete}
                className="inline-flex items-center gap-1 px-2.5 py-1.5 rounded-xl bg-sf-soft border border-sf-card-border text-rose-600 dark:text-rose-400 text-[11px] font-bold hover:border-rose-500/40 transition"
              >
                <Trash2 aria-hidden="true" className="w-3 h-3" />
                Xóa
              </button>
            </div>
          )}
        </div>
      </div>

      {/* Row 2: Structured Student Experience Snapshot (Cơm gà cô Lan · 32.000đ · Ăn tại quán · Đã trải nghiệm) */}
      {hasSnapshot && (
        <div className="rounded-2xl bg-sf-soft/65 border border-sf-card-border p-3.5 sm:p-4 space-y-2.5">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div className="flex flex-wrap items-center gap-2 min-w-0">
              <span className="inline-flex items-center justify-center w-7 h-7 rounded-lg bg-sf-primary-container text-sf-on-primary-container shrink-0">
                <Utensils aria-hidden="true" className="w-3.5 h-3.5" />
              </span>
              <div className="min-w-0">
                <p className="text-sm font-extrabold text-sf-on-surface leading-snug truncate">
                  {primaryDish}
                </p>
                {extraDishes.length > 0 && (
                  <p className="text-[11px] text-sf-on-surface-variant truncate">
                    Kèm: {extraDishes.join(', ')}
                  </p>
                )}
              </div>
            </div>

            {review.spentAmount && review.spentAmount > 0 ? (
              <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-sf-primary text-sf-on-primary text-xs font-extrabold tabular-nums shrink-0 shadow-xs">
                <Banknote aria-hidden="true" className="w-3.5 h-3.5" />
                <span>{formatVnd(review.spentAmount)}</span>
              </div>
            ) : null}
          </div>

          {(diningLabel || timeSlotLabel || visitedLabel || review.resolvedTrustScore >= 75) && (
            <div className="flex flex-wrap items-center gap-2 text-[11px] font-semibold text-sf-on-surface-variant">
              {diningLabel && (
                <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-sf-surface border border-sf-card-border text-sf-on-surface">
                  <Utensils aria-hidden="true" className="w-3 h-3 text-sf-primary" />
                  {diningLabel}
                </span>
              )}
              {timeSlotLabel && (
                <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-sf-surface border border-sf-card-border text-sf-on-surface">
                  <Clock aria-hidden="true" className="w-3 h-3 text-sf-primary" />
                  {timeSlotLabel}
                </span>
              )}
              {visitedLabel && (
                <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-sf-surface border border-sf-card-border text-sf-on-surface tabular-nums">
                  <Calendar aria-hidden="true" className="w-3 h-3 text-sf-primary" />
                  Trải nghiệm: {visitedLabel}
                </span>
              )}
              {review.resolvedTrustScore >= 75 && (
                <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-emerald-500/10 border border-emerald-500/25 text-emerald-700 dark:text-emerald-400 tabular-nums ml-auto">
                  <ShieldCheck aria-hidden="true" className="w-3 h-3" />
                  Tin cậy cao ({review.resolvedTrustScore}%)
                </span>
              )}
            </div>
          )}
        </div>
      )}

      {/* Row 3: Structured 6-Criterion Score Grid */}
      {criterionScores.length > 0 && (
        <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
          {criterionScores.map((item) => {
            const pct = Math.max(0, Math.min(100, (item.score / 5) * 100));
            return (
              <div
                key={item.key}
                className="px-3 py-2 rounded-xl bg-sf-surface border border-sf-card-border/90 space-y-1.5"
              >
                <div className="flex items-center justify-between gap-2 text-xs">
                  <span className="font-semibold text-sf-on-surface-variant truncate">
                    {item.label}
                  </span>
                  <span className={`font-extrabold tabular-nums shrink-0 ${getScoreTextColor(item.score)}`}>
                    {formatScoreValue(item.score)}/5
                  </span>
                </div>
                <div className="h-1.5 w-full rounded-full bg-sf-soft overflow-hidden">
                  <div
                    className={`h-full rounded-full transition-all ${getScoreBarColor(item.score)}`}
                    style={{ width: `${pct}%` }}
                  />
                </div>
              </div>
            );
          })}
        </div>
      )}

      {/* Row 4: Title + Review Commentary */}
      <div className="space-y-1.5">
        {review.title && review.title.trim() !== primaryDish && (
          <h4 className="text-sm font-bold text-sf-on-surface">{review.title}</h4>
        )}
        <p className="text-sm text-sf-on-surface leading-relaxed whitespace-pre-wrap">
          <span className="font-bold text-sf-on-surface-variant mr-1.5">Nhận xét:</span>
          {review.content}
        </p>
      </div>

      {/* Row 5: Student Tags */}
      {review.cleanTags.length > 0 && (
        <div className="flex flex-wrap gap-1.5">
          {review.cleanTags.map((t) => (
            <span
              key={t}
              className="px-2.5 py-0.5 rounded-full bg-sf-soft border border-sf-card-border/70 text-sf-primary text-[11px] font-semibold"
            >
              #{t}
            </span>
          ))}
        </div>
      )}

      {/* Row 6: Real Food Photo Gallery */}
      {hasRealPhotos && (
        <div className="grid grid-cols-3 sm:grid-cols-4 md:grid-cols-6 gap-2">
          {review.mediaUrls!.map((url, idx) => (
            <button
              key={`${url}-${idx}`}
              type="button"
              onClick={() => onOpenLightbox(url)}
              className="group relative aspect-square rounded-xl overflow-hidden border border-sf-card-border bg-sf-soft focus:outline-none focus:ring-2 focus:ring-sf-primary"
              aria-label={`Xem ảnh món ăn thực tế ${idx + 1}`}
            >
              <img
                src={url}
                alt={`Ảnh món ăn thực tế ${idx + 1}`}
                loading="lazy"
                className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-200"
              />
            </button>
          ))}
        </div>
      )}

      {/* Row 7: Owner Reply */}
      {review.ownerReply && (
        <div className="rounded-2xl bg-sf-soft/80 border border-sf-card-border px-4 py-3 text-xs space-y-1">
          <div className="flex items-center justify-between gap-2">
            <span className="font-bold text-sf-primary">Phản hồi từ Chủ quán</span>
            {review.ownerReplyAt && (
              <span className="text-[11px] text-sf-on-surface-variant tabular-nums">
                {formatDateTime(review.ownerReplyAt)}
              </span>
            )}
          </div>
          <p className="text-sf-on-surface leading-relaxed">{review.ownerReply}</p>
        </div>
      )}

      {/* Row 8: Community Actions + Report Review */}
      <div className="flex flex-wrap items-center justify-between gap-2 pt-2 border-t border-sf-outline-variant/40 text-xs tabular-nums">
        <div className="flex flex-wrap items-center gap-2">
          <button
            type="button"
            onClick={() => onAction('helpful')}
            aria-pressed={Boolean(review.isHelpful)}
            className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full border font-bold transition ${
              review.isHelpful
                ? 'bg-sf-primary border-sf-primary text-sf-on-primary'
                : 'bg-sf-surface border-sf-outline-variant text-sf-on-surface-variant hover:border-sf-primary/60 hover:text-sf-primary'
            }`}
          >
            <ThumbsUp aria-hidden="true" className="w-3.5 h-3.5" />
            Hữu ích ({review.helpfulCount || 0})
          </button>

          <button
            type="button"
            onClick={() => onAction('like')}
            aria-pressed={Boolean(review.isLiked)}
            className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full border font-semibold transition ${
              review.isLiked
                ? 'bg-rose-600 border-rose-600 text-white'
                : 'bg-sf-surface border-sf-outline-variant text-sf-on-surface-variant hover:text-rose-500'
            }`}
          >
            <Heart aria-hidden="true" className={`w-3.5 h-3.5 ${review.isLiked ? 'fill-white' : ''}`} />
            {review.likeCount || 0}
          </button>

          <button
            type="button"
            onClick={onOpenComments}
            className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface-variant font-semibold hover:text-sf-primary hover:border-sf-primary/50 transition"
          >
            <MessageSquare aria-hidden="true" className="w-3.5 h-3.5" />
            Bình luận ({review.commentCount || 0})
          </button>

          <button
            type="button"
            onClick={() => onAction('save')}
            aria-pressed={Boolean(review.isSaved)}
            className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full border font-semibold transition ${
              review.isSaved
                ? 'bg-sf-primary-container border-sf-primary/40 text-sf-on-primary-container'
                : 'bg-sf-surface border-sf-outline-variant text-sf-on-surface-variant hover:text-sf-primary'
            }`}
          >
            <Bookmark aria-hidden="true" className="w-3.5 h-3.5" />
            {review.isSaved ? 'Đã lưu' : 'Lưu'}
          </button>
        </div>

        {!isMine && (
          <button
            type="button"
            disabled={isReported}
            onClick={onReport}
            className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full border text-[11px] font-semibold transition ${
              isReported
                ? 'bg-amber-500/10 border-amber-500/30 text-amber-700 dark:text-amber-400 cursor-default'
                : 'bg-sf-surface border-sf-outline-variant text-sf-on-surface-variant hover:border-rose-500/50 hover:text-rose-600 dark:hover:text-rose-400'
            }`}
          >
            <Flag aria-hidden="true" className="w-3.5 h-3.5" />
            {isReported ? 'Đã báo cáo' : 'Báo cáo'}
          </button>
        )}
      </div>
    </article>
  );
};
