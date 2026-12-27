import React, { useEffect, useId, useMemo, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  ArrowRight,
  Bell,
  CloudSun,
  Copy,
  Dice5,
  GraduationCap,
  Loader2,
  MapPin,
  Pencil,
  PlusCircle,
  Search,
  SlidersHorizontal,
  Sparkles,
  Star,
  Tag,
  Trophy,
  Utensils,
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
  AdminCard,
  AdminErrorBanner,
  EmptyState,
  LoadingSpinner,
  useToast,
} from '../../components/UiPrimitives';
import { StudentBrandLogo } from '../../components/BrandLogo';
import {
  AndroidSectionHeader,
  CategoryIcon,
  formatVnd,
  getPlaceImage,
  PlaceNoPhotoArtwork,
  StudentPlaceCard,
  StudentPlaceHorizontalCard,
} from '../../components/student/PlaceCard';

const BUDGET_OPTIONS = [
  { label: 'Tất cả', maxPrice: undefined },
  { label: 'Dưới 20K', maxPrice: 20000 },
  { label: 'Dưới 30K', maxPrice: 30000 },
  { label: 'Dưới 50K', maxPrice: 50000 },
  { label: 'Dưới 100K', maxPrice: 100000 },
];

const PLACEHOLDER_ROTATION = [
  'Cơm tấm sườn bì chả mỡ hành...',
  'Bún đậu mắm tôm mẹt đầy ú ụ...',
  'Trà sữa trân châu giá sinh viên...',
  'Quán ăn khuya mở sau 22h...',
];

function getTimeGreeting(): string {
  const h = new Date().getHours();
  if (h < 11) return 'Chào buổi sáng';
  if (h < 14) return 'Chào buổi trưa';
  if (h < 18) return 'Chào buổi chiều';
  return 'Chào buổi tối';
}

