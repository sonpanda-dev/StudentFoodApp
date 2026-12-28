import type { RestaurantSummary } from '../types/student';

export type BudgetRangeId = 'UNDER_20K' | '20_35K' | '35_50K' | 'OVER_50K';
export type TimeSlotId = 'MORNING' | 'NOON' | 'EVENING' | 'LATE_NIGHT';
export type MealNeedId = 'FILLING' | 'SNACK' | 'DRINK';
export type GroupSizeId = 'SOLO' | 'COUPLE' | 'GROUP';
export type AmenityId = 'SEATING' | 'AC' | 'WIFI' | 'STUDY' | 'PARKING' | 'QR';
export type StudentScenarioId =
  | 'BUDGET_25K'
  | 'NEAR_CAMPUS'
  | 'GROUP_BILL'
  | 'LATE_NIGHT'
  | 'GOOD_AND_CHEAP'
  | 'STUDY_DEADLINE';

export interface BudgetPresetOption {
  id: BudgetRangeId;
  label: string;
  shortLabel: string;
  minPrice?: number;
  maxPrice?: number;
}

export const STUDENT_BUDGET_PRESETS: BudgetPresetOption[] = [
  { id: 'UNDER_20K', label: 'Dưới 20K', shortLabel: '< 20K', minPrice: 0, maxPrice: 20000 },
  { id: '20_35K', label: '20K – 35K', shortLabel: '20–35K', minPrice: 20000, maxPrice: 35000 },
  { id: '35_50K', label: '35K – 50K', shortLabel: '35–50K', minPrice: 35000, maxPrice: 50000 },
  { id: 'OVER_50K', label: 'Trên 50K', shortLabel: '> 50K', minPrice: 50000, maxPrice: undefined },
];

export const STUDENT_DISTANCE_OPTIONS: Array<{ km: number; label: string }> = [
  { km: 0.5, label: '500m' },
  { km: 1, label: '1km' },
  { km: 3, label: '3km' },
];

export const STUDENT_TIME_SLOTS: Array<{ id: TimeSlotId; label: string; hint: string }> = [
  { id: 'MORNING', label: 'Sáng', hint: '05h – 11h' },
  { id: 'NOON', label: 'Trưa', hint: '11h – 15h' },
  { id: 'EVENING', label: 'Tối', hint: '17h – 22h' },
  { id: 'LATE_NIGHT', label: 'Đêm', hint: 'Sau 22h' },
];

export const STUDENT_MEAL_NEEDS: Array<{ id: MealNeedId; label: string; hint: string }> = [
  { id: 'FILLING', label: 'Ăn no', hint: 'Cơm, bún, phở, lẩu' },
  { id: 'SNACK', label: 'Ăn vặt', hint: 'Bánh mì, xiên, chè' },
  { id: 'DRINK', label: 'Uống nước', hint: 'Trà sữa, cafe, trà' },
];

export const STUDENT_GROUP_SIZES: Array<{ id: GroupSizeId; label: string; hint: string }> = [
  { id: 'SOLO', label: 'Đi một mình', hint: 'Nhanh gọn, thoải mái' },
  { id: 'COUPLE', label: 'Đi đôi', hint: 'Không gian dễ chịu' },
  { id: 'GROUP', label: 'Nhóm bạn', hint: 'Bàn rộng, chia bill' },
];

export const STUDENT_AMENITY_OPTIONS: Array<{ id: AmenityId; label: string; core?: boolean }> = [
  { id: 'SEATING', label: 'Có chỗ ngồi', core: true },
  { id: 'AC', label: 'Điều hòa', core: true },
  { id: 'WIFI', label: 'Wi-Fi', core: true },
  { id: 'STUDY', label: 'Chỗ học bài' },
  { id: 'PARKING', label: 'Gửi xe' },
  { id: 'QR', label: 'Thanh toán QR' },
];

export interface StudentDiscoveryFilterPatch {
  minPrice?: number;
  maxPrice?: number;
  radiusKm?: number;
  timeSlot?: TimeSlotId;
  mealNeed?: MealNeedId;
  groupSize?: GroupSizeId;
  amenities?: AmenityId[];
  minRating?: number;
  openNow?: boolean;
  sortBy?: string;
}

export interface StudentScenarioDefinition {
  id: StudentScenarioId;
  title: string;
  question: string;
  subtitle: string;
  badge: string;
  accentClass: string;
  patch: StudentDiscoveryFilterPatch;
}

