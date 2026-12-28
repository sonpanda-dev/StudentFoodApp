import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Bookmark,
  Check,
  CheckCircle2,
  ChevronRight,
  Clock,
  Coffee,
  Croissant,
  CupSoda,
  Flame,
  GraduationCap,
  Heart,
  IceCreamBowl,
  LogIn,
  MapPin,
  Pizza,
  Sandwich,
  Soup,
  Star,
  Store,
  Tag,
  Utensils,
  UtensilsCrossed,
} from 'lucide-react';
import type { RestaurantSummary } from '../../types/student';
import { AdminCard } from '../UiPrimitives';

export function formatVnd(amount?: number | null): string {
  if (amount == null || Number.isNaN(Number(amount))) return '';
  const n = Number(amount);
  if (n >= 1000) {
    const k = Math.round(n / 1000);
    return `${k.toLocaleString('vi-VN')}K`;
  }
  return `${n.toLocaleString('vi-VN')}đ`;
}

export function formatPriceRange(min?: number, max?: number, avg?: number): string {
  if (min && max) return `${formatVnd(min)} – ${formatVnd(max)}`;
  if (avg) return `~${formatVnd(avg)}/người`;
  if (max) return `Dưới ${formatVnd(max)}`;
  if (min) return `Từ ${formatVnd(min)}`;
  return 'Chưa cập nhật giá';
}

export function formatDistance(distanceKm?: number | null): string {
  if (distanceKm == null || Number.isNaN(Number(distanceKm))) return '';
  if (distanceKm < 1) return `${Math.round(distanceKm * 1000)} m`;
  return `${distanceKm.toFixed(1)} km`;
}

export function getPlaceImage(
  place: Pick<RestaurantSummary, 'coverPhotoUrl' | 'coverUrl' | 'avatarUrl'>
): string {
  return place.coverPhotoUrl || place.coverUrl || place.avatarUrl || '';
}

export function getLiveStatusBadge(place: Pick<RestaurantSummary, 'liveStatus' | 'isOpenNow'>): {
  label: string;
  dotColor: string;
  bg: string;
  color: string;
} {
  if (place.liveStatus === 'SELLING_NOW') {
    return {
      label: 'Đang bán',
      dotColor: '#FFFFFF',
      bg: '#2E7D32',
      color: '#FFFFFF',
    };
  }
  if (place.liveStatus === 'SOLD_OUT') {
    return {
      label: 'Hết món',
      dotColor: '#FFFFFF',
      bg: '#D97706',
      color: '#FFFFFF',
    };
  }
  if (place.liveStatus === 'CLOSED_TODAY') {
    return {
      label: 'Nghỉ hôm nay',
      dotColor: '#FFFFFF',
      bg: '#B91C1C',
      color: '#FFFFFF',
    };
  }
  if (place.isOpenNow === true) {
    return {
      label: 'Đang mở cửa',
      dotColor: '#FFFFFF',
      bg: '#2E7D32',
      color: '#FFFFFF',
    };
  }
  if (place.isOpenNow === false) {
    return {
      label: 'Đóng cửa',
      dotColor: '#FFFFFF',
      bg: '#B91C1C',
      color: '#FFFFFF',
    };
  }
  return {
    label: 'Đang mở',
    dotColor: '#FFFFFF',
    bg: '#2E7D32',
    color: '#FFFFFF',
  };
}

/**
 * Section Header: signature vertical accent bar + bold editorial title + optional subtitle & action link
 */