export const StudentHomePage: React.FC = () => {
  const { isAuthenticated } = useAuth();
  const { selectedUniversity, location, openUniPicker, openAi, unreadNotifications } = useStudent();
  const { showSuccess, showError } = useToast();
  const navigate = useNavigate();

  const mobileSearchId = useId();
  const desktopSearchId = useId();
  const [quickQuery, setQuickQuery] = useState('');
  const [phIdx, setPhIdx] = useState(0);

  const [banners, setBanners] = useState<BannerItem[]>([]);
  const [slideIdx, setSlideIdx] = useState(0);
  const [weather, setWeather] = useState<WeatherData | null>(null);
  const [categories, setCategories] = useState<CategoryItem[]>([]);
  const [deals, setDeals] = useState<PromotionItem[]>([]);
  const [trendingDishes, setTrendingDishes] = useState<TrendingDish[]>([]);
  const [leaderboard, setLeaderboard] = useState<LeaderboardOverview | null>(null);
  const [trendingPlaces, setTrendingPlaces] = useState<RestaurantSummary[]>([]);
  const [feedPlaces, setFeedPlaces] = useState<RestaurantSummary[]>([]);

  const [budgetMax, setBudgetMax] = useState<number | undefined>(undefined);
  const [budgetPlaces, setBudgetPlaces] = useState<RestaurantSummary[]>([]);
  const [budgetLoading, setBudgetLoading] = useState(false);

  const [selectedCategory, setSelectedCategory] = useState('');
  const [feedLoading, setFeedLoading] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [randomPlace, setRandomPlace] = useState<RestaurantSummary | null>(null);
  const [randomLoading, setRandomLoading] = useState(false);
  const [favoritedIds, setFavoritedIds] = useState<Record<string, boolean>>({});

  const uniId = selectedUniversity?.id;
  const uniShort = selectedUniversity?.shortName || selectedUniversity?.name || 'SFood';
  const headerLocationText = selectedUniversity
    ? selectedUniversity.address || selectedUniversity.name
    : location.label;

  useEffect(() => {
    const t = window.setInterval(() => {
      setPhIdx((i) => (i + 1) % PLACEHOLDER_ROTATION.length);
    }, 3500);
    return () => window.clearInterval(t);
  }, []);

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
    if (budgetMax == null) {
      setBudgetPlaces([]);
      return;
    }
    let active = true;
    setBudgetLoading(true);
    studentApi
      .searchPlaces({
        maxPrice: budgetMax,
        universityId: uniId,
        sortBy: 'rating',
        page: 0,
        size: 8,
      })
      .then((res) => {
        if (active) setBudgetPlaces(res?.content || []);
      })
      .catch(() => {})
      .finally(() => {
        if (active) setBudgetLoading(false);
      });
    return () => {
      active = false;
    };
  }, [budgetMax, uniId]);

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

  const handleQuickSearch = (e: React.FormEvent) => {
    e.preventDefault();
    const q = quickQuery.trim();
    if (q && isAuthenticated) {
      studentApi.addSearchHistory(q).catch(() => {});
    }
    navigate(q ? `/student/explore?q=${encodeURIComponent(q)}` : '/student/explore');
  };

  const handlePickRandom = async () => {
    setRandomLoading(true);
    try {
      const picked = await studentApi.getRandomPlace({
        latitude: location.latitude,
        longitude: location.longitude,
        maxPrice: budgetMax,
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
      () => showSuccess(`Đã sao chép mã "${code}"`),
      () => showError('Không thể sao chép mã ưu đãi.')
    );
  };

  return (
    <div className="space-y-5 lg:space-y-9 pb-4">
      {/* =====================================================================
          MOBILE HEADER + SEARCH + HERO CAROUSEL (< 1024px) — 100% Android parity
         ===================================================================== */}
      <div className="lg:hidden space-y-4">
        <div className="flex items-center justify-between gap-2 pt-1">
          <Link to="/student" className="shrink-0" aria-label="Trang chủ SFood">
            <StudentBrandLogo size="sm" />
          </Link>

          <button
            type="button"
            onClick={openUniPicker}
            className="flex-1 min-w-0 flex items-center gap-1.5 px-2.5 py-1.5 rounded-full bg-sf-surface-variant/85 text-left hover:opacity-90 transition"
            title="Đổi địa chỉ hoặc trường đại học"
          >
            <span className="w-6 h-6 rounded-full bg-sf-surface flex items-center justify-center shrink-0 shadow-sm">
              <MapPin aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
            </span>
            <span className="text-xs font-bold text-sf-on-surface truncate flex-1">
              {headerLocationText}
            </span>
            <Pencil aria-hidden="true" className="w-3.5 h-3.5 text-sf-on-surface-variant shrink-0" />
          </button>

          <div className="flex items-center gap-1 shrink-0">
            <button
              type="button"
              disabled={randomLoading}
              onClick={handlePickRandom}
              aria-label="Quay ngẫu nhiên quán ăn"
              className="p-2 rounded-full text-sf-primary hover:bg-sf-soft transition"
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
              className="relative p-2 rounded-full text-sf-primary hover:bg-sf-soft transition"
            >
              <Bell aria-hidden="true" className="w-5 h-5" />
              {unreadNotifications > 0 && (
                <span className="absolute top-1 right-1 min-w-[16px] h-4 px-1 rounded-full bg-sf-primary text-white text-[10px] font-extrabold flex items-center justify-center tabular-nums">
                  {unreadNotifications > 9 ? '9+' : unreadNotifications}
                </span>
              )}
            </Link>
          </div>
        </div>

        <form onSubmit={handleQuickSearch} className="flex items-center gap-2.5">
          <div className="sf-rainbow-search flex-1 h-12 rounded-full flex items-center px-4 gap-2.5 shadow-sm">
            <Search aria-hidden="true" className="w-5 h-5 text-sf-primary shrink-0" />
            <label htmlFor={mobileSearchId} className="sr-only">
              Tìm kiếm món ăn, quán ngon
            </label>
            <input
              id={mobileSearchId}
              type="search"
              value={quickQuery}
              onChange={(e) => setQuickQuery(e.target.value)}
              placeholder={PLACEHOLDER_ROTATION[phIdx]}
              className="w-full bg-transparent text-base sm:text-sm text-sf-on-surface placeholder:text-sf-on-surface-variant/75 focus:outline-none"
            />
          </div>
          <Link
            to="/student/explore"
            aria-label="Mở bộ lọc quán ăn nâng cao"
            className="w-12 h-12 rounded-full border border-sf-outline-variant/85 bg-sf-surface text-sf-primary flex items-center justify-center shrink-0 hover:bg-sf-soft transition"
          >
            <SlidersHorizontal aria-hidden="true" className="w-5 h-5" />
          </Link>
        </form>

        {/* Mobile Hero Carousel */}
        <section aria-label="Thẻ nổi bật trang chủ" className="space-y-2.5">
          <div className="relative overflow-hidden rounded-[24px]">
            {slideIdx === 0 ? (
              <div className="relative rounded-[24px] bg-gradient-to-br from-[#0F766E] via-[#1E8E7E] to-[#49AA95] p-5 text-white overflow-hidden min-h-[178px] flex flex-col justify-between">
                <div
                  aria-hidden="true"
                  className="pointer-events-none absolute -right-4 -top-4 w-44 h-44 rounded-full bg-white/10 flex items-center justify-center"
                >
                  <GraduationCap className="w-24 h-24 text-white/35" />
                </div>
                <div className="relative z-10 space-y-2 max-w-[78%]">
                  <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-white/20 backdrop-blur-sm text-xs font-bold">
                    <GraduationCap aria-hidden="true" className="w-3.5 h-3.5" />
                    {uniShort}
                  </span>
                  <h1 className="text-xl font-extrabold leading-tight line-clamp-1">
                    {getTimeGreeting()}, sinh viên...
                  </h1>
                  <p className="text-xs text-white/90 leading-snug">
                    Hôm nay bạn muốn ăn gì? Khám phá món ngon quanh {uniShort}.
                  </p>
                </div>
                <div className="relative z-10 pt-4 flex flex-wrap items-center gap-2">
                  <button
                    type="button"
                    onClick={openUniPicker}
                    className="inline-flex items-center gap-1.5 px-4 py-1.5 rounded-full bg-white/15 border border-white/35 backdrop-blur-sm text-xs font-bold"
                  >
                    <MapPin aria-hidden="true" className="w-3.5 h-3.5" />
                    Đổi khu vực · {uniShort}
                    <ArrowRight aria-hidden="true" className="w-3.5 h-3.5" />
                  </button>
                  <Link
                    to="/student/weather"
                    className="inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full bg-black/15 text-xs font-bold tabular-nums"
                  >
                    <CloudSun aria-hidden="true" className="w-3.5 h-3.5" />
                    {weather ? `${Math.round(weather.temperature)}°C` : 'Thời tiết'}
                  </Link>
                </div>
              </div>
            ) : slideIdx === 1 ? (
              <Link
                to="/student/weather"
                className="block relative rounded-[24px] bg-gradient-to-br from-[#1D4ED8] via-[#2563EB] to-[#38BDF8] p-5 text-white overflow-hidden min-h-[178px]"
              >
                <div className="flex flex-col justify-between h-full gap-4">
                  <div className="space-y-1.5">
                    <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-white/20 text-xs font-bold">
                      <CloudSun aria-hidden="true" className="w-3.5 h-3.5" /> Gợi ý theo thời tiết
                    </span>
                    <p className="text-2xl font-extrabold tabular-nums">
                      {weather ? `${Math.round(weather.temperature)}°C · ${weather.cityName || uniShort}` : 'Thời tiết hôm nay ăn gì?'}
                    </p>
                    <p className="text-xs text-white/90">
                      {weather?.description || 'Xem các món ăn hợp nhiệt độ và thời tiết quanh bạn!'}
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
                return (
                  <div className="relative rounded-[24px] overflow-hidden min-h-[178px] bg-sf-surface-variant">
                    {b.imageUrl ? (
                      <img src={b.imageUrl} alt={b.title} className="w-full h-[178px] object-cover" />
                    ) : (
                      <div className="w-full h-[178px] sf-gradient-btn" />
                    )}
                    <div className="absolute inset-0 bg-gradient-to-t from-black/75 via-black/20 to-transparent p-5 flex flex-col justify-end text-white">
                      <p className="text-base font-extrabold line-clamp-1">{b.title}</p>
                      {b.subtitle && (
                        <p className="text-xs text-white/85 line-clamp-2 mt-0.5">{b.subtitle}</p>
                      )}
                    </div>
                  </div>
                );
              })()
            )}
          </div>
          <div className="flex items-center justify-center gap-1.5">
            {Array.from({ length: totalSlides }).map((_, idx) => (
              <button
                key={idx}
                type="button"
                aria-label={`Chuyển sang thẻ nổi bật ${idx + 1}`}
                onClick={() => setSlideIdx(idx)}
                className={`h-1.5 rounded-full transition-all ${
                  idx === slideIdx ? 'w-6 bg-sf-primary' : 'w-1.5 bg-sf-outline-variant'
                }`}
              />
            ))}
          </div>
        </section>
      </div>

      {/* =====================================================================
          PREMIUM DESKTOP EDITORIAL HERO SHOWCASE (lg+)
         ===================================================================== */}
      <section className="hidden lg:grid lg:grid-cols-12 gap-5 items-stretch">
        {/* Left 7 Cols: Flagship Campus Hero + Integrated Rainbow Search */}
        <div className="lg:col-span-7 xl:col-span-8 relative rounded-[30px] bg-gradient-to-br from-[#0B665F] via-[#178577] to-[#3CA58F] p-8 xl:p-9 text-white overflow-hidden flex flex-col justify-between gap-6 shadow-sm">
          <div
            aria-hidden="true"
            className="pointer-events-none absolute -right-10 -top-10 w-64 h-64 rounded-full bg-white/10 flex items-center justify-center"
          >
            <GraduationCap className="w-36 h-36 text-white/25" />
          </div>
          <div
            aria-hidden="true"
            className="pointer-events-none absolute right-24 -bottom-16 w-44 h-44 rounded-full bg-black/10"
          />

          <div className="relative z-10 space-y-3 max-w-2xl">
            <div className="flex flex-wrap items-center gap-2">
              <button
                type="button"
                onClick={openUniPicker}
                className="inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full bg-white/20 hover:bg-white/25 backdrop-blur-sm text-xs font-bold transition"
              >
                <GraduationCap aria-hidden="true" className="w-3.5 h-3.5" />
                Khu vực: {uniShort}
                <ArrowRight aria-hidden="true" className="w-3.5 h-3.5" />
              </button>
              <span className="px-3 py-1.5 rounded-full bg-black/15 text-xs font-semibold text-white/90">
                Ẩm thực chuẩn giá Sinh viên
              </span>
            </div>

            <h1 className="text-3xl xl:text-4xl font-extrabold tracking-tight leading-tight">
              {getTimeGreeting()}, hôm nay bạn muốn ăn gì quanh {uniShort}?
            </h1>
            <p className="text-sm text-white/90 max-w-xl leading-relaxed">
              Tìm nhanh quán cơm bình dân, bún phở, quán vỉa hè mở khuya, săn ưu đãi độc quyền và đọc đánh giá chân thực từ sinh viên cùng trường.
            </p>
          </div>

          {/* Integrated Search + Filter Bar */}
          <div className="relative z-10 space-y-3">
            <form onSubmit={handleQuickSearch} className="flex items-center gap-2.5 max-w-2xl">
              <div className="sf-rainbow-search flex-1 h-[54px] rounded-full flex items-center px-5 gap-3 shadow-lg">
                <Search aria-hidden="true" className="w-5 h-5 text-sf-primary shrink-0" />
                <label htmlFor={desktopSearchId} className="sr-only">
                  Tìm món ăn, quán ngon, địa chỉ
                </label>
                <input
                  id={desktopSearchId}
                  type="search"
                  value={quickQuery}
                  onChange={(e) => setQuickQuery(e.target.value)}
                  placeholder={PLACEHOLDER_ROTATION[phIdx]}
                  className="w-full bg-transparent text-sm font-medium text-sf-on-surface placeholder:text-sf-on-surface-variant/75 focus:outline-none"
                />
                <button
                  type="submit"
                  className="px-5 py-2 rounded-full sf-gradient-btn text-white text-xs font-extrabold shrink-0"
                >
                  Tìm kiếm
                </button>
              </div>
              <Link
                to="/student/explore"
                title="Bộ lọc nâng cao"
                className="h-[54px] px-4 rounded-full bg-white/20 hover:bg-white/25 backdrop-blur border border-white/30 text-white text-xs font-bold inline-flex items-center gap-1.5 shrink-0 transition"
              >
                <SlidersHorizontal aria-hidden="true" className="w-4 h-4" />
                Bộ lọc
              </Link>
            </form>

            {/* Quick desktop pills */}
            <div className="flex flex-wrap items-center gap-2 text-xs">
              <button
                type="button"
                disabled={randomLoading}
                onClick={handlePickRandom}
                className="inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full bg-white text-[#0B665F] font-extrabold hover:opacity-95 transition"
              >
                {randomLoading ? (
                  <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                ) : (
                  <Dice5 aria-hidden="true" className="w-3.5 h-3.5" />
                )}
                Quay ngẫu nhiên quán ăn
              </button>
              <Link
                to="/student/nearby"
                className="inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full bg-white/15 hover:bg-white/25 font-bold transition"
              >
                <MapPin aria-hidden="true" className="w-3.5 h-3.5" />
                Bản đồ &amp; Ghim vỉa hè
              </Link>
              <Link
                to="/student/suggest-place"
                className="inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full bg-white/15 hover:bg-white/25 font-bold transition"
              >
                <PlusCircle aria-hidden="true" className="w-3.5 h-3.5" />
                Đề xuất quán mới (+20đ)
              </Link>
            </div>
          </div>
        </div>

        {/* Right 5 Cols: Bento Stack (Weather Widget + AI / Promo Spotlight) */}
        <div className="lg:col-span-5 xl:col-span-4 flex flex-col gap-4">
          {/* Weather Food Card */}
          <Link
            to="/student/weather"
            className="flex-1 rounded-[26px] bg-gradient-to-br from-[#1D4ED8] via-[#2563EB] to-[#38BDF8] p-5 text-white flex flex-col justify-between hover:brightness-105 transition shadow-sm"
          >
            <div className="flex items-start justify-between gap-3">
              <div className="space-y-1">
                <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-white/20 text-[11px] font-bold">
                  <CloudSun aria-hidden="true" className="w-3.5 h-3.5" /> Thời tiết hôm nay
                </span>
                <p className="text-3xl font-extrabold tabular-nums pt-1">
                  {weather ? `${Math.round(weather.temperature)}°C` : 'Xem gợi ý'}
                </p>
                <p className="text-xs text-white/90 capitalize">
                  {weather?.description || 'Gợi ý món ăn hợp nhiệt độ quanh bạn'}
                </p>
              </div>
              <div className="w-12 h-12 rounded-2xl bg-white/20 flex items-center justify-center shrink-0">
                <CloudSun aria-hidden="true" className="w-6 h-6" />
              </div>
            </div>
            <span className="inline-flex items-center gap-1.5 text-xs font-extrabold pt-3">
              Khám phá món hợp thời tiết <ArrowRight aria-hidden="true" className="w-3.5 h-3.5" />
            </span>
          </Link>

          {/* Bottom Split: AI Assistant + Promo / Leaderboard */}
          <div className="grid grid-cols-2 gap-4">
            <button
              type="button"
              onClick={() => openAi('Tôi có 30K, ăn gì no bụng gần trường?')}
              className="rounded-[24px] bg-sf-surface border border-sf-card-border p-4 text-left flex flex-col justify-between gap-3 hover:border-sf-primary/50 hover:shadow-sm transition"
            >
              <span className="w-10 h-10 rounded-2xl bg-sf-soft text-sf-primary flex items-center justify-center">
                <Sparkles aria-hidden="true" className="w-5 h-5" />
              </span>
              <div>
                <p className="text-xs font-extrabold text-sf-on-surface">Trợ lý AI SFood</p>
                <p className="text-[11px] text-sf-on-surface-variant mt-0.5">
                  Hỏi 30K ăn gì, đi nhóm, mở khuya
                </p>
              </div>
            </button>

            <Link
              to="/student/leaderboard"
              className="rounded-[24px] bg-sf-surface border border-sf-card-border p-4 text-left flex flex-col justify-between gap-3 hover:border-sf-primary/50 hover:shadow-sm transition"
            >
              <span className="w-10 h-10 rounded-2xl bg-amber-50 dark:bg-amber-950/50 text-amber-600 dark:text-amber-400 flex items-center justify-center">
                <Trophy aria-hidden="true" className="w-5 h-5" />
              </span>
              <div>
                <p className="text-xs font-extrabold text-sf-on-surface">BXH Tuần SFood</p>
                <p className="text-[11px] text-sf-on-surface-variant mt-0.5">
                  Top quán ngon &amp; Thổ địa trường
                </p>
              </div>
            </Link>
          </div>
        </div>
      </section>

      {error && <AdminErrorBanner message={error} onRetry={loadHome} />}

      {loading ? (
        <LoadingSpinner label="Đang tải quán ngon quanh trường..." />
      ) : (
        <>
          {/* 4. Budget Picker */}
          <section className="space-y-3.5">
            <AndroidSectionHeader
              title="Hôm nay bạn có bao nhiêu tiền để ăn?"
              actionLabel={budgetMax ? 'Xem tất cả' : undefined}
              actionTo={budgetMax ? `/student/explore?maxPrice=${budgetMax}` : undefined}
            />
            <div className="flex items-center gap-2 overflow-x-auto no-scrollbar pb-0.5">
              {BUDGET_OPTIONS.map((opt) => {
                const active = budgetMax === opt.maxPrice;
                return (
                  <button
                    key={opt.label}
                    type="button"
                    aria-pressed={active}
                    onClick={() => setBudgetMax(opt.maxPrice)}
                    className={`shrink-0 px-4 py-2 rounded-full text-xs font-bold transition ${
                      active
                        ? 'bg-sf-primary-container text-sf-primary border border-transparent'
                        : 'bg-sf-surface border border-sf-outline-variant/85 text-sf-on-surface hover:border-sf-primary/40'
                    }`}
                  >
                    {opt.label}
                  </button>
                );
              })}
            </div>

            {budgetMax != null && (
              <div>
                {budgetLoading ? (
                  <LoadingSpinner label={`Đang lọc quán dưới ${formatVnd(budgetMax)}...`} />
                ) : budgetPlaces.length === 0 ? (
                  <p className="text-xs text-sf-on-surface-variant py-4 text-center">
                    Chưa có quán nào dưới {formatVnd(budgetMax)} quanh khu vực này.
                  </p>
                ) : (
                  <>
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-2.5 lg:hidden">
                      {budgetPlaces.map((p) => (
                        <StudentPlaceHorizontalCard key={p.placeId} place={p} />
                      ))}
                    </div>
                    <div className="hidden lg:grid lg:grid-cols-4 gap-4">
                      {budgetPlaces.slice(0, 8).map((p) => (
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
          </section>

          {/* 5. Categories: 2-Row Horizontal Scroll on Mobile, Spacious 6-8 Col Grid on Desktop */}
          {categories.length > 0 && (
            <section className="space-y-3.5">
              <AndroidSectionHeader
                title="Danh mục món ăn"
                actionLabel="Xem tất cả"
                actionTo="/student/explore"
              />
              <div className="grid grid-rows-2 grid-flow-col auto-cols-[72px] sm:auto-cols-[88px] lg:grid-rows-none lg:grid-flow-row lg:grid-cols-6 xl:grid-cols-8 gap-x-2.5 gap-y-3 lg:gap-4 overflow-x-auto lg:overflow-visible no-scrollbar pb-1">
                {categories.slice(0, 16).map((cat) => (
                  <Link
                    key={cat.categoryId}
                    to={`/student/explore?type=${encodeURIComponent(cat.name)}`}
                    className="flex flex-col items-center gap-2 lg:p-3 lg:rounded-2xl lg:bg-sf-surface lg:border lg:border-sf-outline-variant/65 lg:hover:border-sf-primary/45 lg:hover:shadow-sm text-center group transition"
                  >
                    <div className="w-14 h-14 rounded-[18px] bg-sf-soft border border-sf-card-border text-sf-primary flex items-center justify-center group-hover:scale-105 transition overflow-hidden">
                      {cat.iconUrl ? (
                        <img
                          src={cat.iconUrl}
                          alt=""
                          loading="lazy"
                          className="w-full h-full object-cover"
                        />
                      ) : (
                        <CategoryIcon name={cat.name} className="w-6 h-6" />
                      )}
                    </div>
                    <span className="text-[11px] lg:text-xs font-bold text-sf-on-surface leading-tight line-clamp-2 w-full">
                      {cat.name}
                    </span>
                  </Link>
                ))}
              </div>
              <div className="flex justify-center lg:hidden">
                <span className="w-12 h-1 rounded-full bg-sf-surface-variant overflow-hidden block">
                  <span className="block w-5 h-full rounded-full bg-sf-primary" />
                </span>
              </div>
            </section>
          )}

          {/* 6. Student Deals Today: Scrollable on Mobile, 4-Col Ticket Grid on Desktop */}
          {deals.length > 0 && (
            <section className="space-y-3.5">
              <AndroidSectionHeader
                title="Ưu đãi sinh viên hôm nay"
                actionLabel="Xem tất cả"
                actionTo="/student/saved?filter=deals"
              />
              <div className="flex lg:grid lg:grid-cols-4 gap-3.5 overflow-x-auto lg:overflow-visible no-scrollbar pb-1">
                {deals.slice(0, 8).map((deal) => (
                  <AdminCard
                    key={deal.promoId}
                    className="shrink-0 w-64 lg:w-auto p-4 flex flex-col justify-between gap-3 hover:border-sf-primary/45 hover:shadow-sm transition"
                  >
                    <div className="space-y-1.5">
                      <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full bg-sf-primary text-white text-[11px] font-bold">
                        <Tag aria-hidden="true" className="w-3 h-3" />
                        {deal.discountType === 'PERCENT' || deal.discountType === 'PERCENTAGE'
                          ? `Giảm ${deal.discountValue || 0}%`
                          : deal.discountValue
                          ? `Giảm ${formatVnd(deal.discountValue)}`
                          : deal.dealTag || 'Ưu đãi SV'}
                      </span>
                      <Link
                        to={`/student/place/${deal.placeId}`}
                        className="block text-sm font-extrabold text-sf-on-surface line-clamp-2 hover:text-sf-primary transition"
                      >
                        {deal.title}
                      </Link>
                      {deal.placeName && (
                        <p className="text-xs font-bold text-sf-primary truncate">
                          {deal.placeName}
                        </p>
                      )}
                    </div>
                    <div className="flex items-center justify-between pt-2.5 border-t border-dashed border-sf-outline-variant/75">
                      {deal.promoCode ? (
                        <button
                          type="button"
                          onClick={() => handleCopyCode(deal.promoCode)}
                          className="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-sf-soft text-sf-primary text-[11px] font-bold hover:bg-sf-primary-container transition"
                        >
                          <Copy aria-hidden="true" className="w-3 h-3" /> {deal.promoCode}
                        </button>
                      ) : (
                        <span className="text-[11px] text-sf-on-surface-variant">Áp dụng tại quán</span>
                      )}
                      <Link
                        to={`/student/place/${deal.placeId}`}
                        className="text-xs font-bold text-sf-primary hover:underline"
                      >
                        Xem quán →
                      </Link>
                    </div>
                  </AdminCard>
                ))}
              </div>
            </section>
          )}

          {/* 7. Campus Trending Dishes */}
          {trendingDishes.length > 0 && (
            <section className="space-y-3.5">
              <AndroidSectionHeader title={`Sinh viên ${uniShort} đang ăn gì?`} />
              <div className="flex lg:grid lg:grid-cols-5 gap-3 overflow-x-auto lg:overflow-visible no-scrollbar pb-1">
                {trendingDishes.slice(0, 10).map((dish) => (
                  <Link
                    key={dish.itemId}
                    to={`/student/place/${dish.placeId}`}
                    className="shrink-0 w-52 lg:w-auto rounded-2xl bg-sf-surface border border-sf-outline-variant/75 p-3 flex items-center gap-3 hover:border-sf-primary/50 hover:shadow-sm transition"
                  >
                    {dish.imageUrl ? (
                      <img
                        src={dish.imageUrl}
                        alt={dish.name}
                        loading="lazy"
                        className="w-12 h-12 rounded-xl object-cover shrink-0"
                      />
                    ) : (
                      <div className="w-12 h-12 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center shrink-0">
                        <Utensils aria-hidden="true" className="w-5 h-5" />
                      </div>
                    )}
                    <div className="min-w-0">
                      <p className="text-xs font-extrabold text-sf-on-surface truncate">
                        {dish.name}
                      </p>
                      <p className="text-[11px] text-sf-on-surface-variant truncate">
                        {dish.placeName}
                      </p>
                      <p className="text-xs font-extrabold text-sf-primary tabular-nums mt-0.5">
                        {dish.price ? formatVnd(dish.price) : 'Xem giá'}
                      </p>
                    </div>
                  </Link>
                ))}
              </div>
            </section>
          )}

          {/* 8. Weekly Leaderboard Preview (3 Columns on Desktop!) */}
          {leaderboard && (leaderboard.places?.length > 0 || leaderboard.users?.length > 0) && (
            <section className="space-y-3.5">
              <AndroidSectionHeader
                title="Bảng xếp hạng tuần"
                actionLabel="Xem đầy đủ 5 BXH"
                actionTo="/student/leaderboard"
              />
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                <AdminCard className="p-4 lg:p-5 space-y-3">
                  <p className="text-xs font-extrabold uppercase tracking-wider text-sf-primary">
                    Top Quán Ăn Tuần Này
                  </p>
                  {leaderboard.places.slice(0, 3).map((pl) => (
                    <Link
                      key={pl.restaurantId}
                      to={`/student/place/${pl.restaurantId}`}
                      className="flex items-center justify-between gap-2.5 py-1 hover:opacity-85"
                    >
                      <div className="flex items-center gap-2.5 min-w-0">
                        <span className="w-6 h-6 rounded-full bg-sf-primary text-white text-[11px] font-extrabold flex items-center justify-center shrink-0 tabular-nums">
                          {pl.rank}
                        </span>
                        <span className="text-xs font-bold text-sf-on-surface truncate">
                          {pl.restaurantName}
                        </span>
                      </div>
                      <span className="inline-flex items-center gap-0.5 text-xs font-bold text-sf-on-surface shrink-0 tabular-nums">
                        <Star aria-hidden="true" className="w-3.5 h-3.5 fill-amber-400 text-amber-500" />
                        {Number(pl.averageRating || 0).toFixed(1)}
                      </span>
                    </Link>
                  ))}
                </AdminCard>

                <AdminCard className="p-4 lg:p-5 space-y-3">
                  <p className="text-xs font-extrabold uppercase tracking-wider text-sf-primary">
                    Top Sinh Viên Nổi Bật
                  </p>
                  {leaderboard.users.slice(0, 3).map((u) => (
                    <Link
                      key={u.userId}
                      to={`/student/user/${u.userId}`}
                      className="flex items-center justify-between gap-2.5 py-1 hover:opacity-85"
                    >
                      <div className="flex items-center gap-2.5 min-w-0">
                        <span className="w-6 h-6 rounded-full bg-sf-primary-container text-sf-primary text-[11px] font-extrabold flex items-center justify-center shrink-0 tabular-nums">
                          {u.rank}
                        </span>
                        <span className="text-xs font-bold text-sf-on-surface truncate">
                          {u.userName}
                        </span>
                      </div>
                      <span className="text-xs font-extrabold text-sf-primary shrink-0 tabular-nums">
                        {Math.round(u.score)}đ
                      </span>
                    </Link>
                  ))}
                </AdminCard>

                <AdminCard className="hidden lg:block p-5 space-y-3">
                  <p className="text-xs font-extrabold uppercase tracking-wider text-sf-primary">
                    Top Trường Đại Học
                  </p>
                  {(leaderboard.universities || []).slice(0, 3).map((s) => (
                    <Link
                      key={s.universityId}
                      to="/student/leaderboard"
                      className="flex items-center justify-between gap-2.5 py-1 hover:opacity-85"
                    >
                      <div className="flex items-center gap-2.5 min-w-0">
                        <span className="w-6 h-6 rounded-full bg-sf-soft text-sf-primary text-[11px] font-extrabold flex items-center justify-center shrink-0 tabular-nums">
                          {s.rank}
                        </span>
                        <span className="text-xs font-bold text-sf-on-surface truncate">
                          {s.shortName || s.name}
                        </span>
                      </div>
                      <span className="text-xs font-extrabold text-sf-primary shrink-0 tabular-nums">
                        {Math.round(s.weeklyScore ?? s.score)}đ
                      </span>
                    </Link>
                  ))}
                </AdminCard>
              </div>
            </section>
          )}

          {/* 9. Highlighted Places: Carousel on Mobile, 4-Column Editorial Grid on Desktop */}
          {trendingPlaces.length > 0 && (
            <section className="space-y-3.5">
              <AndroidSectionHeader
                title="Quán ngon nổi bật gần bạn"
                actionLabel="Xem thêm"
                actionTo="/student/explore?sortBy=popular"
              />
              <div className="flex lg:grid lg:grid-cols-4 gap-3.5 lg:gap-5 overflow-x-auto lg:overflow-visible no-scrollbar pb-1">
                {trendingPlaces.slice(0, 8).map((p) => (
                  <div key={p.placeId} className="shrink-0 w-60 lg:w-auto">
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

          {/* 10. Main Feed: Horizontal Cards on Mobile, 3-4 Col Rich Cards on Desktop */}
          <section className="space-y-4">
            <AndroidSectionHeader
              title="Khám phá xung quanh"
              actionLabel="Đề xuất quán"
              actionTo="/student/suggest-place"
            />

            {categories.length > 0 && (
              <div className="flex items-center gap-2 overflow-x-auto no-scrollbar pb-0.5">
                <button
                  type="button"
                  onClick={() => {
                    setSelectedCategory('');
                    loadHome();
                  }}
                  className={`shrink-0 px-4 py-1.5 rounded-full text-xs font-bold transition ${
                    selectedCategory === ''
                      ? 'bg-sf-primary text-white'
                      : 'bg-sf-surface border border-sf-outline-variant/85 text-sf-on-surface hover:border-sf-primary/40'
                  }`}
                >
                  Tất cả
                </button>
                {categories.slice(0, 10).map((c) => (
                  <button
                    key={c.categoryId}
                    type="button"
                    onClick={() => setSelectedCategory(c.name)}
                    className={`shrink-0 px-4 py-1.5 rounded-full text-xs font-bold transition ${
                      selectedCategory === c.name
                        ? 'bg-sf-primary text-white'
                        : 'bg-sf-surface border border-sf-outline-variant/85 text-sf-on-surface hover:border-sf-primary/40'
                    }`}
                  >
                    {c.name}
                  </button>
                ))}
              </div>
            )}

            {feedLoading ? (
              <LoadingSpinner label="Đang tải danh sách quán..." />
            ) : feedPlaces.length === 0 ? (
              <EmptyState
                title="Chưa có quán ăn nào ở danh mục này"
                action={
                  <Link
                    to="/student/suggest-place"
                    className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-primary text-white text-xs font-bold"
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
            <div className="rounded-2xl overflow-hidden border border-sf-card-border">
              <div className="h-44 w-full">
                {getPlaceImage(randomPlace) ? (
                  <img
                    src={getPlaceImage(randomPlace)}
                    alt={randomPlace.name}
                    className="w-full h-full object-cover"
                  />
                ) : (
                  <PlaceNoPhotoArtwork />
                )}
              </div>
              <div className="p-4 space-y-1">
                <h3 className="text-base font-extrabold text-sf-on-surface">{randomPlace.name}</h3>
                <p className="text-xs text-sf-on-surface-variant">
                  {randomPlace.address || 'Đang cập nhật địa chỉ'}
                </p>
              </div>
            </div>
            <div className="flex items-center gap-2">
              <button
                type="button"
                disabled={randomLoading}
                onClick={handlePickRandom}
                className="flex-1 py-2.5 rounded-full border border-sf-primary text-sf-primary text-xs font-bold"
              >
                Quay quán khác
              </button>
              <Link
                to={`/student/place/${randomPlace.placeId}`}
                onClick={() => setRandomPlace(null)}
                className="flex-1 py-2.5 rounded-full bg-sf-primary text-white text-xs font-bold text-center"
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
