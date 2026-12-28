import { studentApi } from '../api/studentApi';
import type {
  DishComparisonItem,
  DishComparisonSummary,
  RestaurantSummary,
} from '../types/student';
import { calculateHaversineKm } from './studentDiscoveryFilters';
import { hydrateStructuredReview } from './studentReviewMeta';

function computeDistanceKm(
  lat1?: number | null,
  lng1?: number | null,
  lat2?: number | null,
  lng2?: number | null
): number | null {
  if (lat1 == null || lng1 == null || lat2 == null || lng2 == null) return null;
  const km = calculateHaversineKm(lat1, lng1, lat2, lng2);
  return km != null ? Math.round(km * 100) / 100 : null;
}

export const MIN_SAMPLE_FOR_LOWEST_CLAIM = 3;

export const POPULAR_COMPARE_CHIPS: Array<{ keyword: string; label: string }> = [
  { keyword: 'Cơm gà', label: 'Cơm gà' },
  { keyword: 'Bánh mì', label: 'Bánh mì' },
  { keyword: 'Xôi', label: 'Xôi' },
  { keyword: 'Bún bò', label: 'Bún bò' },
  { keyword: 'Phở', label: 'Phở' },
  { keyword: 'Cơm tấm', label: 'Cơm tấm' },
  { keyword: 'Bún đậu', label: 'Bún đậu' },
  { keyword: 'Trà sữa', label: 'Trà sữa' },
  { keyword: 'Bánh tráng', label: 'Bánh tráng' },
  { keyword: 'Nem chua rán', label: 'Nem chua rán' },
];

export type DishCompareSort = 'value' | 'price_asc' | 'portion_desc' | 'distance' | 'freshness';

export const COMPARE_SORT_OPTIONS: Array<{ value: DishCompareSort; label: string }> = [
  { value: 'value', label: 'Đáng tiền nhất (Giá trị / Giá)' },
  { value: 'price_asc', label: 'Giá thấp đến cao' },
  { value: 'portion_desc', label: 'Khẩu phần lớn nhất' },
  { value: 'distance', label: 'Gần tôi nhất' },
  { value: 'freshness', label: 'Giá mới cập nhật' },
];

export const COMPARE_RADIUS_OPTIONS: Array<{ value: number | undefined; label: string }> = [
  { value: undefined, label: 'Toàn khu vực' },
  { value: 1, label: '≤ 1 km' },
  { value: 3, label: '≤ 3 km' },
  { value: 5, label: '≤ 5 km' },
];

export function normalizeVietnameseText(input?: string | null): string {
  if (!input) return '';
  return input
    .toLowerCase()
    .replace(/đ/g, 'd')
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/[^a-z0-9\s]/g, ' ')
    .replace(/\s+/g, ' ')
    .trim();
}

export function matchesDishQuery(haystack: string, query: string): boolean {
  const normHay = normalizeVietnameseText(haystack);
  const normQuery = normalizeVietnameseText(query);
  if (!normQuery) return true;
  if (!normHay) return false;
  if (normHay.includes(normQuery)) return true;
  const tokens = normQuery.split(' ').filter((t) => t.length >= 2);
  if (tokens.length === 0) return false;
  return tokens.every((t) => normHay.includes(t));
}

export function formatDistanceShort(distanceKm?: number | null): string | null {
  if (distanceKm == null || Number.isNaN(distanceKm)) return null;
  if (distanceKm < 1) {
    return `${Math.max(50, Math.round(distanceKm * 1000))}m`;
  }
  return `${distanceKm.toFixed(1)}km`;
}

export function formatPriceUpdatedRelative(iso?: string | null): string {
  if (!iso) return 'Chưa rõ ngày cập nhật';
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) return 'Chưa rõ ngày cập nhật';
  const diffMs = Date.now() - date.getTime();
  const diffDays = Math.floor(diffMs / 86_400_000);
  if (diffDays <= 0) return 'Cập nhật hôm nay';
  if (diffDays === 1) return 'Cập nhật hôm qua';
  if (diffDays <= 7) return `Cập nhật ${diffDays} ngày trước`;
  const dd = String(date.getDate()).padStart(2, '0');
  const mm = String(date.getMonth() + 1).padStart(2, '0');
  const yyyy = date.getFullYear();
  return `Cập nhật ${dd}/${mm}/${yyyy}`;
}