export const AndroidSectionHeader: React.FC<{
  title: string;
  subtitle?: string;
  actionLabel?: string;
  actionTo?: string;
  onActionClick?: () => void;
}> = ({ title, subtitle, actionLabel, actionTo, onActionClick }) => (
  <div className="flex items-end justify-between gap-3">
    <div className="min-w-0 space-y-0.5">
      <h2 className="flex items-center gap-2.5 text-base sm:text-lg lg:text-[20px] font-extrabold text-sf-on-surface tracking-[-0.015em] leading-snug">
        <span aria-hidden="true" className="sf-section-bar" />
        <span>{title}</span>
      </h2>
      {subtitle && (
        <p className="text-xs sm:text-[13px] text-sf-on-surface-variant pl-[14px] leading-relaxed">
          {subtitle}
        </p>
      )}
    </div>
    {actionLabel && actionTo ? (
      <Link
        to={actionTo}
        className="group inline-flex items-center gap-1 px-3 py-1.5 rounded-full text-xs font-bold text-sf-primary bg-sf-soft/75 hover:bg-sf-primary-container/80 border border-sf-card-border/70 shrink-0 transition"
      >
        <span>{actionLabel}</span>
        <ChevronRight
          aria-hidden="true"
          className="w-3.5 h-3.5 group-hover:translate-x-0.5 transition-transform"
        />
      </Link>
    ) : actionLabel && onActionClick ? (
      <button
        type="button"
        onClick={onActionClick}
        className="group inline-flex items-center gap-1 px-3 py-1.5 rounded-full text-xs font-bold text-sf-primary bg-sf-soft/75 hover:bg-sf-primary-container/80 border border-sf-card-border/70 shrink-0 transition"
      >
        <span>{actionLabel}</span>
        <ChevronRight
          aria-hidden="true"
          className="w-3.5 h-3.5 group-hover:translate-x-0.5 transition-transform"
        />
      </button>
    ) : null}
  </div>
);

/**
 * Crisp food category icon resolver matching Android HomeCategorySection
 */
export const CategoryIcon: React.FC<{ name: string; className?: string }> = ({
  name,
  className = 'w-6 h-6',
}) => {
  const n = name.toLowerCase();
  if (n.includes('trà sữa') || n.includes('đồ uống') || n.includes('nước')) {
    return <CupSoda aria-hidden="true" className={className} />;
  }
  if (n.includes('cafe') || n.includes('cà phê')) {
    return <Coffee aria-hidden="true" className={className} />;
  }
  if (n.includes('lẩu') || n.includes('nướng')) {
    return <Flame aria-hidden="true" className={className} />;
  }
  if (n.includes('gà') || n.includes('fast') || n.includes('pizza') || n.includes('burger')) {
    return <Pizza aria-hidden="true" className={className} />;
  }
  if (n.includes('chè') || n.includes('tráng miệng') || n.includes('kem')) {
    return <IceCreamBowl aria-hidden="true" className={className} />;
  }
  if (n.includes('bún') || n.includes('phở') || n.includes('mì') || n.includes('cháo')) {
    return <Soup aria-hidden="true" className={className} />;
  }
  if (n.includes('bánh mì') || n.includes('bữa sáng') || n.includes('xôi')) {
    return <Croissant aria-hidden="true" className={className} />;
  }
  if (n.includes('ăn vặt') || n.includes('vỉa hè')) {
    return <Sandwich aria-hidden="true" className={className} />;
  }
  if (n.includes('cơm')) {
    return <Utensils aria-hidden="true" className={className} />;
  }
  return <UtensilsCrossed aria-hidden="true" className={className} />;
};

/**
 * Refined, theme-harmonized storefront placeholder when a restaurant has no photo or image fails to load
 */
export const PlaceNoPhotoArtwork: React.FC<{ compact?: boolean }> = ({ compact = false }) => (
  <div className="w-full h-full relative bg-gradient-to-br from-sf-soft via-sf-surface-variant to-sf-primary-container/65 flex flex-col items-center justify-center select-none p-3 overflow-hidden">
    <div
      aria-hidden="true"
      className="pointer-events-none absolute -right-6 -bottom-6 w-24 h-24 rounded-full bg-sf-primary/10"
    />
    <div
      className={`relative rounded-2xl bg-sf-surface/95 border border-sf-card-border/80 text-sf-primary flex items-center justify-center shadow-sm ${
        compact ? 'w-11 h-11' : 'w-14 h-14'
      }`}
    >
      <Store aria-hidden="true" className={compact ? 'w-5 h-5' : 'w-7 h-7'} />
    </div>
    {!compact && (
      <span className="relative mt-2 px-2.5 py-0.5 rounded-full bg-sf-surface/90 border border-sf-outline-variant/60 text-sf-on-surface-variant text-[11px] font-semibold">
        Chưa có ảnh quán
      </span>
    )}
  </div>
);

