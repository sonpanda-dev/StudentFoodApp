import React, { useEffect, useId, useMemo, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  ArrowRight,
  ArrowUpRight,
  Bell,
  Check,
  ChevronLeft,
  ChevronRight,
  CloudSun,
  Copy,
  Dice5,
  Flame,
  GraduationCap,
  Loader2,
  MapPin,
  Pencil,
  PlusCircle,
  RotateCcw,
  Scale,
  Search,
  SlidersHorizontal,
  Sparkles,
  Star,
  Store,
  Tag,
  Trophy,
  Utensils,
  X,
} from 'lucide-react';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import { useStudent } from '../../context/StudentContext';
import type {
  BannerItem,
  CategoryItem,
  LeaderboardOverview,
  PromotionItem,
  RestaurantSummary,
  TrendingDish,
  WeatherData,
} from '../../types/student';
import {
  AccessibleModal,
  AdminErrorBanner,
  EmptyState,
  useToast,
} from '../../components/UiPrimitives';
import { StudentBrandLogo } from '../../components/BrandLogo';
import {
  AndroidSectionHeader,
  formatVnd,
  getPlaceImage,
  PlaceNoPhotoArtwork,
  StudentPlaceCard,
  StudentPlaceHorizontalCard,
} from '../../components/student/PlaceCard';
import {
  CategoryDbIcon,
  getCategoryAccentByDbIcon,
} from '../../components/student/CategoryDbIcon';
import { resolveBannerImageUrl, resolveBannerRoute } from '../../utils/bannerAssets';
import {
  refinePlacesForStudentNeeds,
  STUDENT_AMENITY_OPTIONS,
  STUDENT_GROUP_SIZES,
  STUDENT_MEAL_NEEDS,
  STUDENT_SCENARIOS,
  STUDENT_TIME_SLOTS,
} from '../../utils/studentDiscoveryFilters';
import {
  buildExploreUrlFromHomeFilters,
  countActiveHomeFilters,
  EMPTY_HOME_FILTERS,
  HomeFilterCard,
  type HomeFilterState,
} from '../../components/student/HomeFilterCard';

const PLACEHOLDER_ROTATION = [
  'Cơm tấm sườn bì chả mỡ hành...',
  'Bún đậu mắm tôm mẹt đầy ú ụ...',
  'Trà sữa trân châu giá sinh viên...',
  'Quán ăn khuya mở sau 22h...',
];

function getTimeGreeting(): string {
  const h = new Date().getHours();
  if (h >= 5 && h < 11) return 'Chào buổi sáng';
  if (h >= 11 && h < 14) return 'Chào buổi trưa';
  if (h >= 14 && h < 18) return 'Chào buổi chiều';
  return 'Chào buổi tối';
}

function getWeatherMoodHint(temp?: number): string {
  if (temp == null) return 'Gợi ý món ngon hợp thời tiết quanh trường';
  if (temp >= 31) return 'Trời nóng · Hợp trà sữa, bún trộn & chè mát';
  if (temp <= 21) return 'Trời se lạnh · Hợp lẩu nướng, phở nóng & xôi';
  return 'Trời mát mẻ · Tuyệt vời để đi ăn cùng hội bạn';
}

function getRankBadgeClass(rank: number): string {
  if (rank === 1) {
    return 'bg-gradient-to-br from-amber-300 via-amber-400 to-yellow-500 text-amber-950 shadow-sm';
  }
  if (rank === 2) {
    return 'bg-slate-200 dark:bg-slate-600 text-slate-900 dark:text-white';
  }
  if (rank === 3) {
    return 'bg-orange-200 dark:bg-orange-900/80 text-orange-950 dark:text-orange-100';
  }
  return 'bg-sf-surface-variant text-sf-on-surface-variant';
}

