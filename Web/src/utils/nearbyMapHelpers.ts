import { studentApi } from '../api/studentApi';
import type {
  FeaturedDishSummary,
  MapPlacePreview,
  RestaurantSummary,
  ReviewSnippetSummary,
  StudentMenuItem,
} from '../types/student';
import { calculateHaversineKm, type BudgetRangeId } from './studentDiscoveryFilters';
import { hydrateStructuredReview } from './studentReviewMeta';

export type NearbyBudgetId = 'ALL' | BudgetRangeId;

export interface NearbyBudgetOption {
  id: NearbyBudgetId;
  label: string;
  shortLabel: string;
  minPrice?: number;
  maxPrice?: number;
}

export const NEARBY_BUDGET_OPTIONS: NearbyBudgetOption[] = [
  { id: 'ALL', label: 'Mọi mức giá', shortLabel: 'Tất cả' },
  { id: 'UNDER_20K', label: 'Dưới 20K', shortLabel: '< 20K', minPrice: 0, maxPrice: 20000 },
  { id: '20_35K', label: '20K – 35K', shortLabel: '20–35K', minPrice: 20000, maxPrice: 35000 },
  { id: '35_50K', label: '35K – 50K', shortLabel: '35–50K', minPrice: 35000, maxPrice: 50000 },
  { id: 'OVER_50K', label: 'Trên 50K', shortLabel: '> 50K', minPrice: 50000 },
];

export const NEARBY_RADIUS_OPTIONS: Array<{ km: number; label: string; zoom: number }> = [
  { km: 0.5, label: '500m', zoom: 16 },
  { km: 1, label: '1km', zoom: 15 },
  { km: 2, label: '2km', zoom: 14 },
  { km: 3, label: '3km', zoom: 14 },
  { km: 5, label: '5km', zoom: 13 },
];

export type ReliableOpenStatusType = 'OPEN' | 'CLOSED' | 'UNKNOWN';

export interface ReliableOpenStatus {
  hasReliableHours: boolean;
  isVerifiedOpen: boolean;
  status: ReliableOpenStatusType;
  label: string;
  hoursText?: string;
}

function parseMinutes(hhmm?: string | null): number | null {
  if (!hhmm) return null;
  const m = hhmm.trim().match(/^(\d{1,2})[:hH.](\d{2})$/);
  if (!m) return null;
  const h = Number(m[1]);
  const min = Number(m[2]);
  if (!Number.isFinite(h) || !Number.isFinite(min) || h < 0 || h > 24 || min < 0 || min > 59) {
    return null;
  }
  return h * 60 + min;
}

function parseOpeningHoursRange(raw?: string | null): [number, number] | null {
  if (!raw) return null;
  const m = raw.match(/(\d{1,2})[:hH.](\d{2})\s*[-–—]\s*(\d{1,2})[:hH.](\d{2})/);
  if (!m) return null;
  const openH = Number(m[1]);
  const openM = Number(m[2]);
  const closeH = Number(m[3]);
  const closeM = Number(m[4]);
  if (openH > 24 || closeH > 24 || openM > 59 || closeM > 59) return null;
  return [openH * 60 + openM, closeH * 60 + closeM];
}

function is24hString(raw?: string | null): boolean {
  if (!raw) return false;
  const s = raw.toLowerCase();
  return s.includes('24h') || s.includes('24/7') || s.includes('cả ngày') || s.includes('ca ngay');
}

/**
 * Đánh giá trạng thái mở cửa trung thực:
 * CHỈ gắn nhãn "Đang mở" khi có dữ liệu giờ hoạt động đáng tin cậy
 * (trạng thái liveStatus cộng đồng còn hạn, 24/7, hoặc cặp giờ mở-đóng phân tích rõ ràng).
 * Không tự giả định "Đang mở" khi quán thiếu dữ liệu giờ hoạt động.
 */
