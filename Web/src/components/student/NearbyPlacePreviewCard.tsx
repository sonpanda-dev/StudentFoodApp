import React from 'react';
import { Link } from 'react-router-dom';
import {
  BadgeCheck,
  Clock,
  ExternalLink,
  Flame,
  MapPin,
  MessageSquareQuote,
  Navigation,
  Radio,
  Scale,
  Share2,
  Star,
  Store,
  Truck,
  Utensils,
  Wallet,
  X,
} from 'lucide-react';
import type { MapPlacePreview } from '../../types/student';
import {
  evaluateReliableOpenStatus,
  formatVndPrice,
  resolveEffectiveAveragePrice,
} from '../../utils/nearbyMapHelpers';
import {
  formatDistance,
  formatPriceRange,
  getLiveStatusBadge,
  PlaceNoPhotoArtwork,
} from './PlaceCard';

interface NearbyPlacePreviewCardProps {
  preview: MapPlacePreview;
  loadingDetails: boolean;
  anchorLabel: string;
  isCampusMode: boolean;
  reportingStatus: boolean;
  onReportLiveStatus: (status: 'SELLING_NOW' | 'SOLD_OUT' | 'CLOSED_TODAY') => void;
  onShare: () => void;
  onClose: () => void;
}

const DINING_MODE_LABELS: Record<string, string> = {
  DINE_IN: 'Ăn tại quán',
  TAKEAWAY: 'Mang về',
  DELIVERY: 'Giao hàng',
};

