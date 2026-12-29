import type { BannerItem } from '../types/student';

const BUILTIN_BANNER_KEYS = new Set([
  'img_banner1',
  'img_banner2',
  'img_banner3',
  'img_banner4',
  'img_banner5',
  'img_banner6',
  'img_banner7',
  'img_banner8',
  'img_banner9',
]);

export interface ResolvedBannerImage {
  src: string;
  isBuiltInArtwork: boolean;
}

export function resolveBannerImageUrl(raw?: string | null): ResolvedBannerImage {
  if (!raw) return { src: '', isBuiltInArtwork: false };
  const trimmed = raw.trim();
  if (!trimmed) return { src: '', isBuiltInArtwork: false };

  if (
    /^https?:\/\//i.test(trimmed) ||
    trimmed.startsWith('/') ||
    /^data:image\//i.test(trimmed)
  ) {
    return { src: trimmed, isBuiltInArtwork: false };
  }

  const normalized = trimmed
    .replace(/^@drawable\//i, '')
    .replace(/\.(png|jpg|jpeg|webp)$/i, '')
    .toLowerCase();

  if (BUILTIN_BANNER_KEYS.has(normalized)) {
    return {
      src: `/banners/${normalized}.png`,
      isBuiltInArtwork: true,
    };
  }

  return { src: '', isBuiltInArtwork: false };
}

export function resolveBannerRoute(banner: BannerItem): string {
  const direct = (banner.targetUrl || banner.actionTarget || '').trim();
  if (direct.startsWith('/')) return direct;

  const title = (banner.title || '').toLowerCase();
  if (title.includes('ưu đãi') || title.includes('deal') || title.includes('sale')) {
    return '/student/saved?filter=deals';
  }
  if (title.includes('top') || title.includes('yêu thích') || title.includes('tích điểm')) {
    return '/student/leaderboard';
  }
  if (title.includes('review') || title.includes('cộng đồng')) {
    return '/student/community';
  }
  if (title.includes('quanh trường') || title.includes('bản đồ')) {
    return '/student/nearby';
  }
  if (title.includes('cà phê') || title.includes('học bài') || title.includes('deadline')) {
    return '/student/explore?scenario=STUDY_DEADLINE';
  }
  if (title.includes('ăn đêm') || title.includes('lẩu nướng')) {
    return '/student/explore?scenario=LATE_NIGHT';
  }
  if (title.includes('trà sữa') || title.includes('đồ uống')) {
    return '/student/explore?mealNeed=DRINK';
  }
  if (title.includes('món trưa') || title.includes('ngon bổ rẻ')) {
    return '/student/explore?scenario=GOOD_AND_CHEAP';
  }
  return '/student/explore';
}