export function getPriceFreshnessMeta(freshness?: string): {
  label: string;
  toneClass: string;
} {
  switch (freshness) {
    case 'FRESH':
      return {
        label: 'Mới cập nhật',
        toneClass: 'bg-emerald-500/12 text-emerald-700 dark:text-emerald-400 border-emerald-500/25',
      };
    case 'RECENT':
      return {
        label: 'Gần đây',
        toneClass: 'bg-sky-500/12 text-sky-700 dark:text-sky-400 border-sky-500/25',
      };
    default:
      return {
        label: 'Cần cập nhật giá',
        toneClass: 'bg-amber-500/12 text-amber-700 dark:text-amber-400 border-amber-500/25',
      };
  }
}

export function getPortionToneClass(tier?: string): string {
  switch (tier) {
    case 'LARGE':
      return 'bg-emerald-500/12 text-emerald-700 dark:text-emerald-400 border-emerald-500/25';
    case 'MEDIUM':
      return 'bg-sky-500/12 text-sky-700 dark:text-sky-400 border-sky-500/25';
    case 'SMALL':
      return 'bg-amber-500/12 text-amber-700 dark:text-amber-400 border-amber-500/25';
    default:
      return 'bg-sf-soft text-sf-on-surface-variant border-sf-card-border';
  }
}

export function getValueBarColor(score: number): string {
  if (score >= 80) return 'bg-emerald-500';
  if (score >= 68) return 'bg-sky-500';
  if (score >= 55) return 'bg-amber-500';
  return 'bg-rose-500';
}

function resolveFreshness(iso?: string | null): 'FRESH' | 'RECENT' | 'NEEDS_UPDATE' {
  if (!iso) return 'NEEDS_UPDATE';
  const dt = new Date(iso);
  if (Number.isNaN(dt.getTime())) return 'NEEDS_UPDATE';
  const days = (Date.now() - dt.getTime()) / 86_400_000;
  if (days <= 14) return 'FRESH';
  if (days <= 60) return 'RECENT';
  return 'NEEDS_UPDATE';
}

function classifyPortion(avg?: number | null, count = 0): {
  tier: 'LARGE' | 'MEDIUM' | 'SMALL' | 'UNRATED';
  label: string;
} {
  if (avg == null || count <= 0) {
    return { tier: 'UNRATED', label: 'Chưa đủ đánh giá khẩu phần' };
  }
  if (avg >= 4.3) return { tier: 'LARGE', label: 'Khẩu phần lớn' };
  if (avg >= 3.3) return { tier: 'MEDIUM', label: 'Khẩu phần vừa' };
  return { tier: 'SMALL', label: 'Khẩu phần ít' };
}

