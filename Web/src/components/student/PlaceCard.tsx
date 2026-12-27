import React from 'react';
import { Link } from 'react-router-dom';
import {
  Bookmark,
  CheckCircle2,
  Clock,
  GraduationCap,
  Heart,
  LogIn,
  MapPin,
  Star,
  Tag,
  Utensils,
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
  return 'Giá sinh viên';
}

export function getPlaceImage(place: Pick<RestaurantSummary, 'coverPhotoUrl' | 'coverUrl' | 'avatarUrl'>): string {
  return place.coverPhotoUrl || place.coverUrl || place.avatarUrl || '';
}

export function getLiveStatusBadge(place: Pick<RestaurantSummary, 'liveStatus' | 'isOpenNow'>): {
  label: string;
  bg: string;
  color: string;
} {
  if (place.liveStatus === 'SELLING_NOW') {
    return {
      label: 'Đang bán ngay',
      bg: 'var(--sf-status-open-container)',
      color: 'var(--sf-status-open)',
    };
  }
  if (place.liveStatus === 'SOLD_OUT') {
    return {
      label: 'Hết món',
      bg: 'var(--sf-status-pending-container)',
      color: 'var(--sf-status-pending)',
    };
  }
  if (place.liveStatus === 'CLOSED_TODAY') {
    return {
      label: 'Nghỉ hôm nay',
      bg: 'var(--sf-status-closed-container)',
      color: 'var(--sf-status-closed)',
    };
  }
  if (place.isOpenNow === true) {
    return {
      label: 'Đang mở cửa',
      bg: 'var(--sf-status-open-container)',
      color: 'var(--sf-status-open)',
    };
  }
  if (place.isOpenNow === false) {
    return {
      label: 'Đóng cửa',
      bg: 'var(--sf-status-closed-container)',
      color: 'var(--sf-status-closed)',
    };
  }
  return {
    label: 'Xem giờ mở',
    bg: 'var(--sf-surface-variant)',
    color: 'var(--sf-on-surface-variant)',
  };
}