export function evaluateReliableOpenStatus(
  place: Pick<
    RestaurantSummary,
    'liveStatus' | 'is24h' | 'openTime' | 'closeTime' | 'openingHours' | 'hasReliableHours' | 'openStatus' | 'openStatusLabel'
  >,
  nowDate: Date = new Date()
): ReliableOpenStatus {
  const hoursText =
    place.openTime && place.closeTime
      ? `${place.openTime} – ${place.closeTime}`
      : place.openingHours?.trim() || undefined;

  const live = place.liveStatus?.trim().toUpperCase();
  if (live === 'SELLING_NOW') {
    return {
      hasReliableHours: true,
      isVerifiedOpen: true,
      status: 'OPEN',
      label: 'Đang bán',
      hoursText,
    };
  }
  if (live === 'SOLD_OUT') {
    return {
      hasReliableHours: true,
      isVerifiedOpen: false,
      status: 'CLOSED',
      label: 'Sắp hết hàng',
      hoursText,
    };
  }
  if (live === 'CLOSED_TODAY') {
    return {
      hasReliableHours: true,
      isVerifiedOpen: false,
      status: 'CLOSED',
      label: 'Hôm nay nghỉ',
      hoursText,
    };
  }

  if (place.is24h || is24hString(place.openingHours)) {
    return {
      hasReliableHours: true,
      isVerifiedOpen: true,
      status: 'OPEN',
      label: 'Mở 24/7',
      hoursText: 'Mở cửa 24/7',
    };
  }

  const structuredOpen = parseMinutes(place.openTime);
  const structuredClose = parseMinutes(place.closeTime);
  const parsedRange =
    structuredOpen != null && structuredClose != null
      ? ([structuredOpen, structuredClose] as [number, number])
      : parseOpeningHoursRange(place.openingHours);

  if (parsedRange) {
    const [openMin, closeMin] = parsedRange;
    const curMin = nowDate.getHours() * 60 + nowDate.getMinutes();
    let isOpen = false;
    let minsLeft = 0;

    if (openMin === closeMin) {
      isOpen = true;
      minsLeft = 24 * 60;
    } else if (closeMin > openMin) {
      isOpen = curMin >= openMin && curMin < closeMin;
      minsLeft = closeMin - curMin;
    } else {
      isOpen = curMin >= openMin || curMin < closeMin;
      minsLeft = curMin >= openMin ? closeMin + 24 * 60 - curMin : closeMin - curMin;
    }

    if (!isOpen) {
      return {
        hasReliableHours: true,
        isVerifiedOpen: false,
        status: 'CLOSED',
        label: 'Đã đóng cửa',
        hoursText,
      };
    }

    return {
      hasReliableHours: true,
      isVerifiedOpen: true,
      status: 'OPEN',
      label: minsLeft <= 45 ? 'Sắp đóng cửa' : 'Đang mở',
      hoursText,
    };
  }

  // Fallback chỉ khi backend đã tự xác nhận hasReliableHours = true
  if (place.hasReliableHours === true && place.openStatus) {
    const upper = place.openStatus.toUpperCase();
    if (upper === 'OPEN') {
      return {
        hasReliableHours: true,
        isVerifiedOpen: true,
        status: 'OPEN',
        label: place.openStatusLabel || 'Đang mở',
        hoursText,
      };
    }
    if (upper === 'CLOSED') {
      return {
        hasReliableHours: true,
        isVerifiedOpen: false,
        status: 'CLOSED',
        label: place.openStatusLabel || 'Đã đóng cửa',
        hoursText,
      };
    }
  }

  return {
    hasReliableHours: false,
    isVerifiedOpen: false,
    status: 'UNKNOWN',
    label: 'Chưa rõ giờ mở',
    hoursText,
  };
}

export function resolveEffectiveAveragePrice(
  place: Pick<RestaurantSummary, 'avgPricePerPerson' | 'priceMin' | 'priceMax'>
): number | undefined {
  if (place.avgPricePerPerson != null && place.avgPricePerPerson > 0) {
    return Math.round(place.avgPricePerPerson);
  }
  const min = place.priceMin && place.priceMin > 0 ? place.priceMin : undefined;
  const max = place.priceMax && place.priceMax > 0 ? place.priceMax : undefined;
  if (min != null && max != null) return Math.round((min + max) / 2);
  return min ?? max;
}

export function formatShortPricePill(price?: number): string {
  if (price == null || price <= 0) return '';
  if (price >= 1000) {
    const k = Math.round(price / 1000);
    return `${k}K`;
  }
  return `${Math.round(price)}đ`;
}

export function formatVndPrice(price?: number): string {
  if (price == null || price <= 0) return 'Đang cập nhật';
  return `${Math.round(price).toLocaleString('vi-VN')}đ`;
}