function computeValueScore(params: {
  price: number;
  avgPrice: number;
  avgPortion?: number | null;
  avgTaste?: number | null;
  avgPriceRating?: number | null;
  placeRating?: number | null;
  diffPct: number;
  portionLabel: string;
}): {
  score: number;
  tier: 'EXCELLENT' | 'GOOD' | 'FAIR' | 'LOW';
  label: string;
  note: string;
} {
  const ratio = params.avgPrice > 0 ? params.price / params.avgPrice : 1;
  const priceComp = Math.max(8, Math.min(40, 28 + (1 - ratio) * 40));
  const portionComp = ((params.avgPortion ?? 3.5) / 5) * 25;
  const qualityBase =
    params.avgTaste ?? (params.placeRating && params.placeRating > 0 ? params.placeRating : 4.0);
  const qualityComp = (qualityBase / 5) * 25;
  const fairnessComp = ((params.avgPriceRating ?? (ratio <= 1 ? 4.2 : 3.6)) / 5) * 10;

  const score = Math.round(
    Math.max(10, Math.min(99, priceComp + portionComp + qualityComp + fairnessComp))
  );
  const tier: 'EXCELLENT' | 'GOOD' | 'FAIR' | 'LOW' =
    score >= 80 ? 'EXCELLENT' : score >= 68 ? 'GOOD' : score >= 55 ? 'FAIR' : 'LOW';
  const label =
    tier === 'EXCELLENT'
      ? 'Rất đáng tiền'
      : tier === 'GOOD'
      ? 'Đáng tiền'
      : tier === 'FAIR'
      ? 'Hợp lý'
      : 'Cân nhắc';

  const notes: string[] = [];
  if (params.diffPct <= -5) {
    notes.push(`rẻ hơn ${Math.abs(params.diffPct)}% so với TB`);
  } else if (params.diffPct >= 8) {
    notes.push(`cao hơn ${params.diffPct}% so với TB`);
  } else {
    notes.push('sát mức giá TB khu vực');
  }
  if (params.avgPortion != null) {
    notes.push(`${params.portionLabel.toLowerCase()} (${params.avgPortion.toFixed(1)}/5)`);
  }
  if (qualityBase > 0) {
    notes.push(`đánh giá ${qualityBase.toFixed(1)}★`);
  }
  return { score, tier, label, note: notes.join(' · ') };
}

function sortItems(items: DishComparisonItem[], sortBy: DishCompareSort): DishComparisonItem[] {
  const copy = [...items];
  switch (sortBy) {
    case 'price_asc':
      copy.sort((a, b) => a.recordedPrice - b.recordedPrice || b.valueForMoneyScore - a.valueForMoneyScore);
      break;
    case 'portion_desc':
      copy.sort(
        (a, b) =>
          (b.avgPortionRating ?? 0) - (a.avgPortionRating ?? 0) ||
          b.valueForMoneyScore - a.valueForMoneyScore
      );
      break;
    case 'distance':
      copy.sort((a, b) => (a.distanceKm ?? 999) - (b.distanceKm ?? 999));
      break;
    case 'freshness':
      copy.sort(
        (a, b) =>
          new Date(b.priceUpdatedAt || 0).getTime() - new Date(a.priceUpdatedAt || 0).getTime()
      );
      break;
    case 'value':
    default:
      copy.sort((a, b) => b.valueForMoneyScore - a.valueForMoneyScore || a.recordedPrice - b.recordedPrice);
      break;
  }
  return copy;
}

function resolvePlacePrice(place: RestaurantSummary): number | null {
  if (place.avgPricePerPerson && place.avgPricePerPerson > 0) return place.avgPricePerPerson;
  if (place.priceMin && place.priceMax && place.priceMin > 0 && place.priceMax > 0) {
    return Math.round((place.priceMin + place.priceMax) / 2);
  }
  if (place.priceMin && place.priceMin > 0) return place.priceMin;
  if (place.priceMax && place.priceMax > 0) return place.priceMax;
  return null;
}

/**
 * Tải dữ liệu so sánh giá & khẩu phần theo món ăn:
 * - Gọi API chuẩn GET /api/v1/compare/dishes từ Backend trước
 * - Tự động fallback sang tổng hợp trực tiếp từ searchPlaces + menu + reviews
 *   khi kết nối tới server chưa kịp deploy endpoint mới
 */