export const StudentPlaceCard: React.FC<{
  place: RestaurantSummary;
  compact?: boolean;
  onFavoriteToggle?: (place: RestaurantSummary) => void;
  isFavorited?: boolean;
}> = ({ place, compact = false, onFavoriteToggle, isFavorited }) => {
  const img = getPlaceImage(place);
  const status = getLiveStatusBadge(place);
  const priceText = formatPriceRange(place.priceMin, place.priceMax, place.avgPricePerPerson);

  return (
    <article className="group rounded-[22px] bg-sf-surface border border-sf-card-border overflow-hidden hover:border-sf-primary/45 transition flex flex-col">
      <div className={`relative overflow-hidden bg-sf-surface-variant ${compact ? 'h-36' : 'h-44'}`}>
        <Link to={`/student/place/${place.placeId}`} className="block w-full h-full">
          {img ? (
            <img
              src={img}
              alt={place.name}
              loading="lazy"
              className="w-full h-full object-cover group-hover:scale-[1.03] transition-transform duration-300"
            />
          ) : (
            <div className="w-full h-full flex items-center justify-center text-sf-on-surface-variant/40">
              <Utensils aria-hidden="true" className="w-9 h-9" />
            </div>
          )}
        </Link>

        {/* Top-left badges */}
        <div className="absolute top-2.5 left-2.5 flex flex-wrap gap-1.5 pointer-events-none">
          <span
            className="px-2.5 py-0.5 rounded-full text-[11px] font-bold shadow-sm backdrop-blur-sm"
            style={{ backgroundColor: status.bg, color: status.color }}
          >
            {status.label}
          </span>
          {place.spotType === 'STREET_STALL' || place.spotType === 'MOBILE_CART' ? (
            <span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-sf-primary text-sf-on-primary shadow-sm">
              Vỉa hè
            </span>
          ) : null}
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
            className="absolute top-2.5 right-2.5 w-9 h-9 rounded-full bg-sf-surface/90 backdrop-blur flex items-center justify-center text-sf-on-surface hover:scale-105 transition shadow-sm"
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
          <div className="absolute bottom-2 left-2.5 right-2.5 pointer-events-none">
            <div className="inline-flex items-center gap-1 max-w-full px-2.5 py-1 rounded-full bg-sf-primary text-sf-on-primary text-[11px] font-bold shadow-sm">
              <Tag aria-hidden="true" className="w-3 h-3 shrink-0" />
              <span className="truncate">{place.activeDeal.title}</span>
            </div>
          </div>
        )}
      </div>

      <Link
        to={`/student/place/${place.placeId}`}
        className="p-3.5 flex-1 flex flex-col justify-between gap-2"
      >
        <div className="space-y-1">
          <div className="flex items-start justify-between gap-2">
            <h3 className="text-sm font-bold text-sf-on-surface line-clamp-1 group-hover:text-sf-primary transition">
              {place.name}
            </h3>
            {place.isVerified && (
              <CheckCircle2
                aria-label="Quán đã xác minh"
                className="w-4 h-4 text-sf-primary shrink-0 mt-0.5"
              />
            )}
          </div>

          <p className="text-xs text-sf-on-surface-variant line-clamp-1 flex items-center gap-1">
            <MapPin aria-hidden="true" className="w-3.5 h-3.5 shrink-0 text-sf-primary/80" />
            <span className="truncate">
              {place.address || place.landmarkHint || place.district || 'Đang cập nhật địa chỉ'}
            </span>
          </p>
        </div>

        <div className="space-y-2 pt-1">
          <div className="flex items-center justify-between gap-2 text-xs">
            <span className="inline-flex items-center gap-1 font-bold text-amber-700 dark:text-amber-400 tabular-nums">
              <Star aria-hidden="true" className="w-3.5 h-3.5 fill-amber-400 text-amber-500" />
              {Number(place.rating || 0).toFixed(1)}
              <span className="text-sf-on-surface-variant font-normal">
                ({place.totalReviews || 0})
              </span>
            </span>
            <span className="font-bold text-sf-primary tabular-nums">{priceText}</span>
          </div>

          <div className="flex flex-wrap items-center gap-1.5 text-[11px] text-sf-on-surface-variant">
            {place.distanceKm != null && (
              <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-sf-soft font-semibold tabular-nums">
                {place.distanceKm < 1
                  ? `${Math.round(place.distanceKm * 1000)}m`
                  : `${place.distanceKm.toFixed(1)}km`}
              </span>
            )}
            {place.universityShortName && (
              <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-sf-primary-container/70 text-sf-on-primary-container font-semibold">
                <GraduationCap aria-hidden="true" className="w-3 h-3" />
                {place.universityShortName}
              </span>
            )}
            {place.is24h && (
              <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-sf-surface-variant font-semibold">
                <Clock aria-hidden="true" className="w-3 h-3" /> 24h
              </span>
            )}
            {place.cuisine && !compact && (
              <span className="px-2 py-0.5 rounded-full bg-sf-surface-variant truncate max-w-[120px]">
                {place.cuisine}
              </span>
            )}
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
  <AdminCard className="p-8 text-center max-w-lg mx-auto space-y-4">
    <div className="w-14 h-14 rounded-2xl bg-sf-primary-container text-sf-on-primary-container flex items-center justify-center mx-auto">
      <Bookmark aria-hidden="true" className="w-7 h-7" />
    </div>
    <div className="space-y-1.5">
      <h2 className="text-lg font-bold text-sf-on-surface">{title}</h2>
      <p className="text-xs text-sf-on-surface-variant leading-relaxed">{description}</p>
    </div>
    <div className="flex flex-wrap items-center justify-center gap-2.5 pt-1">
      <Link
        to={`/login?redirect=${encodeURIComponent(redirect)}`}
        className="inline-flex items-center gap-2 px-6 py-2.5 rounded-full sf-gradient-btn text-white text-xs font-bold transition"
      >
        <LogIn aria-hidden="true" className="w-4 h-4" /> Đăng nhập ngay
      </Link>
      <Link
        to={`/login?mode=register&redirect=${encodeURIComponent(redirect)}`}
        className="inline-flex items-center gap-2 px-5 py-2.5 rounded-full border border-sf-card-border bg-sf-soft text-sf-primary text-xs font-bold hover:opacity-90 transition"
      >
        Tạo tài khoản Sinh viên
      </Link>
    </div>
  </AdminCard>
);