export function matchesNearbyBudget(
  place: Pick<RestaurantSummary, 'avgPricePerPerson' | 'priceMin' | 'priceMax'>,
  budgetId: NearbyBudgetId
): boolean {
  if (budgetId === 'ALL') return true;
  const option = NEARBY_BUDGET_OPTIONS.find((b) => b.id === budgetId);
  if (!option) return true;

  const avg = resolveEffectiveAveragePrice(place);
  if (avg == null) return false;

  const min = place.priceMin && place.priceMin > 0 ? place.priceMin : avg;
  const max = place.priceMax && place.priceMax > 0 ? place.priceMax : avg;

  if (option.minPrice != null && option.maxPrice != null) {
    // Khớp khi giá trung bình nằm trong khoảng hoặc khoảng giá quán giao với ngân sách
    return (avg >= option.minPrice && avg <= option.maxPrice) || (min <= option.maxPrice && max >= option.minPrice);
  }
  if (option.maxPrice != null) {
    return avg <= option.maxPrice || min <= option.maxPrice;
  }
  if (option.minPrice != null) {
    return avg >= option.minPrice || max >= option.minPrice;
  }
  return true;
}

export function computePlaceDistanceKm(
  place: Pick<RestaurantSummary, 'latitude' | 'longitude' | 'distanceKm'>,
  anchorLat: number,
  anchorLng: number
): number | undefined {
  if (place.latitude != null && place.longitude != null) {
    return calculateHaversineKm(anchorLat, anchorLng, place.latitude, place.longitude);
  }
  return place.distanceKm;
}

// ============================================================================
// Hybrid Cached Map Place Preview Loader
// Works seamlessly against upgraded backend (/map-preview) AND live Render!
// ============================================================================

const previewCache = new Map<string, MapPlacePreview>();
let mapPreviewEndpointSupported: boolean | null = null;

export function getCachedMapPlacePreview(placeId: string): MapPlacePreview | undefined {
  return previewCache.get(placeId);
}

export function buildImmediatePreviewFromSummary(
  place: RestaurantSummary,
  anchorLat: number,
  anchorLng: number
): MapPlacePreview {
  const openEval = evaluateReliableOpenStatus(place);
  const foodPhotos: string[] = [];
  if (place.coverUrl) foodPhotos.push(place.coverUrl);
  else if (place.coverPhotoUrl) foodPhotos.push(place.coverPhotoUrl);
  (place.featuredDishes || []).forEach((d) => {
    if (d.photoUrl && !foodPhotos.includes(d.photoUrl)) foodPhotos.push(d.photoUrl);
  });
  (place.recentReviewSnippets || []).forEach((r) => {
    if (r.photoUrl && !foodPhotos.includes(r.photoUrl)) foodPhotos.push(r.photoUrl);
  });

  return {
    placeId: place.placeId,
    name: place.name,
    address: place.address,
    district: place.district,
    landmarkHint: place.landmarkHint,
    spotType: place.spotType,
    cuisine: place.cuisine,
    universityId: place.universityId,
    universityShortName: place.universityShortName,
    latitude: place.latitude,
    longitude: place.longitude,
    distanceKm: computePlaceDistanceKm(place, anchorLat, anchorLng),
    priceMin: place.priceMin,
    priceMax: place.priceMax,
    avgPricePerPerson: resolveEffectiveAveragePrice(place),
    rating: place.rating,
    totalReviews: place.totalReviews ?? 0,
    openingHours: place.openingHours,
    openTime: place.openTime,
    closeTime: place.closeTime,
    is24h: place.is24h,
    isOpenNow: openEval.hasReliableHours ? openEval.isVerifiedOpen : null,
    hasReliableHours: openEval.hasReliableHours,
    openStatus: openEval.status,
    openStatusLabel: openEval.label,
    liveStatus: place.liveStatus,
    liveStatusUpdatedAt: place.liveStatusUpdatedAt,
    liveStatusReporterName: place.liveStatusReporterName,
    coverPhotoUrl: place.coverUrl || place.coverPhotoUrl || place.avatarUrl,
    foodPhotos,
    featuredDishes: place.featuredDishes || [],
    recentReviews: place.recentReviewSnippets || [],
    activeDeal: place.activeDeal,
  };
}