const SafePlaceImage: React.FC<{
  src: string;
  alt: string;
  compact?: boolean;
  className?: string;
}> = ({ src, alt, compact = false, className = 'w-full h-full object-cover' }) => {
  const [failed, setFailed] = useState(false);
  if (!src || failed) {
    return <PlaceNoPhotoArtwork compact={compact} />;
  }
  return (
    <img
      src={src}
      alt={alt}
      loading="lazy"
      onError={() => setFailed(true)}
      className={className}
    />
  );
};

/**
 * Horizontal Place Card (used on mobile lists & Nearby split panel)
 */
export const StudentPlaceHorizontalCard: React.FC<{
  place: RestaurantSummary;
  onClick?: () => void;
  selected?: boolean;
}> = ({ place, onClick, selected = false }) => {
  const img = getPlaceImage(place);
  const status = getLiveStatusBadge(place);
  const priceText = formatPriceRange(place.priceMin, place.priceMax, place.avgPricePerPerson);
  const distText = formatDistance(place.distanceKm);

  const inner = (
    <div
      className={`group flex items-center gap-3.5 p-3 rounded-2xl bg-sf-surface border transition-all duration-200 ${
        selected
          ? 'border-sf-primary bg-sf-soft/45 shadow-sm'
          : 'border-sf-outline-variant/75 hover:border-sf-primary/45 hover:shadow-md'
      }`}
    >
      {/* Left Square Thumbnail with live status pill & check-in badge */}
      <div className="relative w-[96px] h-[96px] rounded-xl overflow-hidden shrink-0 bg-sf-surface-variant">
        <SafePlaceImage
          src={img}
          alt={place.name}
          compact
          className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
        />
        <span
          className="absolute top-1.5 left-1.5 inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-bold shadow-sm max-w-[84px] truncate"
          style={{ backgroundColor: status.bg, color: status.color }}
        >
          <span
            aria-hidden="true"
            className="w-1.5 h-1.5 rounded-full shrink-0"
            style={{ backgroundColor: status.dotColor }}
          />
          <span className="truncate">{status.label}</span>
        </span>
        {(place.checkInCount ?? 0) > 0 && (
          <span className="absolute bottom-1.5 right-1.5 inline-flex items-center gap-0.5 px-1.5 py-0.5 rounded-full bg-black/70 backdrop-blur-sm text-white text-[10px] font-bold tabular-nums">
            <Check aria-hidden="true" className="w-2.5 h-2.5" />
            {place.checkInCount}
          </span>
        )}
      </div>

      {/* Right Content */}
      <div className="min-w-0 flex-1 space-y-1.5">
        <div className="flex items-start justify-between gap-1.5">
          <h3 className="text-sm font-bold text-sf-on-surface line-clamp-1 group-hover:text-sf-primary transition-colors">
            {place.name}
          </h3>
          {place.isVerified && (
            <CheckCircle2
              aria-label="Quán đã xác minh"
              className="w-4 h-4 text-sf-primary shrink-0 mt-0.5"
            />
          )}
        </div>

        <p className="text-xs text-sf-on-surface-variant line-clamp-1">
          {place.address || place.landmarkHint || place.district || 'Đang cập nhật địa chỉ'}
        </p>

        <div className="flex items-center justify-between gap-2 text-xs tabular-nums">
          <span className="inline-flex items-center gap-1 font-bold text-sf-on-surface">
            <Star aria-hidden="true" className="w-3.5 h-3.5 fill-amber-400 text-amber-500" />
            {Number(place.rating || 4.0).toFixed(1).replace('.', ',')}
            <span className="font-medium text-sf-on-surface-variant">
              ({place.totalReviews || 0})
            </span>
          </span>
          {distText && (
            <span className="inline-flex items-center gap-0.5 font-semibold text-sf-on-surface-variant shrink-0">
              <MapPin aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
              {distText}
            </span>
          )}
        </div>

        <p className="text-[13px] font-extrabold text-sf-primary truncate tabular-nums">
          {priceText}
        </p>
      </div>
    </div>
  );

  if (onClick) {
    return (
      <button type="button" onClick={onClick} className="w-full text-left block">
        {inner}
      </button>
    );
  }

  return (
    <Link to={`/student/place/${place.placeId}`} className="block">
      {inner}
    </Link>
  );
};