export const STUDENT_SCENARIOS: StudentScenarioDefinition[] = [
  {
    id: 'BUDGET_25K',
    title: 'Có 25K ăn gì?',
    question: 'Có 25.000đ thì ăn gì?',
    subtitle: 'Cơm bình dân, xôi, bánh mì no bụng dưới 25K',
    badge: '≤ 25K',
    accentClass: 'bg-emerald-500/12 text-emerald-700 dark:text-emerald-300 border-emerald-500/25',
    patch: {
      minPrice: 0,
      maxPrice: 25000,
      mealNeed: 'FILLING',
      sortBy: 'price_asc',
    },
  },
  {
    id: 'NEAR_CAMPUS',
    title: 'Ngon gần trường',
    question: 'Quán nào ngon gần trường?',
    subtitle: 'Trong bán kính 1km · Đánh giá cao, đi bộ tới ngay',
    badge: '≤ 1km',
    accentClass: 'bg-sky-500/12 text-sky-700 dark:text-sky-300 border-sky-500/25',
    patch: {
      radiusKm: 1,
      minRating: 4.0,
      sortBy: 'distance',
    },
  },
  {
    id: 'GROUP_BILL',
    title: 'Đi nhóm 4 người',
    question: 'Đi ăn nhóm 4 người chọn quán nào?',
    subtitle: 'Lẩu, nướng, gà rán, bàn rộng dễ chia bill',
    badge: 'Nhóm bạn',
    accentClass: 'bg-orange-500/12 text-orange-700 dark:text-orange-300 border-orange-500/25',
    patch: {
      groupSize: 'GROUP',
      amenities: ['SEATING'],
      minRating: 4.0,
      sortBy: 'rating',
    },
  },
  {
    id: 'LATE_NIGHT',
    title: 'Đồ ăn đêm',
    question: 'Quán nào có đồ ăn đêm?',
    subtitle: 'Cứu đói khuya sau 22h & các quán mở xuyên đêm',
    badge: 'Sau 22h',
    accentClass: 'bg-indigo-500/12 text-indigo-700 dark:text-indigo-300 border-indigo-500/25',
    patch: {
      timeSlot: 'LATE_NIGHT',
      sortBy: 'rating',
    },
  },
  {
    id: 'GOOD_AND_CHEAP',
    title: 'Vừa ngon vừa rẻ',
    question: 'Có quán nào vừa ngon vừa rẻ?',
    subtitle: 'Điểm đánh giá ≥ 4.0★ mà giá vẫn mềm dưới 35K',
    badge: 'Ngon · Rẻ',
    accentClass: 'bg-rose-500/12 text-rose-700 dark:text-rose-300 border-rose-500/25',
    patch: {
      maxPrice: 35000,
      minRating: 4.0,
      sortBy: 'value',
    },
  },
  {
    id: 'STUDY_DEADLINE',
    title: 'Chỗ ngồi học bài',
    question: 'Quán nào có chỗ ngồi học bài?',
    subtitle: 'Có chỗ ngồi thoải mái, Wi-Fi ổn định & điều hòa',
    badge: 'Wi-Fi · AC',
    accentClass: 'bg-amber-500/12 text-amber-700 dark:text-amber-300 border-amber-500/25',
    patch: {
      amenities: ['SEATING', 'WIFI', 'AC'],
      sortBy: 'rating',
    },
  },
];

export function buildScenarioExploreUrl(scenarioId: StudentScenarioId): string {
  return `/student/explore?scenario=${encodeURIComponent(scenarioId)}`;
}

export function calculateHaversineKm(
  lat1?: number | null,
  lon1?: number | null,
  lat2?: number | null,
  lon2?: number | null
): number | undefined {
  if (
    lat1 == null ||
    lon1 == null ||
    lat2 == null ||
    lon2 == null ||
    Number.isNaN(lat1) ||
    Number.isNaN(lon1) ||
    Number.isNaN(lat2) ||
    Number.isNaN(lon2)
  ) {
    return undefined;
  }
  const toRad = (deg: number) => (deg * Math.PI) / 180;
  const R = 6371;
  const dLat = toRad(lat2 - lat1);
  const dLon = toRad(lon2 - lon1);
  const a =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  return Math.round(R * c * 100) / 100;
}

function buildSearchBlob(place: RestaurantSummary): string {
  return [
    place.name,
    place.cuisine,
    place.type,
    place.spotType,
    place.address,
    place.landmarkHint,
    ...(place.amenities || []),
    ...(place.bestForTags || []),
    ...(place.timeSlots || []),
  ]
    .filter(Boolean)
    .join(' ')
    .toLowerCase();
}

function isLateNightHours(openingHours?: string, is24h?: boolean): boolean {
  if (is24h) return true;
  if (!openingHours || !openingHours.includes('-')) return false;
  const parts = openingHours.split('-');
  if (parts.length < 2) return false;
  const closeHour = parseInt(parts[1].trim().split(':')[0], 10);
  if (Number.isNaN(closeHour)) return false;
  return closeHour >= 22 || closeHour <= 4;
}