export async function loadHybridMapPlacePreview(
  place: RestaurantSummary,
  anchorLat: number,
  anchorLng: number
): Promise<MapPlacePreview> {
  const cached = previewCache.get(place.placeId);
  if (cached) {
    return {
      ...cached,
      distanceKm: computePlaceDistanceKm(place, anchorLat, anchorLng) ?? cached.distanceKm,
      liveStatus: place.liveStatus ?? cached.liveStatus,
    };
  }

  // 1) Try upgraded single-round-trip endpoint once; skip repeated retries if remote backend predates it
  if (mapPreviewEndpointSupported !== false) {
    try {
      const serverPreview = await studentApi.getMapPlacePreview(place.placeId, {
        latitude: anchorLat,
        longitude: anchorLng,
      });
      if (serverPreview && serverPreview.placeId) {
        mapPreviewEndpointSupported = true;
        const normalized: MapPlacePreview = {
          ...serverPreview,
          foodPhotos: serverPreview.foodPhotos || [],
          featuredDishes: serverPreview.featuredDishes || [],
          recentReviews: serverPreview.recentReviews || [],
        };
        previewCache.set(place.placeId, normalized);
        return normalized;
      }
    } catch {
      mapPreviewEndpointSupported = false;
    }
  }

  // 2) Parallel fallback: Detail + Menu + Top 3 Reviews
  const [detailRes, menuRes, reviewsRes] = await Promise.allSettled([
    studentApi.getPlaceDetail(place.placeId),
    studentApi.getPlaceMenu(place.placeId, false),
    studentApi.getPlaceReviews(place.placeId, { page: 0, size: 3, sortBy: 'newest' }),
  ]);

  const detail = detailRes.status === 'fulfilled' ? detailRes.value : undefined;
  const menu = menuRes.status === 'fulfilled' ? menuRes.value : undefined;
  const reviewsPage = reviewsRes.status === 'fulfilled' ? reviewsRes.value : undefined;

  // Gather featured dishes (menu items first, fallback to detail.featuredMenuItems)
  const rawMenuItems: StudentMenuItem[] = [];
  if (menu) {
    (menu.categories || []).forEach((cat) => {
      (cat.items || []).forEach((item) => rawMenuItems.push(item));
    });
    (menu.uncategorizedItems || []).forEach((item) => rawMenuItems.push(item));
  }

  const featuredDishes: FeaturedDishSummary[] = [];
  if (rawMenuItems.length > 0) {
    const sorted = [...rawMenuItems].sort((a, b) => {
      const sigDiff = (b.isSignature ? 1 : 0) - (a.isSignature ? 1 : 0);
      if (sigDiff !== 0) return sigDiff;
      return (b.recommendCount || 0) - (a.recommendCount || 0);
    });
    sorted.slice(0, 6).forEach((item) => {
      featuredDishes.push({
        itemId: item.itemId,
        name: item.name,
        price: item.price,
        photoUrl: item.imageUrl,
        isSignature: item.isSignature,
        recommendCount: item.recommendCount,
      });
    });
  } else if (detail?.featuredMenuItems?.length) {
    detail.featuredMenuItems.slice(0, 6).forEach((item) => {
      featuredDishes.push({
        itemId: item.itemId,
        name: item.name,
        price: item.price,
        photoUrl: item.photoUrl,
        isSignature: item.isSignature,
        recommendCount: item.recommendCount,
      });
    });
  }

  // Hydrate structured reviews (real spent price, portion score, food photo!)
  const reviewItems = reviewsPage?.content || [];
  const spentValues: number[] = [];
  const recentReviews: ReviewSnippetSummary[] = reviewItems.slice(0, 3).map((rv) => {
    const h = hydrateStructuredReview(rv);
    if (rv.spentAmount && rv.spentAmount > 0) spentValues.push(rv.spentAmount);
    return {
      reviewId: rv.reviewId,
      authorName: rv.author?.fullName || 'Sinh viên',
      authorAvatarUrl: rv.author?.avatarUrl,
      universityShortName: rv.author?.universityName,
      rating: rv.rating,
      spentAmount: rv.spentAmount,
      portionRating: h.resolvedPortionRating,
      tasteRating: rv.tasteRating,
      diningMode: h.resolvedDiningMode,
      content: rv.content,
      photoUrl: rv.mediaUrls?.[0],
      verifiedCheckin: rv.isVerifiedCheckin,
      createdAt: rv.createdAt,
    };
  });

  const avgSpentFromReviews =
    spentValues.length > 0
      ? Math.round(spentValues.reduce((sum, v) => sum + v, 0) / spentValues.length / 1000) * 1000
      : undefined;

  // Derive accurate price bounds from menu items if present
  const menuPrices = rawMenuItems.map((m) => m.price).filter((p): p is number => p != null && p > 0);
  const priceMin = menuPrices.length > 0 ? Math.min(...menuPrices) : detail?.priceMin ?? place.priceMin;
  const priceMax = menuPrices.length > 0 ? Math.max(...menuPrices) : detail?.priceMax ?? place.priceMax;
  const avgPricePerPerson = resolveEffectiveAveragePrice({
    avgPricePerPerson: detail?.avgPricePerPerson ?? place.avgPricePerPerson,
    priceMin,
    priceMax,
  });

  // Deduplicated food photo gallery (dish photos -> review food photos -> cover/place photos)
  const photoSet = new Set<string>();
  featuredDishes.forEach((d) => {
    if (d.photoUrl) photoSet.add(d.photoUrl);
  });
  recentReviews.forEach((r) => {
    if (r.photoUrl) photoSet.add(r.photoUrl);
  });
  if (detail?.coverUrl) photoSet.add(detail.coverUrl);
  (detail?.photos || []).forEach((p) => {
    if (p) photoSet.add(p);
  });
  if (place.coverUrl) photoSet.add(place.coverUrl);
  else if (place.coverPhotoUrl) photoSet.add(place.coverPhotoUrl);

  const openEval = evaluateReliableOpenStatus({
    liveStatus: detail?.liveStatus ?? place.liveStatus,
    is24h: detail?.is24h ?? place.is24h,
    openTime: detail?.openTime ?? place.openTime,
    closeTime: detail?.closeTime ?? place.closeTime,
    openingHours: detail?.openingHours ?? place.openingHours,
    hasReliableHours: place.hasReliableHours,
    openStatus: place.openStatus,
    openStatusLabel: place.openStatusLabel,
  });

  const built: MapPlacePreview = {
    placeId: place.placeId,
    name: detail?.name || place.name,
    address: detail?.address || place.address,
    district: detail?.district || place.district,
    landmarkHint: detail?.landmarkHint || place.landmarkHint,
    spotType: detail?.spotType || place.spotType,
    cuisine: detail?.cuisine || place.cuisine,
    universityId: detail?.universityId || place.universityId,
    universityShortName: detail?.universityShortName || place.universityShortName,
    latitude: detail?.latitude ?? place.latitude,
    longitude: detail?.longitude ?? place.longitude,
    distanceKm: computePlaceDistanceKm(place, anchorLat, anchorLng),
    priceMin,
    priceMax,
    avgPricePerPerson,
    avgSpentFromReviews,
    rating: detail?.ratingAverage ?? place.rating,
    totalReviews: detail?.reviewCount ?? place.totalReviews ?? recentReviews.length,
    openingHours: detail?.openingHours || place.openingHours,
    openTime: detail?.openTime || place.openTime,
    closeTime: detail?.closeTime || place.closeTime,
    is24h: detail?.is24h ?? place.is24h,
    isOpenNow: openEval.hasReliableHours ? openEval.isVerifiedOpen : null,
    hasReliableHours: openEval.hasReliableHours,
    openStatus: openEval.status,
    openStatusLabel: openEval.label,
    liveStatus: detail?.liveStatus || place.liveStatus,
    liveStatusUpdatedAt: detail?.liveStatusUpdatedAt || place.liveStatusUpdatedAt,
    liveStatusReporterName: detail?.liveStatusReporterName || place.liveStatusReporterName,
    coverPhotoUrl: detail?.coverUrl || place.coverUrl || place.coverPhotoUrl || Array.from(photoSet)[0],
    foodPhotos: Array.from(photoSet).slice(0, 8),
    featuredDishes,
    recentReviews,
    activeDeal: detail?.activeDeal ?? place.activeDeal,
  };

  previewCache.set(place.placeId, built);
  return built;
}

export function patchCachedPreviewLiveStatus(placeId: string, liveStatus: string, isOpenNow?: boolean) {
  const existing = previewCache.get(placeId);
  if (!existing) return;
  const openEval = evaluateReliableOpenStatus({
    ...existing,
    liveStatus,
  });
  previewCache.set(placeId, {
    ...existing,
    liveStatus,
    isOpenNow: isOpenNow ?? openEval.isVerifiedOpen,
    hasReliableHours: openEval.hasReliableHours,
    openStatus: openEval.status,
    openStatusLabel: openEval.label,
  });
}