/**
 * Editorial Vertical Place Card (used in carousels & desktop grids)
 */
export const StudentPlaceCard: React.FC<{
  place: RestaurantSummary;
  compact?: boolean;
  onFavoriteToggle?: (place: RestaurantSummary) => void;
  isFavorited?: boolean;
}> = ({ place, compact = false, onFavoriteToggle, isFavorited }) => {
  const img = getPlaceImage(place);
  const status = getLiveStatusBadge(place);
  const priceText = formatPriceRange(place.priceMin, place.priceMax, place.avgPricePerPerson);
  const distText = formatDistance(place.distanceKm);

  return (
    <article className="group h-full rounded-[22px] bg-sf-surface border border-sf-outline-variant/75 overflow-hidden hover:border-sf-primary/45 hover:shadow-[0_14px_30px_-14px_rgba(0,0,0,0.18)] dark:hover:shadow-[0_14px_30px_-14px_rgba(0,0,0,0.65)] transition-all duration-200 flex flex-col">
      <div
        className={`relative overflow-hidden bg-sf-surface-variant ${
          compact ? 'aspect-[16/10]' : 'aspect-[16/10]'
        }`}
      >
        <Link to={`/student/place/${place.placeId}`} className="block w-full h-full">
          <SafePlaceImage
            src={img}
            alt={place.name}
            compact={compact}
            className="w-full h-full object-cover group-hover:scale-[1.04] transition-transform duration-300"
          />
        </Link>

        {/* Subtle bottom scrim for legibility when active deal ribbon or photo overlays exist */}
        {img && (
          <div
            aria-hidden="true"
            className="pointer-events-none absolute inset-x-0 bottom-0 h-14 bg-gradient-to-t from-black/55 via-black/15 to-transparent"
          />
        )}

        {/* Top-left status & spot type pills */}
        <div className="absolute top-2.5 left-2.5 flex flex-wrap gap-1.5 pointer-events-none">
          <span
            className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[11px] font-bold shadow-sm"
            style={{ backgroundColor: status.bg, color: status.color }}
          >
            <span
              aria-hidden="true"
              className="w-1.5 h-1.5 rounded-full"
              style={{ backgroundColor: status.dotColor }}
            />
            {status.label}
          </span>
          {(place.spotType === 'STREET_STALL' || place.spotType === 'MOBILE_CART') && (
            <span className="px-2 py-0.5 rounded-full text-[11px] font-bold bg-amber-600 text-white shadow-sm">
              Vỉa hè
            </span>
          )}
        </div>

        {/* Favorite button (accessible >= 36px hit target) */}
        {onFavoriteToggle && (
          <button
            type="button"
            aria-label={isFavorited ? `Bỏ lưu ${place.name}` : `Lưu quán ${place.name}`}
            aria-pressed={Boolean(isFavorited)}
            onClick={(e) => {
              e.preventDefault();
              e.stopPropagation();
              onFavoriteToggle(place);
            }}
            className="absolute top-2.5 right-2.5 w-9 h-9 rounded-full bg-sf-surface/92 backdrop-blur-md border border-black/5 dark:border-white/10 flex items-center justify-center text-sf-on-surface hover:scale-105 active:scale-95 transition shadow-sm"
          >
            <Heart
              aria-hidden="true"
              className={`w-4 h-4 transition-colors ${
                isFavorited ? 'fill-rose-500 text-rose-500' : 'text-sf-on-surface-variant'
              }`}
            />
          </button>
        )}

        {/* Active Deal Ribbon */}
        {place.activeDeal && (
          <div className="absolute bottom-2.5 left-2.5 right-2.5 pointer-events-none">
            <div className="inline-flex items-center gap-1.5 max-w-full px-2.5 py-1 rounded-full sf-gradient-btn text-white text-[11px] font-bold shadow-sm">
              <Tag aria-hidden="true" className="w-3 h-3 shrink-0" />
              <span className="truncate">{place.activeDeal.title}</span>
            </div>
          </div>
        )}
      </div>

      <Link
        to={`/student/place/${place.placeId}`}
        className="p-3.5 sm:p-4 flex-1 flex flex-col justify-between gap-3"
      >
        <div className="space-y-1">
          <div className="flex items-start justify-between gap-1.5">
            <h3 className="text-[15px] font-bold text-sf-on-surface line-clamp-1 group-hover:text-sf-primary transition-colors leading-snug">
              {place.name}
            </h3>
            {place.isVerified && (
              <CheckCircle2
                aria-label="Quán đã xác minh"
                className="w-4 h-4 text-sf-primary shrink-0 mt-0.5"
              />
            )}
          </div>
          <p className="text-xs text-sf-on-surface-variant line-clamp-1 leading-relaxed">
            {place.address || place.landmarkHint || place.district || 'Đang cập nhật địa chỉ'}
          </p>
        </div>

        <div className="space-y-2.5 pt-2.5 border-t border-sf-outline-variant/55">
          <div className="flex items-center justify-between gap-2 text-xs tabular-nums">
            <span className="inline-flex items-center gap-1 font-bold text-sf-on-surface">
              <Star aria-hidden="true" className="w-3.5 h-3.5 fill-amber-400 text-amber-500" />
              <span>{Number(place.rating || 4.0).toFixed(1).replace('.', ',')}</span>
              <span className="font-medium text-sf-on-surface-variant">
                ({place.totalReviews || 0})
              </span>
            </span>
            {distText && (
              <span className="inline-flex items-center gap-1 font-semibold text-sf-on-surface-variant">
                <MapPin aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                {distText}
              </span>
            )}
          </div>

          <div className="flex items-center justify-between gap-2">
            <span className="text-[13px] font-extrabold text-sf-primary truncate tabular-nums">
              {priceText}
            </span>
            <div className="flex items-center gap-1 shrink-0">
              {place.universityShortName && (
                <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-sf-soft text-sf-primary text-[11px] font-bold">
                  <GraduationCap aria-hidden="true" className="w-3 h-3" />
                  {place.universityShortName}
                </span>
              )}
              {place.is24h && (
                <span className="inline-flex items-center gap-0.5 px-2 py-0.5 rounded-full bg-sf-surface-variant text-sf-on-surface-variant text-[11px] font-semibold">
                  <Clock aria-hidden="true" className="w-3 h-3" /> 24h
                </span>
              )}
            </div>
          </div>
        </div>
      </Link>
    </article>
  );
};

