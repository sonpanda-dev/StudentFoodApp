import React, { useEffect, useId, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import {
  ArrowLeft,
  Clock,
  Flame,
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
import {
  AndroidSectionHeader,
  StudentPlaceHorizontalCard,
} from '../../components/student/PlaceCard';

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

const STUDENT_PRESETS = [
  { value: 'END_OF_MONTH', label: 'Cuối tháng < 25K' },
  { value: 'DAILY_LUNCH', label: 'Cơm trưa 25K–40K' },
  { value: 'STUDY_DEADLINE', label: 'Chạy deadline' },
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

const AMENITY_OPTIONS = ['Wi-Fi', 'Điều hòa', 'Chỗ đậu xe', 'Thanh toán QR', 'Giao hàng', 'Học bài'];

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
  const [showFilters, setShowFilters] = useState(Boolean(type || maxPrice || studentPreset));

  const [categories, setCategories] = useState<CategoryItem[]>([]);
  const [history, setHistory] = useState<SearchHistoryRecord[]>([]);
  const [places, setPlaces] = useState<RestaurantSummary[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const searchInputId = useId();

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

  const loadPlaces = async (queryOverride?: string) => {
    const activeQ = queryOverride !== undefined ? queryOverride : q;
    setLoading(true);
    setError('');
    try {
      const res = await studentApi.searchPlaces({
        q: activeQ.trim() || undefined,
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
    setStudentPreset('');
    setMinPrice('');
    setMaxPrice('');
    setMinRating(0);
    setOpenNow(false);
    setAmenity('');
    setSortBy('rating');
    setPage(0);
    setSearchParams({}, { replace: true });
    loadPlaces('');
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

  return (
    <div className="space-y-4">
      {/* Exact Android Search Header (search.png): Back arrow + Rainbow Pill Search Bar + Filter Toggle */}
      <div className="flex items-center gap-2 pt-1">
        <button
          type="button"
          onClick={() => navigate(-1)}
          aria-label="Quay lại"
          className="p-2 rounded-full text-sf-on-surface hover:bg-sf-surface-variant shrink-0"
        >
          <ArrowLeft aria-hidden="true" className="w-5 h-5" />
        </button>

        <form
          onSubmit={(e) => {
            e.preventDefault();
            runSearch(q);
          }}
          className="sf-rainbow-search flex-1 h-12 rounded-full flex items-center px-3.5 gap-2"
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
            placeholder="Tìm món ăn, quán ngon, địa chỉ..."
            className="w-full bg-transparent text-base sm:text-sm text-sf-on-surface placeholder:text-sf-on-surface-variant/75 focus:outline-none"
          />
          {q && (
            <button
              type="button"
              aria-label="Xóa từ khóa"
              onClick={() => runSearch('')}
              className="p-1 rounded-full text-sf-on-surface-variant hover:text-sf-on-surface"
            >
              <X aria-hidden="true" className="w-4 h-4" />
            </button>
          )}
        </form>

        <button
          type="button"
          aria-label="Bật hoặc tắt bộ lọc nâng cao"
          aria-expanded={showFilters}
          onClick={() => setShowFilters((v) => !v)}
          className={`w-11 h-11 rounded-full border flex items-center justify-center shrink-0 transition ${
            showFilters
              ? 'bg-sf-primary border-sf-primary text-white'
              : 'bg-sf-surface border-sf-outline-variant text-sf-primary'
          }`}
        >
          <SlidersHorizontal aria-hidden="true" className="w-5 h-5" />
        </button>
      </div>

      {/* Popular Searches (Exact Android search.png blush flame pills!) */}
      <section className="space-y-2.5">
        <AndroidSectionHeader title="Tìm kiếm phổ biến" />
        <div className="flex flex-wrap gap-2">
          {POPULAR_SEARCHES.map((kw) => (
            <button
              key={kw}
              type="button"
              onClick={() => runSearch(kw)}
              className={`inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full text-xs font-bold border transition ${
                q.toLowerCase() === kw.toLowerCase()
                  ? 'bg-sf-primary border-sf-primary text-white'
                  : 'bg-sf-soft border-sf-card-border text-sf-primary hover:bg-sf-primary-container'
              }`}
            >
              <Flame aria-hidden="true" className="w-3.5 h-3.5" />
              {kw}
            </button>
          ))}
        </div>
      </section>

      {/* Recent Search History */}
      {history.length > 0 && (
        <section className="space-y-2">
          <div className="flex items-center justify-between">
            <span className="inline-flex items-center gap-1.5 text-xs font-bold text-sf-on-surface-variant">
              <History aria-hidden="true" className="w-3.5 h-3.5 text-sf-primary" /> Gần đây
            </span>
            <button
              type="button"
              onClick={handleClearHistory}
              className="inline-flex items-center gap-1 text-[11px] font-semibold text-sf-on-surface-variant hover:text-sf-primary"
            >
              <Trash2 aria-hidden="true" className="w-3 h-3" /> Xóa tất cả
            </button>
          </div>
          <div className="flex flex-wrap gap-1.5">
            {history.map((h) => (
              <span
                key={h.historyId}
                className="inline-flex items-center gap-1 pl-3 pr-1.5 py-1 rounded-full bg-sf-surface border border-sf-outline-variant/80 text-xs font-semibold"
              >
                <button type="button" onClick={() => runSearch(h.keyword)}>
                  {h.keyword}
                </button>
                <button
                  type="button"
                  aria-label={`Xóa ${h.keyword}`}
                  onClick={async () => {
                    await studentApi.deleteSearchHistoryItem(h.historyId).catch(() => {});
                    setHistory((prev) => prev.filter((x) => x.historyId !== h.historyId));
                  }}
                  className="p-0.5 text-sf-on-surface-variant"
                >
                  <X aria-hidden="true" className="w-3 h-3" />
                </button>
              </span>
            ))}
          </div>
        </section>
      )}

      {/* Student Quick Presets Row */}
      <div className="flex items-center gap-2 overflow-x-auto no-scrollbar pb-0.5">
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
              className={`shrink-0 px-3.5 py-1.5 rounded-full text-xs font-bold transition ${
                active
                  ? 'bg-sf-primary text-white'
                  : 'bg-sf-surface border border-sf-outline-variant/85 text-sf-on-surface'
              }`}
            >
              {preset.label}
            </button>
          );
        })}
      </div>

      {/* Collapsible Advanced Filter Card */}
      {showFilters && (
        <AdminCard className="p-4 space-y-3.5">
          <div className="flex items-center justify-between">
            <span className="text-xs font-extrabold text-sf-on-surface">Bộ lọc chi tiết</span>
            <button
              type="button"
              onClick={resetAllFilters}
              className="inline-flex items-center gap-1 text-xs font-bold text-sf-primary"
            >
              <RotateCcw aria-hidden="true" className="w-3.5 h-3.5" /> Đặt lại
            </button>
          </div>
          <div className="grid grid-cols-2 sm:grid-cols-5 gap-2.5">
            <select
              aria-label="Sắp xếp"
              value={sortBy}
              onChange={(e) => {
                setSortBy(e.target.value);
                setPage(0);
              }}
              className="px-3 py-2 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
            >
              {SORT_OPTIONS.map((o) => (
                <option key={o.value} value={o.value}>
                  {o.label}
                </option>
              ))}
            </select>
            <select
              aria-label="Trường đại học"
              value={universityId}
              onChange={(e) => {
                setUniversityId(e.target.value);
                setPage(0);
              }}
              className="px-3 py-2 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
            >
              <option value="">Tất cả trường</option>
              {universities.map((u) => (
                <option key={u.id} value={u.id}>
                  {u.shortName || u.name}
                </option>
              ))}
            </select>
            <select
              aria-label="Danh mục"
              value={type}
              onChange={(e) => {
                setType(e.target.value);
                setPage(0);
              }}
              className="px-3 py-2 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface"
            >
              <option value="">Tất cả danh mục</option>
              {categories.map((c) => (
                <option key={c.categoryId} value={c.name}>
                  {c.name}
                </option>
              ))}
            </select>
            <input
              type="number"
              aria-label="Giá tối thiểu (VNĐ)"
              min={0}
              step={5000}
              value={minPrice}
              onChange={(e) => setMinPrice(e.target.value)}
              onBlur={() => loadPlaces()}
              placeholder="Giá từ (đ)"
              className="px-3 py-2 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface tabular-nums"
            />
            <input
              type="number"
              aria-label="Giá tối đa (VNĐ)"
              min={0}
              step={5000}
              value={maxPrice}
              onChange={(e) => setMaxPrice(e.target.value)}
              onBlur={() => loadPlaces()}
              placeholder="Giá đến (đ)"
              className="px-3 py-2 text-xs rounded-xl border border-sf-outline-variant bg-sf-surface tabular-nums"
            />
          </div>

          <div className="flex flex-wrap gap-1.5">
            <button
              type="button"
              onClick={() => {
                setOpenNow((v) => !v);
                setPage(0);
              }}
              className={`inline-flex items-center gap-1 px-3 py-1 rounded-full text-xs font-bold ${
                openNow
                  ? 'bg-sf-primary text-white'
                  : 'bg-sf-surface-variant text-sf-on-surface-variant'
              }`}
            >
              <Clock aria-hidden="true" className="w-3 h-3" /> Đang mở
            </button>
            {[4.0, 4.5].map((r) => (
              <button
                key={r}
                type="button"
                onClick={() => {
                  setMinRating(minRating === r ? 0 : r);
                  setPage(0);
                }}
                className={`inline-flex items-center gap-1 px-3 py-1 rounded-full text-xs font-bold tabular-nums ${
                  minRating === r
                    ? 'bg-sf-primary text-white'
                    : 'bg-sf-surface-variant text-sf-on-surface-variant'
                }`}
              >
                <Star aria-hidden="true" className="w-3 h-3 fill-amber-400 text-amber-500" /> ≥{r}
              </button>
            ))}
            {AMENITY_OPTIONS.map((am) => (
              <button
                key={am}
                type="button"
                onClick={() => {
                  setAmenity(amenity === am ? '' : am);
                  setPage(0);
                }}
                className={`px-3 py-1 rounded-full text-xs font-semibold ${
                  amenity === am
                    ? 'bg-sf-primary-container text-sf-primary'
                    : 'bg-sf-surface-variant text-sf-on-surface-variant'
                }`}
              >
                {am}
              </button>
            ))}
          </div>
        </AdminCard>
      )}

      {/* Results Header */}
      <AndroidSectionHeader title={`Kết quả phù hợp (${totalElements})`} />

      {error && <AdminErrorBanner message={error} onRetry={() => loadPlaces()} />}

      {loading ? (
        <LoadingSpinner label="Đang tìm quán ngon..." />
      ) : places.length === 0 ? (
        <EmptyState
          title="Không tìm thấy quán ăn phù hợp"
          subtitle="Thử từ khóa khác hoặc bỏ bớt điều kiện lọc."
          action={
            <button
              type="button"
              onClick={resetAllFilters}
              className="px-4 py-2 rounded-full bg-sf-primary text-white text-xs font-bold"
            >
              Đặt lại bộ lọc
            </button>
          }
        />
      ) : (
        <>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            {places.map((p) => (
              <StudentPlaceHorizontalCard key={p.placeId} place={p} />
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