export const NearbyPlacePreviewCard: React.FC<NearbyPlacePreviewCardProps> = ({
  preview,
  loadingDetails,
  anchorLabel,
  isCampusMode,
  reportingStatus,
  onReportLiveStatus,
  onShare,
  onClose,
}) => {
  const openEval = evaluateReliableOpenStatus(preview);
  const liveBadge = preview.liveStatus
    ? getLiveStatusBadge({ isOpenNow: preview.isOpenNow ?? undefined, liveStatus: preview.liveStatus })
    : null;
  const avgPrice = resolveEffectiveAveragePrice(preview);
  const priceRangeText = formatPriceRange(preview.priceMin, preview.priceMax, avgPrice);
  const heroPhoto = preview.coverPhotoUrl || preview.foodPhotos[0] || '';
  const compareDishQuery = preview.featuredDishes[0]?.name || preview.cuisine || preview.name;

  const openBadgeClass =
    openEval.status === 'OPEN'
      ? 'bg-emerald-600/95 text-white border-emerald-400/40'
      : openEval.status === 'CLOSED'
      ? 'bg-rose-600/95 text-white border-rose-400/40'
      : 'bg-slate-800/85 text-slate-100 border-white/15';

  const openDotClass =
    openEval.status === 'OPEN'
      ? 'bg-emerald-300'
      : openEval.status === 'CLOSED'
      ? 'bg-rose-300'
      : 'bg-slate-400';

  return (
    <div
      role="region"
      aria-label={`Xem nhanh quán ${preview.name}`}
      className="pointer-events-auto w-full lg:w-[420px] max-h-[78vh] lg:max-h-[calc(100vh-110px)] rounded-t-[28px] lg:rounded-3xl bg-sf-surface border border-sf-outline-variant/80 shadow-[0_18px_48px_rgba(15,23,42,0.28)] flex flex-col overflow-hidden"
    >
      {/* Hero Image + Floating Status / Close */}
      <div className="relative h-36 sm:h-40 w-full shrink-0 overflow-hidden bg-sf-surface-variant">
        {heroPhoto ? (
          <img
            src={heroPhoto}
            alt={preview.name}
            className="w-full h-full object-cover"
          />
        ) : (
          <div className="w-full h-full pb-10 flex items-center justify-center bg-gradient-to-br from-sf-surface-variant via-sf-surface to-sf-soft">
            <PlaceNoPhotoArtwork compact />
          </div>
        )}

        <div className="pointer-events-none absolute inset-0 bg-gradient-to-t from-black/75 via-black/20 to-black/30" />

        {/* Top Row: Reliable Open Status + Spot Type + Actions */}
        <div className="absolute top-3 inset-x-3 flex items-start justify-between gap-2">
          <div className="flex flex-wrap items-center gap-1.5 min-w-0">
            <span
              className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[11px] font-bold border backdrop-blur-md shadow-sm ${openBadgeClass}`}
            >
              <span className={`w-1.5 h-1.5 rounded-full ${openDotClass}`} />
              {openEval.label}
            </span>

            {preview.spotType === 'STREET_STALL' && (
              <span className="inline-flex items-center gap-1 px-2 py-1 rounded-full text-[11px] font-bold bg-amber-500/95 text-slate-950 shadow-sm">
                <Store aria-hidden="true" className="w-3 h-3" />
                Vỉa hè
              </span>
            )}
            {preview.spotType === 'MOBILE_CART' && (
              <span className="inline-flex items-center gap-1 px-2 py-1 rounded-full text-[11px] font-bold bg-amber-500/95 text-slate-950 shadow-sm">
                <Truck aria-hidden="true" className="w-3 h-3" />
                Xe đẩy
              </span>
            )}
          </div>

          <div className="flex items-center gap-1.5 shrink-0">
            <button
              type="button"
              onClick={onShare}
              aria-label="Chia sẻ quán ăn"
              className="w-8 h-8 rounded-full bg-black/55 hover:bg-black/75 text-white backdrop-blur-md flex items-center justify-center transition"
            >
              <Share2 aria-hidden="true" className="w-4 h-4" />
            </button>
            <button
              type="button"
              onClick={onClose}
              aria-label="Đóng thẻ xem nhanh"
              className="w-8 h-8 rounded-full bg-black/55 hover:bg-black/75 text-white backdrop-blur-md flex items-center justify-center transition"
            >
              <X aria-hidden="true" className="w-4 h-4" />
            </button>
          </div>
        </div>

        {/* Bottom Overlay: Restaurant Name + Rating */}
        <div className="absolute bottom-2.5 inset-x-3 flex items-end justify-between gap-2">
          <div className="min-w-0">
            <h2 className="text-base font-extrabold text-white leading-snug line-clamp-1 drop-shadow">
              {preview.name}
            </h2>
            <p className="text-[11px] text-white/85 flex items-center gap-1 line-clamp-1 mt-0.5">
              <MapPin aria-hidden="true" className="w-3 h-3 shrink-0" />
              <span className="truncate">
                {preview.landmarkHint || preview.address || 'Chưa cập nhật địa chỉ'}
              </span>
            </p>
          </div>

          <div className="shrink-0 inline-flex items-center gap-1 px-2.5 py-1 rounded-xl bg-black/65 backdrop-blur-md text-white text-xs font-extrabold tabular-nums border border-white/15">
            <Star aria-hidden="true" className="w-3.5 h-3.5 fill-amber-400 text-amber-400" />
            {Number(preview.rating || 0).toFixed(1)}
            <span className="text-[10px] font-medium text-white/75">
              ({preview.totalReviews ?? 0})
            </span>
          </div>
        </div>
      </div>

      {/* Scrollable Body: Price + Hours + Featured Dishes & Photos + Reviews */}
      <div className="flex-1 min-h-0 overflow-y-auto px-4 py-3.5 space-y-4">
        {/* Core Student Strip: Average Price + Distance + Operating Hours */}
        <div className="grid grid-cols-2 gap-2">
          <div className="rounded-2xl bg-sf-soft border border-sf-card-border px-3 py-2.5">
            <div className="flex items-center gap-1.5 text-[11px] font-semibold text-sf-on-surface-variant">
              <Wallet aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
              <span>Giá trung bình SV</span>
            </div>
            <p className="text-base font-extrabold text-sf-primary tabular-nums mt-0.5">
              {avgPrice ? `~${formatVndPrice(avgPrice)}` : priceRangeText}
            </p>
            <p className="text-[11px] text-sf-on-surface-variant tabular-nums truncate">
              {preview.avgSpentFromReviews
                ? `SV thực trả TB: ${formatVndPrice(preview.avgSpentFromReviews)}`
                : priceRangeText}
            </p>
          </div>

          <div className="rounded-2xl bg-sf-surface-variant/55 border border-sf-outline-variant/60 px-3 py-2.5">
            <div className="flex items-center gap-1.5 text-[11px] font-semibold text-sf-on-surface-variant">
              <Clock aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
              <span>Giờ mở & Khoảng cách</span>
            </div>
            <p className="text-sm font-extrabold text-sf-on-surface tabular-nums mt-0.5 truncate">
              {preview.distanceKm != null ? formatDistance(preview.distanceKm) : 'Gần đây'}
              {isCampusMode ? ` · ${anchorLabel}` : ''}
            </p>
            <p className="text-[11px] text-sf-on-surface-variant tabular-nums truncate">
              {openEval.hasReliableHours
                ? openEval.hoursText || openEval.label
                : 'Chưa có giờ mở cửa tin cậy'}
            </p>
          </div>
        </div>

        {/* Active Student Deal if any */}
        {preview.activeDeal && (
          <div className="rounded-2xl bg-amber-500/10 border border-amber-500/30 px-3 py-2 flex items-center gap-2">
            <Flame aria-hidden="true" className="w-4 h-4 text-amber-600 dark:text-amber-400 shrink-0" />
            <p className="text-xs font-bold text-amber-800 dark:text-amber-300 line-clamp-1">
              Ưu đãi SV: {preview.activeDeal.title}
            </p>
          </div>
        )}

        {/* Section 1: Món nổi bật & Ảnh món ăn */}
        <section className="space-y-2">
          <div className="flex items-center justify-between gap-2">
            <h3 className="text-xs font-extrabold uppercase tracking-wider text-sf-on-surface-variant flex items-center gap-1.5">
              <Utensils aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
              Món nổi bật & Ảnh món
            </h3>
            {preview.featuredDishes.length > 0 && (
              <Link
                to={`/student/compare?dish=${encodeURIComponent(compareDishQuery)}`}
                className="inline-flex items-center gap-1 text-[11px] font-bold text-sf-primary hover:underline"
              >
                <Scale aria-hidden="true" className="w-3 h-3" />
                So sánh giá
              </Link>
            )}
          </div>

          {loadingDetails && preview.featuredDishes.length === 0 ? (
            <div className="flex gap-2.5 overflow-hidden">
              {[0, 1, 2].map((idx) => (
                <div
                  key={idx}
                  className="w-36 h-24 rounded-2xl bg-sf-surface-variant/70 animate-pulse shrink-0"
                />
              ))}
            </div>
          ) : preview.featuredDishes.length > 0 ? (
            <div className="flex gap-2.5 overflow-x-auto no-scrollbar pb-1">
              {preview.featuredDishes.slice(0, 6).map((dish) => (
                <div
                  key={dish.itemId}
                  className="w-36 shrink-0 rounded-2xl border border-sf-outline-variant/70 bg-sf-surface overflow-hidden flex flex-col"
                >
                  <div className="relative h-20 w-full bg-sf-surface-variant">
                    {dish.photoUrl ? (
                      <img
                        src={dish.photoUrl}
                        alt={dish.name}
                        loading="lazy"
                        className="w-full h-full object-cover"
                      />
                    ) : (
                      <div className="w-full h-full flex items-center justify-center text-sf-on-surface-variant/60">
                        <Utensils aria-hidden="true" className="w-5 h-5" />
                      </div>
                    )}
                    {dish.isSignature && (
                      <span className="absolute top-1.5 left-1.5 px-1.5 py-0.5 rounded-md bg-black/70 text-amber-300 text-[10px] font-bold backdrop-blur-sm">
                        Đặc sắc
                      </span>
                    )}
                  </div>
                  <div className="p-2 flex flex-col justify-between flex-1 gap-1">
                    <p className="text-xs font-bold text-sf-on-surface line-clamp-1">{dish.name}</p>
                    <div className="flex items-center justify-between gap-1">
                      <span className="text-xs font-extrabold text-sf-primary tabular-nums">
                        {dish.price ? formatVndPrice(dish.price) : 'Liên hệ'}
                      </span>
                      <Link
                        to={`/student/compare?dish=${encodeURIComponent(dish.name)}`}
                        aria-label={`So sánh giá món ${dish.name}`}
                        className="p-1 rounded-lg hover:bg-sf-surface-variant text-sf-on-surface-variant hover:text-sf-primary transition"
                      >
                        <Scale aria-hidden="true" className="w-3 h-3" />
                      </Link>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          ) : preview.foodPhotos.length > 1 ? (
            <div className="flex gap-2 overflow-x-auto no-scrollbar pb-1">
              {preview.foodPhotos.slice(0, 6).map((url, idx) => (
                <img
                  key={`${url}-${idx}`}
                  src={url}
                  alt={`Ảnh món tại ${preview.name}`}
                  loading="lazy"
                  className="w-24 h-20 rounded-xl object-cover border border-sf-outline-variant/60 shrink-0"
                />
              ))}
            </div>
          ) : (
            <div className="rounded-2xl border border-dashed border-sf-outline-variant px-3 py-2.5 text-xs text-sf-on-surface-variant">
              Quán chưa cập nhật danh sách món nổi bật. Bạn có thể xem chi tiết hoặc đóng góp thực đơn.
            </div>
          )}
        </section>

        {/* Section 2: Review thực tế từ sinh viên */}
        <section className="space-y-2">
          <div className="flex items-center justify-between gap-2">
            <h3 className="text-xs font-extrabold uppercase tracking-wider text-sf-on-surface-variant flex items-center gap-1.5">
              <MessageSquareQuote aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
              Review thực tế từ sinh viên
            </h3>
            <Link
              to={`/student/place/${preview.placeId}#reviews`}
              className="text-[11px] font-bold text-sf-primary hover:underline"
            >
              Xem tất cả ({preview.totalReviews ?? 0})
            </Link>
          </div>

          {loadingDetails && preview.recentReviews.length === 0 ? (
            <div className="space-y-2">
              <div className="h-20 rounded-2xl bg-sf-surface-variant/70 animate-pulse" />
            </div>
          ) : preview.recentReviews.length > 0 ? (
            <div className="space-y-2">
              {preview.recentReviews.slice(0, 2).map((rv) => (
                <div
                  key={rv.reviewId}
                  className="rounded-2xl border border-sf-outline-variant/70 bg-sf-surface-variant/35 p-2.5 flex items-start gap-2.5"
                >
                  <div className="flex-1 min-w-0 space-y-1">
                    <div className="flex flex-wrap items-center gap-1.5">
                      <span className="text-xs font-bold text-sf-on-surface truncate max-w-[130px]">
                        {rv.authorName}
                      </span>
                      {rv.universityShortName && (
                        <span className="px-1.5 py-0.5 rounded-md bg-sf-soft text-sf-primary text-[10px] font-bold">
                          {rv.universityShortName}
                        </span>
                      )}
                      {rv.verifiedCheckin && (
                        <span className="inline-flex items-center gap-0.5 text-[10px] font-bold text-emerald-600 dark:text-emerald-400">
                          <BadgeCheck aria-hidden="true" className="w-3 h-3" />
                          Đã ăn
                        </span>
                      )}
                    </div>

                    <div className="flex flex-wrap items-center gap-1.5 text-[11px] tabular-nums">
                      <span className="inline-flex items-center gap-0.5 font-extrabold text-amber-600 dark:text-amber-400">
                        <Star aria-hidden="true" className="w-3 h-3 fill-current" />
                        {Number(rv.rating || 0).toFixed(1)}
                      </span>
                      {rv.spentAmount != null && rv.spentAmount > 0 && (
                        <span className="px-1.5 py-0.5 rounded-md bg-emerald-500/12 text-emerald-700 dark:text-emerald-300 font-bold">
                          Trả {formatVndPrice(rv.spentAmount)}
                        </span>
                      )}
                      {rv.portionRating != null && rv.portionRating > 0 && (
                        <span className="px-1.5 py-0.5 rounded-md bg-sf-surface text-sf-on-surface-variant border border-sf-outline-variant/60 font-semibold">
                          Khẩu phần {Number(rv.portionRating).toFixed(1)}/5
                        </span>
                      )}
                      {rv.diningMode && DINING_MODE_LABELS[rv.diningMode] && (
                        <span className="text-sf-on-surface-variant">
                          · {DINING_MODE_LABELS[rv.diningMode]}
                        </span>
                      )}
                    </div>

                    {rv.content && (
                      <p className="text-xs text-sf-on-surface/90 leading-relaxed line-clamp-2">
                        {rv.content}
                      </p>
                    )}
                  </div>

                  {rv.photoUrl && (
                    <img
                      src={rv.photoUrl}
                      alt="Ảnh món thực tế sinh viên chụp"
                      loading="lazy"
                      className="w-14 h-14 rounded-xl object-cover shrink-0 border border-sf-outline-variant/60"
                    />
                  )}
                </div>
              ))}
            </div>
          ) : (
            <div className="rounded-2xl border border-dashed border-sf-outline-variant px-3 py-2.5 flex items-center justify-between gap-2">
              <p className="text-xs text-sf-on-surface-variant leading-snug">
                {(preview.totalReviews ?? 0) > 0
                  ? `Đã có ${preview.totalReviews} lượt chấm điểm tổng hợp · Chưa có bài review chi tiết mới.`
                  : 'Chưa có review sinh viên cho quán này.'}
              </p>
              <Link
                to={`/student/place/${preview.placeId}#reviews`}
                className="shrink-0 text-xs font-bold text-sf-primary hover:underline whitespace-nowrap"
              >
                Viết đánh giá
              </Link>
            </div>
          )}
        </section>

        {/* Compact Live Community Status (Waze-style) */}
        <div className="rounded-2xl bg-sf-surface-variant/45 border border-sf-outline-variant/60 p-2.5 space-y-2">
          <div className="flex items-center justify-between gap-2">
            <span className="text-[11px] font-bold text-sf-on-surface flex items-center gap-1.5">
              <Radio aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
              Cập nhật trực tiếp từ SV
            </span>
            {liveBadge && (
              <span
                className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-bold"
                style={{ backgroundColor: liveBadge.bg, color: liveBadge.color }}
              >
                <span
                  className="w-1.5 h-1.5 rounded-full"
                  style={{ backgroundColor: liveBadge.dotColor }}
                />
                {liveBadge.label}
              </span>
            )}
          </div>
          <div className="grid grid-cols-3 gap-1.5">
            {(
              [
                { code: 'SELLING_NOW', label: 'Đang bán' },
                { code: 'SOLD_OUT', label: 'Sắp hết' },
                { code: 'CLOSED_TODAY', label: 'Nghỉ bán' },
              ] as const
            ).map((btn) => (
              <button
                key={btn.code}
                type="button"
                disabled={reportingStatus}
                onClick={() => onReportLiveStatus(btn.code)}
                className={`py-1.5 px-2 rounded-xl text-[11px] font-bold border transition disabled:opacity-50 ${
                  preview.liveStatus === btn.code
                    ? 'border-sf-primary bg-sf-primary-container text-sf-primary'
                    : 'border-sf-outline-variant bg-sf-surface text-sf-on-surface hover:border-sf-primary/50'
                }`}
              >
                {btn.label}
              </button>
            ))}
          </div>
        </div>
      </div>

      {/* Bottom Sticky Action Bar */}
      <div className="px-3.5 sm:px-4 py-3 border-t border-sf-outline-variant/70 bg-sf-surface flex items-center gap-2 shrink-0">
        {preview.latitude != null && preview.longitude != null && (
          <a
            href={`https://www.google.com/maps/dir/?api=1&destination=${preview.latitude},${preview.longitude}`}
            target="_blank"
            rel="noreferrer"
            className="inline-flex items-center justify-center gap-1.5 h-10 px-3 rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface text-xs font-bold hover:border-sf-primary hover:text-sf-primary transition shrink-0 whitespace-nowrap"
          >
            <Navigation aria-hidden="true" className="w-3.5 h-3.5 shrink-0" />
            Chỉ đường
          </a>
        )}
        <Link
          to={`/student/compare?dish=${encodeURIComponent(compareDishQuery)}`}
          className="inline-flex items-center justify-center gap-1.5 h-10 px-2.5 sm:px-3 rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface text-xs font-bold hover:border-sf-primary hover:text-sf-primary transition shrink-0 whitespace-nowrap"
        >
          <Scale aria-hidden="true" className="w-3.5 h-3.5 shrink-0" />
          So sánh
        </Link>
        <Link
          to={`/student/place/${preview.placeId}`}
          className="flex-1 min-w-0 inline-flex items-center justify-center gap-1.5 h-10 px-3 sm:px-4 rounded-xl sf-gradient-btn text-white text-xs font-extrabold shadow-sm hover:opacity-95 transition whitespace-nowrap"
        >
          Xem chi tiết
          <ExternalLink aria-hidden="true" className="w-3.5 h-3.5 shrink-0" />
        </Link>
      </div>
    </div>
  );
};
