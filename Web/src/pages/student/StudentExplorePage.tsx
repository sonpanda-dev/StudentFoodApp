import React, { useEffect, useId, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import {
  Clock,
  History,
  RotateCcw,
  Search,
  SlidersHorizontal,
  Star,
  Trash2,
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
  LoadingSpinner,
  Pagination,
  useToast,
} from '../../components/UiPrimitives';
import { StudentPlaceCard } from '../../components/student/PlaceCard';

const STUDENT_PRESETS = [
  { value: 'END_OF_MONTH', label: 'Cuối tháng < 25K' },
  { value: 'DAILY_LUNCH', label: 'Cơm trưa 25K–40K' },
  { value: 'STUDY_DEADLINE', label: 'Chạy deadline (Wi-Fi + ĐH)' },
  { value: 'QUICK_BITE', label: 'Ăn nhanh vào ca' },
  { value: 'GROUP_BILL', label: 'Đi nhóm chia bill' },
  { value: 'LATE_NIGHT', label: 'Cứu đói sau 22h' },
];

const SORT_OPTIONS = [
  { value: 'rating', label: 'Đánh giá cao nhất' },
  { value: 'popular', label: 'Phổ biến nhất' },
  { value: 'price_asc', label: 'Giá thấp → cao' },
  { value: 'price_desc', label: 'Giá cao → thấp' },
];

const AMENITY_OPTIONS = [
  'Wi-Fi',
  'Điều hòa',
  'Chỗ đậu xe',
  'Thanh toán QR',
  'Giao hàng',
  'Học bài',
  'Đi nhóm',
];

const RATING_OPTIONS = [0, 3.5, 4.0, 4.5, 4.8];

export const StudentExplorePage: React.FC = () => {
  const { isAuthenticated } = useAuth();
  const { universities, selectedUniversity } = useStudent();
  const { showSuccess, showError } = useToast();
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();

  const [q, setQ] = useState(searchParams.get('q') || '');
  const [type, setType] = useState(searchParams.get('type') || '');
  const [universityId, setUniversityId] = useState(
    searchParams.get('universityId') || selectedUniversity?.id || ''
  );
  const [studentPreset, setStudentPreset] = useState(searchParams.get('studentPreset') || '');
  const [minPrice, setMinPrice] = useState(searchParams.get('minPrice') || '');
  const [maxPrice, setMaxPrice] = useState(searchParams.get('maxPrice') || '');
  const [minRating, setMinRating] = useState(Number(searchParams.get('minRating') || 0));
  const [openNow, setOpenNow] = useState(searchParams.get('openNow') === 'true');
  const [amenity, setAmenity] = useState(searchParams.get('amenity') || '');
  const [sortBy, setSortBy] = useState(searchParams.get('sortBy') || 'rating');
  const [page, setPage] = useState(0);
  const [showFilters, setShowFilters] = useState(true);

  const [categories, setCategories] = useState<CategoryItem[]>([]);
  const [history, setHistory] = useState<SearchHistoryRecord[]>([]);
  const [places, setPlaces] = useState<RestaurantSummary[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [favoritedIds, setFavoritedIds] = useState<Record<string, boolean>>({});

  const searchInputId = useId();
  const sortId = useId();
  const uniId = useId();
  const catId = useId();
  const minPriceId = useId();
  const maxPriceId = useId();

  useEffect(() => {
    studentApi
      .getCategories()
      .then((c) => setCategories(c.filter((i) => i.active !== false)))
      .catch(() => {});
  }, []);

  const loadHistory = async () => {
    if (!isAuthenticated) return;
    try {
      const list = await studentApi.getSearchHistory(10);
      setHistory(list);
    } catch {
      // ignore
    }
  };

  useEffect(() => {
    loadHistory();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isAuthenticated]);

  const loadPlaces = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await studentApi.searchPlaces({
        q: q.trim() || undefined,
        type: type || undefined,
        universityId: universityId || undefined,
        studentPreset: studentPreset || undefined,
        minPrice: minPrice ? Number(minPrice) : undefined,
        maxPrice: maxPrice ? Number(maxPrice) : undefined,
        minRating: minRating > 0 ? minRating : undefined,
        openNow: openNow || undefined,
        amenity: amenity || undefined,
        sortBy,
        page,
        size: 12,
      });
      setPlaces(res?.content || []);
      setTotalPages(res?.totalPages || 0);
      setTotalElements(res?.totalElements || 0);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadPlaces();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [type, universityId, studentPreset, minRating, openNow, amenity, sortBy, page]);

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setPage(0);
    const trimmed = q.trim();
    const next = new URLSearchParams(searchParams);
    if (trimmed) next.set('q', trimmed);
    else next.delete('q');
    setSearchParams(next, { replace: true });
    if (trimmed && isAuthenticated) {
      studentApi.addSearchHistory(trimmed).then(loadHistory).catch(() => {});
    }
    loadPlaces();
  };

  const resetAllFilters = () => {
    setQ('');
    setType('');
    setUniversityId('');
    setStudentPreset('');
    setMinPrice('');
    setMaxPrice('');
    setMinRating(0);
    setOpenNow(false);
    setAmenity('');
    setSortBy('rating');
    setPage(0);
    setSearchParams({}, { replace: true });
  };

  const handleDeleteHistory = async (id: number) => {
    try {
      await studentApi.deleteSearchHistoryItem(id);
      setHistory((prev) => prev.filter((h) => h.historyId !== id));
    } catch {
      // ignore
    }
  };

  const handleClearHistory = async () => {
    try {
      await studentApi.clearSearchHistory();
      setHistory([]);
      showSuccess('Đã xóa toàn bộ lịch sử tìm kiếm.');
    } catch (err) {
      showError(extractErrorMessage(err));
    }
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

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-xl sm:text-2xl font-extrabold text-sf-on-surface">
            Tìm kiếm &amp; Lọc quán nâng cao
          </h1>
          <p className="text-xs text-sf-on-surface-variant mt-0.5 tabular-nums">
            Tìm thấy <strong className="text-sf-on-surface">{totalElements}</strong> quán ăn phù hợp
          </p>
        </div>
        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => setShowFilters((v) => !v)}
            aria-expanded={showFilters}
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-surface border border-sf-card-border text-xs font-bold text-sf-on-surface hover:border-sf-primary/50 transition"
          >
            <SlidersHorizontal aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
            {showFilters ? 'Ẩn bộ lọc' : 'Hiện bộ lọc'}
          </button>
          <button
            type="button"
            onClick={resetAllFilters}
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-surface-variant text-sf-on-surface-variant text-xs font-semibold hover:text-sf-on-surface transition"
          >
            <RotateCcw aria-hidden="true" className="w-3.5 h-3.5" /> Đặt lại
          </button>
        </div>
      </div>

      {/* Search bar + Search History */}
      <AdminCard className="p-4 sm:p-5 space-y-4">
        <form onSubmit={handleSearchSubmit} className="flex flex-wrap sm:flex-nowrap gap-2.5">
          <div className="relative flex-1 min-w-[200px]">
            <label htmlFor={searchInputId} className="sr-only">
              Từ khóa tìm kiếm quán ăn
            </label>
            <Search
              aria-hidden="true"
              className="w-4 h-4 text-sf-primary absolute left-4 top-1/2 -translate-y-1/2 pointer-events-none"
            />
            <input
              id={searchInputId}
              type="search"
              value={q}
              onChange={(e) => setQ(e.target.value)}
              placeholder="Tên quán, tên món, đường phố..."
              className="w-full pl-11 pr-4 py-2.5 text-base sm:text-sm rounded-full border border-sf-outline-variant bg-sf-bg text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
            />
          </div>
          <button
            type="submit"
            className="px-6 py-2.5 rounded-full sf-gradient-btn text-white text-xs font-bold transition shrink-0"
          >
            Áp dụng tìm kiếm
          </button>
        </form>

        {/* Search History */}
        {history.length > 0 && (
          <div className="space-y-2">
            <div className="flex items-center justify-between">
              <span className="inline-flex items-center gap-1.5 text-[11px] font-bold text-sf-on-surface-variant">
                <History aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" />
                Tìm kiếm gần đây
              </span>
              <button
                type="button"
                onClick={handleClearHistory}
                className="inline-flex items-center gap-1 text-[11px] font-semibold text-sf-on-surface-variant hover:text-sf-status-closed transition"
              >
                <Trash2 aria-hidden="true" className="w-3 h-3" /> Xóa hết
              </button>
            </div>
            <div className="flex flex-wrap gap-1.5">
              {history.map((h) => (
                <span
                  key={h.historyId}
                  className="inline-flex items-center gap-1 pl-3 pr-1.5 py-1 rounded-full bg-sf-soft border border-sf-card-border text-xs font-semibold text-sf-on-surface"
                >
                  <button
                    type="button"
                    onClick={() => {
                      setQ(h.keyword);
                      setPage(0);
                      setTimeout(loadPlaces, 0);
                    }}
                    className="hover:text-sf-primary transition"
                  >
                    {h.keyword}
                  </button>
                  <button
                    type="button"
                    aria-label={`Xóa từ khóa ${h.keyword}`}
                    onClick={() => handleDeleteHistory(h.historyId)}
                    className="p-0.5 rounded-full text-sf-on-surface-variant hover:text-sf-status-closed"
                  >
                    <X aria-hidden="true" className="w-3 h-3" />
                  </button>
                </span>
              ))}
            </div>
          </div>
        )}

        {/* Student Quick Presets */}
        <div className="space-y-2">
          <p className="text-xs font-bold text-sf-on-surface-variant">
            Gợi ý nhanh chuẩn Sinh viên:
          </p>
          <div className="flex flex-wrap gap-2">
            {STUDENT_PRESETS.map((preset) => {
              const active = studentPreset === preset.value;
              return (
                <button
                  key={preset.value}
                  type="button"
                  aria-pressed={active}
                  onClick={() => {
                    setStudentPreset(active ? '' : preset.value);
                    setPage(0);
                  }}
                  className={`px-3.5 py-1.5 rounded-full text-xs font-bold transition ${
                    active
                      ? 'bg-sf-primary text-sf-on-primary shadow-sm'
                      : 'bg-sf-soft border border-sf-card-border text-sf-on-surface hover:border-sf-primary/50'
                  }`}
                >
                  {preset.label}
                </button>
              );
            })}
          </div>
        </div>

        {/* Detailed Filter Panel */}
        {showFilters && (
          <div className="pt-3 border-t border-sf-outline-variant/60 space-y-4">
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-3">
              <div>
                <label htmlFor={sortId} className="block text-[11px] font-bold text-sf-on-surface-variant mb-1">
                  Sắp xếp
                </label>
                <select
                  id={sortId}
                  value={sortBy}
                  onChange={(e) => {
                    setSortBy(e.target.value);
                    setPage(0);
                  }}
                  className="w-full px-3 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35"
                >
                  {SORT_OPTIONS.map((o) => (
                    <option key={o.value} value={o.value}>
                      {o.label}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label htmlFor={uniId} className="block text-[11px] font-bold text-sf-on-surface-variant mb-1">
                  Trường đại học
                </label>
                <select
                  id={uniId}
                  value={universityId}
                  onChange={(e) => {
                    setUniversityId(e.target.value);
                    setPage(0);
                  }}
                  className="w-full px-3 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35"
                >
                  <option value="">Tất cả trường</option>
                  {universities.map((u) => (
                    <option key={u.id} value={u.id}>
                      {u.shortName || u.name}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label htmlFor={catId} className="block text-[11px] font-bold text-sf-on-surface-variant mb-1">
                  Danh mục
                </label>
                <select
                  id={catId}
                  value={type}
                  onChange={(e) => {
                    setType(e.target.value);
                    setPage(0);
                  }}
                  className="w-full px-3 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35"
                >
                  <option value="">Tất cả danh mục</option>
                  {categories.map((c) => (
                    <option key={c.categoryId} value={c.name}>
                      {c.name}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label htmlFor={minPriceId} className="block text-[11px] font-bold text-sf-on-surface-variant mb-1">
                  Giá từ (VNĐ)
                </label>
                <input
                  id={minPriceId}
                  type="number"
                  min={0}
                  step={5000}
                  value={minPrice}
                  onChange={(e) => setMinPrice(e.target.value)}
                  onBlur={loadPlaces}
                  placeholder="VD: 15000"
                  className="w-full px-3 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface tabular-nums focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35"
                />
              </div>

              <div>
                <label htmlFor={maxPriceId} className="block text-[11px] font-bold text-sf-on-surface-variant mb-1">
                  Giá đến (VNĐ)
                </label>
                <input
                  id={maxPriceId}
                  type="number"
                  min={0}
                  step={5000}
                  value={maxPrice}
                  onChange={(e) => setMaxPrice(e.target.value)}
                  onBlur={loadPlaces}
                  placeholder="VD: 50000"
                  className="w-full px-3 py-2 text-base sm:text-xs rounded-xl border border-sf-outline-variant bg-sf-surface text-sf-on-surface tabular-nums focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35"
                />
              </div>
            </div>

            {/* Rating + Open Now + Amenities */}
            <div className="flex flex-wrap items-center gap-2">
              <button
                type="button"
                aria-pressed={openNow}
                onClick={() => {
                  setOpenNow((v) => !v);
                  setPage(0);
                }}
                className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full text-xs font-bold transition ${
                  openNow
                    ? 'bg-sf-primary text-sf-on-primary'
                    : 'bg-sf-surface border border-sf-outline-variant text-sf-on-surface-variant'
                }`}
              >
                <Clock aria-hidden="true" className="w-3.5 h-3.5" /> Đang mở cửa
              </button>

              {RATING_OPTIONS.filter((r) => r > 0).map((r) => {
                const active = minRating === r;
                return (
                  <button
                    key={r}
                    type="button"
                    aria-pressed={active}
                    onClick={() => {
                      setMinRating(active ? 0 : r);
                      setPage(0);
                    }}
                    className={`inline-flex items-center gap-1 px-3 py-1.5 rounded-full text-xs font-bold tabular-nums transition ${
                      active
                        ? 'bg-sf-primary text-sf-on-primary'
                        : 'bg-sf-surface border border-sf-outline-variant text-sf-on-surface-variant'
                    }`}
                  >
                    <Star aria-hidden="true" className="w-3 h-3 fill-amber-400 text-amber-500" />
                    Từ {r.toFixed(1)}
                  </button>
                );
              })}

              {AMENITY_OPTIONS.map((am) => {
                const active = amenity === am;
                return (
                  <button
                    key={am}
                    type="button"
                    aria-pressed={active}
                    onClick={() => {
                      setAmenity(active ? '' : am);
                      setPage(0);
                    }}
                    className={`px-3 py-1.5 rounded-full text-xs font-semibold transition ${
                      active
                        ? 'bg-sf-primary-container text-sf-on-primary-container border border-sf-primary/40'
                        : 'bg-sf-surface border border-sf-outline-variant text-sf-on-surface-variant'
                    }`}
                  >
                    {am}
                  </button>
                );
              })}
            </div>
          </div>
        )}
      </AdminCard>

      {error && <AdminErrorBanner message={error} onRetry={loadPlaces} />}

      {loading ? (
        <LoadingSpinner label="Đang tìm quán ăn phù hợp..." />
      ) : places.length === 0 ? (
        <EmptyState
          title="Không tìm thấy quán ăn nào khớp bộ lọc"
          subtitle="Hãy thử bỏ bớt một số điều kiện lọc hoặc mở rộng mức giá."
          action={
            <button
              type="button"
              onClick={resetAllFilters}
              className="px-4 py-2 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold"
            >
              Xóa toàn bộ bộ lọc
            </button>
          }
        />
      ) : (
        <>
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
            {places.map((p) => (
              <StudentPlaceCard
                key={p.placeId}
                place={p}
                isFavorited={favoritedIds[p.placeId]}
                onFavoriteToggle={handleFavoriteToggle}
              />
            ))}
          </div>
          <AdminCard className="overflow-hidden">
            <Pagination
              page={page}
              totalPages={totalPages}
              totalElements={totalElements}
              onPageChange={setPage}
            />
          </AdminCard>
        </>
      )}
    </div>
  );
};