export function matchesTimeSlotClient(place: RestaurantSummary, slot?: TimeSlotId | ''): boolean {
  if (!slot) return true;
  const slots = (place.timeSlots || []).map((s) => s.toUpperCase());
  if (slots.length > 0) {
    if (slot === 'NOON' && (slots.includes('NOON') || slots.includes('LUNCH') || slots.includes('AFTERNOON'))) {
      return true;
    }
    if (slots.includes(slot)) return true;
  }
  const blob = buildSearchBlob(place);
  if (slot === 'LATE_NIGHT') {
    return (
      isLateNightHours(place.openingHours, place.is24h) ||
      blob.includes('đêm') ||
      blob.includes('khuya') ||
      blob.includes('24h') ||
      blob.includes('24/7')
    );
  }
  if (place.is24h) return true;
  if (place.openingHours && place.openingHours.includes('-')) {
    const [openStr, closeStr] = place.openingHours.split('-');
    const openHour = parseInt(openStr.trim().split(':')[0], 10);
    const closeHour = parseInt(closeStr.trim().split(':')[0], 10);
    if (!Number.isNaN(openHour) && !Number.isNaN(closeHour)) {
      const effectiveClose = closeHour < openHour ? closeHour + 24 : closeHour;
      if (slot === 'MORNING') return openHour <= 10 && effectiveClose >= 7;
      if (slot === 'NOON') return openHour <= 13 && effectiveClose >= 11;
      if (slot === 'EVENING') return openHour <= 21 && effectiveClose >= 18;
    }
  }
  if (slot === 'MORNING') {
    return (
      blob.includes('sáng') ||
      blob.includes('bánh mì') ||
      blob.includes('xôi') ||
      blob.includes('phở') ||
      blob.includes('bún') ||
      blob.includes('cháo')
    );
  }
  return true;
}

export function matchesMealNeedClient(place: RestaurantSummary, need?: MealNeedId | ''): boolean {
  if (!need) return true;
  const blob = buildSearchBlob(place);
  const t = (place.type || '').toUpperCase();
  if (need === 'FILLING') {
    return (
      t === 'RESTAURANT' ||
      t === 'CANTEEN' ||
      ['cơm', 'bún', 'phở', 'mì', 'lẩu', 'nướng', 'xôi', 'cháo', 'buffet'].some((k) =>
        blob.includes(k)
      )
    );
  }
  if (need === 'SNACK') {
    return (
      t === 'STREET_FOOD' ||
      t === 'FAST_FOOD' ||
      t === 'BAKERY' ||
      ['ăn vặt', 'vỉa hè', 'bánh mì', 'chè', 'gà rán', 'xiên', 'nem', 'bánh tráng', 'kem'].some(
        (k) => blob.includes(k)
      )
    );
  }
  if (need === 'DRINK') {
    return (
      t === 'CAFE' ||
      ['trà sữa', 'cà phê', 'cafe', 'coffee', 'đồ uống', 'nước ép', 'sinh tố', 'trà chanh', 'matcha'].some(
        (k) => blob.includes(k)
      )
    );
  }
  return true;
}

export function matchesGroupSizeClient(place: RestaurantSummary, group?: GroupSizeId | ''): boolean {
  if (!group) return true;
  const blob = buildSearchBlob(place);
  const t = (place.type || '').toUpperCase();
  if (group === 'SOLO') {
    return (
      t === 'CANTEEN' ||
      t === 'FAST_FOOD' ||
      t === 'STREET_FOOD' ||
      t === 'CAFE' ||
      Boolean(place.studyFriendly) ||
      ['cơm', 'bún', 'phở', 'bánh mì', 'xôi', 'một mình', 'nhanh'].some((k) => blob.includes(k))
    );
  }
  if (group === 'COUPLE') {
    return (
      t === 'CAFE' ||
      t === 'RESTAURANT' ||
      t === 'BAKERY' ||
      ['trà sữa', 'cà phê', 'cafe', 'lẩu', 'nướng', 'hẹn hò', 'view', 'chill'].some((k) =>
        blob.includes(k)
      )
    );
  }
  if (group === 'GROUP') {
    return (
      Boolean(place.groupFriendly) ||
      ['lẩu', 'nướng', 'nhóm', 'bbq', 'buffet', 'rộng', 'bàn lớn', 'gà rán', 'pizza'].some((k) =>
        blob.includes(k)
      )
    );
  }
  return true;
}