const DishThumb: React.FC<{ imageUrl?: string | null; name: string }> = ({ imageUrl, name }) => {
  const [imgFailed, setImgFailed] = useState(false);
  const hasValidUrl = Boolean(imageUrl && /^https?:\/\//i.test(imageUrl.trim()));

  if (hasValidUrl && !imgFailed) {
    return (
      <img
        src={imageUrl!}
        alt={name}
        loading="lazy"
        onError={() => setImgFailed(true)}
        className="w-16 h-16 rounded-xl object-cover shrink-0 bg-sf-surface-variant"
      />
    );
  }
  return (
    <div className="w-16 h-16 rounded-xl bg-sf-soft border border-sf-card-border/70 text-sf-primary flex items-center justify-center shrink-0">
      <Utensils aria-hidden="true" className="w-6 h-6" />
    </div>
  );
};

const ModalPlaceCover: React.FC<{ place: RestaurantSummary }> = ({ place }) => {
  const [failed, setFailed] = useState(false);
  const src = getPlaceImage(place);
  if (!src || failed) return <PlaceNoPhotoArtwork />;
  return (
    <img
      src={src}
      alt={place.name}
      onError={() => setFailed(true)}
      className="w-full h-full object-cover"
    />
  );
};

const BannerCover: React.FC<{ src?: string; alt: string; className?: string }> = ({
  src,
  alt,
  className = 'w-full h-full object-cover',
}) => {
  const [failed, setFailed] = useState(false);
  const resolved = resolveBannerImageUrl(src);
  if (!resolved.src || failed) {
    return <div className="w-full h-full sf-home-hero" />;
  }
  return (
    <img
      src={resolved.src}
      alt={alt}
      loading="lazy"
      onError={() => setFailed(true)}
      className={className}
    />
  );
};

const PlaceGridSkeleton: React.FC<{ count?: number }> = ({ count = 4 }) => (
  <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 lg:gap-5" aria-busy="true">
    {Array.from({ length: count }).map((_, i) => (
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

const HomeContentSkeleton: React.FC = () => (
  <div className="space-y-8 lg:space-y-10" aria-label="Đang tải dữ liệu trang chủ" aria-busy="true">
    {/* Category grid skeleton */}
    <div className="space-y-3.5">
      <div className="h-5 w-44 rounded-full sf-skeleton" />
      <div className="grid grid-cols-4 lg:grid-cols-8 gap-3 lg:gap-4">
        {Array.from({ length: 8 }).map((_, i) => (
          <div
            key={i}
            className="rounded-2xl bg-sf-surface border border-sf-outline-variant/60 p-3 flex flex-col items-center gap-2.5"
          >
            <div className="w-12 h-12 rounded-2xl sf-skeleton" />
            <div className="h-3 w-14 rounded-full sf-skeleton" />
          </div>
        ))}
      </div>
    </div>

    {/* Places grid skeleton */}
    <div className="space-y-3.5">
      <div className="h-5 w-52 rounded-full sf-skeleton" />
      <PlaceGridSkeleton count={4} />
    </div>
  </div>
);

export const StudentHomePage: React.FC = () => {
  const { isAuthenticated } = useAuth();
  const {
    selectedUniversity,
    location,
    openUniPicker,
    openLocationPicker,
    openAi,
    unreadNotifications,
  } = useStudent();
  const { showSuccess, showError } = useToast();
  const navigate = useNavigate();

  const mobileSearchId = useId();
  const desktopSearchId = useId();
  const [quickQuery, setQuickQuery] = useState('');
  const [searchFocused, setSearchFocused] = useState(false);
  const [phIdx, setPhIdx] = useState(0);

  const [banners, setBanners] = useState<BannerItem[]>([]);
  const [slideIdx, setSlideIdx] = useState(0);
  const [mobileCarouselPaused, setMobileCarouselPaused] = useState(false);
  const [desktopSlideIdx, setDesktopSlideIdx] = useState(0);
  const [desktopCarouselPaused, setDesktopCarouselPaused] = useState(false);
  const [weather, setWeather] = useState<WeatherData | null>(null);
  const [categories, setCategories] = useState<CategoryItem[]>([]);
  const [deals, setDeals] = useState<PromotionItem[]>([]);
  const [trendingDishes, setTrendingDishes] = useState<TrendingDish[]>([]);
  const [leaderboard, setLeaderboard] = useState<LeaderboardOverview | null>(null);
  const [trendingPlaces, setTrendingPlaces] = useState<RestaurantSummary[]>([]);
  const [feedPlaces, setFeedPlaces] = useState<RestaurantSummary[]>([]);

  const [homeFilters, setHomeFilters] = useState<HomeFilterState>(EMPTY_HOME_FILTERS);
  const [filteredPlaces, setFilteredPlaces] = useState<RestaurantSummary[]>([]);
  const [filteredLoading, setFilteredLoading] = useState(false);

  const scrollToFilterCard = () => {
    document.getElementById('home-filter-card')?.scrollIntoView({
      behavior: 'smooth',
      block: 'start',
    });
  };

  const activeFilterCount = useMemo(() => countActiveHomeFilters(homeFilters), [homeFilters]);
  const activeScenarioDef = useMemo(
    () => STUDENT_SCENARIOS.find((s) => s.id === homeFilters.scenario),
    [homeFilters.scenario]
  );

  const [selectedCategory, setSelectedCategory] = useState('');
  const [feedLoading, setFeedLoading] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [randomPlace, setRandomPlace] = useState<RestaurantSummary | null>(null);
  const [randomLoading, setRandomLoading] = useState(false);
  const [favoritedIds, setFavoritedIds] = useState<Record<string, boolean>>({});
  const [copiedCode, setCopiedCode] = useState<string | null>(null);

  const uniId = selectedUniversity?.id;
  const uniShort = selectedUniversity?.shortName || selectedUniversity?.name || '';
  const heroAreaLabel = location.label;
  const refLat = location.latitude;
  const refLng = location.longitude;
  const headerLocationText = location.label;

  // Rotate search placeholder smoothly; pause when input focused or prefers-reduced-motion
  useEffect(() => {
    if (searchFocused) return;
    if (
      typeof window !== 'undefined' &&
      window.matchMedia?.('(prefers-reduced-motion: reduce)').matches
    ) {
      return;
    }
    const t = window.setInterval(() => {
      setPhIdx((i) => (i + 1) % PLACEHOLDER_ROTATION.length);
    }, 3800);
    return () => window.clearInterval(t);
  }, [searchFocused]);

  const loadHome = async () => {
    setLoading(true);
    setError('');
    try {
      const [
        bannerList,
        catList,
        dealList,
        dishList,
        lbData,
        trendList,
        initialFeed,
        weatherRes,
      ] = await Promise.all([
        studentApi.getBanners().catch(() => []),
        studentApi.getCategories().catch(() => []),
        studentApi.getActivePromotions({ universityId: uniId, limit: 8 }).catch(() => []),
        studentApi.getTrendingDishes(uniId, 10).catch(() => []),
        studentApi.getLeaderboardOverview(3).catch(() => null),
        studentApi.getTrendingPlaces(8).catch(() => []),
        studentApi
          .searchPlaces({ universityId: uniId, sortBy: 'rating', page: 0, size: 12 })
          .catch(() => null),
        studentApi
          .getCurrentWeather(location.latitude, location.longitude)
          .catch(() => null),
      ]);

      setBanners(bannerList.filter((b) => b.isActive !== false));
      setCategories(catList.filter((c) => c.active !== false));
      setDeals(dealList);
      setTrendingDishes(dishList);
      setLeaderboard(lbData);
      setTrendingPlaces(trendList);
      setFeedPlaces(initialFeed?.content || []);
      setWeather(weatherRes);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadHome();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [uniId, location.latitude, location.longitude]);

  useEffect(() => {
    if (activeFilterCount === 0) {
      setFilteredPlaces([]);
      return;
    }
    let active = true;
    setFilteredLoading(true);
    const hasClientRefinement = Boolean(
      homeFilters.radiusKm ||
        homeFilters.timeSlot ||
        homeFilters.mealNeed ||
        homeFilters.groupSize ||
        homeFilters.amenities.length > 0 ||
        homeFilters.sortBy === 'distance' ||
        homeFilters.sortBy === 'value'
    );
    studentApi
      .searchPlaces({
        minPrice:
          homeFilters.minPrice != null && homeFilters.minPrice > 0
            ? homeFilters.minPrice
            : undefined,
        maxPrice: homeFilters.maxPrice,
        minRating: homeFilters.minRating > 0 ? homeFilters.minRating : undefined,
        openNow: homeFilters.openNow ? true : undefined,
        universityId: uniId,
        latitude: refLat,
        longitude: refLng,
        sortBy: homeFilters.sortBy === 'value' ? 'rating' : homeFilters.sortBy,
        page: 0,
        size: hasClientRefinement ? 40 : 16,
      })
      .then((res) => {
        if (!active) return;
        const refined = refinePlacesForStudentNeeds(res?.content || [], {
          userLat: refLat,
          userLng: refLng,
          minPrice: homeFilters.minPrice,
          maxPrice: homeFilters.maxPrice,
          radiusKm: homeFilters.radiusKm ?? undefined,
          timeSlot: homeFilters.timeSlot,
          mealNeed: homeFilters.mealNeed,
          groupSize: homeFilters.groupSize,
          amenities: homeFilters.amenities,
          sortBy: homeFilters.sortBy,
        });
        setFilteredPlaces(refined.slice(0, 8));
      })
      .catch(() => {})
      .finally(() => {
        if (active) setFilteredLoading(false);
      });
    return () => {
      active = false;
    };
  }, [activeFilterCount, homeFilters, uniId, refLat, refLng]);

  const activeFilterChips = useMemo(() => {
    const chips: Array<{ key: string; label: string; onRemove: () => void }> = [];
    if (homeFilters.minPrice != null || homeFilters.maxPrice != null) {
      const label =
        homeFilters.minPrice && homeFilters.maxPrice
          ? `${formatVnd(homeFilters.minPrice)} – ${formatVnd(homeFilters.maxPrice)}`
          : homeFilters.maxPrice
          ? `Dưới ${formatVnd(homeFilters.maxPrice)}`
          : `Từ ${formatVnd(homeFilters.minPrice!)}`;
      chips.push({
        key: 'budget',
        label,
        onRemove: () =>
          setHomeFilters((prev) => ({
            ...prev,
            scenario: '',
            minPrice: undefined,
            maxPrice: undefined,
          })),
      });
    }
    if (homeFilters.radiusKm != null) {
      chips.push({
        key: 'radius',
        label: `≤ ${homeFilters.radiusKm < 1 ? `${homeFilters.radiusKm * 1000}m` : `${homeFilters.radiusKm}km`}`,
        onRemove: () => setHomeFilters((prev) => ({ ...prev, scenario: '', radiusKm: null })),
      });
    }
    if (homeFilters.timeSlot) {
      const slot = STUDENT_TIME_SLOTS.find((t) => t.id === homeFilters.timeSlot);
      if (slot) {
        chips.push({
          key: 'time',
          label: `Buổi ${slot.label.toLowerCase()}`,
          onRemove: () => setHomeFilters((prev) => ({ ...prev, scenario: '', timeSlot: '' })),
        });
      }
    }
    if (homeFilters.openNow) {
      chips.push({
        key: 'openNow',
        label: 'Đang mở cửa',
        onRemove: () => setHomeFilters((prev) => ({ ...prev, openNow: false })),
      });
    }
    if (homeFilters.mealNeed) {
      const need = STUDENT_MEAL_NEEDS.find((m) => m.id === homeFilters.mealNeed);
      if (need) {
        chips.push({
          key: 'mealNeed',
          label: need.label,
          onRemove: () => setHomeFilters((prev) => ({ ...prev, scenario: '', mealNeed: '' })),
        });
      }
    }
    if (homeFilters.groupSize) {
      const group = STUDENT_GROUP_SIZES.find((g) => g.id === homeFilters.groupSize);
      if (group) {
        chips.push({
          key: 'groupSize',
          label: group.label,
          onRemove: () => setHomeFilters((prev) => ({ ...prev, scenario: '', groupSize: '' })),
        });
      }
    }
    for (const amId of homeFilters.amenities) {
      const am = STUDENT_AMENITY_OPTIONS.find((a) => a.id === amId);
      if (am) {
        chips.push({
          key: `am-${amId}`,
          label: am.label,
          onRemove: () =>
            setHomeFilters((prev) => ({
              ...prev,
              scenario: '',
              amenities: prev.amenities.filter((a) => a !== amId),
            })),
        });
      }
    }
    if (homeFilters.minRating > 0) {
      chips.push({
        key: 'minRating',
        label: `Đánh giá ≥ ${homeFilters.minRating}★`,
        onRemove: () => setHomeFilters((prev) => ({ ...prev, scenario: '', minRating: 0 })),
      });
    }
    return chips;
  }, [homeFilters]);

  useEffect(() => {
    if (!selectedCategory) return;
    let active = true;
    setFeedLoading(true);
    studentApi
      .searchPlaces({
        type: selectedCategory,
        universityId: uniId,
        sortBy: 'rating',
        page: 0,
        size: 12,
      })
      .then((res) => {
        if (active) setFeedPlaces(res?.content || []);
      })
      .catch(() => {})
      .finally(() => {
        if (active) setFeedLoading(false);
      });
    return () => {
      active = false;
    };
  }, [selectedCategory, uniId]);

  const totalSlides = useMemo(() => 2 + banners.length, [banners.length]);
  const desktopTotalSlides = useMemo(() => 1 + banners.length, [banners.length]);

  useEffect(() => {
    if (desktopSlideIdx >= desktopTotalSlides) setDesktopSlideIdx(0);
  }, [desktopSlideIdx, desktopTotalSlides]);

  useEffect(() => {
    if (slideIdx >= totalSlides) setSlideIdx(0);
  }, [slideIdx, totalSlides]);

  // Auto-rotate desktop banners smoothly next to the weather card; pause on hover or typing
  useEffect(() => {
    if (desktopTotalSlides <= 1) return;
    if (desktopCarouselPaused || searchFocused || quickQuery.trim().length > 0) return;
    if (
      typeof window !== 'undefined' &&
      window.matchMedia?.('(prefers-reduced-motion: reduce)').matches
    ) {
      return;
    }
    const timer = window.setInterval(() => {
      setDesktopSlideIdx((prev) => (prev + 1) % desktopTotalSlides);
    }, 4500);
    return () => window.clearInterval(timer);
  }, [desktopTotalSlides, desktopCarouselPaused, searchFocused, quickQuery]);

  // Auto-rotate mobile hero carousel smoothly
  useEffect(() => {
    if (totalSlides <= 1 || mobileCarouselPaused) return;
    if (
      typeof window !== 'undefined' &&
      window.matchMedia?.('(prefers-reduced-motion: reduce)').matches
    ) {
      return;
    }
    const timer = window.setInterval(() => {
      setSlideIdx((prev) => (prev + 1) % totalSlides);
    }, 4500);
    return () => window.clearInterval(timer);
  }, [totalSlides, mobileCarouselPaused]);

  const handleQuickSearch = (e: React.FormEvent) => {
    e.preventDefault();
    const q = quickQuery.trim();
    if (q && isAuthenticated) {
      studentApi.addSearchHistory(q).catch(() => {});
    }
    navigate(buildExploreUrlFromHomeFilters(homeFilters, { q, universityId: uniId }));
  };

  const handlePickRandom = async () => {
    setRandomLoading(true);
    try {
      const picked = await studentApi.getRandomPlace({
        latitude: location.latitude,
        longitude: location.longitude,
        maxPrice: homeFilters.maxPrice,
        universityId: uniId,
      });
      if (picked) {
        setRandomPlace(picked);
      } else {
        showError('Chưa tìm thấy quán ngẫu nhiên phù hợp.');
      }
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setRandomLoading(false);
    }
  };

  const handleFavoriteToggle = async (place: RestaurantSummary) => {
    if (!isAuthenticated) {
      navigate(`/login?redirect=${encodeURIComponent('/student')}`);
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

  const handleCopyCode = (code?: string) => {
    if (!code) return;
    navigator.clipboard?.writeText(code).then(
      () => {
        setCopiedCode(code);
        showSuccess(`Đã sao chép mã "${code}"`);
        window.setTimeout(() => {
          setCopiedCode((curr) => (curr === code ? null : curr));
        }, 2000);
      },
      () => showError('Không thể sao chép mã ưu đãi.')
    );
  };

  return (
    <div className="space-y-6 lg:space-y-10 pb-6">
      {/* =====================================================================
          MOBILE HEADER + SEARCH + HERO CAROUSEL (< 1024px) — Android parity
         ===================================================================== */}
      <div className="lg:hidden space-y-4">
        <div className="flex items-center justify-between gap-2 pt-1">
          <Link to="/student" className="shrink-0" aria-label="Trang chủ SFood">
            <StudentBrandLogo size="sm" />
          </Link>

          <button
            type="button"
            onClick={openLocationPicker}
            className="flex-1 min-w-0 flex items-center gap-1.5 h-10 px-2.5 rounded-full bg-sf-surface-variant/85 border border-sf-outline-variant/50 text-left hover:opacity-90 transition overflow-hidden"
            title={`Địa chỉ của bạn: ${headerLocationText}. Bấm để mở bản đồ chọn địa chỉ khác`}
            aria-label={`Địa chỉ của bạn: ${headerLocationText}. Bấm để mở bản đồ chọn địa chỉ khác`}
          >
            <span className="w-6 h-6 rounded-full bg-sf-surface flex items-center justify-center shrink-0 shadow-sm">
              <MapPin aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
            </span>
            <span className="text-xs font-bold text-sf-on-surface truncate flex-1">
              {headerLocationText}
            </span>
            <Pencil aria-hidden="true" className="w-3.5 h-3.5 text-sf-on-surface-variant shrink-0" />
          </button>

          <div className="flex items-center gap-0.5 shrink-0">
            <button
              type="button"
              disabled={randomLoading}
              onClick={handlePickRandom}
              aria-label="Quay ngẫu nhiên quán ăn"
              className="w-11 h-11 rounded-full text-sf-primary hover:bg-sf-soft flex items-center justify-center transition"
            >
              {randomLoading ? (
                <Loader2 aria-hidden="true" className="w-5 h-5 animate-spin" />
              ) : (
                <Dice5 aria-hidden="true" className="w-5 h-5" />
              )}
            </button>
            <Link
              to="/student/notifications"
              aria-label="Thông báo"
              className="relative w-11 h-11 rounded-full text-sf-primary hover:bg-sf-soft flex items-center justify-center transition"
            >
              <Bell aria-hidden="true" className="w-5 h-5" />
              {unreadNotifications > 0 && (
                <span className="absolute top-1.5 right-1.5 min-w-[16px] h-4 px-1 rounded-full sf-gradient-btn text-white text-[10px] font-extrabold flex items-center justify-center tabular-nums">
                  {unreadNotifications > 9 ? '9+' : unreadNotifications}
                </span>
              )}
            </Link>
          </div>
        </div>

        <form onSubmit={handleQuickSearch} className="flex items-center gap-2.5">
          <div className="sf-hero-search flex-1 h-12 rounded-full flex items-center px-4 gap-2.5">
            <Search aria-hidden="true" className="w-5 h-5 text-sf-primary shrink-0" />
            <label htmlFor={mobileSearchId} className="sr-only">
              Tìm kiếm món ăn, quán ngon
            </label>
            <input
              id={mobileSearchId}
              type="search"
              value={quickQuery}
              onFocus={() => setSearchFocused(true)}
              onBlur={() => setSearchFocused(false)}
              onChange={(e) => setQuickQuery(e.target.value)}
              placeholder={PLACEHOLDER_ROTATION[phIdx]}
              className="w-full bg-transparent text-base sm:text-sm text-sf-on-surface placeholder:text-sf-on-surface-variant/75 focus:outline-none"
            />
          </div>
          <button
            type="button"
            onClick={scrollToFilterCard}
            aria-label={
              activeFilterCount > 0
                ? `Đi tới bộ lọc quán ăn (${activeFilterCount} tiêu chí đang áp dụng)`
                : 'Đi tới bộ lọc quán ăn'
            }
            className={`relative w-12 h-12 rounded-full border flex items-center justify-center shrink-0 transition shadow-sm ${
              activeFilterCount > 0
                ? 'sf-gradient-btn border-transparent text-white'
                : 'border-sf-outline-variant/85 bg-sf-surface text-sf-primary hover:bg-sf-soft'
            }`}
          >
            <SlidersHorizontal aria-hidden="true" className="w-5 h-5" />
            {activeFilterCount > 0 && (
              <span className="absolute -top-1 -right-1 min-w-[20px] h-5 px-1 rounded-full bg-amber-400 text-neutral-950 text-[10px] font-extrabold flex items-center justify-center tabular-nums shadow-sm">
                {activeFilterCount}
              </span>
            )}
          </button>
        </form>

        {/* Mobile Hero Carousel */}
        <section
          aria-label="Thẻ nổi bật trang chủ"
          className="space-y-2"
          onMouseEnter={() => setMobileCarouselPaused(true)}
          onMouseLeave={() => setMobileCarouselPaused(false)}
          onTouchStart={() => setMobileCarouselPaused(true)}
          onTouchEnd={() => setMobileCarouselPaused(false)}
        >
          <div className="relative overflow-hidden rounded-[24px] shadow-md">
            {slideIdx === 0 ? (
              <div className="relative sf-home-hero rounded-[24px] p-5 text-white overflow-hidden min-h-[168px] flex flex-col justify-between">
                <div
                  aria-hidden="true"
                  className="pointer-events-none absolute inset-0 sf-home-hero-grid opacity-30"
                />
                <div
                  aria-hidden="true"
                  className="pointer-events-none absolute -right-6 -top-6 w-40 h-40 rounded-full bg-white/10 flex items-center justify-center"
                >
                  <GraduationCap className="w-20 h-20 text-white/20" />
                </div>
                <div className="relative z-10 space-y-2 max-w-[82%]">
                  <h1 className="text-xl font-extrabold leading-tight text-balance">
                    {getTimeGreeting()}, sinh viên ơi!
                  </h1>
                  <p className="text-xs text-white/90 leading-relaxed">
                    Khám phá quán ngon giá mềm{' '}
                    {uniShort ? `quanh ${uniShort}` : 'quanh trường bạn'}.
                  </p>
                </div>
                <div className="relative z-10 pt-4 flex flex-wrap items-center gap-2">
                  <button
                    type="button"
                    onClick={openUniPicker}
                    className="inline-flex items-center gap-1.5 h-9 px-3.5 rounded-full bg-white text-neutral-900 text-xs font-extrabold shadow-sm"
                  >
                    <MapPin aria-hidden="true" className="w-3.5 h-3.5" />
                    <span>{uniShort ? `Đổi trường · ${uniShort}` : 'Chọn trường'}</span>
                    <ArrowRight aria-hidden="true" className="w-3.5 h-3.5" />
                  </button>
                  <Link
                    to="/student/weather"
                    className="inline-flex items-center gap-1.5 h-9 px-3.5 rounded-full bg-black/22 border border-white/20 backdrop-blur-sm text-xs font-bold tabular-nums"
                  >
                    <CloudSun aria-hidden="true" className="w-3.5 h-3.5" />
                    <span>{weather ? `${Math.round(weather.temperature)}°C` : 'Thời tiết'}</span>
                  </Link>
                </div>
              </div>
            ) : slideIdx === 1 ? (
              <Link
                to="/student/weather"
                className="block relative rounded-[24px] bg-gradient-to-br from-[#0F294A] via-[#1B4B82] to-[#2563EB] p-5 text-white overflow-hidden min-h-[184px]"
              >
                <div className="flex flex-col justify-between h-full gap-4">
                  <div className="space-y-1.5">
                    <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-white/18 text-xs font-bold">
                      <CloudSun aria-hidden="true" className="w-3.5 h-3.5" /> Gợi ý theo thời tiết
                    </span>
                    <p className="text-2xl font-extrabold tabular-nums">
                      {weather
                        ? `${Math.round(weather.temperature)}°C · ${weather.cityName || heroAreaLabel}`
                        : 'Thời tiết hôm nay ăn gì?'}
                    </p>
                    <p className="text-xs text-white/90">
                      {weather?.description || getWeatherMoodHint(weather?.temperature)}
                    </p>
                  </div>
                  <span className="inline-flex items-center gap-1.5 text-xs font-bold">
                    Xem gợi ý món ngay <ArrowRight aria-hidden="true" className="w-4 h-4" />
                  </span>
                </div>
              </Link>
            ) : (
              (() => {
                const b = banners[slideIdx - 2];
                if (!b) return null;
                const resolved = resolveBannerImageUrl(b.imageUrl);
                return (
                  <Link
                    to={resolveBannerRoute(b)}
                    className="block relative rounded-[24px] overflow-hidden h-[184px] bg-[#141517]"
                  >
                    <BannerCover
                      src={b.imageUrl}
                      alt={b.title}
                      className="w-full h-full object-cover object-center"
                    />
                    {!resolved.isBuiltInArtwork && (
                      <div className="absolute inset-0 bg-gradient-to-t from-black/80 via-black/25 to-transparent p-5 flex flex-col justify-end text-white">
                        <p className="text-base font-extrabold line-clamp-1">{b.title}</p>
                        {b.subtitle && (
                          <p className="text-xs text-white/85 line-clamp-2 mt-0.5">{b.subtitle}</p>
                        )}
                      </div>
                    )}
                  </Link>
                );
              })()
            )}
          </div>
          <div className="flex items-center justify-center gap-1">
            {Array.from({ length: totalSlides }).map((_, idx) => (
              <button
                key={idx}
                type="button"
                aria-label={`Chuyển sang thẻ nổi bật ${idx + 1}`}
                aria-current={idx === slideIdx ? 'true' : undefined}
                onClick={() => setSlideIdx(idx)}
                className="p-2 flex items-center justify-center"
              >
                <span
                  className={`block h-1.5 rounded-full transition-all ${
                    idx === slideIdx ? 'w-6 bg-sf-primary' : 'w-1.5 bg-sf-outline-variant'
                  }`}
                />
              </button>
            ))}
          </div>
        </section>
      </div>

      {/* =====================================================================
          FLAGSHIP DESKTOP SLIDING HERO CAROUSEL + WEATHER BENTO (lg+)
         ===================================================================== */}
      <section className="hidden lg:grid lg:grid-cols-12 gap-5 items-stretch">
        {/* Left 8 Cols: Auto-Sliding Banner Carousel right next to the Weather Card */}
        <div
          role="region"
          aria-roledescription="carousel"
          aria-label="Banner nổi bật trang chủ"
          onMouseEnter={() => setDesktopCarouselPaused(true)}
          onMouseLeave={() => setDesktopCarouselPaused(false)}
          className="group/carousel lg:col-span-7 xl:col-span-8 relative rounded-[28px] overflow-hidden shadow-[0_20px_50px_-24px_rgba(0,0,0,0.45)] border border-white/10 bg-[#141517] min-h-[372px]"
        >
          <div
            className="flex h-full transition-transform duration-500 ease-out motion-reduce:transition-none"
            style={{ transform: `translateX(-${desktopSlideIdx * 100}%)` }}
          >
            {/* Slide 0: Editorial Welcome Hero + Search + Quick Actions */}
            <div
              aria-hidden={desktopSlideIdx !== 0}
              className="w-full shrink-0 h-full relative sf-home-hero p-8 xl:p-10 pb-14 xl:pb-14 text-white overflow-hidden flex flex-col justify-between gap-6"
            >
              <div
                aria-hidden="true"
                className="pointer-events-none absolute inset-0 sf-home-hero-grid opacity-30"
              />
              <div
                aria-hidden="true"
                className="pointer-events-none absolute -right-12 -top-12 w-72 h-72 rounded-full bg-white/10 blur-2xl"
              />
              <div
                aria-hidden="true"
                className="pointer-events-none absolute -right-4 -top-4 w-44 h-44 rounded-full border border-white/10 flex items-center justify-center"
              >
                <GraduationCap className="w-24 h-24 text-white/12" />
              </div>

              <div className="relative z-10 space-y-3 max-w-2xl">
                <h1 className="text-[30px] xl:text-[38px] font-extrabold tracking-[-0.025em] leading-[1.15] text-balance">
                  {getTimeGreeting()}, hôm nay bạn muốn ăn gì{' '}
                  {uniShort ? `quanh ${uniShort}` : 'quanh đây'}?
                </h1>
                <p className="text-sm text-white/85 max-w-xl leading-relaxed">
                  Tìm nhanh quán cơm bình dân, bún phở, xe đẩy vỉa hè mở khuya, săn ưu đãi độc quyền và đọc đánh giá chân thực từ sinh viên cùng trường.
                </p>
              </div>

              {/* Integrated Clean Search Bar + Quick Actions */}
              <div className="relative z-10 space-y-3.5">
                <form onSubmit={handleQuickSearch} className="flex items-center gap-2.5 max-w-2xl">
                  <div className="sf-hero-search flex-1 h-[56px] rounded-full flex items-center pl-5 pr-2 gap-3">
                    <Search aria-hidden="true" className="w-5 h-5 text-sf-primary shrink-0" />
                    <label htmlFor={desktopSearchId} className="sr-only">
                      Tìm món ăn, quán ngon, địa chỉ
                    </label>
                    <input
                      id={desktopSearchId}
                      type="search"
                      value={quickQuery}
                      onFocus={() => setSearchFocused(true)}
                      onBlur={() => setSearchFocused(false)}
                      onChange={(e) => setQuickQuery(e.target.value)}
                      placeholder={PLACEHOLDER_ROTATION[phIdx]}
                      className="w-full bg-transparent text-sm font-medium text-sf-on-surface placeholder:text-sf-on-surface-variant/75 focus:outline-none"
                    />
                    <button
                      type="submit"
                      className="h-10 px-5 rounded-full sf-gradient-btn text-white text-xs font-extrabold shrink-0 whitespace-nowrap"
                    >
                      Tìm kiếm
                    </button>
                  </div>
                </form>

                {/* Quick action pills */}
                <div className="flex flex-wrap items-center gap-2 text-xs">
                  <button
                    type="button"
                    disabled={randomLoading}
                    onClick={handlePickRandom}
                    className="inline-flex items-center gap-1.5 h-9 px-4 rounded-full bg-white text-neutral-900 font-extrabold hover:bg-white/92 shadow-sm transition whitespace-nowrap"
                  >
                    {randomLoading ? (
                      <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                    ) : (
                      <Dice5 aria-hidden="true" className="w-3.5 h-3.5" />
                    )}
                    <span>Quay ngẫu nhiên quán ăn</span>
                  </button>
                  <Link
                    to="/student/compare"
                    className="inline-flex items-center gap-1.5 h-9 px-3.5 rounded-full bg-white/15 hover:bg-white/24 border border-white/15 font-bold transition whitespace-nowrap"
                  >
                    <Scale aria-hidden="true" className="w-3.5 h-3.5" />
                    <span>So sánh giá &amp; khẩu phần</span>
                  </Link>
                  <Link
                    to="/student/nearby"
                    className="inline-flex items-center gap-1.5 h-9 px-3.5 rounded-full bg-white/15 hover:bg-white/24 border border-white/15 font-bold transition whitespace-nowrap"
                  >
                    <MapPin aria-hidden="true" className="w-3.5 h-3.5" />
                    <span>Bản đồ &amp; Ghim vỉa hè</span>
                  </Link>
                  <Link
                    to="/student/suggest-place"
                    className="inline-flex items-center gap-1.5 h-9 px-3.5 rounded-full bg-white/15 hover:bg-white/24 border border-white/15 font-bold transition whitespace-nowrap"
                  >
                    <PlusCircle aria-hidden="true" className="w-3.5 h-3.5" />
                    <span>Đề xuất quán mới (+20đ)</span>
                  </Link>
                </div>
              </div>
            </div>

            {/* Slides 1..N: Database Promo Banners sliding cleanly next to Weather Card */}
            {banners.map((b, idx) => {
              const resolved = resolveBannerImageUrl(b.imageUrl);
              const targetHref = resolveBannerRoute(b);
              const isExternal = /^https?:\/\//i.test(targetHref);
              const isActiveSlide = desktopSlideIdx === idx + 1;

              const slideBody = (
                <div className="group/banner relative w-full h-full bg-[#141517] overflow-hidden">
                  <BannerCover
                    src={b.imageUrl}
                    alt={b.title}
                    className="w-full h-full object-cover object-center group-hover/banner:scale-[1.02] transition-transform duration-500"
                  />
                  {resolved.isBuiltInArtwork ? (
                    <div
                      aria-hidden="true"
                      className="pointer-events-none absolute inset-x-0 bottom-0 h-20 bg-gradient-to-t from-black/55 to-transparent"
                    />
                  ) : (
                    <div className="absolute inset-0 bg-gradient-to-t from-black/85 via-black/35 to-black/10 p-8 xl:p-10 pb-16 flex flex-col justify-end text-white">
                      <span className="inline-flex items-center gap-1.5 w-fit px-3 py-1 rounded-full bg-white/18 backdrop-blur-sm border border-white/20 text-xs font-bold mb-3">
                        <Sparkles aria-hidden="true" className="w-3.5 h-3.5" />
                        Chiến dịch nổi bật
                      </span>
                      <h2 className="text-2xl xl:text-3xl font-extrabold leading-tight line-clamp-2 max-w-2xl">
                        {b.title}
                      </h2>
                      {b.subtitle && (
                        <p className="text-sm text-white/85 line-clamp-2 mt-2 max-w-xl">
                          {b.subtitle}
                        </p>
                      )}
                      <span className="inline-flex items-center gap-1.5 text-xs font-extrabold mt-4 text-white">
                        Khám phá ngay
                        <ArrowRight aria-hidden="true" className="w-3.5 h-3.5" />
                      </span>
                    </div>
                  )}
                </div>
              );

              return (
                <div
                  key={b.bannerId}
                  aria-hidden={!isActiveSlide}
                  className="w-full shrink-0 h-full"
                >
                  {isExternal ? (
                    <a
                      href={targetHref}
                      target="_blank"
                      rel="noreferrer"
                      tabIndex={isActiveSlide ? 0 : -1}
                      aria-label={b.title}
                      className="block w-full h-full"
                    >
                      {slideBody}
                    </a>
                  ) : (
                    <Link
                      to={targetHref}
                      tabIndex={isActiveSlide ? 0 : -1}
                      aria-label={b.title}
                      className="block w-full h-full"
                    >
                      {slideBody}
                    </Link>
                  )}
                </div>
              );
            })}
          </div>

          {/* Carousel Prev / Next Controls + Slide Dots */}
          {desktopTotalSlides > 1 && (
            <>
              <button
                type="button"
                aria-label="Banner trước"
                onClick={() =>
                  setDesktopSlideIdx(
                    (prev) => (prev - 1 + desktopTotalSlides) % desktopTotalSlides
                  )
                }
                className="absolute left-3.5 top-1/2 -translate-y-1/2 z-20 w-10 h-10 rounded-full bg-black/35 hover:bg-black/60 backdrop-blur-md border border-white/20 text-white flex items-center justify-center opacity-0 group-hover/carousel:opacity-100 focus-visible:opacity-100 transition"
              >
                <ChevronLeft aria-hidden="true" className="w-5 h-5" />
              </button>
              <button
                type="button"
                aria-label="Banner tiếp theo"
                onClick={() =>
                  setDesktopSlideIdx((prev) => (prev + 1) % desktopTotalSlides)
                }
                className="absolute right-3.5 top-1/2 -translate-y-1/2 z-20 w-10 h-10 rounded-full bg-black/35 hover:bg-black/60 backdrop-blur-md border border-white/20 text-white flex items-center justify-center opacity-0 group-hover/carousel:opacity-100 focus-visible:opacity-100 transition"
              >
                <ChevronRight aria-hidden="true" className="w-5 h-5" />
              </button>

              <div className="absolute bottom-3.5 left-1/2 -translate-x-1/2 z-20 inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-black/35 backdrop-blur-md border border-white/15">
                {Array.from({ length: desktopTotalSlides }).map((_, idx) => {
                  const active = idx === desktopSlideIdx;
                  return (
                    <button
                      key={idx}
                      type="button"
                      aria-label={
                        idx === 0
                          ? 'Về banner tìm kiếm chính'
                          : `Xem banner ${banners[idx - 1]?.title || idx}`
                      }
                      aria-current={active ? 'true' : undefined}
                      onClick={() => setDesktopSlideIdx(idx)}
                      className="py-1 px-0.5 flex items-center justify-center"
                    >
                      <span
                        className={`block h-1.5 rounded-full transition-all duration-300 ${
                          active ? 'w-6 bg-white' : 'w-1.5 bg-white/45 hover:bg-white/80'
                        }`}
                      />
                    </button>
                  );
                })}
                <span className="ml-1.5 pl-2 border-l border-white/20 text-[10px] font-bold text-white/90 tabular-nums select-none">
                  {desktopSlideIdx + 1}/{desktopTotalSlides}
                </span>
              </div>
            </>
          )}
        </div>

        {/* Right 4-5 Cols: Harmonized Atmospheric Weather Bento + 2 Interactive Utility Tiles */}
        <div className="lg:col-span-5 xl:col-span-4 flex flex-col gap-4">
          {/* Weather Food Mood Card */}
          <Link
            to="/student/weather"
            className="group relative flex-1 rounded-[26px] bg-gradient-to-br from-[#0F294A] via-[#1B4B82] to-[#2563EB] p-6 text-white flex flex-col justify-between overflow-hidden shadow-md border border-white/10 hover:brightness-[1.06] transition"
          >
            <div
              aria-hidden="true"
              className="pointer-events-none absolute -right-10 -bottom-10 w-40 h-40 rounded-full bg-sky-300/20 blur-2xl"
            />
            <div className="relative z-10 flex items-start justify-between gap-3">
              <div className="space-y-1.5">
                <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-white/16 border border-white/15 text-xs font-bold">
                  <CloudSun aria-hidden="true" className="w-3.5 h-3.5" />
                  <span>Thời tiết hôm nay</span>
                </span>
                <div className="flex items-baseline gap-2.5 pt-1">
                  <p className="text-4xl font-extrabold tabular-nums tracking-tight">
                    {weather ? `${Math.round(weather.temperature)}°C` : '--°'}
                  </p>
                  {weather?.description && (
                    <span className="text-xs font-semibold text-white/90 capitalize truncate">
                      {weather.description}
                    </span>
                  )}
                </div>
                <p className="text-xs text-sky-100/90 leading-relaxed">
                  {getWeatherMoodHint(weather?.temperature)}
                </p>
              </div>
              <div className="w-12 h-12 rounded-2xl bg-white/16 border border-white/15 flex items-center justify-center shrink-0">
                <CloudSun aria-hidden="true" className="w-6 h-6 text-sky-100" />
              </div>
            </div>

            <span className="relative z-10 inline-flex items-center gap-1.5 text-xs font-extrabold pt-4 text-white">
              <span>Khám phá món hợp thời tiết</span>
              <ArrowRight
                aria-hidden="true"
                className="w-3.5 h-3.5 group-hover:translate-x-1 transition-transform"
              />
            </span>
          </Link>

          {/* Bottom Split: AI Assistant + Weekly Leaderboard */}
          <div className="grid grid-cols-2 gap-4">
            <button
              type="button"
              onClick={() => openAi('Tôi có 30K, ăn gì no bụng gần trường?')}
              className="group rounded-[24px] bg-sf-surface border border-sf-outline-variant/75 p-4 text-left flex flex-col justify-between gap-3.5 hover:border-sf-primary/45 hover:shadow-md transition-all"
            >
              <div className="flex items-center justify-between w-full">
                <span className="w-11 h-11 rounded-2xl bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center group-hover:scale-105 transition-transform">
                  <Sparkles aria-hidden="true" className="w-5 h-5" />
                </span>
                <ArrowUpRight
                  aria-hidden="true"
                  className="w-4 h-4 text-sf-on-surface-variant group-hover:text-sf-primary group-hover:translate-x-0.5 group-hover:-translate-y-0.5 transition-all"
                />
              </div>
              <div className="space-y-1">
                <p className="text-[13.5px] font-extrabold text-sf-on-surface group-hover:text-sf-primary transition-colors">
                  Trợ lý AI SFood
                </p>
                <p className="text-xs text-sf-on-surface-variant leading-snug">
                  Hỏi 30K ăn gì, đi nhóm, mở khuya
                </p>
              </div>
            </button>

            <Link
              to="/student/leaderboard"
              className="group rounded-[24px] bg-sf-surface border border-sf-outline-variant/75 p-4 text-left flex flex-col justify-between gap-3.5 hover:border-sf-primary/45 hover:shadow-md transition-all"
            >
              <div className="flex items-center justify-between w-full">
                <span className="w-11 h-11 rounded-2xl bg-amber-500/12 border border-amber-500/20 text-amber-600 dark:text-amber-400 flex items-center justify-center group-hover:scale-105 transition-transform">
                  <Trophy aria-hidden="true" className="w-5 h-5" />
                </span>
                <ArrowUpRight
                  aria-hidden="true"
                  className="w-4 h-4 text-sf-on-surface-variant group-hover:text-sf-primary group-hover:translate-x-0.5 group-hover:-translate-y-0.5 transition-all"
                />
              </div>
              <div className="space-y-1">
                <p className="text-[13.5px] font-extrabold text-sf-on-surface group-hover:text-sf-primary transition-colors">
                  BXH Tuần SFood
                </p>
                <p className="text-xs text-sf-on-surface-variant leading-snug">
                  Top quán ngon &amp; Thổ địa trường
                </p>
              </div>
            </Link>
          </div>
        </div>
      </section>

      {error && <AdminErrorBanner message={error} onRetry={loadHome} />}

      {loading ? (
        <HomeContentSkeleton />
      ) : (
        <>
          {/* Standalone 6-Dimension Student Filter Card (directly on Home page) */}
          <HomeFilterCard
            value={homeFilters}
            areaLabel={heroAreaLabel}
            exploreUrl={buildExploreUrlFromHomeFilters(homeFilters, {
              q: quickQuery,
              universityId: uniId,
            })}
            onChange={setHomeFilters}
            onReset={() => setHomeFilters(EMPTY_HOME_FILTERS)}
          >
            {activeFilterCount > 0 && (
              <div className="pt-4 border-t border-sf-outline-variant/65 space-y-4">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div className="space-y-0.5">
                    <h3 className="text-sm sm:text-base font-extrabold text-sf-on-surface">
                      {activeScenarioDef
                        ? `${activeScenarioDef.question} (${filteredPlaces.length} quán)`
                        : `Kết quả phù hợp (${filteredPlaces.length} quán)`}
                    </h3>
                    {activeScenarioDef && (
                      <p className="text-xs text-sf-on-surface-variant">
                        {activeScenarioDef.subtitle}
                      </p>
                    )}
                  </div>

                  {activeFilterChips.length > 0 && (
                    <div className="flex flex-wrap items-center gap-1.5">
                      {activeFilterChips.map((chip) => (
                        <span
                          key={chip.key}
                          className="inline-flex items-center gap-1.5 pl-3 pr-1.5 py-1 rounded-full bg-sf-surface-variant/70 border border-sf-outline-variant/75 text-xs font-bold text-sf-on-surface"
                        >
                          <span>{chip.label}</span>
                          <button
                            type="button"
                            aria-label={`Bỏ tiêu chí ${chip.label}`}
                            onClick={chip.onRemove}
                            className="w-5 h-5 rounded-full hover:bg-sf-surface flex items-center justify-center text-sf-on-surface-variant hover:text-sf-primary transition"
                          >
                            <X aria-hidden="true" className="w-3 h-3" />
                          </button>
                        </span>
                      ))}
                    </div>
                  )}
                </div>

                {filteredLoading ? (
                  <PlaceGridSkeleton count={4} />
                ) : filteredPlaces.length === 0 ? (
                  <div className="rounded-2xl bg-sf-surface-variant/35 border border-sf-outline-variant/65 p-6 text-center space-y-2.5">
                    <p className="text-sm font-bold text-sf-on-surface">
                      Chưa tìm thấy quán nào khớp toàn bộ tiêu chí quanh {heroAreaLabel}
                    </p>
                    <p className="text-xs text-sf-on-surface-variant">
                      Thử nới lỏng khoảng cách hoặc bỏ bớt 1–2 tiêu chí phía trên để xem thêm quán ngon.
                    </p>
                    <button
                      type="button"
                      onClick={() => setHomeFilters(EMPTY_HOME_FILTERS)}
                      className="inline-flex items-center gap-1.5 h-9 px-4 rounded-full bg-sf-soft text-sf-primary text-xs font-bold hover:bg-sf-primary-container transition"
                    >
                      <RotateCcw aria-hidden="true" className="w-3.5 h-3.5" />
                      Đặt lại bộ lọc
                    </button>
                  </div>
                ) : (
                  <>
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-3 lg:hidden">
                      {filteredPlaces.map((p) => (
                        <StudentPlaceHorizontalCard key={p.placeId} place={p} />
                      ))}
                    </div>
                    <div className="hidden lg:grid lg:grid-cols-4 gap-5">
                      {filteredPlaces.slice(0, 8).map((p) => (
                        <StudentPlaceCard
                          key={p.placeId}
                          place={p}
                          compact
                          isFavorited={favoritedIds[p.placeId]}
                          onFavoriteToggle={handleFavoriteToggle}
                        />
                      ))}
                    </div>
                  </>
                )}
              </div>
            )}
          </HomeFilterCard>

          {/* 4.5. Dish Price & Portion Comparison Spotlight (Priority #3 — Feature 1.3) */}
          <section aria-label="So sánh giá và khẩu phần quanh khu vực">
            <div className="rounded-[24px] bg-sf-surface border border-sf-outline-variant/75 p-5 sm:p-6 flex flex-col lg:flex-row lg:items-center justify-between gap-4">
              <div className="space-y-2 max-w-2xl">
                <div className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[11px] font-extrabold uppercase tracking-wider">
                  <Scale aria-hidden="true" className="w-3.5 h-3.5" />
                  So sánh giá &amp; khẩu phần
                </div>
                <h2 className="text-base sm:text-lg font-extrabold text-sf-on-surface">
                  Cùng 1 món ăn — quán nào đáng tiền hơn quanh trường?
                </h2>
                <p className="text-xs text-sf-on-surface-variant leading-relaxed">
                  Đối chiếu giá ghi nhận kèm thời điểm cập nhật, khẩu phần được sinh viên đánh giá và điểm giá trị/tiền bỏ ra.
                </p>
                <div className="flex flex-wrap items-center gap-1.5 pt-1">
                  {['Cơm gà', 'Bánh mì', 'Xôi', 'Bún bò', 'Phở', 'Trà sữa'].map((dish) => (
                    <Link
                      key={dish}
                      to={`/student/compare?q=${encodeURIComponent(dish)}`}
                      className="px-3 py-1.5 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-on-surface hover:border-sf-primary hover:text-sf-primary transition"
                    >
                      {dish}
                    </Link>
                  ))}
                </div>
              </div>

              <Link
                to="/student/compare"
                className="inline-flex items-center justify-center gap-2 px-5 py-3 rounded-full sf-gradient-btn text-white text-xs font-extrabold shrink-0 shadow-sm"
              >
                <Scale aria-hidden="true" className="w-4 h-4" />
                <span>Mở bảng so sánh</span>
                <ArrowRight aria-hidden="true" className="w-3.5 h-3.5" />
              </Link>
            </div>
          </section>

          {/* 5. Categories Grid — Loaded directly from DB icon / iconUrl (Android 1:1 parity) */}
          {categories.length > 0 && (
            <section className="space-y-4">
              <AndroidSectionHeader
                title="Danh mục món ăn"
                subtitle="Khám phá nhanh theo đúng gu ăn uống hôm nay"
                actionLabel="Xem tất cả"
                actionTo="/student/explore"
              />
              <div className="grid grid-rows-2 grid-flow-col auto-cols-[84px] sm:auto-cols-[96px] lg:grid-rows-none lg:grid-flow-row lg:grid-cols-6 xl:grid-cols-9 gap-3 lg:gap-3.5 overflow-x-auto lg:overflow-visible no-scrollbar pb-1">
                {categories.map((cat) => (
                  <Link
                    key={cat.categoryId}
                    to={`/student/explore?type=${encodeURIComponent(cat.name)}`}
                    className="group flex flex-col items-center gap-2.5 p-2.5 lg:p-3 rounded-2xl bg-sf-surface border border-sf-outline-variant/65 hover:border-sf-primary/45 hover:shadow-[0_12px_26px_-14px_rgba(0,0,0,0.2)] dark:hover:shadow-[0_12px_26px_-14px_rgba(0,0,0,0.6)] text-center transition-all duration-200"
                  >
                    <div
                      className={`w-12 h-12 lg:w-[52px] lg:h-[52px] rounded-2xl border flex items-center justify-center group-hover:scale-105 transition-transform overflow-hidden ${getCategoryAccentByDbIcon(
                        cat.icon,
                        cat.iconUrl,
                        cat.name
                      )}`}
                    >
                      <CategoryDbIcon
                        icon={cat.icon}
                        iconUrl={cat.iconUrl}
                        name={cat.name}
                        className="w-7 h-7"
                      />
                    </div>
                    <span className="text-xs font-bold text-sf-on-surface group-hover:text-sf-primary transition-colors leading-snug line-clamp-2 w-full">
                      {cat.name}
                    </span>
                  </Link>
                ))}
              </div>
            </section>
          )}

          {/* 6. Student Deals Today — Authentic Perforated Voucher Tickets */}
          {deals.length > 0 && (
            <section className="space-y-4">
              <AndroidSectionHeader
                title="Ưu đãi sinh viên hôm nay"
                subtitle="Săn mã giảm giá độc quyền và combo tiết kiệm từ các quán quanh trường"
                actionLabel="Xem tất cả"
                actionTo="/student/saved?filter=deals"
              />
              <div className="flex lg:grid lg:grid-cols-4 gap-4 overflow-x-auto lg:overflow-visible no-scrollbar pb-1">
                {deals.slice(0, 8).map((deal) => {
                  const discountLabel =
                    deal.discountType === 'PERCENT' || deal.discountType === 'PERCENTAGE'
                      ? `Giảm ${deal.discountValue || 0}%`
                      : deal.discountValue
                      ? `Giảm ${formatVnd(deal.discountValue)}`
                      : deal.dealTag || 'Ưu đãi SV';
                  const isCopied = Boolean(deal.promoCode && copiedCode === deal.promoCode);

                  return (
                    <article
                      key={deal.promoId}
                      className="group relative shrink-0 w-72 lg:w-auto rounded-2xl bg-sf-surface border border-sf-outline-variant/75 hover:border-sf-primary/45 hover:shadow-md transition-all flex flex-col justify-between overflow-hidden"
                    >
                      {/* Top subtle accent stripe */}
                      <div aria-hidden="true" className="h-1 w-full sf-hero-gradient" />

                      <div className="p-4 space-y-2.5 flex-1">
                        <div className="flex items-center justify-between gap-2">
                          <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full sf-gradient-btn text-white text-xs font-extrabold tabular-nums">
                            <Tag aria-hidden="true" className="w-3 h-3" />
                            <span>{discountLabel}</span>
                          </span>
                          <span className="text-[11px] font-semibold text-sf-on-surface-variant">
                            Dành cho SV
                          </span>
                        </div>

                        <Link
                          to={`/student/place/${deal.placeId}`}
                          className="block text-sm font-bold text-sf-on-surface line-clamp-2 group-hover:text-sf-primary transition-colors leading-snug"
                        >
                          {deal.title}
                        </Link>

                        {deal.placeName && (
                          <p className="inline-flex items-center gap-1 text-xs font-semibold text-sf-on-surface-variant truncate max-w-full">
                            <Store aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary shrink-0" />
                            <span className="truncate">{deal.placeName}</span>
                          </p>
                        )}
                      </div>

                      {/* Perforated coupon divider with side cutout notches */}
                      <div className="relative px-4 py-3 border-t border-dashed border-sf-outline-variant/85 bg-sf-surface-variant/35 flex items-center justify-between gap-2">
                        <span
                          aria-hidden="true"
                          className="absolute -left-2 -top-2 w-4 h-4 rounded-full bg-sf-bg border-r border-sf-outline-variant/75"
                        />
                        <span
                          aria-hidden="true"
                          className="absolute -right-2 -top-2 w-4 h-4 rounded-full bg-sf-bg border-l border-sf-outline-variant/75"
                        />

                        {deal.promoCode ? (
                          <button
                            type="button"
                            onClick={() => handleCopyCode(deal.promoCode)}
                            className={`inline-flex items-center gap-1.5 h-8 px-2.5 rounded-lg text-xs font-bold transition ${
                              isCopied
                                ? 'bg-emerald-600 text-white'
                                : 'bg-sf-soft border border-sf-card-border text-sf-primary hover:bg-sf-primary-container'
                            }`}
                          >
                            {isCopied ? (
                              <>
                                <Check aria-hidden="true" className="w-3.5 h-3.5" />
                                <span>Đã chép</span>
                              </>
                            ) : (
                              <>
                                <Copy aria-hidden="true" className="w-3 h-3" />
                                <span className="tracking-wide">{deal.promoCode}</span>
                              </>
                            )}
                          </button>
                        ) : (
                          <span className="text-xs text-sf-on-surface-variant font-medium">
                            Áp dụng tại quán
                          </span>
                        )}

                        <Link
                          to={`/student/place/${deal.placeId}`}
                          className="inline-flex items-center gap-0.5 text-xs font-bold text-sf-primary hover:underline shrink-0"
                        >
                          <span>Xem quán</span>
                          <ArrowRight aria-hidden="true" className="w-3.5 h-3.5" />
                        </Link>
                      </div>
                    </article>
                  );
                })}
              </div>
            </section>
          )}

          {/* 7. Campus Trending Dishes */}
          {trendingDishes.length > 0 && (
            <section className="space-y-4">
              <AndroidSectionHeader
                title={
                  uniShort
                    ? `Sinh viên ${uniShort} đang ăn gì?`
                    : 'Sinh viên quanh đây đang ăn gì?'
                }
                subtitle="Những món ngon được đặt nhiều và nhắc tên nhiều nhất tuần này"
              />
              <div className="flex lg:grid lg:grid-cols-4 xl:grid-cols-5 gap-3.5 overflow-x-auto lg:overflow-visible no-scrollbar pb-1">
                {trendingDishes.slice(0, 10).map((dish) => (
                  <Link
                    key={dish.itemId}
                    to={`/student/place/${dish.placeId}`}
                    className="group shrink-0 w-60 lg:w-auto rounded-2xl bg-sf-surface border border-sf-outline-variant/75 p-3 flex items-center gap-3 hover:border-sf-primary/45 hover:shadow-md transition-all"
                  >
                    <DishThumb imageUrl={dish.imageUrl} name={dish.name} />
                    <div className="min-w-0 flex-1 space-y-1">
                      <h3 className="text-[13.5px] font-bold text-sf-on-surface line-clamp-1 group-hover:text-sf-primary transition-colors">
                        {dish.name}
                      </h3>
                      <p className="text-xs text-sf-on-surface-variant truncate">
                        {dish.placeName}
                      </p>
                      <span className="inline-block px-2 py-0.5 rounded-md bg-sf-soft text-sf-primary text-xs font-extrabold tabular-nums">
                        {dish.price ? formatVnd(dish.price) : 'Xem giá'}
                      </span>
                    </div>
                  </Link>
                ))}
              </div>
            </section>
          )}

          {/* 8. Weekly Leaderboard Preview — Editorial Gold/Silver/Bronze Podium */}
          {leaderboard && (leaderboard.places?.length > 0 || leaderboard.users?.length > 0) && (
            <section className="space-y-4">
              <AndroidSectionHeader
                title="Bảng xếp hạng tuần"
                subtitle="Vinh danh quán ăn được yêu thích nhất và các thổ địa tích cực"
                actionLabel="Xem đầy đủ BXH"
                actionTo="/student/leaderboard"
              />
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4 lg:gap-5">
                {/* Top Places */}
                <div className="rounded-[22px] bg-sf-surface border border-sf-outline-variant/75 p-5 space-y-3.5 shadow-sm">
                  <div className="flex items-center gap-2.5 pb-2.5 border-b border-sf-outline-variant/55">
                    <span className="w-8 h-8 rounded-xl bg-amber-500/12 text-amber-600 dark:text-amber-400 flex items-center justify-center">
                      <Trophy aria-hidden="true" className="w-4 h-4" />
                    </span>
                    <h3 className="text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                      Top Quán Ăn Tuần Này
                    </h3>
                  </div>
                  <div className="space-y-1">
                    {leaderboard.places.slice(0, 3).map((pl) => (
                      <Link
                        key={pl.restaurantId}
                        to={`/student/place/${pl.restaurantId}`}
                        className="flex items-center justify-between gap-2.5 px-2.5 py-2 -mx-2.5 rounded-xl hover:bg-sf-surface-variant/65 transition"
                      >
                        <div className="flex items-center gap-3 min-w-0">
                          <span
                            className={`w-7 h-7 rounded-full text-xs font-extrabold flex items-center justify-center shrink-0 tabular-nums ${getRankBadgeClass(
                              pl.rank
                            )}`}
                          >
                            {pl.rank}
                          </span>
                          <span className="text-[13px] font-bold text-sf-on-surface truncate">
                            {pl.restaurantName}
                          </span>
                        </div>
                        <span className="inline-flex items-center gap-1 text-xs font-extrabold text-sf-on-surface shrink-0 tabular-nums">
                          <Star
                            aria-hidden="true"
                            className="w-3.5 h-3.5 fill-amber-400 text-amber-500"
                          />
                          {Number(pl.averageRating || 0).toFixed(1)}
                        </span>
                      </Link>
                    ))}
                  </div>
                </div>

                {/* Top Students */}
                <div className="rounded-[22px] bg-sf-surface border border-sf-outline-variant/75 p-5 space-y-3.5 shadow-sm">
                  <div className="flex items-center gap-2.5 pb-2.5 border-b border-sf-outline-variant/55">
                    <span className="w-8 h-8 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center">
                      <Flame aria-hidden="true" className="w-4 h-4" />
                    </span>
                    <h3 className="text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                      Top Sinh Viên Nổi Bật
                    </h3>
                  </div>
                  <div className="space-y-1">
                    {leaderboard.users.slice(0, 3).map((u) => (
                      <Link
                        key={u.userId}
                        to={`/student/user/${u.userId}`}
                        className="flex items-center justify-between gap-2.5 px-2.5 py-2 -mx-2.5 rounded-xl hover:bg-sf-surface-variant/65 transition"
                      >
                        <div className="flex items-center gap-3 min-w-0">
                          <span
                            className={`w-7 h-7 rounded-full text-xs font-extrabold flex items-center justify-center shrink-0 tabular-nums ${getRankBadgeClass(
                              u.rank
                            )}`}
                          >
                            {u.rank}
                          </span>
                          <span className="text-[13px] font-bold text-sf-on-surface truncate">
                            {u.userName}
                          </span>
                        </div>
                        <span className="text-xs font-extrabold text-sf-primary shrink-0 tabular-nums">
                          {Math.round(u.score)}đ
                        </span>
                      </Link>
                    ))}
                  </div>
                </div>

                {/* Top Universities */}
                <div className="hidden lg:block rounded-[22px] bg-sf-surface border border-sf-outline-variant/75 p-5 space-y-3.5 shadow-sm">
                  <div className="flex items-center gap-2.5 pb-2.5 border-b border-sf-outline-variant/55">
                    <span className="w-8 h-8 rounded-xl bg-sky-500/12 text-sky-600 dark:text-sky-400 flex items-center justify-center">
                      <GraduationCap aria-hidden="true" className="w-4 h-4" />
                    </span>
                    <h3 className="text-xs font-extrabold uppercase tracking-wider text-sf-on-surface">
                      Top Trường Đại Học
                    </h3>
                  </div>
                  {(leaderboard.universities || []).length === 0 ? (
                    <p className="text-xs text-sf-on-surface-variant py-4 text-center">
                      Đang tổng hợp điểm thi đua tuần này.
                    </p>
                  ) : (
                    <div className="space-y-1">
                      {(leaderboard.universities || []).slice(0, 3).map((s) => (
                        <Link
                          key={s.universityId}
                          to="/student/leaderboard"
                          className="flex items-center justify-between gap-2.5 px-2.5 py-2 -mx-2.5 rounded-xl hover:bg-sf-surface-variant/65 transition"
                        >
                          <div className="flex items-center gap-3 min-w-0">
                            <span
                              className={`w-7 h-7 rounded-full text-xs font-extrabold flex items-center justify-center shrink-0 tabular-nums ${getRankBadgeClass(
                                s.rank
                              )}`}
                            >
                              {s.rank}
                            </span>
                            <span className="text-[13px] font-bold text-sf-on-surface truncate">
                              {s.shortName || s.name}
                            </span>
                          </div>
                          <span className="text-xs font-extrabold text-sf-primary shrink-0 tabular-nums">
                            {Math.round(s.weeklyScore ?? s.score)}đ
                          </span>
                        </Link>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            </section>
          )}

          {/* 9. Highlighted Places — Carousel on Mobile, 4-Column Editorial Grid on Desktop */}
          {trendingPlaces.length > 0 && (
            <section className="space-y-4">
              <AndroidSectionHeader
                title="Quán ngon nổi bật gần bạn"
                subtitle="Được chấm điểm cao và check-in thường xuyên bởi cộng đồng sinh viên"
                actionLabel="Xem thêm"
                actionTo="/student/explore?sortBy=popular"
              />
              <div className="flex lg:grid lg:grid-cols-4 gap-4 lg:gap-5 overflow-x-auto lg:overflow-visible no-scrollbar pb-1">
                {trendingPlaces.slice(0, 8).map((p) => (
                  <div key={p.placeId} className="shrink-0 w-64 lg:w-auto">
                    <StudentPlaceCard
                      place={p}
                      compact
                      isFavorited={favoritedIds[p.placeId]}
                      onFavoriteToggle={handleFavoriteToggle}
                    />
                  </div>
                ))}
              </div>
            </section>
          )}

          {/* 10. Main Feed — Horizontal Cards on Mobile, 3-4 Col Rich Cards on Desktop */}
          <section className="space-y-4">
            <AndroidSectionHeader
              title="Khám phá xung quanh"
              subtitle="Lọc nhanh theo loại món ăn hoặc đóng góp quán tủ mới của bạn"
              actionLabel="Đề xuất quán"
              actionTo="/student/suggest-place"
            />

            {categories.length > 0 && (
              <div className="flex items-center gap-2 overflow-x-auto no-scrollbar pb-1">
                <button
                  type="button"
                  aria-pressed={selectedCategory === ''}
                  onClick={() => {
                    setSelectedCategory('');
                    loadHome();
                  }}
                  className={`shrink-0 h-9 px-4 rounded-full text-xs font-bold transition whitespace-nowrap ${
                    selectedCategory === ''
                      ? 'sf-gradient-btn text-white'
                      : 'bg-sf-surface border border-sf-outline-variant/85 text-sf-on-surface hover:border-sf-primary/45 hover:bg-sf-soft/45'
                  }`}
                >
                  Tất cả
                </button>
                {categories.slice(0, 12).map((c) => (
                  <button
                    key={c.categoryId}
                    type="button"
                    aria-pressed={selectedCategory === c.name}
                    onClick={() => setSelectedCategory(c.name)}
                    className={`shrink-0 inline-flex items-center gap-1.5 h-9 px-3.5 rounded-full text-xs font-bold transition whitespace-nowrap ${
                      selectedCategory === c.name
                        ? 'sf-gradient-btn text-white'
                        : 'bg-sf-surface border border-sf-outline-variant/85 text-sf-on-surface hover:border-sf-primary/45 hover:bg-sf-soft/45'
                    }`}
                  >
                    <CategoryDbIcon
                      icon={c.icon}
                      iconUrl={c.iconUrl}
                      name={c.name}
                      className="w-3.5 h-3.5 shrink-0"
                      imgClassName="w-4 h-4 rounded-full object-cover shrink-0"
                    />
                    <span>{c.name}</span>
                  </button>
                ))}
              </div>
            )}

            {feedLoading ? (
              <PlaceGridSkeleton count={8} />
            ) : feedPlaces.length === 0 ? (
              <EmptyState
                title="Chưa có quán ăn nào ở danh mục này"
                action={
                  <Link
                    to="/student/suggest-place"
                    className="inline-flex items-center gap-1.5 h-10 px-5 rounded-full sf-gradient-btn text-white text-xs font-bold"
                  >
                    <PlusCircle aria-hidden="true" className="w-4 h-4" /> Đề xuất quán mới
                  </Link>
                }
              />
            ) : (
              <>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-3 lg:hidden">
                  {feedPlaces.map((p) => (
                    <StudentPlaceHorizontalCard key={p.placeId} place={p} />
                  ))}
                </div>
                <div className="hidden lg:grid lg:grid-cols-3 xl:grid-cols-4 gap-5">
                  {feedPlaces.map((p) => (
                    <StudentPlaceCard
                      key={p.placeId}
                      place={p}
                      isFavorited={favoritedIds[p.placeId]}
                      onFavoriteToggle={handleFavoriteToggle}
                    />
                  ))}
                </div>
              </>
            )}
          </section>
        </>
      )}

      {/* Random Place Picker Modal */}
      <AccessibleModal
        open={Boolean(randomPlace)}
        onClose={() => setRandomPlace(null)}
        title="Hôm nay thử quán này nhé!"
        maxWidthClass="max-w-md"
      >
        {randomPlace && (
          <div className="space-y-4">
            <div className="rounded-2xl overflow-hidden border border-sf-outline-variant/75 bg-sf-surface">
              <div className="aspect-[16/10] w-full bg-sf-surface-variant">
                <ModalPlaceCover place={randomPlace} />
              </div>
              <div className="p-4 space-y-1.5">
                <h3 className="text-base font-extrabold text-sf-on-surface">{randomPlace.name}</h3>
                <p className="text-xs text-sf-on-surface-variant leading-relaxed">
                  {randomPlace.address || 'Đang cập nhật địa chỉ'}
                </p>
              </div>
            </div>
            <div className="flex items-center gap-2.5">
              <button
                type="button"
                disabled={randomLoading}
                onClick={handlePickRandom}
                className="flex-1 h-10 rounded-full border border-sf-primary/60 text-sf-primary hover:bg-sf-soft text-xs font-bold transition"
              >
                Quay quán khác
              </button>
              <Link
                to={`/student/place/${randomPlace.placeId}`}
                onClick={() => setRandomPlace(null)}
                className="flex-1 h-10 rounded-full sf-gradient-btn text-white text-xs font-bold inline-flex items-center justify-center"
              >
                Xem chi tiết quán
              </Link>
            </div>
          </div>
        )}
      </AccessibleModal>
    </div>
  );
};