export async function loadDishComparisonHybrid(params: {
  query: string;
  latitude?: number;
  longitude?: number;
  radiusKm?: number;
  universityId?: string;
  sortBy: DishCompareSort;
}): Promise<DishComparisonSummary> {
  const cleanQuery = params.query.trim() || 'Cơm gà';

  try {
    const apiRes = await studentApi.compareDishes({
      q: cleanQuery,
      latitude: params.latitude,
      longitude: params.longitude,
      radiusKm: params.radiusKm,
      universityId: params.universityId,
      sortBy: params.sortBy,
    });
    if (apiRes && Array.isArray(apiRes.items)) {
      return apiRes;
    }
  } catch {
    // Fallback to client-side live aggregation using existing Render APIs
  }

  // Fallback aggregation from live Render endpoints
  const [broadRes, keywordRes] = await Promise.all([
    studentApi
      .searchPlaces({
        universityId: params.universityId || undefined,
        page: 0,
        size: 60,
      })
      .catch(() => null),
    studentApi
      .searchPlaces({
        q: cleanQuery,
        universityId: params.universityId || undefined,
        page: 0,
        size: 30,
      })
      .catch(() => null),
  ]);

  const placeMap = new Map<string, RestaurantSummary>();
  for (const p of [...(keywordRes?.content || []), ...(broadRes?.content || [])]) {
    if (p?.placeId && !placeMap.has(p.placeId)) {
      placeMap.set(p.placeId, p);
    }
  }

  const allPlaces = Array.from(placeMap.values()).filter((p) => {
    if (params.radiusKm && params.latitude != null && params.longitude != null) {
      const dist = computeDistanceKm(params.latitude, params.longitude, p.latitude, p.longitude);
      if (dist != null && dist > params.radiusKm) return false;
    }
    return true;
  });

  // Prioritize places matching by name/cuisine/description first, plus check menus for top 18 places
  const directMatched = allPlaces.filter((p) =>
    matchesDishQuery(
      [
        p.name,
        p.cuisine,
        p.type,
        ...(p.categoryNames || []),
        ...(p.bestForTags || []),
        p.landmarkHint,
      ]
        .filter(Boolean)
        .join(' '),
      cleanQuery
    )
  );

  const inspectPool = [
    ...directMatched,
    ...allPlaces.filter((p) => !directMatched.some((d) => d.placeId === p.placeId)),
  ].slice(0, 18);

  const enrichedRaw = await Promise.all(
    inspectPool.map(async (place) => {
      const [menuRes, revRes] = await Promise.all([
        studentApi.getPlaceMenu(place.placeId).catch(() => null),
        studentApi
          .getPlaceReviews(place.placeId, { page: 0, size: 20, sortBy: 'newest' })
          .catch(() => null),
      ]);

      const allMenuItems = [
        ...(menuRes?.categories || []).flatMap((c) => c.items || []),
        ...(menuRes?.uncategorizedItems || []),
      ].filter((it) => it.isAvailable !== false && typeof it.price === 'number' && it.price > 0);

      const matchedMenuItem = allMenuItems
        .filter((it) => matchesDishQuery(`${it.name} ${it.description || ''}`, cleanQuery))
        .sort((a, b) => (a.price || 0) - (b.price || 0))[0];

      const reviews = (revRes?.content || []).map((r) => hydrateStructuredReview(r));
      const portionScores = reviews
        .map((r) => r.resolvedPortionRating)
        .filter((v): v is number => typeof v === 'number' && v > 0);
      const tasteScores = reviews
        .map((r) => r.tasteRating)
        .filter((v): v is number => typeof v === 'number' && v > 0);
      const priceScores = reviews
        .map((r) => r.priceRating)
        .filter((v): v is number => typeof v === 'number' && v > 0);

      const avgOf = (arr: number[]) =>
        arr.length > 0 ? Math.round((arr.reduce((a, b) => a + b, 0) / arr.length) * 10) / 10 : null;

      // Latest student review matching the dish with real spentAmount
      const latestRevWithDish = reviews.find((r) => {
        if (!r.spentAmount || r.spentAmount < 5000) return false;
        return (
          r.cleanDishes.some((d) => matchesDishQuery(d, cleanQuery)) ||
          matchesDishQuery(`${r.title || ''} ${r.content}`, cleanQuery)
        );
      });

      const isPlaceDirectMatch = directMatched.some((d) => d.placeId === place.placeId);
      if (!matchedMenuItem && !latestRevWithDish && !isPlaceDirectMatch) {
        return null;
      }

      let recordedPrice: number | null = null;
      let priceSource: 'MENU_ITEM' | 'STUDENT_REVIEW' | 'PLACE_RANGE' = 'PLACE_RANGE';
      let priceSourceLabel = 'Mức giá tham khảo quán';
      let matchedDishName = `${cleanQuery} · ${place.name}`;
      let dishImageUrl = place.coverPhotoUrl || place.coverUrl || place.avatarUrl || null;
      let priceUpdatedAt: string | null = place.liveStatusUpdatedAt || null;
      let dishId: string | null = null;

      if (matchedMenuItem && matchedMenuItem.price) {
        recordedPrice = matchedMenuItem.price;
        priceSource = 'MENU_ITEM';
        priceSourceLabel = 'Thực đơn quán';
        matchedDishName = matchedMenuItem.name;
        dishId = matchedMenuItem.itemId;
        if (matchedMenuItem.imageUrl) dishImageUrl = matchedMenuItem.imageUrl;
      }

      if (latestRevWithDish && latestRevWithDish.spentAmount) {
        if (recordedPrice == null || priceSource === 'PLACE_RANGE') {
          recordedPrice = latestRevWithDish.spentAmount;
          priceSource = 'STUDENT_REVIEW';
          priceSourceLabel = 'Review thực tế SV';
          priceUpdatedAt = latestRevWithDish.createdAt || priceUpdatedAt;
          const exactDish = latestRevWithDish.cleanDishes.find((d) =>
            matchesDishQuery(d, cleanQuery)
          );
          if (exactDish) matchedDishName = exactDish;
        }
      }

      if (recordedPrice == null) {
        recordedPrice = resolvePlacePrice(place);
      }
      if (!recordedPrice || recordedPrice <= 0) return null;

      const distKm =
        place.distanceKm ??
        computeDistanceKm(params.latitude, params.longitude, place.latitude, place.longitude);

      return {
        place,
        dishId,
        matchedDishName,
        dishImageUrl,
        recordedPrice,
        priceSource,
        priceSourceLabel,
        priceUpdatedAt: priceUpdatedAt || new Date().toISOString(),
        distKm,
        avgPortionRating: avgOf(portionScores),
        portionReviewCount: portionScores.length,
        avgTasteRating: avgOf(tasteScores),
        avgPriceRating: avgOf(priceScores),
      };
    })
  );

  const valid = enrichedRaw.filter((x): x is NonNullable<typeof x> => x !== null);
  const sampleCount = valid.length;

  if (sampleCount === 0) {
    return {
      query: cleanQuery,
      sampleCount: 0,
      placesWithPortionReviews: 0,
      hasSufficientDataForLowestClaim: false,
      dataConfidenceNote: `Chưa ghi nhận quán nào bán món "${cleanQuery}" trong khu vực hiện tại. Hãy thử món phổ biến khác hoặc mở rộng bán kính tìm kiếm.`,
      items: [],
    };
  }

  const avgPrice = Math.round(
    valid.reduce((acc, cur) => acc + cur.recordedPrice, 0) / sampleCount
  );
  const lowest = valid.reduce((min, cur) => (cur.recordedPrice < min.recordedPrice ? cur : min));
  const highest = valid.reduce((max, cur) => (cur.recordedPrice > max.recordedPrice ? cur : max));
  const latestUpdatedAt = valid
    .map((v) => v.priceUpdatedAt)
    .sort((a, b) => new Date(b).getTime() - new Date(a).getTime())[0];

  const hasSufficientData = sampleCount >= MIN_SAMPLE_FOR_LOWEST_CLAIM;
  let placesWithPortionReviews = 0;
  const portionCounts = new Map<string, number>();

  const builtItems: DishComparisonItem[] = valid.map((v) => {
    const diffPct = avgPrice > 0 ? Math.round(((v.recordedPrice - avgPrice) / avgPrice) * 100) : 0;
    const portion = classifyPortion(v.avgPortionRating, v.portionReviewCount);
    if (portion.tier !== 'UNRATED') {
      placesWithPortionReviews++;
      portionCounts.set(portion.label, (portionCounts.get(portion.label) || 0) + 1);
    }

    const val = computeValueScore({
      price: v.recordedPrice,
      avgPrice,
      avgPortion: v.avgPortionRating,
      avgTaste: v.avgTasteRating,
      avgPriceRating: v.avgPriceRating,
      placeRating: v.place.rating,
      diffPct,
      portionLabel: portion.label,
    });

    return {
      placeId: v.place.placeId,
      placeName: v.place.name,
      placeAddress: v.place.address,
      district: v.place.district,
      placeCoverUrl: v.place.coverPhotoUrl || v.place.coverUrl || v.place.avatarUrl,
      isOpenNow: v.place.isOpenNow,
      distanceKm: v.distKm ?? null,
      dishId: v.dishId,
      matchedDishName: v.matchedDishName,
      dishImageUrl: v.dishImageUrl,
      recordedPrice: v.recordedPrice,
      priceMin: v.place.priceMin,
      priceMax: v.place.priceMax,
      priceSource: v.priceSource,
      priceSourceLabel: v.priceSourceLabel,
      priceUpdatedAt: v.priceUpdatedAt,
      priceFreshness: resolveFreshness(v.priceUpdatedAt),
      priceDiffPercent: diffPct,
      isLowestRecorded: hasSufficientData && v.recordedPrice === lowest.recordedPrice,
      avgPortionRating: v.avgPortionRating,
      portionTier: portion.tier,
      portionLabel: portion.label,
      portionReviewCount: v.portionReviewCount,
      avgTasteRating: v.avgTasteRating,
      avgPriceRating: v.avgPriceRating,
      placeRating: v.place.rating ?? null,
      totalReviews: v.place.totalReviews || 0,
      valueForMoneyScore: val.score,
      valueTier: val.tier,
      valueLabel: val.label,
      valueBreakdownNote: val.note,
    };
  });

  const sorted = sortItems(builtItems, params.sortBy);
  const bestValue = [...sorted].sort((a, b) => b.valueForMoneyScore - a.valueForMoneyScore)[0];
  let dominantPortionLabel = 'Chưa đủ đánh giá khẩu phần';
  let topPortionCnt = 0;
  portionCounts.forEach((cnt, lbl) => {
    if (cnt > topPortionCnt) {
      topPortionCnt = cnt;
      dominantPortionLabel = lbl;
    }
  });

  const dataConfidenceNote = hasSufficientData
    ? `Tổng hợp từ ${sampleCount} quán quanh khu vực. Giá luôn gắn nguồn và thời điểm cập nhật gần nhất — không khẳng định tuyệt đối ngoài phạm vi dữ liệu đã ghi nhận.`
    : `Mới ghi nhận dữ liệu từ ${sampleCount} quán cho món "${cleanQuery}" (cần tối thiểu ${MIN_SAMPLE_FOR_LOWEST_CLAIM} quán để kết luận mức giá thấp nhất khu vực). Hãy đóng góp thêm review giá thực tế!`;

  return {
    query: cleanQuery,
    sampleCount,
    averagePrice: avgPrice,
    lowestRecordedPrice: lowest.recordedPrice,
    lowestRecordedPlaceId: lowest.place.placeId,
    lowestRecordedPlaceName: lowest.place.name,
    lowestRecordedUpdatedAt: lowest.priceUpdatedAt,
    highestRecordedPrice: highest.recordedPrice,
    latestPriceUpdatedAt: latestUpdatedAt,
    placesWithPortionReviews,
    dominantPortionLabel,
    bestValuePlaceId: bestValue?.placeId,
    bestValuePlaceName: bestValue?.placeName,
    bestValueScore: bestValue?.valueForMoneyScore,
    hasSufficientDataForLowestClaim: hasSufficientData,
    dataConfidenceNote,
    items: sorted,
  };
}
