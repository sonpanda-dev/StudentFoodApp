import React, { useEffect, useId, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  ChevronLeft,
  ChevronRight,
  CloudSun,
  Compass,
  Copy,
  Dice5,
  Flame,
  GraduationCap,
  Loader2,
  MapPin,
  PlusCircle,
  Search,
  SlidersHorizontal,
  Sparkles,
  Star,
  Tag,
  Trophy,
  Utensils,
  Wallet,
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
import { formatVnd, getPlaceImage, StudentPlaceCard } from '../../components/student/PlaceCard';

const BUDGET_OPTIONS = [
  { label: 'Tất cả', maxPrice: undefined },
  { label: 'Dưới 20K', maxPrice: 20000 },
  { label: 'Dưới 30K', maxPrice: 30000 },
  { label: 'Dưới 50K', maxPrice: 50000 },
  { label: 'Dưới 100K', maxPrice: 100000 },
];

export const StudentHomePage: React.FC = () => {
  const { user, isAuthenticated } = useAuth();
  const { selectedUniversity, location, openUniPicker, openAi } = useStudent();
  const { showSuccess, showError } = useToast();
  const navigate = useNavigate();

  const searchId = useId();
  const [quickQuery, setQuickQuery] = useState('');

  const [banners, setBanners] = useState<BannerItem[]>([]);
  const [bannerIdx, setBannerIdx] = useState(0);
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

  // Random "Hôm nay ăn gì?" modal
  const [randomPlace, setRandomPlace] = useState<RestaurantSummary | null>(null);
  const [randomLoading, setRandomLoading] = useState(false);

  // Saved/favorited optimistic tracking
  const [favoritedIds, setFavoritedIds] = useState<Record<string, boolean>>({});

  const uniId = selectedUniversity?.id;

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

  // Budget filter fetch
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
        size: 6,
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

  // Category quick filter for feed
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
        showError('Chưa tìm thấy quán ngẫu nhiên phù hợp, hãy thử nới rộng khu vực.');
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

  const greetingName = user?.fullName?.split(' ').slice(-1)[0] || 'bạn';
  const activeBanner = banners[bannerIdx] || null;

  return (
    <div className="space-y-6 sm:space-y-8">
      {/* 1. Hero Greeting + Search + Quick Actions */}
      <section className="rounded-[28px] bg-sf-surface border border-sf-card-border p-5 sm:p-7 space-y-5 sf-theme-transition">
        <div className="flex flex-wrap items-start justify-between gap-4">
          <div className="space-y-1.5">
            <p className="text-xs font-bold text-sf-primary uppercase tracking-wider">
              {selectedUniversity
                ? `Khu vực ${selectedUniversity.shortName || selectedUniversity.name}`
                : location.label}
            </p>
            <h1 className="text-2xl sm:text-3xl font-extrabold text-sf-on-surface tracking-tight">
              Chào {greetingName}, hôm nay ăn gì?
            </h1>
            <p className="text-xs sm:text-sm text-sf-on-surface-variant">
              Khám phá quán ngon giá sinh viên, ưu đãi độc quyền và bản đồ vỉa hè quanh trường.
            </p>
          </div>

          {/* Live Weather Mini Card */}
          <Link
            to="/student/weather"
            className="inline-flex items-center gap-3 px-4 py-2.5 rounded-2xl bg-sf-soft border border-sf-card-border hover:border-sf-primary/50 transition"
          >
            <div className="w-10 h-10 rounded-xl bg-sf-primary-container text-sf-on-primary-container flex items-center justify-center shrink-0">
              <CloudSun aria-hidden="true" className="w-5 h-5" />
            </div>
            <div>
              <p className="text-xs font-bold text-sf-on-surface tabular-nums">
                {weather ? `${Math.round(weather.temperature)}°C · ${weather.cityName || 'Hiện tại'}` : 'Gợi ý theo thời tiết'}
              </p>
              <p className="text-[11px] text-sf-primary font-semibold">
                {weather?.description || 'Xem món hợp thời tiết →'}
              </p>
            </div>
          </Link>
        </div>

        {/* Search bar */}
        <form onSubmit={handleQuickSearch} className="flex flex-wrap sm:flex-nowrap gap-2.5">
          <div className="relative flex-1 min-w-[220px]">
            <label htmlFor={searchId} className="sr-only">
              Tìm kiếm quán ăn, món ăn, khu vực
            </label>
            <Search
              aria-hidden="true"
              className="w-4 h-4 text-sf-primary absolute left-4 top-1/2 -translate-y-1/2 pointer-events-none"
            />
            <input
              id={searchId}
              type="search"
              value={quickQuery}
              onChange={(e) => setQuickQuery(e.target.value)}
              placeholder="Tìm bún chả, cơm tấm, trà sữa, quán mở khuya..."
              className="w-full pl-11 pr-4 py-3 text-base sm:text-sm rounded-full border border-sf-outline-variant bg-sf-bg text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
            />
          </div>
          <button
            type="submit"
            className="px-6 py-3 rounded-full sf-gradient-btn text-white text-xs font-bold transition shrink-0"
          >
            Tìm kiếm
          </button>
          <Link
            to="/student/explore"
            className="inline-flex items-center justify-center gap-1.5 px-4 py-3 rounded-full bg-sf-soft border border-sf-card-border text-sf-on-surface text-xs font-bold hover:border-sf-primary/50 transition shrink-0"
          >
            <SlidersHorizontal aria-hidden="true" className="w-4 h-4 text-sf-primary" />
            <span>Bộ lọc</span>
          </Link>
        </form>

        {/* Quick Action Pills */}
        <div className="flex flex-wrap gap-2">
          <button
            type="button"
            disabled={randomLoading}
            onClick={handlePickRandom}
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold hover:opacity-90 disabled:opacity-60 transition"
          >
            {randomLoading ? (
              <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
            ) : (
              <Dice5 aria-hidden="true" className="w-3.5 h-3.5" />
            )}
            Quay ngẫu nhiên quán ăn
          </button>
          <button
            type="button"
            onClick={() => openAi('Tôi có 30K, gợi ý quán ăn ngon gần trường!')}
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-soft border border-sf-card-border text-sf-on-surface text-xs font-bold hover:border-sf-primary/50 transition"
          >
            <Sparkles aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
            Hỏi AI gợi ý món
          </button>
          <Link
            to="/student/nearby"
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-soft border border-sf-card-border text-sf-on-surface text-xs font-bold hover:border-sf-primary/50 transition"
          >
            <MapPin aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
            Bản đồ &amp; Vỉa hè
          </Link>
          <Link
            to="/student/leaderboard"
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-soft border border-sf-card-border text-sf-on-surface text-xs font-bold hover:border-sf-primary/50 transition"
          >
            <Trophy aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
            BXH Tuần
          </Link>
          <Link
            to="/student/suggest-place"
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-soft border border-sf-card-border text-sf-on-surface text-xs font-bold hover:border-sf-primary/50 transition"
          >
            <PlusCircle aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
            Đề xuất quán mới (+20đ)
          </Link>
          <button
            type="button"
            onClick={openUniPicker}
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-soft border border-sf-card-border text-sf-on-surface text-xs font-bold hover:border-sf-primary/50 transition"
          >
            <GraduationCap aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
            Đổi trường / GPS
          </button>
        </div>
      </section>

      {error && <AdminErrorBanner message={error} onRetry={loadHome} />}

      {loading ? (
        <LoadingSpinner label="Đang tải dữ liệu ẩm thực sinh viên..." />
      ) : (
        <>
          {/* 2. Promo Banner Carousel */}
          {banners.length > 0 && activeBanner && (
            <section aria-label="Banner nổi bật" className="relative rounded-[24px] overflow-hidden border border-sf-card-border bg-sf-surface">
              <div className="relative h-44 sm:h-56 w-full bg-sf-surface-variant">
                {activeBanner.imageUrl ? (
                  <img
                    src={activeBanner.imageUrl}
                    alt={activeBanner.title}
                    fetchPriority="high"
                    className="w-full h-full object-cover"
                  />
                ) : (
                  <div className="w-full h-full sf-gradient-btn opacity-85" />
                )}
                <div className="absolute inset-0 bg-gradient-to-t from-black/75 via-black/25 to-transparent flex flex-col justify-end p-5 sm:p-6 text-white">
                  <p className="text-base sm:text-xl font-extrabold line-clamp-1">
                    {activeBanner.title}
                  </p>
                  {activeBanner.subtitle && (
                    <p className="text-xs sm:text-sm text-white/85 line-clamp-2 mt-0.5 max-w-2xl">
                      {activeBanner.subtitle}
                    </p>
                  )}
                </div>

                {banners.length > 1 && (
                  <>
                    <button
                      type="button"
                      aria-label="Banner trước"
                      onClick={() =>
                        setBannerIdx((i) => (i - 1 + banners.length) % banners.length)
                      }
                      className="absolute left-3 top-1/2 -translate-y-1/2 w-9 h-9 rounded-full bg-black/45 text-white flex items-center justify-center hover:bg-black/65 transition"
                    >
                      <ChevronLeft aria-hidden="true" className="w-5 h-5" />
                    </button>
                    <button
                      type="button"
                      aria-label="Banner tiếp theo"
                      onClick={() => setBannerIdx((i) => (i + 1) % banners.length)}
                      className="absolute right-3 top-1/2 -translate-y-1/2 w-9 h-9 rounded-full bg-black/45 text-white flex items-center justify-center hover:bg-black/65 transition"
                    >
                      <ChevronRight aria-hidden="true" className="w-5 h-5" />
                    </button>
                    <div className="absolute bottom-3 right-4 flex items-center gap-1.5">
                      {banners.map((b, i) => (
                        <button
                          key={b.bannerId || i}
                          type="button"
                          aria-label={`Chọn banner ${i + 1}`}
                          onClick={() => setBannerIdx(i)}
                          className={`h-2 rounded-full transition-all ${
                            i === bannerIdx ? 'w-6 bg-white' : 'w-2 bg-white/50'
                          }`}
                        />
                      ))}
                    </div>
                  </>
                )}
              </div>
            </section>
          )}

          {/* 3. Student Food Budget Picker */}
          <section className="rounded-[24px] bg-sf-surface border border-sf-card-border p-5 space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                <Wallet aria-hidden="true" className="w-5 h-5 text-sf-primary" />
                <h2 className="text-base font-bold text-sf-on-surface">
                  Hôm nay bạn có bao nhiêu tiền để ăn?
                </h2>
              </div>
              {budgetMax && (
                <Link
                  to={`/student/explore?maxPrice=${budgetMax}`}
                  className="text-xs font-bold text-sf-primary hover:underline inline-flex items-center gap-0.5"
                >
                  Xem tất cả <ChevronRight aria-hidden="true" className="w-3.5 h-3.5" />
                </Link>
              )}
            </div>

            <div className="flex flex-wrap gap-2">
              {BUDGET_OPTIONS.map((opt) => {
                const active = budgetMax === opt.maxPrice;
                return (
                  <button
                    key={opt.label}
                    type="button"
                    aria-pressed={active}
                    onClick={() => setBudgetMax(opt.maxPrice)}
                    className={`px-4 py-2 rounded-full text-xs font-bold transition ${
                      active
                        ? 'bg-sf-primary text-sf-on-primary shadow-sm'
                        : 'bg-sf-soft border border-sf-card-border text-sf-on-surface hover:border-sf-primary/50'
                    }`}
                  >
                    {opt.label}
                  </button>
                );
              })}
            </div>

            {budgetMax != null && (
              <div className="pt-1">
                {budgetLoading ? (
                  <LoadingSpinner label={`Đang lọc quán dưới ${formatVnd(budgetMax)}...`} />
                ) : budgetPlaces.length === 0 ? (
                  <p className="text-xs text-sf-on-surface-variant py-4 text-center">
                    Chưa có quán nào trong mức giá này tại khu vực đang chọn.
                  </p>
                ) : (
                  <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                    {budgetPlaces.map((p) => (
                      <StudentPlaceCard
                        key={p.placeId}
                        place={p}
                        compact
                        isFavorited={favoritedIds[p.placeId]}
                        onFavoriteToggle={handleFavoriteToggle}
                      />
                    ))}
                  </div>
                )}
              </div>
            )}
          </section>

          {/* 4. Categories Strip */}
          {categories.length > 0 && (
            <section className="space-y-3">
              <div className="flex items-center justify-between gap-2">
                <h2 className="text-base font-bold text-sf-on-surface">Danh mục món ăn</h2>
                <Link
                  to="/student/explore"
                  className="text-xs font-bold text-sf-primary hover:underline inline-flex items-center gap-0.5"
                >
                  Khám phá tất cả <ChevronRight aria-hidden="true" className="w-3.5 h-3.5" />
                </Link>
              </div>
              <div className="grid grid-cols-3 sm:grid-cols-4 md:grid-cols-6 lg:grid-cols-8 gap-2.5">
                {categories.slice(0, 16).map((cat) => (
                  <Link
                    key={cat.categoryId}
                    to={`/student/explore?type=${encodeURIComponent(cat.name)}`}
                    className="flex flex-col items-center gap-2 p-3 rounded-2xl bg-sf-surface border border-sf-card-border hover:border-sf-primary/50 hover:bg-sf-soft/50 transition text-center"
                  >
                    {cat.iconUrl ? (
                      <img
                        src={cat.iconUrl}
                        alt=""
                        loading="lazy"
                        className="w-9 h-9 rounded-xl object-cover"
                      />
                    ) : (
                      <div className="w-9 h-9 rounded-xl bg-sf-primary-container text-sf-on-primary-container flex items-center justify-center">
                        <Utensils aria-hidden="true" className="w-4 h-4" />
                      </div>
                    )}
                    <span className="text-[11px] font-bold text-sf-on-surface line-clamp-1">
                      {cat.name}
                    </span>
                  </Link>
                ))}
              </div>
            </section>
          )}

          {/* 5. Student Deals Today */}
          {deals.length > 0 && (
            <section className="space-y-3">
              <div className="flex items-center justify-between gap-2">
                <div className="flex items-center gap-2">
                  <Tag aria-hidden="true" className="w-5 h-5 text-sf-primary" />
                  <h2 className="text-base font-bold text-sf-on-surface">Ưu đãi sinh viên hôm nay</h2>
                </div>
                <Link
                  to="/student/saved?filter=deals"
                  className="text-xs font-bold text-sf-primary hover:underline"
                >
                  Ưu đãi đã lưu
                </Link>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3.5">
                {deals.slice(0, 8).map((deal) => (
                  <AdminCard key={deal.promoId} className="p-4 flex flex-col justify-between gap-3">
                    <div className="space-y-1.5">
                      <div className="flex items-center justify-between gap-2">
                        <span className="px-2.5 py-0.5 rounded-full bg-sf-primary text-sf-on-primary text-[11px] font-bold tabular-nums">
                          {deal.discountType === 'PERCENT' || deal.discountType === 'PERCENTAGE'
                            ? `Giảm ${deal.discountValue || 0}%`
                            : deal.discountValue
                            ? `Giảm ${formatVnd(deal.discountValue)}`
                            : deal.dealTag || 'Ưu đãi SV'}
                        </span>
                        {deal.confirmCount != null && deal.confirmCount > 0 && (
                          <span className="text-[11px] font-semibold text-sf-on-surface-variant tabular-nums">
                            {deal.confirmCount} xác nhận
                          </span>
                        )}
                      </div>
                      <Link
                        to={`/student/place/${deal.placeId}`}
                        className="block text-sm font-bold text-sf-on-surface hover:text-sf-primary line-clamp-2 transition"
                      >
                        {deal.title}
                      </Link>
                      {deal.placeName && (
                        <p className="text-xs font-semibold text-sf-primary truncate">
                          {deal.placeName}
                        </p>
                      )}
                      {deal.conditionText && (
                        <p className="text-[11px] text-sf-on-surface-variant line-clamp-2">
                          {deal.conditionText}
                        </p>
                      )}
                    </div>
                    <div className="flex items-center justify-between gap-2 pt-2 border-t border-sf-outline-variant/50">
                      {deal.promoCode ? (
                        <button
                          type="button"
                          onClick={() => handleCopyCode(deal.promoCode)}
                          className="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-sf-soft border border-sf-card-border text-[11px] font-bold text-sf-primary hover:opacity-85 transition"
                        >
                          <Copy aria-hidden="true" className="w-3 h-3" />
                          {deal.promoCode}
                        </button>
                      ) : (
                        <span className="text-[11px] text-sf-on-surface-variant">Áp dụng tại quán</span>
                      )}
                      <Link
                        to={`/student/place/${deal.placeId}`}
                        className="text-xs font-bold text-sf-primary hover:underline"
                      >
                        Xem quán
                      </Link>
                    </div>
                  </AdminCard>
                ))}
              </div>
            </section>
          )}

          {/* 6. Campus Food Trending Dishes */}
          {trendingDishes.length > 0 && (
            <section className="space-y-3">
              <div className="flex items-center gap-2">
                <Flame aria-hidden="true" className="w-5 h-5 text-sf-primary" />
                <h2 className="text-base font-bold text-sf-on-surface">
                  Sinh viên {selectedUniversity?.shortName || 'SFood'} đang ăn gì?
                </h2>
              </div>
              <div className="flex gap-3 overflow-x-auto pb-2">
                {trendingDishes.map((dish) => (
                  <Link
                    key={dish.itemId}
                    to={`/student/place/${dish.placeId}`}
                    className="shrink-0 w-56 rounded-2xl bg-sf-surface border border-sf-card-border p-3 flex items-center gap-3 hover:border-sf-primary/50 transition"
                  >
                    {dish.imageUrl ? (
                      <img
                        src={dish.imageUrl}
                        alt={dish.name}
                        loading="lazy"
                        className="w-14 h-14 rounded-xl object-cover shrink-0 border border-sf-outline-variant/50"
                      />
                    ) : (
                      <div className="w-14 h-14 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center shrink-0">
                        <Utensils aria-hidden="true" className="w-5 h-5" />
                      </div>
                    )}
                    <div className="min-w-0">
                      <p className="text-xs font-bold text-sf-on-surface truncate">{dish.name}</p>
                      <p className="text-[11px] text-sf-on-surface-variant truncate">
                        {dish.placeName}
                      </p>
                      <p className="text-xs font-bold text-sf-primary mt-0.5 tabular-nums">
                        {dish.price ? formatVnd(dish.price) : 'Xem giá'}
                      </p>
                    </div>
                  </Link>
                ))}
              </div>
            </section>
          )}

          {/* 7. Weekly Leaderboard Preview */}
          {leaderboard && (leaderboard.places?.length > 0 || leaderboard.users?.length > 0) && (
            <section className="rounded-[24px] bg-sf-surface border border-sf-card-border p-5 space-y-4">
              <div className="flex items-center justify-between gap-2">
                <div className="flex items-center gap-2">
                  <Trophy aria-hidden="true" className="w-5 h-5 text-sf-primary" />
                  <h2 className="text-base font-bold text-sf-on-surface">Bảng xếp hạng tuần này</h2>
                </div>
                <Link
                  to="/student/leaderboard"
                  className="text-xs font-bold text-sf-primary hover:underline inline-flex items-center gap-0.5"
                >
                  Xem đầy đủ 5 BXH <ChevronRight aria-hidden="true" className="w-3.5 h-3.5" />
                </Link>
              </div>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                {/* Top Places */}
                <div className="rounded-2xl bg-sf-soft/60 border border-sf-card-border p-4 space-y-2.5">
                  <p className="text-xs font-bold text-sf-primary uppercase tracking-wider">
                    Top Quán Ăn Nổi Bật
                  </p>
                  {leaderboard.places.slice(0, 3).map((pl) => (
                    <Link
                      key={pl.restaurantId}
                      to={`/student/place/${pl.restaurantId}`}
                      className="flex items-center justify-between gap-3 py-1.5 hover:opacity-85 transition"
                    >
                      <div className="flex items-center gap-2.5 min-w-0">
                        <span className="w-6 h-6 rounded-full bg-sf-primary text-sf-on-primary text-xs font-extrabold flex items-center justify-center shrink-0 tabular-nums">
                          {pl.rank}
                        </span>
                        <span className="text-xs font-bold text-sf-on-surface truncate">
                          {pl.restaurantName}
                        </span>
                      </div>
                      <span className="inline-flex items-center gap-1 text-xs font-bold text-amber-700 dark:text-amber-400 shrink-0 tabular-nums">
                        <Star aria-hidden="true" className="w-3 h-3 fill-amber-400 text-amber-500" />
                        {Number(pl.averageRating || 0).toFixed(1)}
                      </span>
                    </Link>
                  ))}
                </div>

                {/* Top Reviewers */}
                <div className="rounded-2xl bg-sf-soft/60 border border-sf-card-border p-4 space-y-2.5">
                  <p className="text-xs font-bold text-sf-primary uppercase tracking-wider">
                    Top Thổ Địa Sinh Viên
                  </p>
                  {leaderboard.users.slice(0, 3).map((u) => (
                    <Link
                      key={u.userId}
                      to={`/student/user/${u.userId}`}
                      className="flex items-center justify-between gap-3 py-1.5 hover:opacity-85 transition"
                    >
                      <div className="flex items-center gap-2.5 min-w-0">
                        <span className="w-6 h-6 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-extrabold flex items-center justify-center shrink-0 tabular-nums">
                          {u.rank}
                        </span>
                        <span className="text-xs font-bold text-sf-on-surface truncate">
                          {u.userName}
                        </span>
                      </div>
                      <span className="text-xs font-bold text-sf-primary shrink-0 tabular-nums">
                        {Math.round(u.score)} điểm
                      </span>
                    </Link>
                  ))}
                </div>
              </div>
            </section>
          )}

          {/* 8. Highlighted / Trending Places */}
          {trendingPlaces.length > 0 && (
            <section className="space-y-3">
              <div className="flex items-center justify-between gap-2">
                <h2 className="text-base font-bold text-sf-on-surface">Quán ngon nổi bật gần bạn</h2>
                <Link
                  to="/student/explore?sortBy=popular"
                  className="text-xs font-bold text-sf-primary hover:underline inline-flex items-center gap-0.5"
                >
                  Xem thêm <ChevronRight aria-hidden="true" className="w-3.5 h-3.5" />
                </Link>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
                {trendingPlaces.slice(0, 8).map((place) => (
                  <StudentPlaceCard
                    key={place.placeId}
                    place={place}
                    compact
                    isFavorited={favoritedIds[place.placeId]}
                    onFavoriteToggle={handleFavoriteToggle}
                  />
                ))}
              </div>
            </section>
          )}

          {/* 9. Main Place Feed with Quick Category Filter */}
          <section className="space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <h2 className="text-base font-bold text-sf-on-surface">
                Khám phá quán ăn {selectedUniversity ? `quanh ${selectedUniversity.shortName}` : ''}
              </h2>
              <Link
                to="/student/explore"
                className="text-xs font-bold text-sf-primary hover:underline inline-flex items-center gap-1"
              >
                <Compass aria-hidden="true" className="w-3.5 h-3.5" /> Lọc nâng cao
              </Link>
            </div>

            {categories.length > 0 && (
              <div className="flex items-center gap-2 overflow-x-auto pb-1">
                <button
                  type="button"
                  aria-pressed={selectedCategory === ''}
                  onClick={() => {
                    setSelectedCategory('');
                    loadHome();
                  }}
                  className={`shrink-0 px-3.5 py-1.5 rounded-full text-xs font-bold transition ${
                    selectedCategory === ''
                      ? 'bg-sf-primary text-sf-on-primary'
                      : 'bg-sf-surface border border-sf-card-border text-sf-on-surface-variant hover:text-sf-on-surface'
                  }`}
                >
                  Tất cả
                </button>
                {categories.slice(0, 10).map((c) => (
                  <button
                    key={c.categoryId}
                    type="button"
                    aria-pressed={selectedCategory === c.name}
                    onClick={() => setSelectedCategory(c.name)}
                    className={`shrink-0 px-3.5 py-1.5 rounded-full text-xs font-bold transition ${
                      selectedCategory === c.name
                        ? 'bg-sf-primary text-sf-on-primary'
                        : 'bg-sf-surface border border-sf-card-border text-sf-on-surface-variant hover:text-sf-on-surface'
                    }`}
                  >
                    {c.name}
                  </button>
                ))}
              </div>
            )}

            {feedLoading ? (
              <LoadingSpinner label="Đang lọc danh sách quán..." />
            ) : feedPlaces.length === 0 ? (
              <EmptyState
                title="Chưa có quán ăn nào ở danh mục này"
                subtitle="Bạn có thể chuyển sang tất cả khu vực hoặc đề xuất thêm quán ngon cho cộng đồng."
                action={
                  <Link
                    to="/student/suggest-place"
                    className="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold"
                  >
                    <PlusCircle aria-hidden="true" className="w-4 h-4" /> Đề xuất quán mới
                  </Link>
                }
              />
            ) : (
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                {feedPlaces.map((place) => (
                  <StudentPlaceCard
                    key={place.placeId}
                    place={place}
                    isFavorited={favoritedIds[place.placeId]}
                    onFavoriteToggle={handleFavoriteToggle}
                  />
                ))}
              </div>
            )}
          </section>
        </>
      )}

      {/* Random Place Picker Result Modal */}
      <AccessibleModal
        open={Boolean(randomPlace)}
        onClose={() => setRandomPlace(null)}
        title="Hôm nay thử quán này nhé!"
        maxWidthClass="max-w-md"
      >
        {randomPlace && (
          <div className="space-y-4">
            <div className="rounded-2xl overflow-hidden border border-sf-card-border">
              {getPlaceImage(randomPlace) ? (
                <img
                  src={getPlaceImage(randomPlace)}
                  alt={randomPlace.name}
                  className="w-full h-44 object-cover"
                />
              ) : (
                <div className="w-full h-36 bg-sf-soft flex items-center justify-center text-sf-primary">
                  <Utensils aria-hidden="true" className="w-8 h-8" />
                </div>
              )}
              <div className="p-4 space-y-1.5">
                <h3 className="text-base font-bold text-sf-on-surface">{randomPlace.name}</h3>
                <p className="text-xs text-sf-on-surface-variant">
                  {randomPlace.address || 'Đang cập nhật địa chỉ'}
                </p>
                <div className="flex items-center gap-3 text-xs pt-1">
                  <span className="inline-flex items-center gap-1 font-bold text-amber-700 dark:text-amber-400 tabular-nums">
                    <Star aria-hidden="true" className="w-3.5 h-3.5 fill-amber-400 text-amber-500" />
                    {Number(randomPlace.rating || 0).toFixed(1)}
                  </span>
                  {randomPlace.avgPricePerPerson && (
                    <span className="font-bold text-sf-primary tabular-nums">
                      ~{formatVnd(randomPlace.avgPricePerPerson)}/người
                    </span>
                  )}
                </div>
              </div>
            </div>
            <div className="flex items-center justify-between gap-2">
              <button
                type="button"
                disabled={randomLoading}
                onClick={handlePickRandom}
                className="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-full bg-sf-surface-variant text-sf-on-surface text-xs font-bold hover:opacity-90 disabled:opacity-50 transition"
              >
                {randomLoading ? (
                  <Loader2 aria-hidden="true" className="w-3.5 h-3.5 animate-spin" />
                ) : (
                  <Dice5 aria-hidden="true" className="w-3.5 h-3.5" />
                )}
                Quay quán khác
              </button>
              <Link
                to={`/student/place/${randomPlace.placeId}`}
                onClick={() => setRandomPlace(null)}
                className="inline-flex items-center gap-1.5 px-5 py-2.5 rounded-full sf-gradient-btn text-white text-xs font-bold transition"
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
