import React, { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import {
  AlertCircle,
  ArrowLeft,
  ArrowUpRight,
  Award,
  Banknote,
  Check,
  Clock,
  Info,
  MapPin,
  Scale,
  Search,
  ShieldCheck,
  Sparkles,
  Star,
  TrendingDown,
  Utensils,
  X,
} from 'lucide-react';
import { useStudent } from '../../context/StudentContext';
import type { DishComparisonItem, DishComparisonSummary } from '../../types/student';
import { AdminCard, EmptyState } from '../../components/UiPrimitives';
import { formatVnd } from '../../components/student/PlaceCard';
import {
  COMPARE_RADIUS_OPTIONS,
  COMPARE_SORT_OPTIONS,
  formatDistanceShort,
  formatPriceUpdatedRelative,
  getPortionToneClass,
  getPriceFreshnessMeta,
  getValueBarColor,
  loadDishComparisonHybrid,
  POPULAR_COMPARE_CHIPS,
  type DishCompareSort,
} from '../../utils/dishComparisonEngine';

export const StudentComparePage: React.FC = () => {
  const [searchParams, setSearchParams] = useSearchParams();
  const navigate = useNavigate();
  const { selectedUniversity, location: studentLoc } = useStudent();

  const initialQuery = searchParams.get('q')?.trim() || 'Bánh mì';
  const [inputQuery, setInputQuery] = useState(initialQuery);
  const [activeQuery, setActiveQuery] = useState(initialQuery);
  const [radiusKm, setRadiusKm] = useState<number | undefined>(undefined);
  const [sortBy, setSortBy] = useState<DishCompareSort>('value');

  const [summary, setSummary] = useState<DishComparisonSummary | null>(null);
  const [loading, setLoading] = useState(true);
  const [pinnedPlaceIds, setPinnedPlaceIds] = useState<string[]>([]);

  const areaLabel = selectedUniversity
    ? selectedUniversity.shortName || selectedUniversity.name
    : studentLoc.label;

  useEffect(() => {
    const qParam = searchParams.get('q')?.trim();
    if (qParam && qParam !== activeQuery) {
      setInputQuery(qParam);
      setActiveQuery(qParam);
    }
  }, [searchParams, activeQuery]);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setPinnedPlaceIds([]);

    loadDishComparisonHybrid({
      query: activeQuery,
      latitude: studentLoc.latitude,
      longitude: studentLoc.longitude,
      radiusKm,
      universityId: selectedUniversity?.id,
      sortBy,
    })
      .then((res) => {
        if (!cancelled) setSummary(res);
      })
      .catch(() => {
        if (!cancelled) setSummary(null);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });

    return () => {
      cancelled = true;
    };
  }, [activeQuery, radiusKm, sortBy, studentLoc.latitude, studentLoc.longitude, selectedUniversity?.id]);

  const applyDishQuery = (nextQ: string) => {
    const trimmed = nextQ.trim();
    if (!trimmed) return;
    setInputQuery(trimmed);
    setActiveQuery(trimmed);
    setSearchParams({ q: trimmed });
  };

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    applyDishQuery(inputQuery);
  };

  const togglePinPlace = (placeId: string) => {
    setPinnedPlaceIds((prev) => {
      if (prev.includes(placeId)) return prev.filter((id) => id !== placeId);
      if (prev.length >= 3) return [...prev.slice(1), placeId];
      return [...prev, placeId];
    });
  };

  const items = summary?.items || [];

  const pinnedItems = useMemo(
    () =>
      pinnedPlaceIds
        .map((id) => items.find((it) => it.placeId === id))
        .filter((it): it is DishComparisonItem => Boolean(it)),
    [pinnedPlaceIds, items]
  );

  const handleQuickCompareTop3 = () => {
    setPinnedPlaceIds(items.slice(0, 3).map((it) => it.placeId));
  };

  return (
    <div className="space-y-6 pb-8">
      {/* Top Back Bar */}
      <div className="flex flex-wrap items-center justify-between gap-2">
        <button
          type="button"
          onClick={() => navigate(-1)}
          className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-surface border border-sf-card-border text-xs font-bold text-sf-on-surface hover:border-sf-primary/50 transition"
        >
          <ArrowLeft aria-hidden="true" className="w-4 h-4 text-sf-primary" />
          Quay lại
        </button>

        <span className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-sf-soft border border-sf-card-border text-[11px] font-bold text-sf-on-surface-variant">
          <MapPin aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
          Khu vực: <span className="text-sf-on-surface">{areaLabel}</span>
        </span>
      </div>

      {/* Hero Search & Dish Switcher */}
      <AdminCard className="p-5 sm:p-6 space-y-4">
        <div className="flex flex-col lg:flex-row lg:items-end justify-between gap-4">
          <div className="space-y-1.5">
            <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[11px] font-extrabold uppercase tracking-wider">
              <Scale aria-hidden="true" className="w-3.5 h-3.5" />
              So sánh giá &amp; khẩu phần sinh viên
            </span>
            <h1 className="text-xl sm:text-2xl font-extrabold text-sf-on-surface tracking-tight">
              So sánh &ldquo;{activeQuery}&rdquo; quanh khu vực
            </h1>
            <p className="text-xs sm:text-sm text-sf-on-surface-variant max-w-2xl">
              Đặt cùng một món ăn lên bàn cân theo giá ghi nhận, thời điểm cập nhật, khẩu phần cộng đồng và điểm đáng tiền thực tế.
            </p>
          </div>

          {items.length >= 2 && (
            <button
              type="button"
              onClick={
                pinnedItems.length >= 2 ? () => setPinnedPlaceIds([]) : handleQuickCompareTop3
              }
              className="inline-flex items-center justify-center gap-1.5 px-4 py-2.5 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary hover:border-sf-primary/60 transition shrink-0"
            >
              <Scale aria-hidden="true" className="w-3.5 h-3.5" />
              {pinnedItems.length >= 2
                ? 'Đóng bảng so sánh đối chiếu'
                : `So sánh nhanh Top ${Math.min(3, items.length)} quán`}
            </button>
          )}
        </div>

        {/* Search Input */}
        <form onSubmit={handleSearchSubmit} className="flex flex-col sm:flex-row gap-2.5">
          <div className="relative flex-1">
            <Search
              aria-hidden="true"
              className="w-4 h-4 text-sf-on-surface-variant absolute left-4 top-1/2 -translate-y-1/2 pointer-events-none"
            />
            <input
              type="search"
              aria-label="Nhập tên món ăn cần so sánh"
              value={inputQuery}
              onChange={(e) => setInputQuery(e.target.value)}
              placeholder="Nhập tên món muốn so sánh (VD: Cơm gà, Bánh mì, Xôi, Bún bò, Trà sữa)..."
              className="w-full pl-11 pr-4 py-3 rounded-2xl border border-sf-outline-variant bg-sf-surface text-base sm:text-sm text-sf-on-surface focus:outline-none focus:border-sf-primary transition"
            />
          </div>
          <button
            type="submit"
            className="px-6 py-3 rounded-2xl sf-gradient-btn text-white text-xs sm:text-sm font-extrabold shrink-0 shadow-sm"
          >
            So sánh ngay
          </button>
        </form>

        {/* Popular Student Dish Chips */}
        <div className="space-y-2">
          <span className="block text-[11px] font-bold uppercase tracking-wider text-sf-on-surface-variant">
            Món sinh viên hay so sánh
          </span>
          <div className="flex flex-wrap gap-1.5">
            {POPULAR_COMPARE_CHIPS.map((dish) => {
              const isSelected = activeQuery.toLowerCase() === dish.keyword.toLowerCase();
              return (
                <button
                  key={dish.keyword}
                  type="button"
                  aria-pressed={isSelected}
                  onClick={() => applyDishQuery(dish.keyword)}
                  className={`px-3 py-1.5 rounded-full text-xs font-bold transition ${
                    isSelected
                      ? 'bg-sf-primary text-sf-on-primary shadow-xs'
                      : 'bg-sf-soft border border-sf-card-border text-sf-on-surface-variant hover:text-sf-on-surface hover:border-sf-primary/50'
                  }`}
                >
                  {dish.label}
                </button>
              );
            })}
          </div>
        </div>

        {/* Radius + Sort Controls */}
        <div className="flex flex-wrap items-center justify-between gap-3 pt-3 border-t border-sf-outline-variant/50">
          <div className="flex flex-wrap items-center gap-1.5">
            <span className="text-[11px] font-bold text-sf-on-surface-variant mr-1">Bán kính:</span>
            {COMPARE_RADIUS_OPTIONS.map((opt) => {
              const active = radiusKm === opt.value;
              return (
                <button
                  key={String(opt.value)}
                  type="button"
                  aria-pressed={active}
                  onClick={() => setRadiusKm(opt.value)}
                  className={`px-3 py-1.5 rounded-full text-xs font-bold tabular-nums transition ${
                    active
                      ? 'bg-sf-primary text-sf-on-primary'
                      : 'bg-sf-surface border border-sf-card-border text-sf-on-surface-variant hover:border-sf-primary/50'
                  }`}
                >
                  {opt.label}
                </button>
              );
            })}
          </div>

          <div className="flex items-center gap-2 ml-auto">
            <label
              htmlFor="sf-compare-sort"
              className="text-[11px] font-bold text-sf-on-surface-variant whitespace-nowrap"
            >
              Sắp xếp:
            </label>
            <select
              id="sf-compare-sort"
              value={sortBy}
              onChange={(e) => setSortBy(e.target.value as DishCompareSort)}
              className="px-3.5 py-2 leading-tight rounded-full border border-sf-outline-variant bg-sf-surface text-sf-on-surface text-xs font-bold"
            >
              {COMPARE_SORT_OPTIONS.map((opt) => (
                <option key={opt.value} value={opt.value}>
                  {opt.label}
                </option>
              ))}
            </select>
          </div>
        </div>
      </AdminCard>

      {/* Loading Shimmer */}
      {loading ? (
        <div className="space-y-4">
          <div className="grid grid-cols-2 md:grid-cols-3 xl:grid-cols-5 gap-3">
            {Array.from({ length: 5 }).map((_, i) => (
              <div
                key={i}
                className="h-28 rounded-2xl bg-sf-surface border border-sf-card-border animate-pulse"
              />
            ))}
          </div>
          <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
            {Array.from({ length: 3 }).map((_, i) => (
              <div
                key={i}
                className="h-72 rounded-3xl bg-sf-surface border border-sf-card-border animate-pulse"
              />
            ))}
          </div>
        </div>
      ) : !summary || summary.sampleCount === 0 ? (
        <AdminCard className="p-8 space-y-4">
          <EmptyState
            title={`Chưa có quán nào ghi nhận món "${activeQuery}"`}
            subtitle={
              summary?.dataConfidenceNote ||
              'Hãy thử tìm món phổ biến khác (Bánh mì, Xôi, Bánh tráng, Nem chua rán...) hoặc mở rộng phạm vi sang Toàn khu vực.'
            }
          />
          <div className="flex flex-wrap justify-center gap-2">
            {['Bánh mì', 'Xôi', 'Bánh tráng', 'Nem chua rán'].map((fallback) => (
              <button
                key={fallback}
                type="button"
                onClick={() => {
                  setRadiusKm(undefined);
                  applyDishQuery(fallback);
                }}
                className="px-4 py-2 rounded-full bg-sf-primary-container text-sf-on-primary-container text-xs font-bold hover:opacity-90 transition"
              >
                Thử so sánh &ldquo;{fallback}&rdquo;
              </button>
            ))}
          </div>
        </AdminCard>
      ) : (
        <>
          {/* 5 Deep Market Intelligence Metrics */}
          <section
            aria-label="Chỉ số so sánh giá và khẩu phần"
            className="grid grid-cols-2 md:grid-cols-3 xl:grid-cols-5 gap-3"
          >
            {/* Metric 1: Average Price */}
            <div className="p-4 rounded-2xl bg-sf-surface border border-sf-card-border space-y-1.5">
              <div className="flex items-center gap-1.5 text-[11px] font-bold text-sf-on-surface-variant">
                <Banknote aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                <span>Giá trung bình món</span>
              </div>
              <p className="text-xl sm:text-2xl font-extrabold text-sf-on-surface tabular-nums">
                {summary.averagePrice ? formatVnd(summary.averagePrice) : '—'}
              </p>
              <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                Từ {summary.sampleCount} quán đã ghi nhận
              </p>
            </div>

            {/* Metric 2: Lowest Recorded Price (Honest Claim Guard!) */}
            <div className="p-4 rounded-2xl bg-sf-surface border border-sf-card-border space-y-1.5">
              <div className="flex items-center gap-1.5 text-[11px] font-bold text-sf-on-surface-variant">
                <TrendingDown aria-hidden="true" className="w-3.5 h-3.5 text-emerald-500" />
                <span>Giá thấp nhất ghi nhận</span>
              </div>
              <p className="text-xl sm:text-2xl font-extrabold text-emerald-600 dark:text-emerald-400 tabular-nums">
                {summary.lowestRecordedPrice ? formatVnd(summary.lowestRecordedPrice) : '—'}
              </p>
              <p className="text-[11px] text-sf-on-surface-variant line-clamp-1">
                {summary.hasSufficientDataForLowestClaim
                  ? summary.lowestRecordedPlaceName || 'Trong nhóm đã ghi nhận'
                  : `Chưa đủ mẫu (${summary.sampleCount}/3 quán)`}
              </p>
            </div>

            {/* Metric 3: Latest Price Update */}
            <div className="p-4 rounded-2xl bg-sf-surface border border-sf-card-border space-y-1.5">
              <div className="flex items-center gap-1.5 text-[11px] font-bold text-sf-on-surface-variant">
                <Clock aria-hidden="true" className="w-3.5 h-3.5 text-sky-500" />
                <span>Giá cập nhật gần nhất</span>
              </div>
              <p className="text-sm sm:text-base font-extrabold text-sf-on-surface leading-snug pt-0.5">
                {formatPriceUpdatedRelative(summary.latestPriceUpdatedAt)}
              </p>
              <p className="text-[11px] text-sf-on-surface-variant">
                Mọi mức giá đều gắn mốc thời gian
              </p>
            </div>

            {/* Metric 4: Community Portion Evaluation */}
            <div className="p-4 rounded-2xl bg-sf-surface border border-sf-card-border space-y-1.5">
              <div className="flex items-center gap-1.5 text-[11px] font-bold text-sf-on-surface-variant">
                <Utensils aria-hidden="true" className="w-3.5 h-3.5 text-amber-500" />
                <span>Khẩu phần cộng đồng</span>
              </div>
              <p className="text-sm sm:text-base font-extrabold text-sf-on-surface leading-snug pt-0.5">
                {summary.placesWithPortionReviews > 0 && summary.dominantPortionLabel
                  ? summary.dominantPortionLabel
                  : 'Chưa có đánh giá'}
              </p>
              <p className="text-[11px] text-sf-on-surface-variant tabular-nums">
                {summary.placesWithPortionReviews}/{summary.sampleCount} quán có review khẩu phần
              </p>
            </div>

            {/* Metric 5: Value for Money */}
            <div className="col-span-2 md:col-span-1 p-4 rounded-2xl bg-sf-surface border border-sf-card-border space-y-1.5">
              <div className="flex items-center gap-1.5 text-[11px] font-bold text-sf-on-surface-variant">
                <Award aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                <span>Đáng tiền nhất</span>
              </div>
              <p className="text-xl sm:text-2xl font-extrabold text-sf-primary tabular-nums">
                {summary.bestValueScore ?? 0}
                <span className="text-xs font-bold text-sf-on-surface-variant">/100</span>
              </p>
              <p className="text-[11px] text-sf-on-surface-variant line-clamp-1">
                {summary.bestValuePlaceName || 'Theo giá + khẩu phần + vị'}
              </p>
            </div>
          </section>

          {/* Transparent Honesty & Freshness Disclaimer Banner */}
          <div
            role="status"
            className={`flex items-start gap-2.5 p-3.5 rounded-2xl border text-xs leading-relaxed ${
              summary.hasSufficientDataForLowestClaim
                ? 'bg-emerald-500/8 border-emerald-500/25 text-sf-on-surface'
                : 'bg-amber-500/10 border-amber-500/30 text-sf-on-surface'
            }`}
          >
            {summary.hasSufficientDataForLowestClaim ? (
              <ShieldCheck
                aria-hidden="true"
                className="w-4 h-4 text-emerald-500 shrink-0 mt-0.5"
              />
            ) : (
              <AlertCircle
                aria-hidden="true"
                className="w-4 h-4 text-amber-500 shrink-0 mt-0.5"
              />
            )}
            <div className="space-y-0.5">
              <p className="font-bold">
                {summary.hasSufficientDataForLowestClaim
                  ? 'Minh bạch dữ liệu giá & khẩu phần'
                  : 'Chưa đủ dữ liệu để kết luận quán rẻ nhất khu vực'}
              </p>
              <p className="text-sf-on-surface-variant">{summary.dataConfidenceNote}</p>
            </div>
          </div>

          {/* Side-by-Side Head-to-Head Comparison Matrix (2-3 Selected Restaurants) */}
          {pinnedItems.length >= 2 && (
            <AdminCard className="p-5 space-y-4 border-sf-primary/40">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div className="flex items-center gap-2">
                  <Scale aria-hidden="true" className="w-4 h-4 text-sf-primary" />
                  <h2 className="text-sm sm:text-base font-extrabold text-sf-on-surface">
                    Bảng đối chiếu trực tiếp ({pinnedItems.length} quán)
                  </h2>
                </div>
                <button
                  type="button"
                  onClick={() => setPinnedPlaceIds([])}
                  className="inline-flex items-center gap-1 px-3 py-1 rounded-full bg-sf-soft text-xs font-bold text-sf-on-surface-variant hover:text-sf-on-surface transition"
                >
                  <X aria-hidden="true" className="w-3.5 h-3.5" />
                  Bỏ chọn tất cả
                </button>
              </div>

              <div className="overflow-x-auto">
                <table className="w-full min-w-[560px] text-xs border-collapse">
                  <thead>
                    <tr className="border-b border-sf-outline-variant/60">
                      <th className="py-2.5 pr-3 text-left font-bold text-sf-on-surface-variant w-36">
                        Tiêu chí so sánh
                      </th>
                      {pinnedItems.map((it) => (
                        <th key={it.placeId} className="py-2.5 px-3 text-left align-top">
                          <div className="flex items-start justify-between gap-2">
                            <div className="min-w-0">
                              <Link
                                to={`/student/place/${it.placeId}`}
                                className="text-sm font-extrabold text-sf-on-surface hover:text-sf-primary line-clamp-1"
                              >
                                {it.placeName}
                              </Link>
                              <p className="text-[11px] font-medium text-sf-on-surface-variant line-clamp-1">
                                {it.matchedDishName}
                              </p>
                            </div>
                            <button
                              type="button"
                              aria-label={`Bỏ ${it.placeName} khỏi bảng so sánh`}
                              onClick={() => togglePinPlace(it.placeId)}
                              className="p-1 rounded-full hover:bg-sf-soft text-sf-on-surface-variant"
                            >
                              <X aria-hidden="true" className="w-3.5 h-3.5" />
                            </button>
                          </div>
                        </th>
                      ))}
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-sf-outline-variant/40 tabular-nums">
                    <tr>
                      <td className="py-2.5 pr-3 font-bold text-sf-on-surface-variant">
                        Giá ghi nhận
                      </td>
                      {pinnedItems.map((it) => (
                        <td key={it.placeId} className="py-2.5 px-3">
                          <span className="text-sm font-extrabold text-sf-primary">
                            {formatVnd(it.recordedPrice)}
                          </span>
                          <span className="ml-1.5 text-[11px] font-semibold text-sf-on-surface-variant">
                            {it.priceDiffPercent === 0
                              ? '(bằng TB)'
                              : it.priceDiffPercent < 0
                              ? `(${it.priceDiffPercent}% so với TB)`
                              : `(+${it.priceDiffPercent}% so với TB)`}
                          </span>
                        </td>
                      ))}
                    </tr>
                    <tr>
                      <td className="py-2.5 pr-3 font-bold text-sf-on-surface-variant">
                        Thời điểm cập nhật
                      </td>
                      {pinnedItems.map((it) => (
                        <td key={it.placeId} className="py-2.5 px-3 text-sf-on-surface">
                          <p className="font-semibold">{formatPriceUpdatedRelative(it.priceUpdatedAt)}</p>
                          <p className="text-[11px] text-sf-on-surface-variant">{it.priceSourceLabel}</p>
                        </td>
                      ))}
                    </tr>
                    <tr>
                      <td className="py-2.5 pr-3 font-bold text-sf-on-surface-variant">
                        Khẩu phần cộng đồng
                      </td>
                      {pinnedItems.map((it) => (
                        <td key={it.placeId} className="py-2.5 px-3">
                          <span
                            className={`inline-flex items-center px-2 py-0.5 rounded-full border text-[11px] font-bold ${getPortionToneClass(
                              it.portionTier
                            )}`}
                          >
                            {it.portionLabel}
                          </span>
                          {it.avgPortionRating ? (
                            <p className="text-[11px] text-sf-on-surface-variant mt-0.5">
                              {it.avgPortionRating.toFixed(1)}/5 ({it.portionReviewCount} đánh giá)
                            </p>
                          ) : null}
                        </td>
                      ))}
                    </tr>
                    <tr>
                      <td className="py-2.5 pr-3 font-bold text-sf-on-surface-variant">
                        Khoảng cách
                      </td>
                      {pinnedItems.map((it) => (
                        <td key={it.placeId} className="py-2.5 px-3 font-bold text-sf-on-surface">
                          {formatDistanceShort(it.distanceKm) || 'Chưa rõ vị trí'}
                        </td>
                      ))}
                    </tr>
                    <tr>
                      <td className="py-2.5 pr-3 font-bold text-sf-on-surface-variant">
                        Đánh giá &amp; Hương vị
                      </td>
                      {pinnedItems.map((it) => (
                        <td key={it.placeId} className="py-2.5 px-3 font-bold text-sf-on-surface">
                          {it.placeRating ? `${Number(it.placeRating).toFixed(1)}★` : 'Mới'}
                          {it.avgTasteRating ? ` · Vị ${it.avgTasteRating.toFixed(1)}/5` : ''}
                        </td>
                      ))}
                    </tr>
                    <tr>
                      <td className="py-2.5 pr-3 font-bold text-sf-on-surface-variant">
                        Giá trị / Số tiền bỏ ra
                      </td>
                      {pinnedItems.map((it) => (
                        <td key={it.placeId} className="py-2.5 px-3 space-y-1">
                          <div className="flex items-center justify-between gap-2">
                            <span className="font-extrabold text-sf-on-surface">
                              {it.valueForMoneyScore}/100
                            </span>
                            <span className="text-[11px] font-bold text-sf-primary">
                              {it.valueLabel}
                            </span>
                          </div>
                          <div className="h-1.5 w-full rounded-full bg-sf-soft overflow-hidden">
                            <div
                              className={`h-full rounded-full ${getValueBarColor(it.valueForMoneyScore)}`}
                              style={{ width: `${it.valueForMoneyScore}%` }}
                            />
                          </div>
                        </td>
                      ))}
                    </tr>
                  </tbody>
                </table>
              </div>
            </AdminCard>
          )}

          {/* Selection hint bar when 1 restaurant is pinned */}
          {pinnedItems.length === 1 && (
            <div className="flex items-center justify-between gap-3 px-4 py-2.5 rounded-2xl bg-sf-primary-container/60 border border-sf-primary/30 text-xs">
              <div className="flex items-center gap-2 text-sf-on-surface font-semibold">
                <Info aria-hidden="true" className="w-4 h-4 text-sf-primary shrink-0" />
                <span>
                  Đã chọn <strong>{pinnedItems[0].placeName}</strong> — chọn thêm 1–2 quán nữa để mở bảng đối chiếu trực tiếp.
                </span>
              </div>
              <button
                type="button"
                onClick={() => setPinnedPlaceIds([])}
                className="text-sf-primary font-bold hover:underline shrink-0"
              >
                Bỏ chọn
              </button>
            </div>
          )}

          {/* Ranked Dish Comparison Cards Grid */}
          <section
            aria-label="Danh sách quán so sánh"
            className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4"
          >
            {items.map((item, idx) => {
              const distText = formatDistanceShort(item.distanceKm);
              const freshness = getPriceFreshnessMeta(item.priceFreshness);
              const isPinned = pinnedPlaceIds.includes(item.placeId);
              const isBestValue =
                summary.bestValuePlaceId === item.placeId && summary.sampleCount >= 2;
              const coverImg = item.dishImageUrl || item.placeCoverUrl;

              return (
                <article
                  key={`${item.placeId}-${item.dishId || idx}`}
                  className={`rounded-3xl bg-sf-surface border overflow-hidden flex flex-col transition hover:shadow-md ${
                    isPinned
                      ? 'border-sf-primary ring-2 ring-sf-primary/25'
                      : 'border-sf-card-border hover:border-sf-primary/40'
                  }`}
                >
                  {/* Visual Cover + Key Badges */}
                  <div className="relative aspect-[16/10] bg-sf-soft overflow-hidden">
                    {coverImg ? (
                      <img
                        src={coverImg}
                        alt={item.matchedDishName}
                        loading="lazy"
                        className="w-full h-full object-cover"
                      />
                    ) : (
                      <div className="w-full h-full flex flex-col items-center justify-center gap-1.5 text-sf-on-surface-variant/50">
                        <Utensils aria-hidden="true" className="w-8 h-8" />
                        <span className="text-[11px] font-semibold">Chưa có ảnh món</span>
                      </div>
                    )}

                    {/* Top badges */}
                    <div className="absolute top-3 left-3 right-3 flex items-start justify-between gap-2">
                      <div className="flex flex-wrap gap-1.5">
                        {isBestValue && (
                          <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-emerald-600 text-white text-[10px] font-extrabold shadow-sm">
                            <Sparkles aria-hidden="true" className="w-3 h-3" />
                            Đáng tiền nhất
                          </span>
                        )}
                        {item.isLowestRecorded && summary.hasSufficientDataForLowestClaim && (
                          <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-amber-500 text-slate-950 text-[10px] font-extrabold shadow-sm">
                            <TrendingDown aria-hidden="true" className="w-3 h-3" />
                            Thấp nhất trong {summary.sampleCount} quán
                          </span>
                        )}
                      </div>

                      {distText && (
                        <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-black/70 backdrop-blur-sm text-white text-[11px] font-bold tabular-nums shrink-0">
                          <MapPin aria-hidden="true" className="w-3 h-3 text-sf-primary" />
                          {distText}
                        </span>
                      )}
                    </div>

                    {/* Bottom open/rating strip */}
                    <div className="absolute bottom-3 left-3 right-3 flex items-center justify-between gap-2">
                      <span
                        className={`px-2.5 py-0.5 rounded-full text-[10px] font-bold backdrop-blur-sm ${
                          item.isOpenNow
                            ? 'bg-emerald-600/90 text-white'
                            : 'bg-black/70 text-white/90'
                        }`}
                      >
                        {item.isOpenNow ? 'Đang mở cửa' : 'Tạm đóng / Giờ khác'}
                      </span>

                      <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full bg-black/75 text-white text-[11px] font-bold tabular-nums">
                        <Star aria-hidden="true" className="w-3 h-3 fill-amber-400 text-amber-400" />
                        {item.placeRating ? Number(item.placeRating).toFixed(1) : 'Mới'}
                        {item.totalReviews > 0 ? ` (${item.totalReviews})` : ''}
                      </span>
                    </div>
                  </div>

                  {/* Card Body */}
                  <div className="p-4 flex-1 flex flex-col gap-3">
                    {/* Restaurant & Dish Name */}
                    <div className="space-y-0.5">
                      <Link
                        to={`/student/place/${item.placeId}`}
                        className="text-base font-extrabold text-sf-on-surface hover:text-sf-primary transition line-clamp-1"
                      >
                        {item.placeName}
                      </Link>
                      <p className="text-xs font-semibold text-sf-on-surface-variant line-clamp-1">
                        Món: <span className="text-sf-on-surface">{item.matchedDishName}</span>
                      </p>
                      {item.placeAddress && (
                        <p className="text-[11px] text-sf-on-surface-variant line-clamp-1">
                          {item.placeAddress}
                        </p>
                      )}
                    </div>

                    {/* Price + Timestamp + Source Block */}
                    <div className="p-3 rounded-2xl bg-sf-soft/75 border border-sf-card-border space-y-2">
                      <div className="flex items-baseline justify-between gap-2 tabular-nums">
                        <span className="text-xl font-extrabold text-sf-primary">
                          {formatVnd(item.recordedPrice)}
                        </span>
                        <span
                          className={`px-2 py-0.5 rounded-full text-[11px] font-bold ${
                            item.priceDiffPercent <= -5
                              ? 'bg-emerald-500/15 text-emerald-700 dark:text-emerald-400'
                              : item.priceDiffPercent >= 8
                              ? 'bg-amber-500/15 text-amber-700 dark:text-amber-400'
                              : 'bg-sf-surface text-sf-on-surface-variant'
                          }`}
                        >
                          {item.priceDiffPercent === 0
                            ? 'Bằng TB khu vực'
                            : item.priceDiffPercent < 0
                            ? `${item.priceDiffPercent}% so với TB`
                            : `+${item.priceDiffPercent}% so với TB`}
                        </span>
                      </div>

                      <div className="flex flex-wrap items-center justify-between gap-1.5 text-[11px]">
                        <span className="inline-flex items-center gap-1 text-sf-on-surface-variant">
                          <Clock aria-hidden="true" className="w-3 h-3 shrink-0" />
                          {formatPriceUpdatedRelative(item.priceUpdatedAt)} · {item.priceSourceLabel}
                        </span>
                        <span
                          className={`px-2 py-0.5 rounded-full border text-[10px] font-bold ${freshness.toneClass}`}
                        >
                          {freshness.label}
                        </span>
                      </div>
                    </div>

                    {/* Community Portion + Value for Money */}
                    <div className="space-y-2.5">
                      <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
                        <span
                          className={`inline-flex items-center gap-1 px-2.5 py-1 rounded-full border text-[11px] font-bold ${getPortionToneClass(
                            item.portionTier
                          )}`}
                        >
                          <Utensils aria-hidden="true" className="w-3 h-3" />
                          {item.portionLabel}
                        </span>
                        {item.avgPortionRating ? (
                          <span className="text-[11px] font-bold text-sf-on-surface-variant tabular-nums">
                            {item.avgPortionRating.toFixed(1)}/5 · {item.portionReviewCount} review
                          </span>
                        ) : (
                          <Link
                            to={`/student/place/${item.placeId}?tab=reviews`}
                            className="text-[11px] font-bold text-sf-primary hover:underline"
                          >
                            Đánh giá khẩu phần
                          </Link>
                        )}
                      </div>

                      <div className="space-y-1">
                        <div className="flex items-center justify-between gap-2 text-xs tabular-nums">
                          <span className="font-semibold text-sf-on-surface-variant">
                            Giá trị / Số tiền bỏ ra
                          </span>
                          <span className="font-extrabold text-sf-on-surface">
                            {item.valueForMoneyScore}/100 ·{' '}
                            <span className="text-sf-primary">{item.valueLabel}</span>
                          </span>
                        </div>
                        <div className="h-2 w-full rounded-full bg-sf-soft overflow-hidden">
                          <div
                            className={`h-full rounded-full transition-all ${getValueBarColor(
                              item.valueForMoneyScore
                            )}`}
                            style={{ width: `${item.valueForMoneyScore}%` }}
                          />
                        </div>
                        <p className="text-[11px] text-sf-on-surface-variant line-clamp-1">
                          {item.valueBreakdownNote}
                        </p>
                      </div>
                    </div>

                    {/* Footer Actions */}
                    <div className="mt-auto pt-3 border-t border-sf-outline-variant/45 flex items-center gap-2">
                      <button
                        type="button"
                        aria-pressed={isPinned}
                        onClick={() => togglePinPlace(item.placeId)}
                        className={`flex-1 inline-flex items-center justify-center gap-1.5 px-3 py-2 rounded-xl border text-xs font-bold transition ${
                          isPinned
                            ? 'bg-sf-primary border-sf-primary text-sf-on-primary'
                            : 'bg-sf-soft border-sf-card-border text-sf-on-surface hover:border-sf-primary/50'
                        }`}
                      >
                        {isPinned ? (
                          <Check aria-hidden="true" className="w-3.5 h-3.5" />
                        ) : (
                          <Scale aria-hidden="true" className="w-3.5 h-3.5" />
                        )}
                        {isPinned ? 'Đang so sánh' : 'So sánh'}
                      </button>

                      <Link
                        to={`/student/place/${item.placeId}`}
                        className="inline-flex items-center justify-center gap-1 px-3.5 py-2 rounded-xl sf-gradient-btn text-white text-xs font-bold shrink-0"
                      >
                        Xem quán
                        <ArrowUpRight aria-hidden="true" className="w-3.5 h-3.5" />
                      </Link>
                    </div>
                  </div>
                </article>
              );
            })}
          </section>
        </>
      )}
    </div>
  );
};