export const StudentGuestLoginCard: React.FC<{
  title?: string;
  description?: string;
  redirect?: string;
}> = ({
  title = 'Đăng nhập để trải nghiệm trọn vẹn SFood',
  description = 'Lưu quán yêu thích, săn ưu đãi, viết đánh giá tích điểm đổi danh hiệu, rủ bạn đi ăn cùng và tham gia cộng đồng sinh viên.',
  redirect = '/student',
}) => (
  <AdminCard className="p-8 text-center max-w-md mx-auto space-y-4 mt-4">
    <div className="w-16 h-16 rounded-full bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center mx-auto">
      <Bookmark aria-hidden="true" className="w-7 h-7" />
    </div>
    <div className="space-y-1.5">
      <h2 className="text-base font-extrabold text-sf-on-surface">{title}</h2>
      <p className="text-xs text-sf-on-surface-variant leading-relaxed">{description}</p>
    </div>
    <div className="flex flex-col sm:flex-row items-center justify-center gap-2.5 pt-1">
      <Link
        to={`/login?redirect=${encodeURIComponent(redirect)}`}
        className="w-full sm:w-auto inline-flex items-center justify-center gap-2 px-6 py-3 rounded-full sf-gradient-btn text-white text-xs font-bold transition"
      >
        <LogIn aria-hidden="true" className="w-4 h-4" /> Đăng nhập ngay
      </Link>
      <Link
        to={`/login?mode=register&redirect=${encodeURIComponent(redirect)}`}
        className="w-full sm:w-auto inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded-full border border-sf-card-border bg-sf-soft text-sf-primary text-xs font-bold hover:opacity-90 transition"
      >
        Tạo tài khoản Sinh viên
      </Link>
    </div>
  </AdminCard>
);
