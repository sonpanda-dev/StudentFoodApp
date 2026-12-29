import React, { useEffect, useId, useMemo, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import {
  AirVent,
  Armchair,
  ArrowLeft,
  Award,
  Car,
  Clock,
  Coffee,
  Cookie,
  Flame,
  History,
  Laptop,
  MapPin,
  Moon,
  QrCode,
  RotateCcw,
  Search,
  SlidersHorizontal,
  Star,
  Sun,
  Sunrise,
  Sunset,
  Trash2,
  User,
  Users,
  Utensils,
  Wallet,
  Wifi,
  X,
} from 'lucide-react';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import { useStudent } from '../../context/StudentContext';
import type { CategoryItem, RestaurantSummary, SearchHistoryRecord } from '../../types/student';
import {
  AdminCard,
  AdminErrorBanner,
  EmptyState,
  Pagination,
  useToast,
} from '../../components/UiPrimitives';
import {
  AndroidSectionHeader,
  formatVnd,
  StudentPlaceCard,
  StudentPlaceHorizontalCard,
} from '../../components/student/PlaceCard';
import {
  refinePlacesForStudentNeeds,
  STUDENT_AMENITY_OPTIONS,
  STUDENT_BUDGET_PRESETS,
  STUDENT_DISTANCE_OPTIONS,
  STUDENT_GROUP_SIZES,
  STUDENT_MEAL_NEEDS,
  STUDENT_SCENARIOS,
  STUDENT_TIME_SLOTS,
  type AmenityId,
  type BudgetRangeId,
  type GroupSizeId,
  type MealNeedId,
  type StudentScenarioId,
  type TimeSlotId,
} from '../../utils/studentDiscoveryFilters';

const POPULAR_SEARCHES = [
  'Cơm tấm',
  'Bún đậu',
  'Trà sữa',
  'Cà phê',
  'Phở bò',
  'Bánh mì',
  'Ăn vặt',
  'Lẩu nướng',
];

const SORT_OPTIONS = [
  { value: 'rating', label: 'Đánh giá cao nhất' },
  { value: 'value', label: 'Vừa ngon vừa rẻ' },
  { value: 'distance', label: 'Gần tôi nhất' },
  { value: 'price_asc', label: 'Giá thấp → cao' },
  { value: 'popular', label: 'Phổ biến nhất' },
];

const ScenarioPillIcon: React.FC<{ id: StudentScenarioId; className?: string }> = ({
  id,
  className = 'w-3.5 h-3.5',
}) => {
  switch (id) {
    case 'BUDGET_25K':
      return <Wallet aria-hidden="true" className={className} />;
    case 'NEAR_CAMPUS':
      return <MapPin aria-hidden="true" className={className} />;
    case 'GROUP_BILL':
      return <Users aria-hidden="true" className={className} />;
    case 'LATE_NIGHT':
      return <Moon aria-hidden="true" className={className} />;
    case 'GOOD_AND_CHEAP':
      return <Award aria-hidden="true" className={className} />;
    case 'STUDY_DEADLINE':
      return <Laptop aria-hidden="true" className={className} />;
  }
};

const TimeSlotIcon: React.FC<{ id: TimeSlotId; className?: string }> = ({
  id,
  className = 'w-3.5 h-3.5',
}) => {
  switch (id) {
    case 'MORNING':
      return <Sunrise aria-hidden="true" className={className} />;
    case 'NOON':
      return <Sun aria-hidden="true" className={className} />;
    case 'EVENING':
      return <Sunset aria-hidden="true" className={className} />;
    case 'LATE_NIGHT':
      return <Moon aria-hidden="true" className={className} />;
  }
};

const MealNeedIcon: React.FC<{ id: MealNeedId; className?: string }> = ({
  id,
  className = 'w-3.5 h-3.5',
}) => {
  switch (id) {
    case 'FILLING':
      return <Utensils aria-hidden="true" className={className} />;
    case 'SNACK':
      return <Cookie aria-hidden="true" className={className} />;
    case 'DRINK':
      return <Coffee aria-hidden="true" className={className} />;
  }
};

const AmenityIcon: React.FC<{ id: AmenityId; className?: string }> = ({
  id,
  className = 'w-3.5 h-3.5',
}) => {
  switch (id) {
    case 'SEATING':
      return <Armchair aria-hidden="true" className={className} />;
    case 'AC':
      return <AirVent aria-hidden="true" className={className} />;
    case 'WIFI':
      return <Wifi aria-hidden="true" className={className} />;
    case 'STUDY':
      return <Laptop aria-hidden="true" className={className} />;
    case 'PARKING':
      return <Car aria-hidden="true" className={className} />;
    case 'QR':
      return <QrCode aria-hidden="true" className={className} />;
  }
};

const ExploreGridSkeleton: React.FC = () => (
  <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5" aria-busy="true">
    {Array.from({ length: 6 }).map((_, i) => (
      <div
        key={i}
        className="rounded-[22px] bg-sf-surface border border-sf-outline-variant/65 overflow-hidden"
      >
        <div className="aspect-[16/10] w-full sf-skeleton" />
        <div className="p-4 space-y-2.5">
          <div className="h-4 w-3/4 rounded-full sf-skeleton" />
          <div className="h-3 w-full rounded-full sf-skeleton" />
          <div className="pt-2 border-t border-sf-outline-variant/50 flex justify-between">
            <div className="h-3.5 w-20 rounded-full sf-skeleton" />
            <div className="h-3.5 w-14 rounded-full sf-skeleton" />
          </div>
        </div>
      </div>
    ))}
  </div>
);

function parseInitialAmenities(raw: string | null): AmenityId[] {
  if (!raw) return [];
  const valid = new Set<string>(STUDENT_AMENITY_OPTIONS.map((a) => a.id));
  return raw
    .split(',')
    .map((s) => s.trim().toUpperCase())
    .filter((s): s is AmenityId => valid.has(s));
}

export const StudentExplorePage: React.FC = () => {
  const { isAuthenticated } = useAuth();
  const { universities, selectedUniversity, location } = useStudent();
  const { showSuccess, showError } = useToast();
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();

  // Resolve optional initial scenario or budget preset from URL
  const initialScenarioParam = (searchParams.get('scenario') || searchParams.get('studentPreset') || '')
    .trim()
    .toUpperCase() as StudentScenarioId | '';
  const initialScenarioDef = STUDENT_SCENARIOS.find((s) => s.id === initialScenarioParam);
  const initialBudgetParam = (searchParams.get('budget') || '').trim().toUpperCase() as BudgetRangeId | '';
  const initialBudgetDef = STUDENT_BUDGET_PRESETS.find((b) => b.id === initialBudgetParam);

  const [q, setQ] = useState(searchParams.get('q') || '');
  const [type, setType] = useState(searchParams.get('type') || '');
  const [universityId, setUniversityId] = useState(
    searchParams.get('universityId') || selectedUniversity?.id || ''
  );
  const [scenario, setScenario] = useState<StudentScenarioId | ''>(
    initialScenarioDef ? initialScenarioDef.id : ''
  );
  const [minPrice, setMinPrice] = useState(
    searchParams.get('minPrice') ||
      (initialBudgetDef?.minPrice != null && initialBudgetDef.minPrice > 0
        ? String(initialBudgetDef.minPrice)
        : initialScenarioDef?.patch.minPrice != null && initialScenarioDef.patch.minPrice > 0
        ? String(initialScenarioDef.patch.minPrice)
        : '')
  );
  const [maxPrice, setMaxPrice] = useState(
    searchParams.get('maxPrice') ||
      (initialBudgetDef?.maxPrice != null
        ? String(initialBudgetDef.maxPrice)
        : initialScenarioDef?.patch.maxPrice != null
        ? String(initialScenarioDef.patch.maxPrice)
        : '')
  );
  const [radiusKm, setRadiusKm] = useState<number | null>(() => {
    const raw = searchParams.get('radiusKm');
    if (raw && !Number.isNaN(Number(raw))) return Number(raw);
    return initialScenarioDef?.patch.radiusKm ?? null;
  });
  const [timeSlot, setTimeSlot] = useState<TimeSlotId | ''>(
    ((searchParams.get('timeSlot') || '').toUpperCase() as TimeSlotId) ||
      initialScenarioDef?.patch.timeSlot ||
      ''
  );
  const [mealNeed, setMealNeed] = useState<MealNeedId | ''>(
    ((searchParams.get('mealNeed') || '').toUpperCase() as MealNeedId) ||
      initialScenarioDef?.patch.mealNeed ||
      ''
  );
  const [groupSize, setGroupSize] = useState<GroupSizeId | ''>(
    ((searchParams.get('groupSize') || '').toUpperCase() as GroupSizeId) ||
      initialScenarioDef?.patch.groupSize ||
      ''
  );
  const [amenities, setAmenities] = useState<AmenityId[]>(() => {
    const parsed = parseInitialAmenities(searchParams.get('amenities'));
    if (parsed.length > 0) return parsed;
    return initialScenarioDef?.patch.amenities ? [...initialScenarioDef.patch.amenities] : [];
  });
  const [minRating, setMinRating] = useState<number>(
    Number(searchParams.get('minRating') || initialScenarioDef?.patch.minRating || 0)
  );
  const [openNow, setOpenNow] = useState(
    searchParams.get('openNow') === 'true' || Boolean(initialScenarioDef?.patch.openNow)
  );
  const [sortBy, setSortBy] = useState(
    searchParams.get('sortBy') || initialScenarioDef?.patch.sortBy || 'rating'
  );
  const [page, setPage] = useState(0);
  const [showMobileFilters, setShowMobileFilters] = useState(
    searchParams.get('openFilters') === '1' ||
      Boolean(initialScenarioDef || initialBudgetDef || type || maxPrice)
  );

  const [categories, setCategories] = useState<CategoryItem[]>([]);
  const [history, setHistory] = useState<SearchHistoryRecord[]>([]);
  const [places, setPlaces] = useState<RestaurantSummary[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [favoritedIds, setFavoritedIds] = useState<Record<string, boolean>>({});

  const searchInputId = useId();
  const desktopSearchInputId = useId();

  // Reference coordinates for distance filtering (explicitly filtered university, else user's own address)
  const activeUniversityObj = useMemo(
    () => (universityId ? universities.find((u) => u.id === universityId) || null : null),
    [universities, universityId]
  );
  const refLat = activeUniversityObj?.latitude ?? location.latitude;
  const refLng = activeUniversityObj?.longitude ?? location.longitude;
  const refAreaLabel = activeUniversityObj?.shortName || activeUniversityObj?.name || location.label;

  useEffect(() => {
    studentApi
      .getCategories()
      .then((c) => setCategories(c.filter((i) => i.active !== false)))
      .catch(() => {});
  }, []);

  const loadHistory = async () => {
    if (!isAuthenticated) return;
    try {
      setHistory(await studentApi.getSearchHistory(10));
    } catch {
      // ignore
    }
  };

  useEffect(() => {
    loadHistory();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isAuthenticated]);

  const hasClientRefinableFilter = Boolean(
    radiusKm || timeSlot || mealNeed || groupSize || amenities.length > 0 || sortBy === 'distance' || sortBy === 'value'
  );

  const loadPlaces = async (queryOverride?: string) => {
    const activeQ = queryOverride !== undefined ? queryOverride : q;
    const minP = minPrice ? Number(minPrice) : undefined;
    const maxP = maxPrice ? Number(maxPrice) : undefined;
    const pageSize = 12;

    setLoading(true);
    setError('');
    try {
      // Request a larger slice when 6-dimension filters are active so hybrid client-refinement works seamlessly
      // against both current Render production API and upgraded Spring Boot backend.
      const res = await studentApi.searchPlaces({
        q: activeQ.trim() || undefined,
        type: type || undefined,
        universityId: universityId || undefined,
        studentPreset: scenario || undefined,
        minPrice: minP,
        maxPrice: maxP,
        minRating: minRating > 0 ? minRating : undefined,
        openNow: openNow || undefined,
        amenities: amenities.length > 0 ? amenities.join(',') : undefined,
        latitude: refLat,
        longitude: refLng,
        radiusKm: radiusKm ?? undefined,
        timeSlot: timeSlot || undefined,
        mealNeed: mealNeed || undefined,
        groupSize: groupSize || undefined,
        sortBy,
        page: hasClientRefinableFilter ? 0 : page,
        size: hasClientRefinableFilter ? 50 : pageSize,
      });

      const raw = res?.content || [];
      if (hasClientRefinableFilter) {
        const refined = refinePlacesForStudentNeeds(raw, {
          userLat: refLat,
          userLng: refLng,
          minPrice: minP,
          maxPrice: maxP,
          radiusKm: radiusKm ?? undefined,
          timeSlot,
          mealNeed,
          groupSize,
          amenities,
          sortBy,
        });
        const total = refined.length;
        const computedPages = Math.max(1, Math.ceil(total / pageSize));
        const safePage = Math.min(page, computedPages - 1);
        const start = safePage * pageSize;
        setPlaces(refined.slice(start, start + pageSize));
        setTotalElements(total);
        setTotalPages(total === 0 ? 0 : computedPages);
      } else {
        const withDist = refinePlacesForStudentNeeds(raw, {
          userLat: refLat,
          userLng: refLng,
        });
        setPlaces(withDist);
        setTotalPages(res?.totalPages || 0);
        setTotalElements(res?.totalElements || 0);
      }
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadPlaces();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [
    type,
    universityId,
    scenario,
    minPrice,
    maxPrice,
    radiusKm,
    timeSlot,
    mealNeed,
    groupSize,
    amenities,
    minRating,
    openNow,
    sortBy,
    page,
    refLat,
    refLng,
  ]);

  const applyScenario = (targetId: StudentScenarioId) => {
    if (scenario === targetId) {
      resetAllFilters();
      return;
    }
    const def = STUDENT_SCENARIOS.find((s) => s.id === targetId);
    if (!def) return;
    setScenario(def.id);
    setMinPrice(def.patch.minPrice != null && def.patch.minPrice > 0 ? String(def.patch.minPrice) : '');
    setMaxPrice(def.patch.maxPrice != null ? String(def.patch.maxPrice) : '');
    setRadiusKm(def.patch.radiusKm ?? null);
    setTimeSlot(def.patch.timeSlot ?? '');
    setMealNeed(def.patch.mealNeed ?? '');
    setGroupSize(def.patch.groupSize ?? '');
    setAmenities(def.patch.amenities ? [...def.patch.amenities] : []);
    setMinRating(def.patch.minRating ?? 0);
    setOpenNow(Boolean(def.patch.openNow));
    setSortBy(def.patch.sortBy || 'rating');
    setPage(0);
    const next = new URLSearchParams(searchParams);
    next.set('scenario', def.id);
    setSearchParams(next, { replace: true });
  };

  const toggleBudgetPreset = (presetId: BudgetRangeId) => {
    const def = STUDENT_BUDGET_PRESETS.find((b) => b.id === presetId);
    if (!def) return;
    const expectedMin = def.minPrice && def.minPrice > 0 ? String(def.minPrice) : '';
    const expectedMax = def.maxPrice != null ? String(def.maxPrice) : '';
    const isSame = minPrice === expectedMin && maxPrice === expectedMax;
    setScenario('');
    if (isSame) {
      setMinPrice('');
      setMaxPrice('');
    } else {
      setMinPrice(expectedMin);
      setMaxPrice(expectedMax);
    }
    setPage(0);
  };

  const toggleAmenity = (id: AmenityId) => {
    setScenario('');
    setAmenities((prev) =>
      prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id]
    );
    setPage(0);
  };

  const runSearch = (keyword: string) => {
    setQ(keyword);
    setPage(0);
    const trimmed = keyword.trim();
    const next = new URLSearchParams(searchParams);
    if (trimmed) next.set('q', trimmed);
    else next.delete('q');
    setSearchParams(next, { replace: true });
    if (trimmed && isAuthenticated) {
      studentApi.addSearchHistory(trimmed).then(loadHistory).catch(() => {});
    }
    loadPlaces(trimmed);
  };

  const resetAllFilters = () => {
    setQ('');
    setType('');
    setUniversityId('');
    setScenario('');
    setMinPrice('');
    setMaxPrice('');
    setRadiusKm(null);
    setTimeSlot('');
    setMealNeed('');
    setGroupSize('');
    setAmenities([]);
    setMinRating(0);
    setOpenNow(false);
    setSortBy('rating');
    setPage(0);
    setSearchParams({}, { replace: true });
  };

  const handleFavoriteToggle = async (place: RestaurantSummary) => {
    if (!isAuthenticated) {
      navigate(`/login?redirect=${encodeURIComponent('/student/explore')}`);
      return;
    }
    const current = Boolean(favoritedIds[place.placeId]);
    try {
      const res = await studentApi.toggleFavoritePlace(place.placeId, current);
      setFavoritedIds((prev) => ({ ...prev, [place.placeId]: Boolean(res?.isFavorited) }));
      showSuccess(res?.isFavorited ? `Đã lưu "${place.name}".` : `Đã bỏ lưu "${place.name}".`);
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const handleClearHistory = async () => {
    try {
      await studentApi.clearSearchHistory();
      setHistory([]);
      showSuccess('Đã xóa lịch sử tìm kiếm.');
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const activeBudgetId = useMemo<BudgetRangeId | null>(() => {
    const found = STUDENT_BUDGET_PRESETS.find((b) => {
      const expMin = b.minPrice && b.minPrice > 0 ? String(b.minPrice) : '';
      const expMax = b.maxPrice != null ? String(b.maxPrice) : '';
      return minPrice === expMin && maxPrice === expMax;
    });
    return found ? found.id : null;
  }, [minPrice, maxPrice]);

  // Build readable active filter summary pills
  const activeFilterChips = useMemo(() => {
    const chips: Array<{ key: string; label: string; onRemove: () => void }> = [];
    if (minPrice || maxPrice) {
      const budgetDef = STUDENT_BUDGET_PRESETS.find((b) => b.id === activeBudgetId);
      const label = budgetDef
        ? `Ngân sách: ${budgetDef.label}`
        : minPrice && maxPrice
        ? `Giá: ${formatVnd(Number(minPrice))} – ${formatVnd(Number(maxPrice))}`
        : maxPrice
        ? `Dưới ${formatVnd(Number(maxPrice))}`
        : `Từ ${formatVnd(Number(minPrice))}`;
      chips.push({
        key: 'budget',
        label,
        onRemove: () => {
          setScenario('');
          setMinPrice('');
          setMaxPrice('');
          setPage(0);
        },
      });
    }
    if (radiusKm != null) {
      chips.push({
        key: 'radius',
        label: `Trong ${radiusKm < 1 ? `${Math.round(radiusKm * 1000)}m` : `${radiusKm}km`}`,
        onRemove: () => {
          setScenario('');
          setRadiusKm(null);
          setPage(0);
        },
      });
    }
    if (timeSlot) {
      const t = STUDENT_TIME_SLOTS.find((s) => s.id === timeSlot);
      chips.push({
        key: 'timeSlot',
        label: `Buổi: ${t?.label || timeSlot}`,
        onRemove: () => {
          setScenario('');
          setTimeSlot('');
          setPage(0);
        },
      });
    }
    if (mealNeed) {
      const m = STUDENT_MEAL_NEEDS.find((s) => s.id === mealNeed);
      chips.push({
        key: 'mealNeed',
        label: `Nhu cầu: ${m?.label || mealNeed}`,
        onRemove: () => {
          setScenario('');
          setMealNeed('');
          setPage(0);
        },
      });
    }
    if (groupSize) {
      const g = STUDENT_GROUP_SIZES.find((s) => s.id === groupSize);
      chips.push({
        key: 'groupSize',
        label: g?.label || groupSize,
        onRemove: () => {
          setScenario('');
          setGroupSize('');
          setPage(0);
        },
      });
    }
    amenities.forEach((am) => {
      const def = STUDENT_AMENITY_OPTIONS.find((a) => a.id === am);
      chips.push({
        key: `amenity_${am}`,
        label: def?.label || am,
        onRemove: () => toggleAmenity(am),
      });
    });
    if (type) {
      chips.push({
        key: 'type',
        label: `Món: ${type}`,
        onRemove: () => {
          setType('');
          setPage(0);
        },
      });
    }
    if (minRating > 0) {
      chips.push({
        key: 'rating',
        label: `Đánh giá ≥ ${minRating}★`,
        onRemove: () => {
          setScenario('');
          setMinRating(0);
          setPage(0);
        },
      });
    }
    if (openNow) {
      chips.push({
        key: 'openNow',
        label: 'Đang mở cửa',
        onRemove: () => {
          setOpenNow(false);
          setPage(0);
        },
      });
    }
    return chips;
  }, [
    minPrice,
    maxPrice,
    activeBudgetId,
    radiusKm,
    timeSlot,
    mealNeed,
    groupSize,
    amenities,
    type,
    minRating,
    openNow,
  ]);

  const activeFilterCount = activeFilterChips.length + (universityId ? 1 : 0);
  const activeScenarioDef = STUDENT_SCENARIOS.find((s) => s.id === scenario);

  const renderSixDimensionFilters = () => (
    <div className="space-y-5">
      {/* 1. Theo ngân sách */}
      <div className="space-y-2.5">
        <div className="flex items-center justify-between">
          <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
            <Wallet aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
            1. Ngân sách
          </span>
          {(minPrice || maxPrice) && (
            <button
              type="button"
              onClick={() => {
                setScenario('');
                setMinPrice('');
                setMaxPrice('');
                setPage(0);
              }}
              className="text-[11px] font-bold text-sf-primary hover:underline"
            >
              Xóa
            </button>
          )}
        </div>
        <div className="grid grid-cols-2 gap-1.5">
          {STUDENT_BUDGET_PRESETS.map((b) => {
            const active = activeBudgetId === b.id;
            return (
              <button
                key={b.id}
                type="button"
                aria-pressed={active}
                onClick={() => toggleBudgetPreset(b.id)}
                className={`h-9 px-2.5 rounded-xl text-xs font-bold transition text-center whitespace-nowrap ${
                  active
                    ? 'sf-gradient-btn text-white'
                    : 'bg-sf-surface-variant/65 text-sf-on-surface hover:bg-sf-soft hover:text-sf-primary border border-transparent'
                }`}
              >
                {b.label}
              </button>
            );
          })}
        </div>
        <div className="grid grid-cols-2 gap-2 pt-0.5">
          <input
            type="number"
            aria-label="Giá tối thiểu (VNĐ)"
            min={0}
            step={5000}
            value={minPrice}
            onChange={(e) => {
              setScenario('');
              setMinPrice(e.target.value);
              setPage(0);
            }}
            placeholder="Từ (đ)"
            className="w-full h-9 px-2.5 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface tabular-nums focus:outline-none focus:border-sf-primary"
          />
          <input
            type="number"
            aria-label="Giá tối đa (VNĐ)"
            min={0}
            step={5000}
            value={maxPrice}
            onChange={(e) => {
              setScenario('');
              setMaxPrice(e.target.value);
              setPage(0);
            }}
            placeholder="Đến (đ)"
            className="w-full h-9 px-2.5 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface tabular-nums focus:outline-none focus:border-sf-primary"
          />
        </div>
      </div>

      {/* 2. Theo khoảng cách */}
      <div className="space-y-2 pt-3 border-t border-sf-outline-variant/55">
        <div className="space-y-0.5">
          <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface whitespace-nowrap">
            <MapPin aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary shrink-0" />
            2. Khoảng cách
          </span>
          <p className="text-[11px] text-sf-on-surface-variant truncate">
            Tính từ: {refAreaLabel}
          </p>
        </div>
        <div className="grid grid-cols-3 gap-1.5">
          {STUDENT_DISTANCE_OPTIONS.map((d) => {
            const active = radiusKm === d.km;
            return (
              <button
                key={d.km}
                type="button"
                aria-pressed={active}
                onClick={() => {
                  setScenario('');
                  setRadiusKm(active ? null : d.km);
                  if (!active && sortBy === 'rating') setSortBy('distance');
                  setPage(0);
                }}
                className={`h-9 rounded-xl text-xs font-bold tabular-nums transition ${
                  active
                    ? 'sf-gradient-btn text-white'
                    : 'bg-sf-surface-variant/65 text-sf-on-surface hover:bg-sf-soft hover:text-sf-primary'
                }`}
              >
                ≤ {d.label}
              </button>
            );
          })}
        </div>
      </div>

      {/* 3. Theo thời điểm */}
      <div className="space-y-2 pt-3 border-t border-sf-outline-variant/55">
        <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
          <Clock aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
          3. Thời điểm
        </span>
        <div className="grid grid-cols-2 gap-1.5">
          {STUDENT_TIME_SLOTS.map((slot) => {
            const active = timeSlot === slot.id;
            return (
              <button
                key={slot.id}
                type="button"
                aria-pressed={active}
                onClick={() => {
                  setScenario('');
                  setTimeSlot(active ? '' : slot.id);
                  setPage(0);
                }}
                className={`h-10 px-3 rounded-xl text-left flex items-center gap-2 transition ${
                  active
                    ? 'sf-gradient-btn text-white'
                    : 'bg-sf-surface-variant/65 text-sf-on-surface hover:bg-sf-soft hover:text-sf-primary'
                }`}
              >
                <TimeSlotIcon id={slot.id} className="w-4 h-4 shrink-0" />
                <div className="min-w-0 leading-tight">
                  <p className="text-xs font-bold">{slot.label}</p>
                  <p className={`text-[10px] ${active ? 'text-white/85' : 'text-sf-on-surface-variant'}`}>
                    {slot.hint}
                  </p>
                </div>
              </button>
            );
          })}
        </div>
        <button
          type="button"
          aria-pressed={openNow}
          onClick={() => {
            setOpenNow((v) => !v);
            setPage(0);
          }}
          className={`w-full h-9 px-3 rounded-xl text-xs font-bold inline-flex items-center justify-center gap-1.5 transition ${
            openNow
              ? 'bg-emerald-600 text-white shadow-sm'
              : 'bg-sf-surface border border-sf-outline-variant/80 text-sf-on-surface hover:border-sf-primary/45'
          }`}
        >
          <Clock aria-hidden="true" className="w-3.5 h-3.5" />
          <span>Chỉ quán đang mở cửa ngay lúc này</span>
        </button>
      </div>

      {/* 4. Theo nhu cầu */}
      <div className="space-y-2 pt-3 border-t border-sf-outline-variant/55">
        <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
          <Utensils aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
          4. Nhu cầu ăn uống
        </span>
        <div className="grid grid-cols-3 gap-1.5">
          {STUDENT_MEAL_NEEDS.map((m) => {
            const active = mealNeed === m.id;
            return (
              <button
                key={m.id}
                type="button"
                aria-pressed={active}
                onClick={() => {
                  setScenario('');
                  setMealNeed(active ? '' : m.id);
                  setPage(0);
                }}
                className={`py-2 px-2 rounded-xl flex flex-col items-center gap-1 text-center transition ${
                  active
                    ? 'sf-gradient-btn text-white'
                    : 'bg-sf-surface-variant/65 text-sf-on-surface hover:bg-sf-soft hover:text-sf-primary'
                }`}
              >
                <MealNeedIcon id={m.id} className="w-4 h-4" />
                <span className="text-xs font-bold leading-tight">{m.label}</span>
              </button>
            );
          })}
        </div>
      </div>

      {/* 5. Theo nhóm */}
      <div className="space-y-2 pt-3 border-t border-sf-outline-variant/55">
        <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
          <Users aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
          5. Đi cùng ai
        </span>
        <div className="grid grid-cols-3 gap-1.5">
          {STUDENT_GROUP_SIZES.map((g) => {
            const active = groupSize === g.id;
            return (
              <button
                key={g.id}
                type="button"
                aria-pressed={active}
                onClick={() => {
                  setScenario('');
                  setGroupSize(active ? '' : g.id);
                  setPage(0);
                }}
                className={`py-2 px-1.5 rounded-xl flex flex-col items-center gap-1 text-center transition ${
                  active
                    ? 'sf-gradient-btn text-white'
                    : 'bg-sf-surface-variant/65 text-sf-on-surface hover:bg-sf-soft hover:text-sf-primary'
                }`}
              >
                {g.id === 'SOLO' ? (
                  <User aria-hidden="true" className="w-4 h-4" />
                ) : (
                  <Users aria-hidden="true" className="w-4 h-4" />
                )}
                <span className="text-[11px] font-bold leading-tight">{g.label}</span>
              </button>
            );
          })}
        </div>
      </div>

      {/* 6. Theo tiện ích (Multi-select) */}
      <div className="space-y-2 pt-3 border-t border-sf-outline-variant/55">
        <div className="flex items-center justify-between">
          <span className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
            <Wifi aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
            6. Tiện ích quán
          </span>
          <span className="text-[11px] text-sf-on-surface-variant">Chọn nhiều</span>
        </div>
        <div className="flex flex-wrap gap-1.5">
          {STUDENT_AMENITY_OPTIONS.map((am) => {
            const active = amenities.includes(am.id);
            return (
              <button
                key={am.id}
                type="button"
                aria-pressed={active}
                onClick={() => toggleAmenity(am.id)}
                className={`inline-flex items-center gap-1.5 h-8 px-3 rounded-full text-xs font-bold transition ${
                  active
                    ? 'sf-gradient-btn text-white'
                    : 'bg-sf-surface-variant/65 text-sf-on-surface hover:bg-sf-soft hover:text-sf-primary'
                }`}
              >
                <AmenityIcon id={am.id} className="w-3.5 h-3.5 shrink-0" />
                <span>{am.label}</span>
              </button>
            );
          })}
        </div>
      </div>

      {/* Secondary Refinements: University, Category, Min Rating */}
      <div className="space-y-3 pt-3 border-t border-sf-outline-variant/55">
        <div>
          <label className="block text-xs font-bold text-sf-on-surface-variant mb-1">
            Khu vực trường đại học
          </label>
          <select
            aria-label="Lọc theo trường đại học"
            value={universityId}
            onChange={(e) => {
              setUniversityId(e.target.value);
              setPage(0);
            }}
            className="w-full h-9 px-3 text-xs font-semibold rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface"
          >
            <option value="">Tất cả trường đại học</option>
            {universities.map((u) => (
              <option key={u.id} value={u.id}>
                {u.shortName || u.name}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label className="block text-xs font-bold text-sf-on-surface-variant mb-1">
            Danh mục món ăn
          </label>
          <select
            aria-label="Lọc theo danh mục"
            value={type}
            onChange={(e) => {
              setType(e.target.value);
              setPage(0);
            }}
            className="w-full h-9 px-3 text-xs font-semibold rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface"
          >
            <option value="">Tất cả danh mục</option>
            {categories.map((c) => (
              <option key={c.categoryId} value={c.name}>
                {c.name}
              </option>
            ))}
          </select>
        </div>

        <div className="space-y-1.5">
          <span className="block text-xs font-bold text-sf-on-surface-variant">Đánh giá tối thiểu</span>
          <div className="grid grid-cols-3 gap-1.5">
            {[0, 4.0, 4.5].map((r) => {
              const active = minRating === r;
              return (
                <button
                  key={r}
                  type="button"
                  aria-pressed={active}
                  onClick={() => {
                    setScenario('');
                    setMinRating(r);
                    setPage(0);
                  }}
                  className={`h-8 rounded-xl text-xs font-bold inline-flex items-center justify-center gap-1 tabular-nums transition ${
                    active
                      ? 'sf-gradient-btn text-white'
                      : 'bg-sf-surface-variant/65 text-sf-on-surface hover:bg-sf-soft'
                  }`}
                >
                  {r === 0 ? (
                    'Mọi mức'
                  ) : (
                    <>
                      <Star aria-hidden="true" className="w-3 h-3 fill-amber-400 text-amber-400" />
                      ≥ {r}
                    </>
                  )}
                </button>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  );

  return (
    <div className="space-y-5 lg:space-y-6 pb-6">
      {/* =====================================================================
          MOBILE SEARCH + SCENARIO BAR (< 1024px)
         ===================================================================== */}
      <div className="lg:hidden space-y-3.5">
        <div className="flex items-center gap-2 pt-1">
          <button
            type="button"
            onClick={() => navigate(-1)}
            aria-label="Quay lại"
            className="w-10 h-10 rounded-full text-sf-on-surface hover:bg-sf-surface-variant flex items-center justify-center shrink-0"
          >
            <ArrowLeft aria-hidden="true" className="w-5 h-5" />
          </button>

          <form
            onSubmit={(e) => {
              e.preventDefault();
              runSearch(q);
            }}
            className="sf-hero-search flex-1 h-12 rounded-full flex items-center px-3.5 gap-2"
          >
            <Search aria-hidden="true" className="w-5 h-5 text-sf-primary shrink-0" />
            <label htmlFor={searchInputId} className="sr-only">
              Tìm món ăn, quán ngon, địa chỉ
            </label>
            <input
              id={searchInputId}
              type="search"
              value={q}
              onChange={(e) => setQ(e.target.value)}
              placeholder="Tìm món ăn, quán ngon, nhu cầu..."
              className="w-full bg-transparent text-base sm:text-sm text-sf-on-surface placeholder:text-sf-on-surface-variant/75 focus:outline-none"
            />
            {q && (
              <button
                type="button"
                aria-label="Xóa từ khóa"
                onClick={() => runSearch('')}
                className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-sf-on-surface"
              >
                <X aria-hidden="true" className="w-4 h-4" />
              </button>
            )}
          </form>

          <button
            type="button"
            aria-label="Bật hoặc tắt bộ lọc 6 tiêu chí"
            aria-expanded={showMobileFilters}
            onClick={() => setShowMobileFilters((v) => !v)}
            className={`relative w-12 h-12 rounded-full border flex items-center justify-center shrink-0 transition ${
              showMobileFilters || activeFilterCount > 0
                ? 'sf-gradient-btn border-transparent text-white'
                : 'bg-sf-surface border-sf-outline-variant/85 text-sf-primary'
            }`}
          >
            <SlidersHorizontal aria-hidden="true" className="w-5 h-5" />
            {activeFilterCount > 0 && (
              <span className="absolute -top-1 -right-1 min-w-[20px] h-5 px-1 rounded-full bg-amber-400 text-neutral-950 text-[10px] font-extrabold flex items-center justify-center tabular-nums shadow-sm">
                {activeFilterCount}
              </span>
            )}
          </button>
        </div>

        {/* Mobile Quick 6 Student Need Scenario Pills */}
        <div className="flex items-center gap-2 overflow-x-auto no-scrollbar pb-0.5">
          {STUDENT_SCENARIOS.map((sc) => {
            const active = scenario === sc.id;
            return (
              <button
                key={sc.id}
                type="button"
                aria-pressed={active}
                onClick={() => applyScenario(sc.id)}
                className={`shrink-0 inline-flex items-center gap-1.5 h-9 px-3.5 rounded-full text-xs font-bold transition whitespace-nowrap ${
                  active
                    ? 'sf-gradient-btn text-white'
                    : 'bg-sf-surface border border-sf-outline-variant/80 text-sf-on-surface'
                }`}
              >
                <ScenarioPillIcon id={sc.id} />
                <span>{sc.title}</span>
              </button>
            );
          })}
        </div>

        {/* Mobile Expandable 6-Dimension Filter Panel */}
        {showMobileFilters && (
          <AdminCard className="p-4 space-y-4">
            <div className="flex items-center justify-between pb-2.5 border-b border-sf-outline-variant/65">
              <h2 className="text-sm font-extrabold text-sf-on-surface flex items-center gap-2">
                <SlidersHorizontal aria-hidden="true" className="w-4 h-4 text-sf-primary" />
                Bộ lọc 6 tiêu chí sinh viên
              </h2>
              <div className="flex items-center gap-2">
                {activeFilterCount > 0 && (
                  <button
                    type="button"
                    onClick={resetAllFilters}
                    className="text-xs font-bold text-sf-primary hover:underline"
                  >
                    Đặt lại
                  </button>
                )}
                <button
                  type="button"
                  aria-label="Đóng bộ lọc"
                  onClick={() => setShowMobileFilters(false)}
                  className="p-1.5 rounded-full hover:bg-sf-surface-variant"
                >
                  <X aria-hidden="true" className="w-4 h-4" />
                </button>
              </div>
            </div>
            {renderSixDimensionFilters()}
            <button
              type="button"
              onClick={() => setShowMobileFilters(false)}
              className="w-full h-11 rounded-full sf-gradient-btn text-white text-xs font-extrabold"
            >
              Xem {totalElements} quán phù hợp
            </button>
          </AdminCard>
        )}
      </div>

      {/* =====================================================================
          DESKTOP DISCOVERY HEADER + 6 STUDENT SCENARIO STRIP (lg+)
         ===================================================================== */}
      <section className="hidden lg:block rounded-[26px] bg-sf-surface border border-sf-outline-variant/75 p-6 space-y-5 shadow-sm">
        <div className="flex items-end justify-between gap-4">
          <div className="space-y-1">
            <h1 className="text-xl font-extrabold text-sf-on-surface tracking-tight">
              Khám phá quán ăn theo nhu cầu sinh viên
            </h1>
            <p className="text-xs text-sf-on-surface-variant">
              Tìm đúng quán theo túi tiền, khoảng cách, khung giờ, nhu cầu ăn uống, đi nhóm và tiện ích.
            </p>
          </div>
          <span className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary shrink-0">
            <MapPin aria-hidden="true" className="w-3.5 h-3.5" />
            <span>Tâm tìm kiếm: {refAreaLabel}</span>
          </span>
        </div>

        {/* Search Input + Submit */}
        <form
          onSubmit={(e) => {
            e.preventDefault();
            runSearch(q);
          }}
          className="flex items-center gap-3"
        >
          <div className="sf-hero-search flex-1 h-[52px] rounded-full flex items-center px-5 gap-3">
            <Search aria-hidden="true" className="w-5 h-5 text-sf-primary shrink-0" />
            <label htmlFor={desktopSearchInputId} className="sr-only">
              Tìm món ăn, quán ngon, địa chỉ
            </label>
            <input
              id={desktopSearchInputId}
              type="search"
              value={q}
              onChange={(e) => setQ(e.target.value)}
              placeholder="VD: cơm sườn 25K, quán ngồi học bài điều hòa, bún đậu nhóm 4 người..."
              className="w-full bg-transparent text-sm font-medium text-sf-on-surface placeholder:text-sf-on-surface-variant/75 focus:outline-none"
            />
            {q && (
              <button
                type="button"
                aria-label="Xóa từ khóa"
                onClick={() => runSearch('')}
                className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-sf-on-surface"
              >
                <X aria-hidden="true" className="w-4 h-4" />
              </button>
            )}
          </div>
          <button
            type="submit"
            className="h-[52px] px-7 rounded-full sf-gradient-btn text-white text-sm font-extrabold shrink-0 whitespace-nowrap"
          >
            Tìm kiếm
          </button>
        </form>

        {/* 6 Quick Student Need Scenario Pills */}
        <div className="space-y-2">
          <span className="text-[11px] font-extrabold uppercase tracking-wider text-sf-on-surface-variant">
            Nhu cầu nhanh của sinh viên
          </span>
          <div className="grid grid-cols-3 xl:grid-cols-6 gap-2.5">
            {STUDENT_SCENARIOS.map((sc) => {
              const active = scenario === sc.id;
              return (
                <button
                  key={sc.id}
                  type="button"
                  aria-pressed={active}
                  onClick={() => applyScenario(sc.id)}
                  className={`group rounded-2xl p-3 text-left border transition-all flex items-center gap-2.5 ${
                    active
                      ? 'sf-gradient-btn border-transparent text-white shadow-sm'
                      : 'bg-sf-surface-variant/45 hover:bg-sf-soft/60 border-sf-outline-variant/65 hover:border-sf-primary/40 text-sf-on-surface'
                  }`}
                >
                  <span
                    className={`w-8 h-8 rounded-xl flex items-center justify-center shrink-0 ${
                      active ? 'bg-white/20 text-white' : sc.accentClass
                    }`}
                  >
                    <ScenarioPillIcon id={sc.id} className="w-4 h-4" />
                  </span>
                  <div className="min-w-0">
                    <p className="text-xs font-extrabold truncate">{sc.title}</p>
                    <p
                      className={`text-[11px] truncate ${
                        active ? 'text-white/85' : 'text-sf-on-surface-variant'
                      }`}
                    >
                      {sc.badge}
                    </p>
                  </div>
                </button>
              );
            })}
          </div>
        </div>

        {/* Popular Keywords + Search History */}
        <div className="flex flex-wrap items-center gap-2 pt-2 border-t border-sf-outline-variant/55">
          <span className="text-xs font-bold text-sf-on-surface-variant mr-1">Từ khóa phổ biến:</span>
          {POPULAR_SEARCHES.map((kw) => {
            const active = q.toLowerCase() === kw.toLowerCase();
            return (
              <button
                key={kw}
                type="button"
                onClick={() => runSearch(kw)}
                className={`inline-flex items-center gap-1 h-7 px-3 rounded-full text-xs font-bold transition ${
                  active
                    ? 'sf-gradient-btn text-white'
                    : 'bg-sf-soft/80 border border-sf-card-border text-sf-primary hover:bg-sf-primary-container'
                }`}
              >
                <Flame aria-hidden="true" className="w-3 h-3" />
                <span>{kw}</span>
              </button>
            );
          })}

          {history.length > 0 && (
            <div className="w-full flex flex-wrap items-center gap-2 pt-2">
              <span className="inline-flex items-center gap-1.5 text-xs font-bold text-sf-on-surface-variant">
                <History aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" /> Tìm gần đây:
              </span>
              {history.map((h) => (
                <span
                  key={h.historyId}
                  className="inline-flex items-center gap-1 pl-3 pr-1.5 py-0.5 rounded-full bg-sf-bg border border-sf-outline-variant/75 text-xs font-semibold"
                >
                  <button
                    type="button"
                    onClick={() => runSearch(h.keyword)}
                    className="hover:text-sf-primary"
                  >
                    {h.keyword}
                  </button>
                  <button
                    type="button"
                    aria-label={`Xóa ${h.keyword}`}
                    onClick={async () => {
                      await studentApi.deleteSearchHistoryItem(h.historyId).catch(() => {});
                      setHistory((prev) => prev.filter((x) => x.historyId !== h.historyId));
                    }}
                    className="p-0.5 text-sf-on-surface-variant hover:text-sf-on-surface"
                  >
                    <X aria-hidden="true" className="w-3 h-3" />
                  </button>
                </span>
              ))}
              <button
                type="button"
                onClick={handleClearHistory}
                className="ml-auto inline-flex items-center gap-1 text-xs font-semibold text-sf-on-surface-variant hover:text-sf-primary"
              >
                <Trash2 aria-hidden="true" className="w-3.5 h-3.5" /> Xóa lịch sử
              </button>
            </div>
          )}
        </div>
      </section>

      {/* =====================================================================
          MAIN WORKSPACE: Sticky 6-Dimension Filter Sidebar + Results Grid
         ===================================================================== */}
      <div className="lg:grid lg:grid-cols-12 lg:gap-6 items-start">
        {/* Desktop Sticky Left 6-Dimension Filter Sidebar (3 cols) */}
        <aside className="hidden lg:block lg:col-span-3 lg:sticky lg:top-[88px]">
          <AdminCard className="p-5 space-y-4 max-h-[calc(100dvh-108px)] overflow-y-auto">
            <div className="flex items-center justify-between pb-3 border-b border-sf-outline-variant/65">
              <h2 className="flex items-center gap-2 text-sm font-extrabold text-sf-on-surface">
                <SlidersHorizontal aria-hidden="true" className="w-4 h-4 text-sf-primary" />
                Bộ lọc 6 tiêu chí
                {activeFilterCount > 0 && (
                  <span className="min-w-[20px] h-5 px-1.5 rounded-full sf-gradient-btn text-white text-[11px] font-extrabold inline-flex items-center justify-center tabular-nums">
                    {activeFilterCount}
                  </span>
                )}
              </h2>
              {activeFilterCount > 0 && (
                <button
                  type="button"
                  onClick={resetAllFilters}
                  className="inline-flex items-center gap-1 text-xs font-bold text-sf-primary hover:underline"
                >
                  <RotateCcw aria-hidden="true" className="w-3 h-3" /> Đặt lại
                </button>
              )}
            </div>

            {renderSixDimensionFilters()}
          </AdminCard>
        </aside>

        {/* Results Column (Full width on Mobile, 9 Cols on Desktop) */}
        <div className="lg:col-span-9 space-y-4">
          {/* Active Scenario Banner (if picked) */}
          {activeScenarioDef && (
            <div className="rounded-2xl bg-sf-soft/65 border border-sf-card-border px-4 py-3 flex items-center justify-between gap-3">
              <div className="flex items-center gap-3 min-w-0">
                <span
                  className={`w-9 h-9 rounded-xl border flex items-center justify-center shrink-0 ${activeScenarioDef.accentClass}`}
                >
                  <ScenarioPillIcon id={activeScenarioDef.id} className="w-4 h-4" />
                </span>
                <div className="min-w-0">
                  <p className="text-xs font-extrabold text-sf-on-surface truncate">
                    {activeScenarioDef.question}
                  </p>
                  <p className="text-xs text-sf-on-surface-variant truncate">
                    {activeScenarioDef.subtitle}
                  </p>
                </div>
              </div>
              <button
                type="button"
                onClick={resetAllFilters}
                className="shrink-0 text-xs font-bold text-sf-primary hover:underline"
              >
                Bỏ chọn
              </button>
            </div>
          )}

          {/* Results Count + Sort Selector */}
          <div className="flex flex-wrap items-center justify-between gap-3">
            <AndroidSectionHeader
              title={`Kết quả phù hợp (${totalElements})`}
              subtitle={
                activeFilterChips.length > 0
                  ? `Đang áp dụng ${activeFilterChips.length} tiêu chí lọc`
                  : undefined
              }
            />
            <div className="flex items-center gap-2 shrink-0">
              <label htmlFor="explore-sort-select" className="text-xs font-bold text-sf-on-surface-variant">
                Sắp xếp:
              </label>
              <select
                id="explore-sort-select"
                value={sortBy}
                onChange={(e) => {
                  setSortBy(e.target.value);
                  setPage(0);
                }}
                className="py-2 px-3.5 text-xs font-bold leading-tight rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus:outline-none focus:border-sf-primary"
              >
                {SORT_OPTIONS.map((o) => (
                  <option key={o.value} value={o.value}>
                    {o.label}
                  </option>
                ))}
              </select>
            </div>
          </div>

          {/* Removable Active Filter Chips */}
          {(activeFilterChips.length > 0 || q) && (
            <div className="flex flex-wrap items-center gap-1.5">
              {q && (
                <span className="inline-flex items-center gap-1.5 h-8 px-3 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary">
                  Từ khóa: &ldquo;{q}&rdquo;
                  <button
                    type="button"
                    aria-label="Xóa lọc từ khóa"
                    onClick={() => runSearch('')}
                    className="hover:opacity-75"
                  >
                    <X aria-hidden="true" className="w-3.5 h-3.5" />
                  </button>
                </span>
              )}
              {activeFilterChips.map((chip) => (
                <span
                  key={chip.key}
                  className="inline-flex items-center gap-1.5 h-8 px-3 rounded-full bg-sf-surface border border-sf-outline-variant/85 text-xs font-bold text-sf-on-surface"
                >
                  <span>{chip.label}</span>
                  <button
                    type="button"
                    aria-label={`Bỏ lọc ${chip.label}`}
                    onClick={chip.onRemove}
                    className="text-sf-on-surface-variant hover:text-sf-primary"
                  >
                    <X aria-hidden="true" className="w-3.5 h-3.5" />
                  </button>
                </span>
              ))}
              <button
                type="button"
                onClick={resetAllFilters}
                className="inline-flex items-center gap-1 h-8 px-2.5 text-xs font-bold text-sf-primary hover:underline"
              >
                <RotateCcw aria-hidden="true" className="w-3 h-3" /> Xóa tất cả
              </button>
            </div>
          )}

          {error && <AdminErrorBanner message={error} onRetry={() => loadPlaces()} />}

          {loading ? (
            <ExploreGridSkeleton />
          ) : places.length === 0 ? (
            <EmptyState
              title="Chưa có quán ăn nào khớp đủ các tiêu chí này"
              subtitle="Thử nới rộng khoảng cách (1km → 3km), đổi mức ngân sách hoặc bỏ bớt 1–2 tiện ích."
              action={
                <button
                  type="button"
                  onClick={resetAllFilters}
                  className="h-10 px-5 rounded-full sf-gradient-btn text-white text-xs font-bold"
                >
                  Đặt lại toàn bộ bộ lọc
                </button>
              }
            />
          ) : (
            <>
              {/* Mobile & Tablet (< 1024px): Horizontal Cards */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-3 lg:hidden">
                {places.map((p) => (
                  <StudentPlaceHorizontalCard key={p.placeId} place={p} />
                ))}
              </div>

              {/* Desktop (lg+): Crisp 3-Column Editorial Photo Cards */}
              <div className="hidden lg:grid lg:grid-cols-3 gap-5">
                {places.map((p) => (
                  <StudentPlaceCard
                    key={p.placeId}
                    place={p}
                    isFavorited={favoritedIds[p.placeId]}
                    onFavoriteToggle={handleFavoriteToggle}
                  />
                ))}
              </div>

              {totalPages > 1 && (
                <AdminCard className="overflow-hidden">
                  <Pagination
                    page={page}
                    totalPages={totalPages}
                    totalElements={totalElements}
                    onPageChange={setPage}
                  />
                </AdminCard>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
};
