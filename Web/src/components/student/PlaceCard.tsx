import React from 'react';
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
 * Android-style Section Header: vertical 4px primary bar + bold title + optional action link
 */
export const AndroidSectionHeader: React.FC<{
  title: string;
  actionLabel?: string;
  actionTo?: string;
  onActionClick?: () => void;
}> = ({ title, actionLabel, actionTo, onActionClick }) => (
  <div className="flex items-center justify-between gap-2">
    <h2 className="flex items-center gap-2 text-[15px] sm:text-base font-extrabold text-sf-on-surface tracking-tight">
      <span aria-hidden="true" className="sf-section-bar" />
      <span>{title}</span>
    </h2>
    {actionLabel && actionTo ? (
      <Link
        to={actionTo}
        className="inline-flex items-center gap-0.5 text-xs font-bold text-sf-primary hover:underline shrink-0"
      >
        {actionLabel} <ChevronRight aria-hidden="true" className="w-3.5 h-3.5" />
      </Link>
    ) : actionLabel && onActionClick ? (
      <button
        type="button"
        onClick={onActionClick}
        className="inline-flex items-center gap-0.5 text-xs font-bold text-sf-primary hover:underline shrink-0"
      >
        {actionLabel} <ChevronRight aria-hidden="true" className="w-3.5 h-3.5" />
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
 * Placeholder storefront illustration matching Android's green storefront card when place has no photo
 */
export const PlaceNoPhotoArtwork: React.FC<{ compact?: boolean }> = ({ compact = false }) => (
  <div className="w-full h-full bg-gradient-to-br from-[#65C431] via-[#4EA926] to-[#3B8B1E] flex flex-col items-center justify-center text-white/95 select-none p-2">
    <div
      className={`rounded-2xl bg-white/95 text-[#2E7D32] flex items-center justify-center shadow-sm ${
        compact ? 'w-11 h-11' : 'w-14 h-14'
      }`}
    >
      <Store aria-hidden="true" className={compact ? 'w-6 h-6' : 'w-8 h-8'} />
    </div>
    {!compact && (
      <span className="mt-1.5 px-2 py-0.5 rounded-full bg-white/90 text-[#1F4E22] text-[10px] font-bold">
        Chưa có hình ảnh
      </span>
    )}
  </div>
);

/**
 * Exact Android Horizontal Place Card (matching nearby.png & home vertical list!)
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
      className={`flex items-center gap-3 p-2.5 rounded-[20px] bg-sf-surface border transition ${
        selected
          ? 'border-sf-primary bg-sf-soft/45'
          : 'border-sf-outline-variant/75 hover:border-sf-primary/45'
      }`}
    >
      {/* Left Square Thumbnail with green status pill & check-in badge */}
      <div className="relative w-[92px] h-[92px] rounded-[16px] overflow-hidden shrink-0 bg-sf-surface-variant">
        {img ? (
          <img
            src={img}
            alt={place.name}
            loading="lazy"
            className="w-full h-full object-cover"
          />
        ) : (
          <PlaceNoPhotoArtwork compact />
        )}
        <span
          className="absolute top-1.5 left-1.5 inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-bold shadow-sm max-w-[80px] truncate"
          style={{ backgroundColor: status.bg, color: status.color }}
        >
          <span
            aria-hidden="true"
            className="w-1.5 h-1.5 rounded-full shrink-0"
            style={{ backgroundColor: status.dotColor }}
          />
          <span className="truncate">{status.label}</span>
        </span>
        <span className="absolute bottom-1.5 right-1.5 inline-flex items-center gap-0.5 px-1.5 py-0.5 rounded-full bg-black/70 text-white text-[10px] font-bold tabular-nums">
          <Check aria-hidden="true" className="w-2.5 h-2.5" />
          {place.checkInCount || 0}
        </span>
      </div>

      {/* Right Content */}
      <div className="min-w-0 flex-1 space-y-1">
        <div className="flex items-start justify-between gap-1.5">
          <h3 className="text-[14px] font-extrabold text-sf-on-surface line-clamp-1">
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
          <span className="inline-flex items-center gap-1 font-extrabold text-sf-on-surface">
            <Star aria-hidden="true" className="w-3.5 h-3.5 fill-amber-400 text-amber-500" />
            {Number(place.rating || 4.0).toFixed(1).replace('.', ',')}
            <span className="font-semibold text-emerald-700 dark:text-emerald-400">
              ({place.totalReviews || 0}+)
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
 * Vertical Grid Place Card (used in horizontal carousels & desktop grids)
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
    <article className="group rounded-[20px] bg-sf-surface border border-sf-outline-variant/75 overflow-hidden hover:border-sf-primary/45 transition flex flex-col">
      <div className={`relative overflow-hidden bg-sf-surface-variant ${compact ? 'h-32' : 'h-40'}`}>
        <Link to={`/student/place/${place.placeId}`} className="block w-full h-full">
          {img ? (
            <img
              src={img}
              alt={place.name}
              loading="lazy"
              className="w-full h-full object-cover group-hover:scale-[1.03] transition-transform duration-300"
            />
          ) : (
            <PlaceNoPhotoArtwork compact={compact} />
          )}
        </Link>

        {/* Top-left status pill */}
        <div className="absolute top-2 left-2 flex flex-wrap gap-1 pointer-events-none">
          <span
            className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[10px] font-bold shadow-sm"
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
            <span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-amber-500 text-white shadow-sm">
              Vỉa hè
            </span>
          )}
        </div>

        {/* Favorite button */}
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
            className="absolute top-2 right-2 w-8 h-8 rounded-full bg-sf-surface/90 backdrop-blur flex items-center justify-center text-sf-on-surface hover:scale-105 transition shadow-sm"
          >
            <Heart
              aria-hidden="true"
              className={`w-4 h-4 ${
                isFavorited ? 'fill-red-600 text-red-600' : 'text-sf-on-surface-variant'
              }`}
            />
          </button>
        )}

        {/* Active Deal Ribbon */}
        {place.activeDeal && (
          <div className="absolute bottom-2 left-2 right-2 pointer-events-none">
            <div className="inline-flex items-center gap-1 max-w-full px-2.5 py-0.5 rounded-full bg-sf-primary text-sf-on-primary text-[10px] font-bold shadow-sm">
              <Tag aria-hidden="true" className="w-3 h-3 shrink-0" />
              <span className="truncate">{place.activeDeal.title}</span>
            </div>
          </div>
        )}
      </div>

      <Link
        to={`/student/place/${place.placeId}`}
        className="p-3 flex-1 flex flex-col justify-between gap-1.5"
      >
        <div className="space-y-0.5">
          <div className="flex items-start justify-between gap-1.5">
            <h3 className="text-[13.5px] font-extrabold text-sf-on-surface line-clamp-1 group-hover:text-sf-primary transition">
              {place.name}
            </h3>
            {place.isVerified && (
              <CheckCircle2
                aria-label="Quán đã xác minh"
                className="w-3.5 h-3.5 text-sf-primary shrink-0 mt-0.5"
              />
            )}
          </div>
          <p className="text-[11px] text-sf-on-surface-variant line-clamp-1">
            {place.address || place.landmarkHint || place.district || 'Đang cập nhật địa chỉ'}
          </p>
        </div>

        <div className="space-y-1.5 pt-1">
          <div className="flex items-center justify-between gap-2 text-xs tabular-nums">
            <span className="inline-flex items-center gap-1 font-extrabold text-sf-on-surface">
              <Star aria-hidden="true" className="w-3.5 h-3.5 fill-amber-400 text-amber-500" />
              {Number(place.rating || 4.0).toFixed(1).replace('.', ',')}
              <span className="text-[11px] font-semibold text-emerald-700 dark:text-emerald-400">
                ({place.totalReviews || 0}+)
              </span>
            </span>
            {distText && (
              <span className="inline-flex items-center gap-0.5 text-[11px] font-semibold text-sf-on-surface-variant">
                <MapPin aria-hidden="true" className="w-3 h-3 text-sf-primary" />
                {distText}
              </span>
            )}
          </div>

          <div className="flex items-center justify-between gap-1.5">
            <span className="text-xs font-extrabold text-sf-primary truncate tabular-nums">
              {priceText}
            </span>
            <div className="flex items-center gap-1 shrink-0">
              {place.universityShortName && (
                <span className="inline-flex items-center gap-0.5 px-1.5 py-0.5 rounded-full bg-sf-soft text-sf-primary text-[10px] font-bold">
                  <GraduationCap aria-hidden="true" className="w-2.5 h-2.5" />
                  {place.universityShortName}
                </span>
              )}
              {place.is24h && (
                <span className="inline-flex items-center gap-0.5 px-1.5 py-0.5 rounded-full bg-sf-surface-variant text-[10px] font-semibold">
                  <Clock aria-hidden="true" className="w-2.5 h-2.5" /> 24h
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