export function matchesAmenitiesClient(place: RestaurantSummary, amenities: AmenityId[]): boolean {
  if (!amenities.length) return true;
  const blob = [
    ...(place.amenities || []),
    ...(place.bestForTags || []),
    place.type,
    place.spotType,
    place.name,
  ]
    .filter(Boolean)
    .join(' ')
    .toLowerCase();

  return amenities.every((token) => {
    switch (token) {
      case 'WIFI':
        return Boolean(place.studyFriendly) || blob.includes('wi-fi') || blob.includes('wifi');
      case 'AC':
        return (
          blob.includes('điều hòa') ||
          blob.includes('máy lạnh') ||
          blob.includes('air_conditioning')
        );
      case 'SEATING':
        return (
          (place.spotType || 'FIXED_SHOP').toUpperCase() !== 'MOBILE_CART' ||
          blob.includes('chỗ ngồi') ||
          blob.includes('bàn') ||
          blob.includes('rộng')
        );
      case 'STUDY':
        return (
          Boolean(place.studyFriendly) ||
          (place.type || '').toUpperCase() === 'CAFE' ||
          blob.includes('học bài') ||
          blob.includes('ổ cắm') ||
          blob.includes('yên tĩnh') ||
          blob.includes('deadline')
        );
      case 'PARKING':
        return (
          blob.includes('đậu xe') ||
          blob.includes('đỗ xe') ||
          blob.includes('gửi xe') ||
          blob.includes('parking')
        );
      case 'QR':
        return (
          blob.includes('qr') ||
          blob.includes('chuyển khoản') ||
          blob.includes('thẻ') ||
          blob.includes('momo')
        );
      default:
        return true;
    }
  });
}

export function computePlaceValueScore(place: RestaurantSummary): number {
  const rating = Number(place.rating || 3.5);
  const price =
    (place.avgPricePerPerson && place.avgPricePerPerson > 0
      ? place.avgPricePerPerson
      : place.priceMin && place.priceMin > 0
      ? place.priceMin
      : 35000);
  const priceBonus = Math.min(2.5, Math.max(0.4, 60000 / Math.max(15000, price)));
  return rating * 2 + priceBonus;
}

export function refinePlacesForStudentNeeds(
  rawPlaces: RestaurantSummary[],
  opts: {
    userLat?: number;
    userLng?: number;
    minPrice?: number;
    maxPrice?: number;
    radiusKm?: number;
    timeSlot?: TimeSlotId | '';
    mealNeed?: MealNeedId | '';
    groupSize?: GroupSizeId | '';
    amenities?: AmenityId[];
    sortBy?: string;
  }
): RestaurantSummary[] {
  const enriched = rawPlaces.map((p) => {
    const computedDist =
      p.distanceKm != null
        ? p.distanceKm
        : calculateHaversineKm(opts.userLat, opts.userLng, p.latitude, p.longitude);
    return computedDist != null ? { ...p, distanceKm: computedDist } : p;
  });

  const filtered = enriched.filter((p) => {
    if (opts.radiusKm && opts.radiusKm > 0) {
      if (p.distanceKm == null || p.distanceKm > opts.radiusKm) return false;
    }
    if (opts.minPrice != null && opts.minPrice > 0) {
      const upper = p.priceMax && p.priceMax > 0 ? p.priceMax : p.avgPricePerPerson || p.priceMin || 0;
      if (upper > 0 && upper < opts.minPrice) return false;
    }
    if (opts.maxPrice != null && opts.maxPrice > 0) {
      const lower = p.priceMin && p.priceMin > 0 ? p.priceMin : p.avgPricePerPerson || p.priceMax || 0;
      if (lower > 0 && lower > opts.maxPrice) return false;
    }
    if (!matchesTimeSlotClient(p, opts.timeSlot)) return false;
    if (!matchesMealNeedClient(p, opts.mealNeed)) return false;
    if (!matchesGroupSizeClient(p, opts.groupSize)) return false;
    if (!matchesAmenitiesClient(p, opts.amenities || [])) return false;
    return true;
  });

  if (opts.sortBy === 'distance') {
    filtered.sort((a, b) => (a.distanceKm ?? Number.MAX_VALUE) - (b.distanceKm ?? Number.MAX_VALUE));
  } else if (opts.sortBy === 'value') {
    filtered.sort((a, b) => computePlaceValueScore(b) - computePlaceValueScore(a));
  } else if (opts.sortBy === 'price_asc') {
    filtered.sort(
      (a, b) =>
        (a.priceMin || a.avgPricePerPerson || Number.MAX_VALUE) -
        (b.priceMin || b.avgPricePerPerson || Number.MAX_VALUE)
    );
  }

  return filtered;
}
